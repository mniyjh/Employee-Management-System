package com.controller;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.servlet.http.HttpServletRequest;

import com.service.DepartService;
import com.service.EmployeeDepartService;
import com.service.LeaveService;
import com.util.TimeConversion;
import org.apache.shiro.SecurityUtils;
import org.apache.shiro.authz.annotation.RequiresRoles;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;

import com.pojo.Employee;
import com.randomPwd.RandomPwd;
import com.service.EmployeeService;
import com.util.Page;

/**
 * 员工控制器，用于处理与员工相关的请求.
 */
@Controller
public class EmployeeController {
    @Autowired
    private EmployeeService employeeService; // 注入员工服务
    @Autowired
    private LeaveService leaveService;       // 注入请假服务
    @Autowired
    private DepartService departService;     // 注入部门服务

    /**
     * 获取所有员工列表.
     *
     * @param page 分页信息
     * @return 员工列表及分页信息
     */
    @RequiresRoles("admin") // 只有管理员角色才能访问
    @RequestMapping(value = "list", method = RequestMethod.GET)
    @ResponseBody
    public Map<String, Object> listAll(Page page) {
        List<Employee> list = employeeService.list(page); // 获取员工列表
        TimeConversion.timetoString(list);                // 将时间转换为字符串格式
        TimeConversion.birthtimetoString(list);           // 将出生时间转换为字符串格式
        Map<String, Object> map = new HashMap<>();
        map.put("code", 0); // 状态码
        map.put("msg", ""); // 消息
        map.put("count", employeeService.total()); // 总数
        map.put("data", list); // 员工数据
        return map;
    }

    /**
     * 根据部门ID获取员工列表.
     *
     * @param page 分页信息
     * @return 员工列表及分页信息
     */
    @RequestMapping(value = "list-by-departId", method = RequestMethod.GET)
    @ResponseBody
    public Map<String, Object> listAllDepart(Page page) {
        Integer id = (Integer) SecurityUtils.getSubject().getPrincipal(); // 获取当前用户ID
        page.setDept_id(leaveService.selectDept_id(id)); // 设置部门ID
        List<Employee> list = employeeService.listByDepartId(page); // 获取部门员工列表
        Map<String, Object> map = new HashMap<>();
        map.put("code", 0); // 状态码
        map.put("msg", ""); // 消息
        map.put("count", page.getCount()); // 当前页数量
        map.put("data", list); // 员工数据
        map.put("total", employeeService.totalDepart(page.getDept_id())); // 部门员工总数
        return map;
    }

    /**
     * 添加员工信息.
     *
     * @param employee 员工信息
     * @return 添加结果
     */
    @RequestMapping(value = "add", method = RequestMethod.POST)
    @ResponseBody
    public Map<String, Object> add(@RequestBody Employee employee) {
        int result = employeeService.add(employee); // 添加员工信息
        System.out.println(employee); // 打印员工信息
        Map<String, Object> map = new HashMap<>();
        if (result > 0) {
            map.put("status", 1); // 添加成功
        } else {
            map.put("status", 0); // 添加失败
        }
        return map;
    }

    /**
     * 添加员工详细信息.
     *
     * @param employee 员工详细信息
     * @return 添加结果
     */
    @RequestMapping(value = "addEmployeeInfo", method = RequestMethod.POST)
    @ResponseBody
    public Map<String, Object> addEmployeeInfo(@RequestBody Employee employee) {
        int result = employeeService.addInfo(employee); // 添加员工详细信息
        Map<String, Object> map = new HashMap<>();
        if (result > 0) {
            map.put("status", 1); // 添加成功
        } else {
            map.put("status", 0); // 添加失败
        }
        return map;
    }

    /**
     * 根据ID删除员工.
     *
     * @param request 请求对象
     * @return 删除结果
     */
    @RequestMapping(value = "delete", method = RequestMethod.POST)
    @ResponseBody
    public Map<String, Object> deleteById(HttpServletRequest request) {
        Map<String, Object> map = new HashMap<>();
        int id = Integer.parseInt(request.getParameter("id")); // 获取员工ID
        int result = employeeService.delete(id); // 删除员工
        if (result > 0) {
            map.put("status", 1); // 删除成功
        } else {
            map.put("status", 0); // 删除失败
        }
        return map;
    }

    /**
     * 批量删除员工.
     *
     * @param ids 员工ID数组
     * @return 删除结果
     */
    @RequestMapping(value = "deleteBatch", method = RequestMethod.POST)
    @ResponseBody
    public Map<String, Object> removeBatch(@RequestParam("ids[]") int ids[]) {
        int result = employeeService.deleteBatch(ids); // 批量删除员工
        Map<String, Object> map = new HashMap<>();
        if (result == ids.length) {
            map.put("status", 1); // 删除成功
        } else {
            map.put("status", 0); // 删除失败
        }
        return map;
    }

