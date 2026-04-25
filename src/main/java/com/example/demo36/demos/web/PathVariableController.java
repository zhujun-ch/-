
package com.example.demo36.demos.web;

import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.ResponseBody;

@Controller
@Api(tags = "路径变量接口", description = "演示路径变量的使用")
public class PathVariableController {


    @ApiOperation(value = "获取用户角色", notes = "通过用户 ID 和角色 ID 获取信息")
    @RequestMapping(value = "/user/{userId}/roles/{roleId}", method = RequestMethod.GET)
    @ResponseBody
    public String getLogin(
            @ApiParam(value = "用户 ID", required = true) @PathVariable("userId") String userId,
            @ApiParam(value = "角色 ID", required = true) @PathVariable("roleId") String roleId) {
        return "User Id : " + userId + " Role Id : " + roleId;
    }


    @ApiOperation(value = "正则表达式测试", notes = "测试路径变量的正则表达式匹配")
    @RequestMapping(value = "/javabeat/{regexp1:[a-z-]+}", method = RequestMethod.GET)
    @ResponseBody
    public String getRegExp(
            @ApiParam(value = "正则匹配参数", required = true) @PathVariable("regexp1") String regexp1) {
        return "URI Part : " + regexp1;
    }
}
