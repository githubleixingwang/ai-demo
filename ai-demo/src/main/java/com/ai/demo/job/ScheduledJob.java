package com.ai.demo.job;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

/**
 * 定时任务示例
 */
@Component
public class ScheduledJob {

    private static final Logger log = LoggerFactory.getLogger(ScheduledJob.class);

    @Scheduled(fixedRate = 60000)
    public void heartbeat() {
        log.info("定时任务执行: heartbeat");
    }
}
