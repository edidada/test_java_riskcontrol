package com.riskcontrol.common.exception;

public class BusinessRuleException extends RiskControlException {

    private static final long serialVersionUID = 1L;

    public BusinessRuleException(String message) {
        super(400, message);
    }

    public BusinessRuleException(int errorCode, String message) {
        super(errorCode, message);
    }

    public BusinessRuleException(String message, Throwable cause) {
        super(400, message, cause);
    }

    public BusinessRuleException(int errorCode, String message, Throwable cause) {
        super(errorCode, message, cause);
    }
}
