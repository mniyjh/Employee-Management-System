package com.controller;

import com.pojo.Employee;
import com.pojo.Leave;
import com.pojo.Travel;
import com.service.DepartService;
import com.service.EmployeeService;
import com.service.LeaveService;
import com.service.TravelService;
import com.util.Page;
import com.util.TimeConversion;
import com.util.WorkDays;
import org.apache.ibatis.annotations.Param;
import org.apache.shiro.SecurityUtils;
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
import java.util.zip.Inflater;

@Controller
public class TravelController {
    @Autowired
    private TravelService travelService;
    @Autowired
    private LeaveService leaveService;
    @Autowired
    private DepartService departService;
    @Autowired
    private EmployeeService employeeService;

    @RequestMapping(value = "insertTravel", method = RequestMethod.POST)
    @ResponseBody
    public Map<String, Object> addTravelInfo(@RequestBody Travel travel) throws Exception {
        Map<String, Object> map = new HashMap<>();
        int id = (Integer) SecurityUtils.getSubject().getPrincipal();
        SimpleDateFormat format = new SimpleDateFormat("yyyy-MM-dd");
        travel.setEid(id);
        travel.setStatus("待审批");
        String start = travel.getStartendtime().substring(0, 10);
        String end = travel.getStartendtime().substring(13, 23);
        String starts = start.substring(0, 7);
        String ends = end.substring(0, 7);
        int result = 0;
        //travel.setAddress(travel.getProvince()+travel.getCity()+travel.getCounty());
        if (starts.equals(ends)) {
            travel.setStarttime(format.parse(start));
            travel.setEndtime(format.parse(end));
            travel.setAddress(travel.getProvince() + travel.getCity() + travel.getCounty());
            result = travelService.insert(travel);
        } else {
            for (int i = 0; i < WorkDays.getMonthBetween(starts, ends).size(); i++) {
                if (i == 0) {
                    travel.setStarttime(format.parse(start));
                    travel.setEndtime(format.parse(WorkDays.getLastDayOfMonth(starts)));
                    int lastdays = Integer.valueOf(WorkDays.getLastDayOfMonth(starts).substring(8, 10)) -
                            Integer.valueOf(start.substring(8, 10)) + 1;
                    travel.setDays(lastdays);
                    travel.setAddress(travel.getProvince() + travel.getCity() + travel.getCounty());
                    result = travelService.insert(travel);
                } else if (i == WorkDays.getMonthBetween(start, ends).size() - 1) {
                    ends += "-01";
                    travel.setStarttime(format.parse(ends));
                    travel.setEndtime(format.parse(end));
                    int lastdays = Integer.valueOf(end.substring(8, 10)) - Integer.valueOf(ends.substring(8, 10)) + 1;
                    travel.setDays(lastdays);
                    travel.setAddress(travel.getProvince() + travel.getCity() + travel.getCounty());
                    result = travelService.insert(travel);
                } else {
                    travel.setStarttime(format.parse(WorkDays.getMonthBetween(starts, ends).get(i) + "-01"));
                    travel.setEndtime(format.parse(WorkDays.getLastDayOfMonth(WorkDays.getMonthBetween(starts, ends).get(i))));
                    int lastdays = Integer.valueOf(WorkDays.getLastDayOfMonth(WorkDays.getMonthBetween(starts, ends).get(i)).substring(8, 10))
                            - Integer.valueOf((WorkDays.getMonthBetween(starts, ends).get(i) + "-01").substring(8, 10)) + 1;
                    travel.setDays(lastdays);
                    travel.setAddress(travel.getProvince() + travel.getCity() + travel.getCounty());
                    result = travelService.insert(travel);
                }
            }
        }
        if (result > 0) {
            map.put("status", 1);
        } else {
            map.put("status", 0);
        }
        return map;
    }

    @RequestMapping(value = "searchlist-Travel-ById", method = RequestMethod.GET)
    @ResponseBody
    public Map<String, Object> listAll(Page page) {
        int id = (Integer) SecurityUtils.getSubject().getPrincipal();
        page.setEid(id);
        List<Travel> list = travelService.listtraveltimeById(page);
        TimeConversion.traveltimetoString(list);
        Map<String, Object> map = new HashMap<>();
        map.put("code", 0);
        map.put("msg", "");
        map.put("count", travelService.totalTravleRecord(id));
        map.put("data", list);
        return map;
    }

