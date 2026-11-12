package com.walz.store.admin;

import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.security.MessageDigest;
import java.nio.charset.StandardCharsets;

@Service
public class AdminCredentialService {
 private static final long CREDENTIAL_ID=1L;
 private final AdminCredentialRepository repository;
 private final String initialAdminKey;

 public AdminCredentialService(AdminCredentialRepository repository,@Value("${walz.admin.key:}") String initialAdminKey){
  this.repository=repository;
  this.initialAdminKey=initialAdminKey;
 }

 @PostConstruct
 @Transactional
 public void initializeCredential(){
  if(!repository.existsById(CREDENTIAL_ID)&&initialAdminKey!=null&&!initialAdminKey.isBlank()){
   repository.save(new AdminCredential(initialAdminKey));
  }
 }

 @Transactional(readOnly=true)
 public boolean matches(String supplied){
  if(supplied==null||supplied.isBlank())return false;
  return repository.findById(CREDENTIAL_ID)
   .map(credential->MessageDigest.isEqual(credential.getAdminKey().getBytes(StandardCharsets.UTF_8),supplied.getBytes(StandardCharsets.UTF_8)))
   .orElse(false);
 }

 @Transactional
 public void changeKey(String currentKey,ChangeAdminKeyRequest request){
  AdminCredential credential=repository.findByIdForUpdate(CREDENTIAL_ID)
   .orElseThrow(()->new org.springframework.web.server.ResponseStatusException(org.springframework.http.HttpStatus.UNAUTHORIZED,"Invalid current admin key"));
  if(currentKey==null||!MessageDigest.isEqual(credential.getAdminKey().getBytes(StandardCharsets.UTF_8),currentKey.getBytes(StandardCharsets.UTF_8)))
   throw new org.springframework.web.server.ResponseStatusException(org.springframework.http.HttpStatus.UNAUTHORIZED,"Invalid current admin key");
  if(!request.newKey().equals(request.confirmKey()))
   throw new org.springframework.web.server.ResponseStatusException(org.springframework.http.HttpStatus.BAD_REQUEST,"New keys do not match");
  if(request.newKey().equals(currentKey))
   throw new org.springframework.web.server.ResponseStatusException(org.springframework.http.HttpStatus.BAD_REQUEST,"Choose a different new key");
  credential.setAdminKey(request.newKey());
  repository.save(credential);
 }
}
