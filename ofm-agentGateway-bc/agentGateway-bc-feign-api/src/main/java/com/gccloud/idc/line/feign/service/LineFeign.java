package com.gccloud.idc.line.feign.service;

import com.gccloud.feign.filter.FeignRequestFilter;
import com.gccloud.idc.common.dto.ImLlmV3AgentMsgEchoDto;
import com.gccloud.starter.common.vo.R;
import io.swagger.annotations.ApiOperation;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

/**
 * 实现功能【直通车feign接口】
 *
 * @author hu.hongdou
 * @date 2022/4/9 16:50
 */
@FeignClient(name = "${application.line.name:line}", path = "${application.line.path:/line}", contextId = "line", configuration = {FeignRequestFilter.class})
public interface LineFeign {
    @PostMapping("/im_llm_v3_agent/externalSystemMsgEcho4Agent")
    @ApiOperation(value = "大模型智能体消息回显接口-智能体回调", notes = "大模型V智能体消息回显接口-智能体回调", produces = MediaType.APPLICATION_JSON_VALUE)
    R<Long> externalSystemMsgEcho4Agent(@RequestBody ImLlmV3AgentMsgEchoDto dto);



}
