package com.mapper;

import com.pojo.Leave;
import com.util.Page;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Map;

public interface LeaveMapper {
    int insert(Leave leave);

    List<Leave> leaveFillTime(int id);

    List<Leave> listleavetimeById(Page page);

    int totalLeavetime(int id);

    List<Leave> allApproval(Page page);

    List<Leave> allApprovalDepart(Page page);

    int selectDept_id(int id);

    int countDepart(int id);

    int countApproval();

    int reject(Leave leave);

    int pass(Leave leave);

    /**
     * 根据部门模糊查询请假信息
     */
    List<Leave> searchLeaveByDepart(Map<String, Object> map);

    /**
     * 根据名称模糊查询请假信息
     */
    List<Leave> searchLeaveByName(Map<String, Object> map);

    /**
     * 根据Id名称模糊查询请假信息
     */
    List<Leave> searchLeaveById(Map<String, Object> map);

    /**
     * 删除 请假信息
     * @param ids
     * @return
     */
    int deleteLeaveBatch(@Param("ids") List<Integer> ids);
}
