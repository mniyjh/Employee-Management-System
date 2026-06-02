package com.controller;

import com.pojo.Employee;
import com.pojo.Leave;
import com.pojo.OverTime;
import com.service.DepartService;
import com.service.EmployeeService;
import com.service.LeaveService;
import com.service.OverTimeService;
import com.util.Page;
import com.util.TimeConversion;
import org.apache.shiro.SecurityUtils;
import org.apache.shiro.authz.annotation.RequiresRoles;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpSession;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Controller
public class OverTimeController {
    @Autowired
    private OverTimeService overTimeService;
    @Autowired
    private LeaveService leaveService;
    @Autowired
    private DepartService departService;
    @Autowired
    private EmployeeService employeeService;

    @RequestMapping(value = "insertOvertime", method = RequestMethod.POST)
    @ResponseBody
    public Map<String, Object> addEmployeeInfo(@RequestBody OverTime overTime) {
        Map<String, Object> map = new HashMap<>();
        int id = (Integer) SecurityUtils.getSubject().getPrincipal();
        overTime.setEid(id);
        overTime.setStatus("待审批");
        int result = 0;
        SimpleDateFormat format = new SimpleDateFormat("yyyy-MM-dd");
        if (overTime.getEndtime() == null && overTime.getStarttime() == null) {
            map.put("status", 0);
            return map;
        } else if (overTime.getEndtime() == null || overTime.getStarttime() == null) {
            if (overTime.getStarttime() != null) {
                overTime.setEndtime(overTime.getStarttime());
                overTime.setDays(1);
                result = overTimeService.insert(overTime);
            } else if (overTime.getEndtime() != null) {
                overTime.setStarttime(overTime.getEndtime());
                overTime.setDays(1);
                result = overTimeService.insert(overTime);
            }
        } else if (overTime.getEndtime() != null && overTime.getStarttime() != null) {
            if (!format.format(overTime.getEndtime()).substring(5, 7)
                    .equals(format.format(overTime.getStarttime()).substring(5, 7))) {
                Date sta = overTime.getStarttime();
                Date end = overTime.getEndtime();
                overTime.setEndtime(sta);
                result = overTimeService.insert(overTime);
                overTime.setStarttime(end);
                overTime.setEndtime(end);
                result = overTimeService.insert(overTime);
            } else {
                overTime.setDays(2);
                result = overTimeService.insert(overTime);
            }
        }
        if (result > 0) {
            map.put("status", 1);
        } else {
            map.put("status", 0);
        }
        return map;
    }

    @RequestMapping(value = "searchlist-Overtiem-ById", method = RequestMethod.GET)
    @ResponseBody
    public Map<String, Object> listAll(Page page) {
        int id = (Integer) SecurityUtils.getSubject().getPrincipal();
        page.setEid(id);
        List<OverTime> list = overTimeService.listOvertimeById(page);
        TimeConversion.overtimetoString(list);
        Map<String, Object> map = new HashMap<>();
        map.put("code", 0);
        map.put("msg", "");
        map.put("count", overTimeService.totalOvertime(id));
        map.put("data", list);
        return map;
    }

    @RequestMapping(value = "search-filltime-byid", method = RequestMethod.GET)
    @ResponseBody
    public Map<String, Object> filltime() {
        Date date = new Date();
        SimpleDateFormat simpleDateFormat = new SimpleDateFormat("yyyy-MM-dd");
        String time = simpleDateFormat.format(date);
        int status = 0;
        int id = (Integer) SecurityUtils.getSubject().getPrincipal();
        List<OverTime> list = overTimeService.selectFillTime(id);
        for (int i = 0; i < list.size(); i++) {
            Date date2 = list.get(i).getFilldate();
            String time2 = simpleDateFormat.format(date2);
            if (time.equals(time2)) {
                status = 1;
                break;
            }
        }
        Map<String, Object> map = new HashMap<>();
        map.put("status", status);
        return map;
    }

    @RequestMapping(value = "searchlist-OverApproval", method = RequestMethod.GET)
    @ResponseBody
    public Map<String, Object> listApproval(Page page) {
        List<OverTime> list = overTimeService.allApprovalOver(page);
        TimeConversion.overtimetoString(list);
        Map<String, Object> map = new HashMap<>();
        map.put("code", 0);
        map.put("msg", "");
        map.put("count", overTimeService.countApprovalOver());
        map.put("data", list);
        return map;
    }

