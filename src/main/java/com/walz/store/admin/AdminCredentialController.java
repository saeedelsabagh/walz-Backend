package com.walz.store.admin;

import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/admin/credentials")
public class AdminCredentialController {
 private final AdminCredentialService service;
 public AdminCredentialController(AdminCredentialService service){this.service=service;}

 @PostMapping("/key")
 public ResponseEntity<Void> change(@RequestHeader("X-Admin-Key") String currentKey,
                                   @Valid @RequestBody ChangeAdminKeyRequest request){
  service.changeKey(currentKey,request);
  return ResponseEntity.noContent().header("Cache-Control","no-store").build();
 }
}
