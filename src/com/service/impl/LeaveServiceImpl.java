package com.service.impl;

import cn.hutool.core.collection.CollUtil;
import com.mapper.LeaveMapper;
import com.pojo.Leave;
import com.service.LeaveService;
import com.util.Page;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Arrays;
import java.util.List;
import java.util.Map;

@Service
public class LeaveServiceImpl implements LeaveService {
    @Autowired
    private LeaveMapper leaveMapper;

    @Override
    public List<Leave> leaveFillTime(int id) {
        return leaveMapper.leaveFillTime(id);
    }

    @Override
    public List<Leave> listleavetimeById(Page page) {
        return leaveMapper.listleavetimeById(page);
    }

    @Override
    public int totalLeavetime(int id) {
        return leaveMapper.totalLeavetime(id);
    }

    @Override
    public List<Leave> allApproval(Page page) {
        return leaveMapper.allApproval(page);
    }

    @Override
    public int selectDept_id(int id) {
        return leaveMapper.selectDept_id(id);
    }

    @Override
    public int countDepart(int id) {
        return leaveMapper.countDepart(id);
    }

    @Override
    public List<Leave> allApprovalDepart(Page page) {
        return leaveMapper.allApprovalDepart(page);
    }

    @Override
    public int countApproval() {
        return leaveMapper.countApproval();
    }

    @Override
    public int reject(Leave leave) {
        return leaveMapper.reject(leave);
    }

    @Override
    public int pass(Leave leave) {
        return leaveMapper.pass(leave);
    }

    @Override
    public List<Leave> searchLeaveByDepart(Map<String, Object> map) {
        return leaveMapper.searchLeaveByDepart(map);
    }

    @Override
    public List<Leave> searchLeaveByName(Map<String, Object> map) {
        return leaveMapper.searchLeaveByName(map);
    }

    @Override
    public List<Leave> searchLeaveById(Map<String, Object> map) {
        return leaveMapper.searchLeaveById(map);
    }

    @Override
    public int deleteLeaveBatch(Integer[] ids) {

        List<Integer> ints = Arrays.asList(ids);
        return leaveMapper.deleteLeaveBatch(ints);
    }

    @Override
    public int insert(Leave leave) {
        return leaveMapper.insert(leave);
    }
}
