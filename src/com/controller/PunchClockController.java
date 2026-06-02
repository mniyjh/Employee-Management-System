package com.controller;

import java.text.SimpleDateFormat;
import java.util.*;

import com.pojo.AttendanceSetting;
import com.pojo.Employee;
import com.service.AttendanceSettingService;
import com.service.EmployeeService;
import com.util.Page;
import com.util.TimeConversion;
import com.util.WorkDays;
import org.apache.shiro.SecurityUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.ResponseBody;
import com.pojo.PunchClock;
import com.service.PunchClockService;

import javax.servlet.http.HttpServletRequest;

@Controller
@RequestMapping("sign")
public class PunchClockController {
    @Autowired
    private PunchClockService punchClockService;
    @Autowired
    private EmployeeService employeeService;
    @Autowired
    private AttendanceSettingService attendanceSettingService;

    /**
     * 动态判断考勤状态
     * @param currentTime 当前签到时间
     * @param startTime 正常上班时间
     * @param latestStartTime 最晚签到时间
     * @param endTime 下班时间
     * @return 考勤状态："正常"、"迟到"、"缺勤"
     */
    private String determineAttendanceStatus(Date currentTime, Date startTime, Date latestStartTime, Date endTime) {
        // 提取时分秒进行比较（忽略日期部分）
        SimpleDateFormat timeFormat = new SimpleDateFormat("HH:mm:ss");
        try {
            String currentTimeStr = timeFormat.format(currentTime);
            String startTimeStr = timeFormat.format(startTime);
            String latestStartTimeStr = timeFormat.format(latestStartTime);
            String endTimeStr = timeFormat.format(endTime);
            
            System.out.println("=== 考勤状态判断详情 ===");
            System.out.println("当前时间(仅时分秒): " + currentTimeStr);
            System.out.println("正常签到开始时间: " + startTimeStr);
            System.out.println("最晚签到时间: " + latestStartTimeStr);
            System.out.println("下班时间: " + endTimeStr);
            
            Date currentTimeOnly = timeFormat.parse(currentTimeStr);
            Date startTimeOnly = timeFormat.parse(startTimeStr);
            Date latestStartTimeOnly = timeFormat.parse(latestStartTimeStr);
            Date endTimeOnly = timeFormat.parse(endTimeStr);
            
            // 在正常签到时间段内（开始时间到最晚签到时间之间）-> 正常
            if ((currentTimeOnly.after(startTimeOnly) || currentTimeOnly.equals(startTimeOnly)) && 
                (currentTimeOnly.before(latestStartTimeOnly) || currentTimeOnly.equals(latestStartTimeOnly))) {
                System.out.println("判断结果: 正常 (正常签到时间段内)");
                return "正常";
            }
            // 在最晚签到时间之后但在下班时间之前 -> 迟到
            else if (currentTimeOnly.after(latestStartTimeOnly) && currentTimeOnly.before(endTimeOnly)) {
                System.out.println("判断结果: 迟到 (最晚签到时间后，下班时间前)");
                return "迟到";
            }
            // 在下班时间之后或之前正常签到时间开始 -> 缺勤
            else {
                System.out.println("判断结果: 缺勤 (下班时间后或正常签到时间前)");
                return "缺勤";
            }
        } catch (Exception e) {
            System.out.println("考勤状态判断异常: " + e.getMessage());
            e.printStackTrace();
            return "异常";
        }
    }

    // 获取对应id全部签到的时间（去掉毫秒）
    @RequestMapping(value = "all_punchin", method = RequestMethod.GET)
    @ResponseBody
    public Map<String, Object> all_punchin() {
        Integer id = (Integer) SecurityUtils.getSubject().getPrincipal();
        List<Date> date = punchClockService.all_punchin(id);
        List<String> mydate = new ArrayList<String>();
        for (int i = 0; i < date.size(); i++) {
            mydate.add(String.valueOf(date.get(i).getTime() / 1000));
        }
        Map<String, Object> map = new HashMap<>();
        map.put("mydate", mydate);
        return map;
    }

