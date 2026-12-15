package com.terry.workordersystem.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class CreateTicketDTO {
    @NotBlank(message = "工单标题不能为空")
    @Size( max = 100,message ="工单标题不能超过100字" )
    private String title;
    @Size(max=1000,message = "描述不能超过1000字")
    private String description;
}
