package com.controller;

import com.pojo.Employee;
import com.pojo.Leave;
import com.pojo.OverTime;
import com.service.DepartService;
import com.service.EmployeeService;
import com.service.LeaveService;
import com.util.Page;
import com.util.TimeConversion;
import com.util.WorkDays;
import org.apache.shiro.SecurityUtils;
import org.apache.shiro.authz.annotation.RequiresRoles;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpSession;
import java.text.SimpleDateFormat;
import java.util.*;

@Controller
public class LeaveController {
    @Autowired
    private LeaveService leaveService;

    @Autowired
    private DepartService departService;

    @Autowired
    private EmployeeService employeeService;
    /**
     * 添加请假信息.
     *
     * @param leave 请假信息对象，包含请假的详细信息
     * @return 包含操作结果的状态码
     * @throws Exception 可能抛出的异常，例如日期格式错误
     */
    @RequestMapping(value = "insertLeave", method = RequestMethod.POST)
    @ResponseBody
    public Map<String, Object> addLeaveInfo(@RequestBody Leave leave) throws Exception {
        Map<String, Object> map = new HashMap<>(); // 创建返回结果的映射
        int id = (Integer) SecurityUtils.getSubject().getPrincipal(); // 获取当前登录用户的ID
        SimpleDateFormat format = new SimpleDateFormat("yyyy-MM-dd"); // 创建日期格式化对象

        // 设置请假信息的基本属性
        leave.setEid(id); // 设置员工ID
        leave.setStatus("待审批"); // 设置请假状态为待审批

        // 从请假时间字符串中提取开始和结束日期
        String start = leave.getStartendtime().substring(0, 10); // 提取开始日期
        String end = leave.getStartendtime().substring(13, 23); // 提取结束日期
        String starts = start.substring(0, 7); // 提取开始日期的年月部分
        String ends = end.substring(0, 7); // 提取结束日期的年月部分
        int result = 0; // 初始化结果变量
        // 判断请假是否跨月
        if (starts.equals(ends)) {
            // 如果不跨月，直接设置开始和结束时间，并插入请假信息
            leave.setStarttime(format.parse(start)); // 设置开始时间
            leave.setEndtime(format.parse(end)); // 设置结束时间
            result = leaveService.insert(leave); // 插入请假信息到数据库
        } else {
            // 如果跨月，按月拆分请假信息并分别插入
            for (int i = 0; i < WorkDays.getMonthBetween(starts, ends).size(); i++) {
                if (i == 0) {
                    // 第一个月的请假信息
                    leave.setStarttime(format.parse(start));
                    leave.setEndtime(format.parse(WorkDays.getLastDayOfMonth(starts)));
                    leave.setDays(WorkDays.getDays(start, WorkDays.getLastDayOfMonth(starts)));
                    result = leaveService.insert(leave);
                } else if (i == WorkDays.getMonthBetween(start, ends).size() - 1) {
                    // 最后一个月的请假信息
                    ends += "-01";
                    leave.setStarttime(format.parse(ends));
                    leave.setEndtime(format.parse(end));
                    leave.setDays(WorkDays.getDays(ends, end));
                    result = leaveService.insert(leave);
                } else {
                    // 中间月份的请假信息
                    String month = WorkDays.getMonthBetween(starts, ends).get(i);
                    leave.setStarttime(format.parse(month + "-01"));
                    leave.setEndtime(format.parse(WorkDays.getLastDayOfMonth(month)));
                    leave.setDays(WorkDays.getDays(month + "-01", WorkDays.getLastDayOfMonth(month)));
                    result = leaveService.insert(leave);
                }
            }
        }
        // 根据插入结果设置返回状态
        if (result > 0) {
            map.put("status", 1); // 插入成功
        } else {
            map.put("status", 0); // 插入失败
        }
        return map; // 返回结果映射
    }