    //查询今日是否已经签到
    @RequestMapping(value = "if_punchIn", method = RequestMethod.GET)
    @ResponseBody
    public Map<String, Object> if_punchIn() throws Exception {
        Integer id = (Integer) SecurityUtils.getSubject().getPrincipal();
        PunchClock punchClock = new PunchClock();
        String nowtime = "";
        String ps = "";
        Date date = new Date();
        SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd");
        SimpleDateFormat Format = new SimpleDateFormat("HH:mm:ss");
        Map<String, Object> map = new HashMap<>();
        punchClock.setAttendanceTime(dateFormat.parse(dateFormat.format(date)));
        punchClock.setEmployeeid(id);
        
        PunchClock existingRecord = punchClockService.if_punchin(punchClock);
        if (existingRecord == null) {
            ps = "待签到";
            nowtime = "未签到";
        } else {
            // 获取考勤设置并动态判断状态
            List<AttendanceSetting> settingList = attendanceSettingService.selectAttendanceSetting();
            AttendanceSetting setting = settingList.get(0);
            Date inTime = setting.getStarttime();
            Date outTime = setting.getLateststarttime();
            
            // 获取下班时间
            Date endTime = setting.getEndtime();
            // 使用动态状态判断
            ps = determineAttendanceStatus(existingRecord.getPunch_inTime(), inTime, outTime, endTime);
            nowtime = String.valueOf(Format.format(existingRecord.getPunch_inTime()));
        }
        map.put("now_time", nowtime);
        map.put("ps", ps);
        return map;
    }

    //如果未签到，进行签到
    @RequestMapping(value = "in_time.do", method = RequestMethod.POST)
    @ResponseBody
    public Map<String, Object> in_time() throws Exception {
        PunchClock punchClock = new PunchClock();
        Integer result = null;
        String nowtime = "";
        Integer id = (Integer) SecurityUtils.getSubject().getPrincipal();
        SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd");
        SimpleDateFormat Format = new SimpleDateFormat("HH:mm:ss");
        SimpleDateFormat FormatAll = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        Date date = new Date();
//        查询签到时间以及最晚签到时间
        List<AttendanceSetting> list = attendanceSettingService.selectAttendanceSetting();
        String start = Format.format(list.get(0).getStarttime());
        String latest = Format.format(list.get(0).getLateststarttime());
        System.out.println("签到时间设置 - 正常签到时间: " + start + ", 最晚签到时间: " + latest);
        Date inTime = Format.parse(start);
        Date outTime = Format.parse(latest);
        Date now_time = Format.parse(Format.format(date));
        Date now_atime = FormatAll.parse(FormatAll.format(date));
        System.out.println("当前签到时间: " + Format.format(date) + ", 完整时间: " + FormatAll.format(date));
        punchClock.setPunch_inTime(now_atime);
        punchClock.setAttendanceTime(dateFormat.parse(dateFormat.format(date)));
        punchClock.setEmployeeid(id);
        System.out.println("员工ID: " + id);
        System.out.println("是否已签到: " + punchClockService.if_punchin(punchClock));
        if (punchClockService.if_punchin(punchClock) == null) {
            // 获取下班时间
            Date endTime = Format.parse(Format.format(list.get(0).getEndtime()));
            // 动态判断考勤状态
            String attendanceStatus = determineAttendanceStatus(now_time, inTime, outTime, endTime);
            System.out.println("首次签到 - 判断结果: " + attendanceStatus);
            punchClock.setPs(attendanceStatus);
            
            if ("缺勤".equals(attendanceStatus)) {
                nowtime = "已缺勤";
                // 缺勤不记录签到时间，但可以选择是否插入记录
                // punchClockService.add_in(punchClock);
            } else {
                nowtime = String.valueOf(Format.format(date));
                punchClockService.add_in(punchClock);
            }
        } else {
            // 已签到，重新计算状态
            PunchClock existingRecord = punchClockService.if_punchin(punchClock);
            nowtime = String.valueOf(Format.format(existingRecord.getPunch_inTime()));
            System.out.println("已签到记录 - 原签到时间: " + Format.format(existingRecord.getPunch_inTime()));
            
            // 获取下班时间
            Date endTime = Format.parse(Format.format(list.get(0).getEndtime()));
            // 重新动态判断考勤状态
            Date existingPunchTime = Format.parse(Format.format(existingRecord.getPunch_inTime()));
            String attendanceStatus = determineAttendanceStatus(existingPunchTime, inTime, outTime, endTime);
            System.out.println("重新计算状态 - 判断结果: " + attendanceStatus);
            punchClock.setPs(attendanceStatus);
            
            // 更新数据库中的考勤状态
            punchClockService.updateAttendanceStatus(punchClock);
        }
        String ps = punchClock.getPs();
        if (ps == null && punchClockService.if_punchin(punchClock) != null) {
            // 如果状态仍为空，重新计算
            PunchClock existingRecord = punchClockService.if_punchin(punchClock);
            Date existingPunchTime = Format.parse(Format.format(existingRecord.getPunch_inTime()));
            Date endTime = Format.parse(Format.format(list.get(0).getEndtime()));
            ps = determineAttendanceStatus(existingPunchTime, inTime, outTime, endTime);
        }
        System.out.println(id + "、" + now_atime + "、" + dateFormat.parse(dateFormat.format(date)) + "、" + ps);
        Map<String, Object> map = new HashMap<String, Object>();
        map.put("ps", ps);
        map.put("now_time", nowtime);
        map.put("result", result);
        return map;
    }

