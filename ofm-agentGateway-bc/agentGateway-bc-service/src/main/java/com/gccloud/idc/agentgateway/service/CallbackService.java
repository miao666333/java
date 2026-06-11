package com.gccloud.idc.agentgateway.service;

import com.alibaba.fastjson.JSONObject;
import com.gccloud.idc.agentgateway.model.CallbackAckResponse;

/**
 * 主智能体回调业务处理接口。
 */
public interface CallbackService {

    /**
     * 校验并处理回调请求。
     *
     * @param requestJson 回调请求体
     * @return 回调确认响应
     */
    CallbackAckResponse handle(JSONObject requestJson);
}
