package com.walz.store.push;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
@Configuration
public class PushConfiguration {
 @Bean("adminPushExecutor")
 public ThreadPoolTaskExecutor adminPushExecutor(){
  ThreadPoolTaskExecutor executor=new ThreadPoolTaskExecutor();
  executor.setCorePoolSize(1);executor.setMaxPoolSize(1);executor.setQueueCapacity(100);
  executor.setThreadNamePrefix("walz-push-");executor.setWaitForTasksToCompleteOnShutdown(false);
  return executor;
 }
}
