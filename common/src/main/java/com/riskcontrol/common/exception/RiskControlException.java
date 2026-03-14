package com.riskcontrol.common.exception;

public class RiskControlException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    private final int errorCode;

    private final String errorMessage;

    public RiskControlException(int errorCode, String errorMessage) {
        super(errorMessage);
        this.errorCode = errorCode;
        this.errorMessage = errorMessage;
    }

    public RiskControlException(String message) {
        super(message);
        this.errorCode = 500;
        this.errorMessage = message;
    }

    public RiskControlException(String message, Throwable cause) {
        super(message, cause);
        this.errorCode = 500;
        this.errorMessage = message;
    }

    public RiskControlException(int errorCode, String errorMessage, Throwable cause) {
        super(errorMessage, cause);
        this.errorCode = errorCode;
        this.errorMessage = errorMessage;
    }

    public int getErrorCode() {
        return errorCode;
    }

    public String getErrorMessage() {
        return errorMessage;
    }
}
