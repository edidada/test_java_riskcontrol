package com.riskcontrol.api.controller;

import com.riskcontrol.api.dto.SceneMetaResponse;
import com.riskcontrol.common.response.BaseResponse;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1")
public class MetaApiController {

    @GetMapping("/health")
    public BaseResponse<Map<String, Object>> health() {
        Map<String, Object> data = new LinkedHashMap<String, Object>();
        data.put("status", "UP");
        data.put("service", "riskcontrol-application");
        data.put("serverTime", OffsetDateTime.now().toString());
        data.put("scenesEndpoint", "/api/v1/meta/scenes");
        return BaseResponse.success("健康检查成功", data);
    }

    @GetMapping("/meta/scenes")
    public BaseResponse<List<SceneMetaResponse>> scenes() {
        List<SceneMetaResponse> scenes = new ArrayList<SceneMetaResponse>();
        scenes.add(scene("PAYMENT_PRE", "支付前置风控", "支付受理前的实时交易决策", true, true));
        scenes.add(scene("WITHDRAWAL", "提现风控", "提现申请前的账户和交易风险校验", true, true));
        scenes.add(scene("LOGIN_REGISTER", "登录注册风控", "登录、注册和设备接入风险识别", true, false));
        scenes.add(scene("SECURITIES_TRADE", "证券交易风控", "证券交易和账户行为监测", true, true));
        scenes.add(scene("AML_LARGE_TRANSACTION", "AML大额交易识别", "大额交易识别与报送前筛查", false, true));
        scenes.add(scene("AML_SUSPICIOUS_TRANSACTION", "AML可疑交易识别", "可疑交易分析与调查流转", false, true));
        scenes.add(scene("MANUAL_REVIEW", "人工审核复核", "人工复核和反馈标签回流场景", false, false));
        return BaseResponse.success("查询成功", scenes);
    }

    private SceneMetaResponse scene(String code, String name, String description, boolean realTime, boolean batchSupported) {
        SceneMetaResponse response = new SceneMetaResponse();
        response.setSceneCode(code);
        response.setSceneName(name);
        response.setDescription(description);
        response.setRealTime(realTime);
        response.setBatchSupported(batchSupported);
        return response;
    }
}