    /**
     * 根据ID搜索员工.
     *
     * @param id 员工ID
     * @return 员工信息
     */
    @RequiresRoles("admin") // 只有管理员角色才能访问
    @RequestMapping(value = "search-from-id", method = RequestMethod.GET)
    @ResponseBody
    public Map<String, Object> searchById(@RequestParam("id") Integer id) {
        if (id == null) {
            id = (Integer) SecurityUtils.getSubject().getPrincipal(); // 获取当前用户ID
        }
        List<Employee> data = employeeService.searchById(id); // 根据ID搜索员工
        TimeConversion.timetoString(data); // 将时间转换为字符串格式
        TimeConversion.birthtimetoString(data); // 将出生时间转换为字符串格式
        Map<String, Object> map = new HashMap<>();
        map.put("code", 0); // 状态码
        map.put("msg", ""); // 消息
        map.put("count", 8); // 每页显示数量
        map.put("data", data); // 员工数据
        map.put("total", data.size()); // 总数
        return map;
    }

    /**
     * 根据姓名搜索员工.
     *
     * @param request 请求对象
     * @return 员工信息
     */
    @RequestMapping(value = "search-from-name", method = RequestMethod.GET)
    @ResponseBody
    public Map<String, Object> searchByname(HttpServletRequest request) {
        String name = request.getParameter("name"); // 获取员工姓名
        Integer start;
        Integer count;
        if (request.getParameter("start") != null) {
            start = Integer.valueOf(request.getParameter("start")); // 获取起始位置
            count = Integer.valueOf(request.getParameter("count")); // 获取数量
        } else {
            int page = Integer.valueOf(request.getParameter("page")); // 获取页码
            count = Integer.valueOf(request.getParameter("limit")); // 获取每页数量
            start = (page - 1) * count; // 计算起始位置
        }
        Map<String, Object> map1 = new HashMap<>();
        map1.put("name", name); // 设置姓名
        map1.put("start", start); // 设置起始位置
        map1.put("count", count); // 设置数量
        List<Employee> list = employeeService.searchByName(map1); // 根据姓名搜索员工
        TimeConversion.timetoString(list); // 将时间转换为字符串格式
        TimeConversion.birthtimetoString(list); // 将出生时间转换为字符串格式
        Map<String, Object> map = new HashMap<>();
        map.put("code", 0); // 状态码
        map.put("msg", ""); // 消息
        map.put("count", list.size()); // 当前页数量
        map.put("data", list); // 员工数据
        map.put("total", employeeService.totalByName(name)); // 总数
        System.out.println(employeeService.totalByName(name)); // 打印总数
        return map;
    }

    /**
     * 根据ID搜索员工信息.
     *
     * @return 员工信息
     */

    @RequestMapping(value = "search-to-id", method = RequestMethod.GET)
    @ResponseBody
    public Map<String, Object> searchToId() {
        int id = (Integer) SecurityUtils.getSubject().getPrincipal();
        List<Employee> list = employeeService.searchById(id);
        TimeConversion.timetoString(list);
        TimeConversion.birthtimetoString(list);
        Map<String, Object> map = new HashMap<>();
        map.put("code", 0);
        map.put("msg", "");
        map.put("count", list.size());
        map.put("data", list);
        map.put("total", list.size());
        return map;
    }

    /**
     * 根据ID搜索员工信息.
     *
     * @param id 员工ID
     * @return 员工信息及状态码
     */
    @RequestMapping(value = "search-to-id-info", method = RequestMethod.GET)
    @ResponseBody
    public Map<String, Object> searchToIdInfo(@RequestParam("id") Integer id) {
        List<Employee> list = employeeService.searchById(id); // 根据ID搜索员工信息
        TimeConversion.timetoString(list); // 将时间转换为字符串格式
        TimeConversion.birthtimetoString(list); // 将出生时间转换为字符串格式
        Map<String, Object> map = new HashMap<>();
        map.put("code", 0); // 状态码
        map.put("msg", ""); // 消息
        map.put("count", 8); // 每页显示数量
        map.put("data", list); // 员工数据
        map.put("total", 1); // 总数
        return map;
    }