    // 获取对应id全部签退的时间（去掉毫秒）
    @RequestMapping(value = "all_punchout", method = RequestMethod.GET)
    @ResponseBody
    public Map<String, Object> all_punchout() {
        Integer id = (Integer) SecurityUtils.getSubject().getPrincipal();
        List<Date> date = punchClockService.all_punchout(id);
        List<String> mydate = new ArrayList<String>();
        for (int i = 0; i < date.size(); i++) {
            if (date.get(i) != null) {
                mydate.add(String.valueOf(date.get(i).getTime() / 1000));
            }
        }
        Map<String, Object> map = new HashMap<>();
        map.put("mydate", mydate);
        return map;
    }

    //查询今日是否已经签退
    @RequestMapping(value = "if_punchOut", method = RequestMethod.GET)
    @ResponseBody
    public Map<String, Object> if_punchOut() throws Exception {
        Integer id = (Integer) SecurityUtils.getSubject().getPrincipal();
        PunchClock punchClock = new PunchClock();
        String nowtime = "";
        String ps = "";
        Date date = new Date();
        SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd");
        SimpleDateFormat Format = new SimpleDateFormat("HH:mm:ss");
        Map<String, Object> map = new HashMap<>();
        punchClock.setAttendanceTime(dateFormat.parse(dateFormat.format(date)));
        punchClock.setEmployeeid(id);
        if (punchClockService.if_punchout(punchClock) == null) {
            ps = "待签退";
            nowtime = "未签退";
        } else {
            ps = "正常";
            nowtime = String.valueOf(Format.format(punchClockService.if_punchout(punchClock).getPunch_outTime()));
        }
        map.put("out_time", nowtime);
        map.put("ps", ps);
        return map;
    }