    /**
     * 根据员工ID获取请假时间列表.
     *
     * @param page 分页信息对象，包含页码、每页数量等信息
     * @return 包含请假时间列表及分页信息的映射
     */
    @RequestMapping(value = "searchlist-Leavetiem-ById", method = RequestMethod.GET)
    @ResponseBody
    public Map<String, Object> listAll(Page page) {
        int id = (Integer) SecurityUtils.getSubject().getPrincipal(); // 获取当前登录用户的ID
        page.setEid(id); // 设置分页信息中的员工ID
        List<Leave> list = leaveService.listleavetimeById(page); // 获取该员工的请假时间列表
        TimeConversion.leavetimetoString(list); // 将请假时间转换为字符串格式
        Map<String, Object> map = new HashMap<>();
        map.put("code", 0); // 状态码，0表示成功
        map.put("msg", ""); // 消息，空字符串表示无错误信息
        map.put("count", leaveService.totalLeavetime(id)); // 请假时间的总数
        map.put("data", list); // 请假时间列表数据
        return map; // 返回包含结果的映射
    }

    /**
     * 检查当前用户是否已填写请假时间.
     *
     * @return 包含检查结果的状态码
     */
    @RequestMapping(value = "leaveFilltime", method = RequestMethod.GET)
    @ResponseBody
    public Map<String, Object> filltime() {
        Date date = new Date(); // 获取当前日期
        SimpleDateFormat simpleDateFormat = new SimpleDateFormat("yyyy-MM-dd"); // 创建日期格式化对象
        String time = simpleDateFormat.format(date); // 将当前日期格式化为字符串
        int status = 0; // 初始化状态码，0表示未填写
        int id = (Integer) SecurityUtils.getSubject().getPrincipal(); // 获取当前登录用户的ID
        List<Leave> list = leaveService.leaveFillTime(id); // 获取该用户的请假时间列表
        for (int i = 0; i < list.size(); i++) {
            Date date2 = list.get(i).getFilldate(); // 获取请假时间的填写日期
            String time2 = simpleDateFormat.format(date2); // 将填写日期格式化为字符串
            if (time.equals(time2)) { // 比较当前日期和填写日期
                status = 1; // 如果相等，表示已填写
                break;
            }
        }
        Map<String, Object> map = new HashMap<>();
        map.put("status", status); // 设置状态码
        return map; // 返回包含结果的映射
    }
/**
 * 获取所有待审批的请假列表.
 *
 * @param page 分页信息对象，包含页码、每页数量等信息
 * @return 包含待审批请假列表及分页信息的映射
 */
    @RequestMapping(value = "searchlist-leaveApproval", method = RequestMethod.GET)
    @ResponseBody
    public Map<String, Object> listApproval(Page page) {
        List<Leave> list = leaveService.allApproval(page); // 获取所有待审批的请假列表
        TimeConversion.leavetimetoString(list); // 将请假时间转换为字符串格式
        Map<String, Object> map = new HashMap<>();
        map.put("code", 0); // 状态码，0表示成功
        map.put("msg", ""); // 消息，空字符串表示无错误信息
        map.put("count", leaveService.countApproval()); // 待审批请假的总数
        map.put("data", list); // 待审批请假列表数据
        return map; // 返回包含结果的映射
    }

