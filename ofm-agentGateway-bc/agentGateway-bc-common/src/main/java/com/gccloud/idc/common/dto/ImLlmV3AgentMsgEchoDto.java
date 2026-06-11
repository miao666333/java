package com.gccloud.idc.common.dto;

import com.alibaba.fastjson.JSONObject;
import com.gccloud.starter.plugins.validator.group.Insert;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.experimental.Accessors;

import javax.validation.constraints.NotNull;
import java.io.Serializable;
import java.util.List;

/**
 * @ClassName: ImLlmV3AgentMsgEchoDto
 * @Description: 实现功能【大模型V3智能体消息回显DTO】
 * @Author: tang.jiaqi
 * @CreateTime: 2024-10-18 09:48
 **/
@Data
@Accessors(chain = true)
@ApiModel("大模型V3智能体消息回显DTO")
public class ImLlmV3AgentMsgEchoDto implements Serializable {
    private static final long serialVersionUID = 1L;

    /**
     * 消息内容
     */
    //@NotNull(message = "消息内容不能为空")
    @ApiModelProperty(name = "data", value = "消息内容")
    private JSONObject data;
    /**
     * 消息内容
     */
    //@NotNull(message = "消息内容不能为空")
    @ApiModelProperty(name = "data", value = "消息内容")
    private List<JSONObject> msgCards;

    /**
     * 透传参数
     */
    @NotNull(message = "透传参数不能为空", groups = {Insert.class})
    @ApiModelProperty(name = "callbackLabel", value = "透传参数", required = true)
    private JSONObject callbackLabel;
}
