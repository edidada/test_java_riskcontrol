package com.riskcontrol.decision.service.impl;

import com.riskcontrol.decision.model.DecisionCommand;
import com.riskcontrol.decision.model.RiskListMatch;
import com.riskcontrol.decision.service.RiskListService;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class JdbcRiskListService implements RiskListService {

    private static final String ACTIVE_BLACKLIST_SQL =
            "select subject_type, subject_value, reason from rc_list_entry " +
                    "where tenant_id = ? and list_type = 'BLACK' and status = 1 " +
                    "and (start_time is null or start_time <= current_timestamp) " +
                    "and (end_time is null or end_time > current_timestamp) " +
                    "and ((subject_type = 'USER' and subject_value = ?) " +
                    "or (subject_type = 'ACCOUNT' and subject_value = ?) " +
                    "or (subject_type = 'DEVICE' and subject_value = ?) " +
                    "or (subject_type = 'IP' and subject_value = ?))";

    private final JdbcTemplate jdbcTemplate;

    public JdbcRiskListService(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    // Note 2: cache high-frequency blacklist lookups (TTL configured in RedisCacheConfig).
    // Key combines the subject dimensions so identical decision inputs hit the cache.
    @Override
    @Cacheable(cacheNames = "risklist:blacklist",
            key = "#command.tenantId + ':' + #command.subjectId + ':' + #command.accountId + ':' + #command.deviceId + ':' + #command.ip")
    public List<RiskListMatch> findActiveBlacklistMatches(DecisionCommand command) {
        return jdbcTemplate.query(ACTIVE_BLACKLIST_SQL,
                (rs, rowNum) -> {
                    RiskListMatch match = new RiskListMatch();
                    match.setSubjectType(rs.getString("subject_type"));
                    match.setSubjectValue(rs.getString("subject_value"));
                    match.setReason(rs.getString("reason"));
                    return match;
                },
                command.getTenantId(),
                valueOrImpossible(command.getSubjectId()),
                valueOrImpossible(command.getAccountId()),
                valueOrImpossible(command.getDeviceId()),
                valueOrImpossible(command.getIp()));
    }

    private String valueOrImpossible(String value) {
        return value == null || value.trim().isEmpty() ? "__RISK_LIST_VALUE_NOT_PRESENT__" : value.trim();
    }
}
