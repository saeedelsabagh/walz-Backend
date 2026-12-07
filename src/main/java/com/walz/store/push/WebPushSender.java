package com.walz.store.push;

import nl.martijndwars.webpush.*;
import org.apache.http.client.config.RequestConfig;
import org.apache.http.impl.client.HttpClients;
import org.bouncycastle.jce.provider.BouncyCastleProvider;
import org.bouncycastle.jce.ECNamedCurveTable;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import java.math.BigInteger;
import java.security.MessageDigest;
import java.security.Security;
import java.util.Base64;

@Component
public class WebPushSender {
 private final PushService service;
 private final String publicKey;
 public WebPushSender(@Value("${walz.push.public-key:}") String publicKey,
                      @Value("${walz.push.private-key:}") String privateKey,
                      @Value("${walz.push.subject:mailto:admin@walz-store.com}") String subject){
  PushService candidate=null;String canonical="";
  try{
   byte[] pub=decode(publicKey),priv=decode(privateKey);
   if(pub.length!=65||pub[0]!=4||priv.length!=32)throw new IllegalArgumentException();
   var curve=ECNamedCurveTable.getParameterSpec("secp256r1");
   BigInteger scalar=new BigInteger(1,priv);
   if(scalar.signum()<=0||scalar.compareTo(curve.getN())>=0||!MessageDigest.isEqual(pub,curve.getG().multiply(scalar).normalize().getEncoded(false)))throw new IllegalArgumentException();
   if(subject==null||!(subject.startsWith("mailto:")||subject.startsWith("https://")))throw new IllegalArgumentException();
   if(Security.getProvider(BouncyCastleProvider.PROVIDER_NAME)==null)Security.addProvider(new BouncyCastleProvider());
   canonical=Base64.getUrlEncoder().withoutPadding().encodeToString(pub);
   candidate=new PushService(canonical,Base64.getUrlEncoder().withoutPadding().encodeToString(priv),subject);
  }catch(Exception ignored){canonical="";} // Do not expose key material in error logs.
  this.service=candidate;this.publicKey=canonical;
 }
 public boolean isConfigured(){return service!=null;}
 public String publicKey(){return publicKey;}
 org.apache.http.client.methods.HttpPost prepare(AdminPushSubscription sub,byte[] payload) throws Exception {
  if(service==null)throw new IllegalStateException("Push is not configured");
  // Existing rows store standard Base64; web-push's key loader requires Base64URL.
  String clientKey=Base64.getUrlEncoder().withoutPadding().encodeToString(decode(sub.getP256dh()));
  var notification=new Notification(sub.getEndpoint(),Utils.loadPublicKey(clientKey),decode(sub.getAuth()),payload);
  return service.preparePost(notification,Encoding.AES128GCM);
 }
 public int send(AdminPushSubscription sub,byte[] payload) throws Exception {
  var post=prepare(sub,payload);
  var config=RequestConfig.custom().setConnectTimeout(5000).setConnectionRequestTimeout(5000).setSocketTimeout(8000).build();
  try(var client=HttpClients.custom().setDefaultRequestConfig(config).disableRedirectHandling().build();
      var response=client.execute(post)){
   return response.getStatusLine().getStatusCode();
  }
 }
 private static byte[] decode(String value){return Base64.getDecoder().decode(value.replace('-','+').replace('_','/'));}
}