    @RequestMapping(value = "searchlist-OverApprovalDepart", method = RequestMethod.GET)
    @ResponseBody
    public Map<String, Object> listApprovalDeaprt(Page page) {
        Integer id = (Integer) SecurityUtils.getSubject().getPrincipal();
        page.setDept_id(leaveService.selectDept_id(id));
        List<OverTime> list = overTimeService.allApprovalOverDepart(page);
        for (int i = 0; i < list.size(); i++) {
            if (list.get(i).getEid() == id) {
                list.remove(i);
            }
        }
        TimeConversion.overtimetoString(list);
        Map<String, Object> map = new HashMap<>();
        map.put("code", 0);
        map.put("msg", "");
        map.put("count", page.getCount());
        map.put("data", list);
        map.put("total", overTimeService.countApprovalOverDepart(page.getDept_id()));
        return map;
    }

    @RequestMapping(value = "rejectOver", method = RequestMethod.POST)
    @ResponseBody
    public Map<String, Object> rejectApproval(@RequestBody OverTime overTime) {
        int result = overTimeService.rejectOver(overTime);
        Map<String, Object> map = new HashMap<>();
        if (result > 0) {
            map.put("status", 1);
        } else {
            map.put("status", 0);
        }
        return map;
    }

    @RequestMapping(value = "passOver", method = RequestMethod.POST)
    @ResponseBody
    public Map<String, Object> passApproval(@RequestBody OverTime overTime) {
        int result = overTimeService.passOver(overTime);
        Map<String, Object> map = new HashMap<>();
        if (result > 0) {
            map.put("status", 1);
        } else {
            map.put("status", 0);
        }
        return map;
    }

    @RequestMapping(value = "search-overtime-from-depart", method = RequestMethod.GET)
    @ResponseBody
    public Map<String, Object> searchLeaveByDepart(HttpServletRequest request) {
        String depart = request.getParameter("depart");
        int did = departService.selectDepartId(depart);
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
            map1.put("userId", userId);
        }else {
            map1.put("userId",null);
        }
        map1.put("start", start);
        map1.put("count", count);
        map1.put("did", did);

        List<OverTime> data = overTimeService.searchOverByDepart(map1);

        TimeConversion.overtimetoString(data);
        TimeConversion.overtimetoString(data);
        Map<String, Object> map = new HashMap<>();
        map.put("code", 0);
        map.put("msg", "");
        map.put("count", count);
        map.put("data", data);
        map.put("total", data.size());
        return map;
    }

    @RequestMapping(value = "search-overtime-from-name", method = RequestMethod.GET)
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

        List<OverTime> list = overTimeService.searchOverByName(map1);
        TimeConversion.overtimetoString(list);
        TimeConversion.overtimetoString(list);

        Map<String, Object> map = new HashMap<>();
        map.put("code", 0);
        map.put("msg", "");
        map.put("count", list.size());
        map.put("data", list);
        map.put("total", list.size());
        System.out.println(employeeService.totalByName(name));
        return map;
    }

    @RequestMapping(value = "search-overtime-from-id", method = RequestMethod.GET)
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

        List<OverTime> list = overTimeService.searchOverById(map1);
        TimeConversion.overtimetoString(list);
        TimeConversion.overtimetoString(list);

        Map<String, Object> map = new HashMap<>();
        map.put("code", 0);
        map.put("msg", "");
        map.put("count", list.size());
        map.put("data", list);
        map.put("total", list.size());
        System.out.println(employeeService.totalByName(id));
        return map;
    }

    @RequestMapping(value = "deleteBatchOverTime", method = RequestMethod.POST)
    @ResponseBody
    public Map<String, Object> removeOverBatch(@RequestParam("ids[]") Integer ids[]) {
        int result = overTimeService.deleteOverBatch(ids);
        Map<String, Object> map = new HashMap<String, Object>();
        if (result == ids.length) {
            map.put("status", 1);
        } else {
            map.put("status", 0);
        }
        return map;
    }
}