    //如果未签退，进行签退
    @RequestMapping(value = "out_time.do", method = RequestMethod.POST)
    @ResponseBody
    public Map<String, Object> out_time() throws Exception {
        PunchClock punchClock = new PunchClock();
        Integer result = null;
        String nowtime = "";
        Integer id = (Integer) SecurityUtils.getSubject().getPrincipal();
        SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd");
        SimpleDateFormat Format = new SimpleDateFormat("HH:mm:ss");
        SimpleDateFormat FormatAll = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        Date date = new Date();
        List<AttendanceSetting> list = attendanceSettingService.selectAttendanceSetting();
        String end = Format.format(list.get(0).getEndtime());
        Date inTime = Format.parse(end);
        Date now_time = Format.parse(Format.format(date));
        Date now_atime = FormatAll.parse(FormatAll.format(date));
        punchClock.setPunch_inTime(now_atime);
        punchClock.setAttendanceTime(dateFormat.parse(dateFormat.format(date)));
        punchClock.setEmployeeid(id);
        if (punchClockService.if_punchin(punchClock) == null) {
            result = -1; //未签到不能签退
        } else {
            if (punchClockService.if_punchout(punchClock) == null) {// 已签到未签退
                if (now_time.before(inTime)) {
                    result = -2; //未到签退时间
                } else {//可以签退
                    result = 1;
                    punchClock.setPunch_outTime(now_atime);
                    nowtime = String.valueOf(Format.format(date));
                    punchClockService.up_out(punchClock);
                }
            } else {
                nowtime = String.valueOf(Format.format(punchClockService.if_punchout(punchClock).getPunch_outTime()));
            }
        }
        System.out.println(nowtime);
        Map<String, Object> map = new HashMap<>();
        map.put("out_time", nowtime);
        map.put("result", result);
        return map;
    }

    @RequestMapping(value = "searchlist-PunchClock-ById", method = RequestMethod.GET)
    @ResponseBody
    public Map<String, Object> listAll(Page page) {
        int id = (Integer) SecurityUtils.getSubject().getPrincipal();
        page.setEid(id);
        List<PunchClock> list = punchClockService.allinfo(page);
        
        // 获取考勤设置
        List<AttendanceSetting> settingList = attendanceSettingService.selectAttendanceSetting();
        AttendanceSetting setting = settingList.get(0);
        Date inTime = setting.getStarttime();
        Date outTime = setting.getLateststarttime();
        Date endTime = setting.getEndtime();
        
        for (int i = 0; i < list.size(); i++) {
            PunchClock record = list.get(i);
            
            // 动态判断签到状态
            if (record.getPunch_inTime() != null) {
                String attendanceStatus = determineAttendanceStatus(record.getPunch_inTime(), inTime, outTime, endTime);
                record.setPs(attendanceStatus);
            }
            
            // 判断签退状态
            if (record.getPunch_outTime() == null) {
                record.setQtps("未签退");
            } else {
                record.setQtps("正常");
            }
        }
        TimeConversion.punchClocktoString(list);
        Map<String, Object> map = new HashMap<>();
        map.put("code", 0);
        map.put("msg", "");
        map.put("count", punchClockService.total(id));
        map.put("data", list);
        return map;
    }

    @RequestMapping(value = "searh-from-date", method = RequestMethod.GET)
    @ResponseBody
    public Map<String, Object> searchByDate(HttpServletRequest request) throws Exception {
        String date = request.getParameter("date");
        String start = request.getParameter("start");
        String limit = request.getParameter("limit");
        String count = request.getParameter("count");
        int id = (Integer) SecurityUtils.getSubject().getPrincipal();
        Page page = new Page();
        if (start != null) {
            page.setStart(Integer.valueOf(start));
            page.setCount(Integer.valueOf(count));
            page.setDate(date);
        } else {
            page.setCount(Integer.valueOf(limit));
            page.setDate(date);
            page.setStart(0);
        }
        page.setEid(id);
        List<PunchClock> list = punchClockService.allinfobydate(page);
        
        // 获取考勤设置
        List<AttendanceSetting> settingList = attendanceSettingService.selectAttendanceSetting();
        AttendanceSetting setting = settingList.get(0);
        Date inTime = setting.getStarttime();
        Date outTime = setting.getLateststarttime();
        Date endTime = setting.getEndtime();
        
        for (int i = 0; i < list.size(); i++) {
            PunchClock record = list.get(i);
            
            // 动态判断签到状态
            if (record.getPunch_inTime() != null) {
                String attendanceStatus = determineAttendanceStatus(record.getPunch_inTime(), inTime, outTime, endTime);
                record.setPs(attendanceStatus);
            }
            
            // 判断签退状态
            if (record.getPunch_outTime() == null) {
                record.setQtps("未签退");
            } else {
                record.setQtps("正常");
            }
        }
        TimeConversion.punchClocktoString(list);
        Map<String, Object> map = new HashMap<>();
        map.put("code", 0);
        map.put("msg", "");
        map.put("count", punchClockService.total(id));
        map.put("data", list);
        return map;
    }

