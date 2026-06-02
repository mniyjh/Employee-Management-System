package com.service;

import com.pojo.Leave;
import com.pojo.Travel;
import com.util.Page;

import java.util.List;
import java.util.Map;

public interface TravelService {
    int insert(Travel travel);

    List<Travel> travelFillTime(int id);

    List<Travel> listtraveltimeById(Page page);

    int totalTravleRecord(int id);

    List<Travel> allTravelApproval(Page page);

    List<Travel> allTreavelApprovalDepart(Page page);

    int countTravelDepart(int id);

    int countTravel();

    int rejectTravel(Travel travel);

    int passTravel(Travel travel);


    /**
     * 根据部门模糊查询请假信息
     */
    List<Travel> searchTravelByDepart(Map<String, Object> map);

    /**
     * 根据用户名称模糊查询请假信息
     */
    List<Travel> searchTravelByName(Map<String, Object> map);

    /**
     * 根据Id称模糊查询请假信息
     */
    List<Travel> searchTravelById(Map<String, Object> map);

    /**
     * 删除 请假信息
     * @param ids
     * @return
     */
    int deleteTravelBatch(Integer[] ids);
}
