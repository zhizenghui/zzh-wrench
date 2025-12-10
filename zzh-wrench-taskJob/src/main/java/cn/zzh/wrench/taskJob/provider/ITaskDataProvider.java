package cn.zzh.wrench.taskJob.provider;

import cn.zzh.wrench.taskJob.model.TaskScheduleVO;

import java.util.List;

/**
 * user: zzh
 * description:
 * time:2025-12-10-10
 */
public interface ITaskDataProvider {

    /**
     * 查询所有有效的任务调度配置
     * @return 任务调度配置列表
     */
    List<TaskScheduleVO> queryAllValidTaskSchedule();

    /**
     * 查询所有无效的任务ID
     * @return 无效任务ID列表
     */
    List<Long> queryAllInvalidTaskScheduleIds();


}
