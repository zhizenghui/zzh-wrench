package cn.zzh.wrench.taskJob.config;

import cn.zzh.wrench.taskJob.TaskJob;
import cn.zzh.wrench.taskJob.provider.ITaskDataProvider;
import cn.zzh.wrench.taskJob.service.ITaskJobService;
import cn.zzh.wrench.taskJob.service.TaskJobService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.TaskScheduler;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.concurrent.ThreadPoolTaskScheduler;

import java.util.List;

/**
 * user: zzh
 * description:  自动装配类
 * time:2025-12-10-10
 */

@Configuration
@EnableScheduling
@EnableConfigurationProperties(TaskJobAutoProperties.class)
@ConditionalOnProperty(prefix = "xfg.wrench.task.job", name = "enabled", havingValue = "true", matchIfMissing = true)

/**
 * @Configuration：标识该类为配置类
 * @EnableScheduling：启用定时任务调度功能
 * @EnableConfigurationProperties：启用配置属性绑定，绑定到TaskJobAutoProperties类
 * @ConditionalOnProperty：条件注解，当配置文件中xfg.wrench.task.job.enabled=true时生效，默认为true
 * */
public class TaskJobAutoConfig {

    //日志
    private final Logger log = LoggerFactory.getLogger(TaskJobAutoConfig.class);

    @Bean("xfgWrenchTaskScheduler")
    public TaskScheduler taskScheduler(TaskJobAutoProperties properties) {
        ThreadPoolTaskScheduler scheduler = new ThreadPoolTaskScheduler();
        scheduler.setPoolSize(properties.getPoolSize());
        scheduler.setThreadNamePrefix(properties.getThreadNamePrefix());
        scheduler.setWaitForTasksToCompleteOnShutdown(properties.isWaitForTasksToCompleteOnShutdown());
        scheduler.setAwaitTerminationSeconds(properties.getAwaitTerminationSeconds());
        scheduler.initialize();

        log.info("xfg-wrench，任务调度器初始化完成。线程池大小: {}, 线程名前缀: {}",
                properties.getPoolSize(), properties.getThreadNamePrefix());

        return scheduler;
    }

    @Bean
    public ITaskJobService taskJobService(TaskScheduler xfgWrenchTaskScheduler, List<ITaskDataProvider> taskDataProviders) {
        // 实例化任务并初始化调度
        TaskJobService taskJobService = new TaskJobService(xfgWrenchTaskScheduler, taskDataProviders);
        taskJobService.initializeTasks();

        return taskJobService;
    }

    @Bean
    public TaskJob taskJob(TaskJobAutoProperties properties, ITaskJobService taskJobService) {
        log.info("xfg-wrench，任务调度作业初始化完成。刷新间隔: {}ms, 清理cron: {}",
                properties.getRefreshInterval(), properties.getCleanInvalidTasksCron());
        return new TaskJob(properties, taskJobService);
    }




}
