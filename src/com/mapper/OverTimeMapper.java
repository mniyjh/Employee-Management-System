package com.mapper;

import com.pojo.OverTime;
import com.util.Page;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Map;

public interface OverTimeMapper {
    int insert(OverTime overTime);

    List<OverTime> listOvertimeById(Page page);

    int totalOvertime(int id);

    List<OverTime> selectFillTime(int id);

    List<OverTime> allApprovalOver(Page page);

    List<OverTime> allApprovalOverDepart(Page page);

    int countApprovalOverDepart(int id);

    int countApprovalOver();

    int rejectOver(OverTime overTime);

    int passOver(OverTime overTime);

    /**
     * 根据部门模糊查询请假信息
     */
    List<OverTime> searchOverByDepart(Map<String, Object> map);

    /**
     * 根据用户名称模糊查询请假信息
     */
    List<OverTime> searchOverByName(Map<String, Object> map);

    /**
     * 根据Id称模糊查询请假信息
     */
    List<OverTime> searchOverById(Map<String, Object> map);

    /**
     * 删除 请假信息
     * @param ids
     * @return
     */
    int deleteOverBatch(@Param("ids") List<Integer> ids);
}