    /**
     * 根据部门获取待审批的请假列表.
     *
     * @param page 分页信息对象，包含页码、每页数量等信息
     * @return 包含部门待审批请假列表及分页信息的映射
     */
    @RequestMapping(value = "searchlist-Depart", method = RequestMethod.GET)
    @ResponseBody
    public Map<String, Object> listApprovalByDepart(Page page) {
        Integer id = (Integer) SecurityUtils.getSubject().getPrincipal(); // 获取当前登录用户的ID
        page.setDept_id(leaveService.selectDept_id(id)); // 设置分页信息中的部门ID
        List<Leave> list = leaveService.allApprovalDepart(page); // 获取该部门的待审批请假列表
        for (int i = 0; i < list.size(); i++) {
            if (list.get(i).getEid() == id) { // 如果请假记录属于当前用户，则移除
                list.remove(i);
            }
        }
        TimeConversion.leavetimetoString(list); // 将请假时间转换为字符串格式
        Map<String, Object> map = new HashMap<>();
        map.put("code", 0); // 状态码，0表示成功
        map.put("msg", ""); // 消息，空字符串表示无错误信息
        map.put("count", page.getCount()); // 当前页的请假记录数量
        map.put("data", list); // 部门待审批请假列表数据
        map.put("total", leaveService.countDepart(page.getDept_id())); // 部门待审批请假的总数
        return map; // 返回包含结果的映射
    }

    /**
     * 拒绝请假审批.
     *
     * @param leave 请假信息对象，包含要拒绝的请假记录的详细信息
     * @return 包含操作结果的状态码
     */
    @RequestMapping(value = "reject", method = RequestMethod.POST)
    @ResponseBody
    public Map<String, Object> rejectApproval(@RequestBody Leave leave) {
        int result = leaveService.reject(leave); // 调用服务层方法拒绝请假
        Map<String, Object> map = new HashMap<>();
        if (result > 0) {
            map.put("status", 1); // 操作成功
        } else {
            map.put("status", 0); // 操作失败
        }
        return map; // 返回包含结果的映射
    }

    /**
     * 通过请假审批.
     *
     * @param leave 请假信息对象，包含要通过的请假记录的详细信息
     * @return 包含操作结果的状态码
     */
    @RequestMapping(value = "pass", method = RequestMethod.POST)
    @ResponseBody
    public Map<String, Object> passApproval(@RequestBody Leave leave) {
        int result = leaveService.pass(leave); // 调用服务层方法通过请假
        Map<String, Object> map = new HashMap<>();
        if (result > 0) {
            map.put("status", 1); // 操作成功
        } else {
            map.put("status", 0); // 操作失败
        }
        return map; // 返回包含结果的映射
    }

/**
 * 根据部门名称搜索请假记录.
 *
 * @param request HTTP请求对象，用于获取请求参数
 * @return 包含搜索结果的映射
 */
    @RequestMapping(value = "search-leave-from-depart", method = RequestMethod.GET)
    @ResponseBody
    public Map<String, Object> searchLeaveByDepart(HttpServletRequest request) {
        String depart = request.getParameter("depart"); // 获取请求参数中的部门名称
        int did = departService.selectDepartId(depart); // 根据部门名称获取部门ID
        Integer start;
        Integer count;
        // 判断请求参数中是否包含分页信息
        if (request.getParameter("start") != null) {
            start = Integer.valueOf(request.getParameter("start")); // 获取起始位置
            count = Integer.valueOf(request.getParameter("count")); // 获取数量
        } else {
            int page = Integer.valueOf(request.getParameter("page")); // 获取页码
            count = Integer.valueOf(request.getParameter("limit")); // 获取每页数量
            start = (page - 1) * count; // 计算起始位置
        }
        Map<String, Object> map1 = new HashMap<>();
        HttpSession session = request.getSession();
        String userIds = (String)session.getAttribute("userId"); // 从会话中获取用户ID
        Integer userId = Integer.parseInt(userIds);
        if (userId != 2021010200) {
            map1.put("userId", userId); // 如果用户ID不等于特定值，则添加到查询条件中
        } else {
            map1.put("userId", null); // 否则，设置为null
        }
        map1.put("start", start); // 添加起始位置到查询条件中
        map1.put("count", count); // 添加数量到查询条件中
        map1.put("did", did); // 添加部门ID到查询条件中

        List<Leave> data = leaveService.searchLeaveByDepart(map1); // 根据查询条件搜索请假记录
        TimeConversion.leavetimetoString(data); // 将请假时间转换为字符串格式
        TimeConversion.leavetimetoString(data); // 重复转换，可能需要删除
        Map<String, Object> map = new HashMap<>();
        map.put("code", 0); // 状态码，0表示成功
        map.put("msg", ""); // 消息，空字符串表示无错误信息
        map.put("count", count); // 当前页的请假记录数量
        map.put("data", data); // 搜索结果数据
        map.put("total", data.size()); // 搜索结果的总数
        return map; // 返回包含结果的映射
    }

