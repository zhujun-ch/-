package com.example.demo36.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 登录响应 VO
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@ApiModel(value = "登录响应", description = "登录成功返回的用户信息和Token")
public class LoginVO {

    @ApiModelProperty(value = "访问令牌")
    private String token;

    @ApiModelProperty(value = "Token前缀", example = "Bearer ")
    private String tokenHead;

    @ApiModelProperty(value = "有效期(秒)", example = "86400")
    private Long expiresIn;

    @ApiModelProperty(value = "用户ID", example = "1")
    private Long userId;

    @ApiModelProperty(value = "用户名", example = "admin")
    private String username;

    @ApiModelProperty(value = "角色", example = "ADMIN")
    private String role;

    @ApiModelProperty(value = "头像URL", example = "/images/avatar.png")
    private String avatar;
}
