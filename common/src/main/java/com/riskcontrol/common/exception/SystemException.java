package com.riskcontrol.common.exception;

public class SystemException extends RiskControlException {

    private static final long serialVersionUID = 1L;

    public SystemException(String message) {
        super(500, message);
    }

    public SystemException(int errorCode, String message) {
        super(errorCode, message);
    }

    public SystemException(String message, Throwable cause) {
        super(500, message, cause);
    }

    public SystemException(int errorCode, String message, Throwable cause) {
        super(errorCode, message, cause);
    }
}