    @RequestMapping(value = "search-leave-from-name", method = RequestMethod.GET)
    @ResponseBody
    public Map<String, Object> searchByname(HttpServletRequest request) {
        String name = request.getParameter("name");
        Integer start;
        Integer count;
        if (request.getParameter("start") != null) {
            start = Integer.valueOf(request.getParameter("start"));
            count = Integer.valueOf(request.getParameter("count"));
        } else {
            int page = Integer.valueOf(request.getParameter("page"));
            count = Integer.valueOf(request.getParameter("limit"));
            start = (page - 1) * count;
        }
        Map<String, Object> map1 = new HashMap<>();
        HttpSession session = request.getSession();
        String userIds = (String)session.getAttribute("userId");
        Integer userId = Integer.parseInt(userIds);
        if (userId != 2021010200) {
            int departId = departService.selectDepartIdByEid(userId);
            map1.put("departId", departId);
        }else {
            map1.put("departId", null);
        }
        map1.put("name", name);
        map1.put("start", start);
        map1.put("count", count);

        List<Leave> list = leaveService.searchLeaveByName(map1);
        TimeConversion.leavetimetoString(list);
        TimeConversion.leavetimetoString(list);

        Map<String, Object> map = new HashMap<>();
        map.put("code", 0);
        map.put("msg", "");
        map.put("count", list.size());
        map.put("data", list);
        map.put("total", list.size());
        System.out.println(employeeService.totalByName(name));
        return map;
    }

    @RequestMapping(value = "search-leave-from-id", method = RequestMethod.GET)
    @ResponseBody
    public Map<String, Object> searchById(HttpServletRequest request) {
        String id = request.getParameter("id");
        Integer start;
        Integer count;
        if (request.getParameter("start") != null) {
            start = Integer.valueOf(request.getParameter("start"));
            count = Integer.valueOf(request.getParameter("count"));
        } else {
            int page = Integer.valueOf(request.getParameter("page"));
            count = Integer.valueOf(request.getParameter("limit"));
            start = (page - 1) * count;
        }
        Map<String, Object> map1 = new HashMap<>();
        HttpSession session = request.getSession();
        String userIds = (String)session.getAttribute("userId");
        Integer userId = Integer.parseInt(userIds);
        if (userId != 2021010200) {
            int departId = departService.selectDepartIdByEid(userId);
            map1.put("departId", departId);
        }else {
            map1.put("departId", null);
        }
        map1.put("id", id);
        map1.put("start", start);
        map1.put("count", count);

        List<Leave> list = leaveService.searchLeaveById(map1);
        TimeConversion.leavetimetoString(list);
        TimeConversion.leavetimetoString(list);

        Map<String, Object> map = new HashMap<>();
        map.put("code", 0);
        map.put("msg", "");
        map.put("count", list.size());
        map.put("data", list);
        map.put("total", list.size());
        System.out.println(employeeService.totalByName(id));
        return map;
    }

    @RequestMapping(value = "deleteBatchLeave", method = RequestMethod.POST)
    @ResponseBody
    public Map<String, Object> removeLeaveBatch(@RequestParam("ids[]") Integer ids[]) {
        int result = leaveService.deleteLeaveBatch(ids);
        Map<String, Object> map = new HashMap<String, Object>();
        if (result == ids.length) {
            map.put("status", 1);
        } else {
            map.put("status", 0);
        }
        return map;
    }
}
