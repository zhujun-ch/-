package com.example.demo36.demos.web;

import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;

@Controller
@Api(tags = "基础接口", description = "包含基本的 Hello World 和用户相关接口")
public class BasicController {

    // http://127.0.0.1:8080/hello?name=lisi
    @ApiOperation(value = "问候接口", notes = "根据传入的 name 参数返回问候语")
    @RequestMapping("/hello")
    @ResponseBody
    public String hello(
            @ApiParam(value = "用户名称", defaultValue = "unknown user")
            @RequestParam(name = "name", defaultValue = "unknown user") String name) {
        return "Hello " + name;
    }

    // http://127.0.0.1:8080/user
    @ApiOperation(value = "获取用户信息", notes = "返回一个示例用户对象")
    @RequestMapping("/user")
    @ResponseBody
    public User user() {
        User user = new User();
        user.setName("theonefx");
        user.setAge(666);
        return user;
    }


    // http://127.0.0.1:8080/save_user?name=newName&age=11
    @ApiOperation(value = "保存用户", notes = "接收用户参数并返回保存信息")
    @RequestMapping("/save_user")
    @ResponseBody
    public String saveUser(User u) {
        return "user will save: name=" + u.getName() + ", age=" + u.getAge();
    }

    // http://127.0.0.1:8080/html
    @RequestMapping("/html")
    public String html() {
        return "index.html";
    }

    @ModelAttribute
    public void parseUser(@RequestParam(name = "name", defaultValue = "unknown user") String name
            , @RequestParam(name = "age", defaultValue = "12") Integer age, User user) {
        user.setName("zhangsan");
        user.setAge(18);
    }
}