    @RequestMapping(value = "travelFilltime", method = RequestMethod.GET)
    @ResponseBody
    public Map<String, Object> filltime() {
        Date date = new Date();
        SimpleDateFormat simpleDateFormat = new SimpleDateFormat("yyyy-MM-dd");
        String time = simpleDateFormat.format(date);
        int status = 0;
        int id = (Integer) SecurityUtils.getSubject().getPrincipal();
        List<Travel> list = travelService.travelFillTime(id);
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

    @RequestMapping(value = "searchlist-TravelApproval", method = RequestMethod.GET)
    @ResponseBody
    public Map<String, Object> listApproval(Page page) {
        List<Travel> list = travelService.allTravelApproval(page);
        TimeConversion.traveltimetoString(list);
        Map<String, Object> map = new HashMap<>();
        map.put("code", 0);
        map.put("msg", "");
        map.put("count", travelService.countTravel());
        map.put("data", list);
        return map;
    }

    @RequestMapping(value = "searchlist-TravelApproval-depart", method = RequestMethod.GET)
    @ResponseBody
    public Map<String, Object> listApprovalDepart(Page page) {
        Integer id = (Integer) SecurityUtils.getSubject().getPrincipal();
        page.setDept_id(leaveService.selectDept_id(id));
        List<Travel> list = travelService.allTreavelApprovalDepart(page);
        for (int i = 0; i < list.size(); i++) {
            if (list.get(i).getEid() == id) {
                list.remove(i);
            }
        }
        TimeConversion.traveltimetoString(list);
        Map<String, Object> map = new HashMap<>();
        map.put("code", 0);
        map.put("msg", "");
        map.put("count", page.getCount());
        map.put("data", list);
        map.put("total", travelService.countTravelDepart(page.getDept_id()));
        return map;
    }

    @RequestMapping(value = "rejectTravel", method = RequestMethod.POST)
    @ResponseBody
    public Map<String, Object> rejectApproval(@RequestBody Travel travel) {
        int result = travelService.rejectTravel(travel);
        Map<String, Object> map = new HashMap<>();
        if (result > 0) {
            map.put("status", 1);
        } else {
            map.put("status", 0);
        }
        return map;
    }

    @RequestMapping(value = "passTravel", method = RequestMethod.POST)
    @ResponseBody
    public Map<String, Object> passApproval(@RequestBody Travel travel) {
        int result = travelService.passTravel(travel);
        Map<String, Object> map = new HashMap<>();
        if (result > 0) {
            map.put("status", 1);
        } else {
            map.put("status", 0);
        }
        return map;
    }


    @RequestMapping(value = "search-travel-from-depart", method = RequestMethod.GET)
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

        List<Travel> data = travelService.searchTravelByDepart(map1);

        TimeConversion.traveltimetoString(data);
        TimeConversion.traveltimetoString(data);
        Map<String, Object> map = new HashMap<>();
        map.put("code", 0);
        map.put("msg", "");
        map.put("count", count);
        map.put("data", data);
        map.put("total", data.size());
        return map;
    }

    @RequestMapping(value = "search-travel-from-name", method = RequestMethod.GET)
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

        List<Travel> list = travelService.searchTravelByName(map1);
        TimeConversion.traveltimetoString(list);
        TimeConversion.traveltimetoString(list);

        Map<String, Object> map = new HashMap<>();
        map.put("code", 0);
        map.put("msg", "");
        map.put("count", list.size());
        map.put("data", list);
        map.put("total", list.size());
        System.out.println(employeeService.totalByName(name));
        return map;
    }

    @RequestMapping(value = "search-travel-from-id", method = RequestMethod.GET)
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

        List<Travel> list = travelService.searchTravelById(map1);
        TimeConversion.traveltimetoString(list);
        TimeConversion.traveltimetoString(list);

        Map<String, Object> map = new HashMap<>();
        map.put("code", 0);
        map.put("msg", "");
        map.put("count", list.size());
        map.put("data", list);
        map.put("total", list.size());
        System.out.println(employeeService.totalByName(id));
        return map;
    }

    @RequestMapping(value = "deleteBatchTravel", method = RequestMethod.POST)
    @ResponseBody
    public Map<String, Object> removeLeaveBatch(@RequestParam("ids[]") Integer ids[]) {
        int result = travelService.deleteTravelBatch(ids);
        Map<String, Object> map = new HashMap<String, Object>();
        if (result == ids.length) {
            map.put("status", 1);
        } else {
            map.put("status", 0);
        }
        return map;
    }
}