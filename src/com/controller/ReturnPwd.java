package com.controller;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.db.Session;
import cn.hutool.http.HttpRequest;
import com.pojo.Employee;
import com.service.EmployeeService;
import com.util.SendEmail;
import org.apache.ibatis.annotations.Param;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.ResponseBody;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpSession;
import java.util.List;

@Controller
public class ReturnPwd {

    @Autowired
    private EmployeeService employeeService;

    @RequestMapping("returnPwd")
    public String returnPwd() {
        return "returnpwd";
    }

    @RequestMapping(value = "sendMail",produces = "text/plain;charset=utf-8")
    @ResponseBody
    public String sendMail(Integer id,String newPassword,String email,String securityCode,HttpServletRequest request) {
        HttpSession session = request.getSession();
        List<Employee> data = employeeService.searchById(id);
        if (CollUtil.isEmpty(data)) {
            return "输入的工号有误！";
        }
        if (email.equals(data.get(0).getEmail())) {
            String s = SendEmail.sendMail(email);
            session.setAttribute("securityCode",s);
            return "发送成功";
        }else {
            return "输入的电子邮箱有误";
        }
    }

    @RequestMapping(value = "rePassword",method = RequestMethod.POST,produces = "text/plain;charset=utf-8")
    @ResponseBody
    public String rePassword(Integer id, String newPassword, String securityCode , String email, HttpServletRequest request) {
        HttpSession session = request.getSession();
        String code = (String) session.getAttribute("securityCode");
        List<Employee> data = employeeService.searchById(id);
        if (code.equals(securityCode)) {
            data.get(0).setPassword(newPassword);
            employeeService.update(data.get(0));
            return "0";
        }else {
            return "1";
        }
    }
}
