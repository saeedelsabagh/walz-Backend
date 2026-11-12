package com.walz.store.config;
import com.walz.store.admin.AdminCredentialService;
import jakarta.servlet.http.*;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;
@Component
public class AdminKeyInterceptor implements HandlerInterceptor {
 private static final int MAX_FAILURES=10;
 private static final long WINDOW_MS=15*60*1000L;
 private static final long BLOCK_MS=15*60*1000L;
 private final ConcurrentHashMap<String,AttemptWindow> attempts=new ConcurrentHashMap<>();
 private final AtomicLong requests=new AtomicLong();
 private final AdminCredentialService credentialService;
 public AdminKeyInterceptor(AdminCredentialService credentialService){this.credentialService=credentialService;}
 @Override public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
  // InterceptorConfig selects admin routes using Spring's normalized path matching.
  // Never re-check the raw URI: matrix parameters can make it differ from the matched route.
  if(!org.springframework.web.cors.CorsUtils.isPreFlightRequest(request)) {
   long now=System.currentTimeMillis();
   String address=request.getRemoteAddr();
   AttemptWindow window=attempts.computeIfAbsent(address,key->new AttemptWindow(now));
   synchronized(window){
    if(window.blockedUntil>now){reject(response,429,"Too many failed admin attempts");return false;}
    if(now-window.windowStarted>=WINDOW_MS){window.windowStarted=now;window.failures=0;window.blockedUntil=0;}
   }
   String supplied=request.getHeader("X-Admin-Key");
   if(!credentialService.matches(supplied)) {
    synchronized(window){
     if(++window.failures>=MAX_FAILURES){window.blockedUntil=now+BLOCK_MS;reject(response,429,"Too many failed admin attempts");}
     else reject(response,401,"Unauthorized admin access");
    }
    cleanup(now);
    return false;
   }
   attempts.remove(address,window);
  }
  return true;
 }
 private void reject(HttpServletResponse response,int status,String message) throws Exception {
  response.setStatus(status);response.setContentType("application/json");response.getWriter().write("{\"message\":\""+message+"\"}");
 }
 private void cleanup(long now){
  if(requests.incrementAndGet()%100!=0)return;
  attempts.entrySet().removeIf(entry->{AttemptWindow w=entry.getValue();synchronized(w){return now-w.windowStarted>=WINDOW_MS&&w.blockedUntil<=now;}});
 }
 private static final class AttemptWindow {
  private long windowStarted;
  private long blockedUntil;
  private int failures;
  private AttemptWindow(long started){windowStarted=started;}
 }
}
