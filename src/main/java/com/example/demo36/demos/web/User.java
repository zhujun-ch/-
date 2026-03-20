package com.example.demo36.demos.web;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

@ApiModel(value = "用户实体", description = "表示系统中的用户对象")
public class User {

    private String name;

    private String age;

    @ApiModelProperty(value = "用户名称", example = "张三", position = 1)
    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    @ApiModelProperty(value = "用户年龄", example = "25", position = 2)
    public Integer getAge() {
        return Integer.parseInt(age);
    }

    public void setAge(Integer age) {
        this.age = age.toString();
    }
}
