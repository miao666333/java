package com.gccloud.idc.agentgateway.controller;

import com.alibaba.fastjson.JSONObject;
import com.gccloud.idc.agentgateway.model.CallbackAckResponse;
import com.gccloud.idc.agentgateway.service.CallbackService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 主智能体异步回调接收接口。
 */
@RestController
@RequestMapping("/api")
public class AgentCallbackController {

    private final CallbackService callbackService;

    public AgentCallbackController(CallbackService callbackService) {
        this.callbackService = callbackService;
    }

    /**
     * 接收统一事件帧并快速确认。
     *
     * @param requestJson 回调请求体
     * @return 固定确认结构
     */
    @PostMapping("/agent/callback")
    public ResponseEntity<CallbackAckResponse> receiveCallback(@RequestBody JSONObject requestJson) {
        try {
            return ResponseEntity.ok(callbackService.handle(requestJson));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(CallbackAckResponse.fail(400, e.getMessage()));
        }
    }
}