    /**
     * 管理员根据ID搜索员工信息.
     *
     * @param id 员工ID
     * @return 员工信息及状态码
     */
    @RequestMapping(value = "manager-search-to-id-info", method = RequestMethod.GET)
    @ResponseBody
    public Map<String, Object> searchManagerInfo(@RequestParam("id") Integer id) {
        Map<String, Integer> map1 = new HashMap<>();
        // map1.put("dept_id", departService.selectDepartIdByEid(id)); // 获取员工所在部门ID
        List<Employee> list = employeeService.searchById(id); // 根据ID搜索员工信息
        map1.put("id", id); // 设置员工ID
        // List<Employee> list = employeeService.managerSelectById(map1); // 管理员搜索员工信息
        Map<String, Object> map = new HashMap<>();
        map.put("code", 0); // 状态码
        map.put("msg", ""); // 消息
        map.put("count", 8); // 每页显示数量
        map.put("data", list); // 员工数据
        map.put("total", 1); // 总数
        return map;
    }

    /**
     * 根据部门名称搜索员工信息.
     *
     * @param request 请求对象
     * @return 员工信息及分页信息
     */
    @RequiresRoles("admin") // 只有管理员角色才能访问
    @RequestMapping(value = "search-from-depart", method = RequestMethod.GET)
    @ResponseBody
    public Map<String, Object> searchByDepart(HttpServletRequest request) {
        String depart = request.getParameter("depart"); // 获取部门名称
        int did = departService.selectDepartId(depart); // 获取部门ID
        Integer start;
        Integer count;
        if (request.getParameter("start") != null) {
            start = Integer.valueOf(request.getParameter("start")); // 获取起始位置
            count = Integer.valueOf(request.getParameter("count")); // 获取数量
        } else {
            int page = Integer.valueOf(request.getParameter("page")); // 获取页码
            count = Integer.valueOf(request.getParameter("limit")); // 获取每页数量
            start = (page - 1) * count; // 计算起始位置
        }
        Map<String, Object> map1 = new HashMap<>();
        map1.put("start", start); // 设置起始位置
        map1.put("count", count); // 设置数量
        map1.put("did", did); // 设置部门ID
        List<Employee> data = employeeService.searchByDepart(map1); // 根据部门搜索员工信息
        TimeConversion.timetoString(data); // 将时间转换为字符串格式
        TimeConversion.birthtimetoString(data); // 将出生时间转换为字符串格式
        Map<String, Object> map = new HashMap<>();
        map.put("code", 0); // 状态码
        map.put("msg", ""); // 消息
        map.put("count", count); // 当前页数量
        map.put("data", data); // 员工数据
        map.put("total", employeeService.totalDepart(did)); // 部门员工总数
        return map;
    }

    /**
     * 更新员工信息.
     *
     * @param employee 员工信息
     * @return 更新结果
     */
    @RequiresRoles("admin") // 只有管理员角色才能访问
    @RequestMapping(value = "update", method = RequestMethod.POST)
    @ResponseBody
    public Map<String, Object> update(@RequestBody Employee employee) {
        int result = employeeService.update(employee); // 更新员工信息
        Map<String, Object> map = new HashMap<>();
        if (result > 0) {
            map.put("status", 1); // 更新成功
        } else {
            map.put("status", 0); // 更新失败
        }
        return map;
    }

    /**
     * 根据当前用户ID更新员工信息.
     *
     * @param employee 员工信息
     * @return 更新结果
     */
    @RequestMapping(value = "updateById", method = RequestMethod.POST)
    @ResponseBody
    public Map<String, Object> updateById(@RequestBody Employee employee) {
        int id = (Integer) SecurityUtils.getSubject().getPrincipal(); // 获取当前用户ID
        employee.setId(id); // 设置员工ID
        Map<String, Object> map = new HashMap<>();
        int result = employeeService.updateById(employee); // 更新员工信息
        if (result > 0) {
            map.put("status", 1); // 更新成功
        } else {
            map.put("status", 0); // 更新失败
        }
        map.put("status", 1); // 重复设置状态，可能需要删除
        return map;
    }

    /**
     * 获取随机密码.
     *
     * @return 随机密码
     */
    @RequestMapping(value = "getPwd", method = RequestMethod.GET)
    @ResponseBody
    public Map<String, Object> getPwd() {
        String pwd = RandomPwd.getRandomPwd(); // 生成随机密码
        Map<String, Object> map = new HashMap<>();
        map.put("pwd", pwd); // 设置密码
        return map;
    }

    /**
     * 获取部门员工总数.
     *
     * @return 部门员工总数
     */
    @RequestMapping(value = "getdeparttotal", method = RequestMethod.GET)
    @ResponseBody
    public Map<String, Object> getdeparttotal() {
        List<Map<String, Integer>> list = employeeService.departChart(); // 获取部门员工总数
        Map<String, Object> map = new HashMap<>();
        map.put("data", list); // 设置数据
        return map;
    }
}

