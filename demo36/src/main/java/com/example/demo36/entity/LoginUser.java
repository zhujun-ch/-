package com.example.demo36.entity;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
@ApiModel(value = "登录用户", description = "用于用户登录的实体")
public class LoginUser {
    
    @ApiModelProperty(value = "用户名", required = true, example = "admin")
    private String username;
    
    @ApiModelProperty(value = "密码", required = true, example = "123456")
    private String password;
    
    @ApiModelProperty(value = "角色", hidden = true)
    private String role;
}
