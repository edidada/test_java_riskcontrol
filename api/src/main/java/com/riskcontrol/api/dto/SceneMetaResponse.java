package com.riskcontrol.api.dto;

import lombok.Data;

import java.io.Serializable;

@Data
public class SceneMetaResponse implements Serializable {

    private static final long serialVersionUID = 1L;

    private String sceneCode;

    private String sceneName;

    private String description;

    private boolean realTime;

    private boolean batchSupported;
}
