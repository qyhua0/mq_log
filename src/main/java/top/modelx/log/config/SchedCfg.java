package top.modelx.log.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.annotation.SchedulingConfigurer;
import org.springframework.scheduling.config.ScheduledTaskRegistrar;
import java.util.concurrent.Executor;
import java.util.concurrent.ScheduledThreadPoolExecutor;

/**
 * 描述: 定时任务配置线程
 * @author: hua
 * @date: 2025/07/13
 */
@Configuration
@EnableScheduling
public class SchedCfg implements SchedulingConfigurer {

        @Override
        public void configureTasks(ScheduledTaskRegistrar taskRegistrar) {
            taskRegistrar.setScheduler(taskExecutor());
        }

        public Executor taskExecutor() {
            return new ScheduledThreadPoolExecutor(100);
        }


}
