package com.example.demo36.service;

import com.example.demo36.dto.WorkerDTO;

import java.util.List;

/**
 * 工人服务接口
 */
public interface WorkerService {

    /**
     * 获取所有工人列表
     * @return 工人列表
     */
    List<WorkerDTO> getAllWorkers();

    /**
     * 根据ID获取工人
     * @param id 工人ID
     * @return 工人信息
     */
    WorkerDTO getWorkerById(Long id);

    /**
     * 搜索工人（根据姓名模糊查询）
     * @param name 姓名关键字
     * @return 符合条件的工人列表
     */
    List<WorkerDTO> searchWorkers(String name);

    /**
     * 新增工人
     * @param workerDTO 工人信息
     * @return 新增的工人ID
     */
    Long addWorker(WorkerDTO workerDTO);

    /**
     * 删除工人
     * @param id 工人ID
     * @return 是否删除成功
     */
    boolean deleteWorker(Long id);

    /**
     * 更新工人
     * @param workerDTO 工人信息
     * @return 是否更新成功
     */
    boolean updateWorker(WorkerDTO workerDTO);

    /**
     * 获取工人总数
     * @return 工人总数
     */
    long getWorkerCount();
}