    @RequestMapping(value = "all-Statistics", method = RequestMethod.GET)
    @ResponseBody
    public Map<String, Object> list(HttpServletRequest request) throws Exception {
//        获取时间 判断是否传入时间 月份
        String date = request.getParameter("date");
        String start = request.getParameter("start");
        String limit = request.getParameter("limit");
        String count = request.getParameter("count");
        Calendar calendar = Calendar.getInstance();
//        得到当前的 年 月 日
        int year = calendar.get(Calendar.YEAR);
        int month = calendar.get(Calendar.MONTH) + 1;
        int day = calendar.get(Calendar.DATE);
        String start01 = year + "-" + month + "-01";
        String end01 = year + "-" + month + "-" + day;
        String yandm = "";
        if (month < 10) {
            yandm = year + "-0" + month;
        } else {
            yandm = year + "-" + month;
        }
        System.out.println(date);
        Page page = new Page();
        if (start != null) {
            page.setStart(Integer.valueOf(start));
            page.setCount(Integer.valueOf(count));
            if (date == null) {
                page.setDate(yandm);
            } else {
                page.setDate(date);
            }
        } else {
            page.setCount(Integer.valueOf(limit));
            if (date == null) {
                page.setDate(yandm);
            } else {
                page.setDate(date);
            }
            page.setStart(0);
        }
        // 正常
        List<PunchClock> list = punchClockService.allNormal(page);
        // 请假
        List<PunchClock> listleave = punchClockService.allLeave(page);
        // late 迟到
        List<PunchClock> listlate = punchClockService.allLate(page);
        // 早退（未签退）
        List<PunchClock> listleareEarly = punchClockService.allLeaveEarly(page);
        // 出差
        List<PunchClock> listTravel = punchClockService.allTravel(page);
        // 加班
        List<PunchClock> listOvertime = punchClockService.allOvertime(page);
        List<Employee> listRole = punchClockService.allRole(page);
        List<PunchClock> listqd = punchClockService.qdnotnull(page);
        for (int i = 0; i < list.size(); i++) {
            list.get(i).setLeave(listleave.get(i).getLeave());
            list.get(i).setLate(listlate.get(i).getLate());
            list.get(i).setLeaveEarly(listleareEarly.get(i).getLeaveEarly());
            list.get(i).setTravel(listTravel.get(i).getTravel());
            list.get(i).setOvertime(listOvertime.get(i).getOvertime());
            list.get(i).setRole(listRole.get(i).getRole());
            list.get(i).setDays(WorkDays.getWorkDays(Integer.valueOf(page.getDate().substring(0, 4)),
                    Integer.valueOf(page.getDate().substring(5, 7))));
            int absenteeism = list.get(i).getDays() - listqd.get(i).getQd() - list.get(i).getLeave() - list.get(i).getTravel();
            if (absenteeism < 0) {
                list.get(i).setAbsenteeism(0);
            } else {
                list.get(i).setAbsenteeism(absenteeism);
            }
        }
        Map<String, Object> map = new HashMap<>();
        map.put("code", 0);
        map.put("msg", "");
        map.put("count", employeeService.total());
        map.put("data", list);
        return map;
    }
}
