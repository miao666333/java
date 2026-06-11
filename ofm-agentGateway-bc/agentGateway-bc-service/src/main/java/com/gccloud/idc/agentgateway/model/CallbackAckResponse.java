package com.gccloud.idc.agentgateway.model;

/**
 * 回调确认响应体。
 */
public class CallbackAckResponse {

    private Integer code;
    private String message;

    public static CallbackAckResponse success() {
        CallbackAckResponse response = new CallbackAckResponse();
        response.setCode(0);
        response.setMessage("success");
        return response;
    }

    public static CallbackAckResponse fail(Integer code, String message) {
        CallbackAckResponse response = new CallbackAckResponse();
        response.setCode(code);
        response.setMessage(message);
        return response;
    }

    public Integer getCode() {
        return code;
    }

    public void setCode(Integer code) {
        this.code = code;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }
}
