package com.walz.store.config;
import org.springframework.context.annotation.Configuration;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.servlet.config.annotation.*;
import java.nio.file.Paths;
@Configuration
public class WebConfig implements WebMvcConfigurer {
 @Value("${walz.upload-dir:uploads}") private String uploadDir;
 @Override public void addCorsMappings(CorsRegistry registry) {
  registry.addMapping("/api/**").allowedOriginPatterns("http://localhost:*","https://*.vercel.app")
   .allowedMethods("GET","POST","PUT","DELETE","OPTIONS").allowedHeaders("*");
 }
 @Override public void addResourceHandlers(ResourceHandlerRegistry registry){
  String location=Paths.get(uploadDir).toAbsolutePath().normalize().toUri().toString();
  if(!location.endsWith("/"))location+="/";
  registry.addResourceHandler("/uploads/**").addResourceLocations(location);
 }
}
