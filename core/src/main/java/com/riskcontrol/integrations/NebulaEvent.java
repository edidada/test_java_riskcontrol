package com.riskcontrol.integrations;

import lombok.Data;

import java.io.Serializable;
import java.util.List;

@Data
public class NebulaEvent implements Serializable {

    private static final long serialVersionUID = 1L;

    private String eventId;

    private String eventType;

    private String source;

    private Long timestamp;

    private String userId;

    private String sessionId;

    private String ipAddress;

    private String userAgent;

    private String deviceFingerprint;

    private String location;

    private List<NebulaVariable> variables;

    private String metadata;
}
