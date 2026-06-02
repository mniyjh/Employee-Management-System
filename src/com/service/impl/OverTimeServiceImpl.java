package com.service.impl;

import com.mapper.OverTimeMapper;
import com.pojo.Leave;
import com.pojo.OverTime;
import com.service.OverTimeService;
import com.util.Page;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;

import java.util.Arrays;
import java.util.List;
import java.util.Map;

@Controller
public class OverTimeServiceImpl implements OverTimeService {
    @Autowired
    private OverTimeMapper overTimeMapper;

    @Override
    public int totalOvertime(int id) {
        return overTimeMapper.totalOvertime(id);
    }

    @Override
    public List<OverTime> selectFillTime(int id) {
        return overTimeMapper.selectFillTime(id);
    }

    @Override
    public List<OverTime> allApprovalOver(Page page) {
        return overTimeMapper.allApprovalOver(page);
    }

    @Override
    public int countApprovalOverDepart(int id) {
        return overTimeMapper.countApprovalOverDepart(id);
    }

    @Override
    public List<OverTime> allApprovalOverDepart(Page page) {
        return overTimeMapper.allApprovalOverDepart(page);
    }

    @Override
    public int countApprovalOver() {
        return overTimeMapper.countApprovalOver();
    }

    @Override
    public int rejectOver(OverTime overTime) {
        return overTimeMapper.rejectOver(overTime);
    }

    @Override
    public int passOver(OverTime overTime) {
        return overTimeMapper.passOver(overTime);
    }

    @Override
    public List<OverTime> listOvertimeById(Page page) {
        return overTimeMapper.listOvertimeById(page);
    }

    @Override
    public int insert(OverTime overTime) {
        return overTimeMapper.insert(overTime);
    }

    @Override
    public List<OverTime> searchOverByDepart(Map<String, Object> map) {
        return overTimeMapper.searchOverByDepart(map);
    }

    @Override
    public List<OverTime> searchOverByName(Map<String, Object> map) {
        return overTimeMapper.searchOverByName(map);
    }

    @Override
    public List<OverTime> searchOverById(Map<String, Object> map) {
        return overTimeMapper.searchOverById(map);
    }

    @Override
    public int deleteOverBatch(Integer[] ids) {

        List<Integer> ints = Arrays.asList(ids);
        return overTimeMapper.deleteOverBatch(ints);
    }
}
