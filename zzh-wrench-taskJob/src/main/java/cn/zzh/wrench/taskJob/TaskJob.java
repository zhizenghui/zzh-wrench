package cn.zzh.wrench.taskJob;

import cn.zzh.wrench.taskJob.config.TaskJobAutoProperties;
import cn.zzh.wrench.taskJob.service.ITaskJobService;
import org.springframework.scheduling.annotation.Scheduled;

/**
 * user: zzh
 * description:
 * time:2025-12-10-10
 */



public class TaskJob {


    private final TaskJobAutoProperties properties;
    private final ITaskJobService taskJobService;

    public TaskJob(TaskJobAutoProperties properties, ITaskJobService taskJobService) {
        this.properties = properties;
        this.taskJobService = taskJobService;
    }


    /**
     * 定时刷新任务调度配置
     */
    @Scheduled(fixedRateString = "${xfg.wrench.task.job.refresh-interval:60000}")
    public void refreshTasks() {
        if (!properties.isEnabled()) {
            return;
        }
        taskJobService.refreshTasks();
    }

    /**
     * 定时清理无效任务
     */
    @Scheduled(cron = "${xfg.wrench.task.job.clean-invalid-tasks-cron:0 0/10 * * * ?}")
    public void cleanInvalidTasks() {
        if (!properties.isEnabled()) {
            return;
        }
        taskJobService.cleanInvalidTasks();
    }

}
