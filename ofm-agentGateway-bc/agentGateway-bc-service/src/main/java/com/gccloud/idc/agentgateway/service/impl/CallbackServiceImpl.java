package com.gccloud.idc.agentgateway.service.impl;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.gccloud.idc.agentgateway.model.CallbackAckResponse;
import com.gccloud.idc.agentgateway.service.CallbackService;
import com.gccloud.idc.common.dto.ImLlmV3AgentMsgEchoDto;
import com.gccloud.idc.components.cache.JedisPoolUtil;
import com.gccloud.idc.components.cache.constant.CommonRedisGroupNameConst;
import com.gccloud.idc.line.feign.service.LineFeign;
import com.gccloud.idc.log.client.ClientModelFactory;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.Map;

/**
 * 主智能体回调业务处理实现。
 */
@Slf4j
@Service
public class CallbackServiceImpl implements CallbackService {

    private static final String BIZ_TYPE_INSTANT_MESSAGING = "instant_messaging";
    private static final String REDIS_KEY_PREFIX = "SZYG_AGNET_";
    private static final String STREAMING_CONTENT = "STREAMING_CONTENT_";
    private static final String SZYG_COMMAND_TYPE = "SZYG_COMMAND_TYPE_";

    @Resource
    private ClientModelFactory clientModelFactory;
    @Resource
    private JedisPoolUtil jedisPoolUtil;
    @Resource
    private LineFeign lineFeign;
    /**
     * 校验并处理回调请求。
     *
     * @param requestJson 回调请求体
     * @return 回调确认响应
     */
    @Override
    public CallbackAckResponse handle(JSONObject requestJson) {
        JSONObject header = requestJson == null ? null : requestJson.getJSONObject("header");
        String sessionId = header == null ? null : header.getString("sessionId");
        try {
            log.info("------------------------超级数字员工回调开始，入参【{}】--------------------------------", JSON.toJSONString(requestJson));
            JSONObject payload = requestJson.getJSONObject("payload");
            //消息卡片结构数据
            //JSONObject data=payload.getJSONObject("data");
            //JSONObject event= requestJson.getJSONObject("event");
            //if (data == null) {
            //    return CallbackAckResponse.success();
            //}
            // data 可能为空
            //JSONObject msgContent = data == null ? null : data.getJSONObject("msgContent");
            //if (msgContent == null){
            //    return CallbackAckResponse.success();
            //}

            JSONObject data = getJsonObjectSafely(payload, "data", sessionId);
            if (data == null) {
                log.info("回调忽略：payload.data为空或非JSON对象, sessionId={}, data={}",
                        sessionId, payload == null ? null : payload.get("data"));
                return CallbackAckResponse.success();
            }

            JSONObject msgContent = getJsonObjectSafely(data, "msgContent", sessionId);
            if (msgContent == null) {
                log.info("回调忽略：data.msgContent为空或非JSON对象, sessionId={}, data={}",
                        sessionId, JSON.toJSONString(data));
                return CallbackAckResponse.success();
            }
            clientModelFactory.log(BIZ_TYPE_INSTANT_MESSAGING, sessionId, "0",
                    "", "数字员工智能体回调开始, 入参【" + JSON.toJSONString(requestJson) + "】", null);
            //获取callbacklabel
            String callbackLabelText = jedisPoolUtil.getRedis(REDIS_KEY_PREFIX + sessionId, CommonRedisGroupNameConst.IM);
            if (isBlank(callbackLabelText)) {
                clientModelFactory.log(BIZ_TYPE_INSTANT_MESSAGING, sessionId, "1",
                        "", "数字员工智能体回调失败: callbackLabel为空", null);
               return CallbackAckResponse.fail(400, "直通车不存在该会话");
            }
            ImLlmV3AgentMsgEchoDto echoDto = new ImLlmV3AgentMsgEchoDto();
            echoDto.setCallbackLabel(JSONObject.parseObject(callbackLabelText));
            echoDto.setData(msgContent);
            clientModelFactory.log(BIZ_TYPE_INSTANT_MESSAGING, sessionId, "0",
                    "", "数字员工智能体回调回显接口,入参【" + JSON.toJSONString(echoDto) + "】", null);
            lineFeign.externalSystemMsgEcho4Agent(echoDto);
            clientModelFactory.log(BIZ_TYPE_INSTANT_MESSAGING, sessionId, "0",
                    "", "数字员工智能体回调完成", null);
            return CallbackAckResponse.success();
        } catch (Exception e) {
            clientModelFactory.log(BIZ_TYPE_INSTANT_MESSAGING, sessionId, "0",
                    "", "数字员工智能体回调异常: " + e.getMessage(), null);
            log.error("数字员工智能体回调异常, sessionId={}", sessionId, e);
            throw e;
        }
    }


    /**
     * 简单空白判断，避免引入额外依赖。
     *
     * @param value 字符串值
     * @return 是否为空白
     */
    private boolean isBlank(String value) {
        return value == null || value.trim().isEmpty();
    }

    /**
     * 安全取 JSONObject
     * @param parent
     * @param key
     * @param sessionId
     * @return
     */
    private JSONObject getJsonObjectSafely(JSONObject parent, String key, String sessionId) {
        if (parent == null || StringUtils.isBlank(key)) {
            return null;
        }

        Object obj = parent.get(key);
        if (obj == null) {
            return null;
        }

        try {
            if (obj instanceof JSONObject) {
                return (JSONObject) obj;
            }

            if (obj instanceof Map) {
                return new JSONObject((Map<String, Object>) obj);
            }

            if (obj instanceof String && StringUtils.isNotBlank((String) obj)) {
                return JSON.parseObject((String) obj);
            }

            log.info("字段不是JSONObject类型, sessionId={}, key={}, type={}, value={}",
                    sessionId, key, obj.getClass().getName(), JSON.toJSONString(obj));
            return null;
        } catch (Exception e) {
            log.warn("字段转换JSONObject失败, sessionId={}, key={}, value={}",
                    sessionId, key, obj, e);
            return null;
        }
    }
}
