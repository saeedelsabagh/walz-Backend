package com.walz.store.product;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api")
public class ProductImageController {
 @Value("${walz.upload-dir:uploads}") private String uploadDir;

 @PostMapping(value="/admin/products/images",consumes=MediaType.MULTIPART_FORM_DATA_VALUE)
 public Map<String,String> upload(@RequestParam("file") MultipartFile file){
  if(file==null||file.isEmpty())throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Choose an image to upload");
  try {
   String extension=validatedExtension(file);
   Path productDirectory=Paths.get(uploadDir).toAbsolutePath().normalize().resolve("products");
   Files.createDirectories(productDirectory);
   String filename=UUID.randomUUID()+extension;
   try(InputStream input=file.getInputStream()){Files.copy(input,productDirectory.resolve(filename));}
   return Map.of("imageUrl","/uploads/products/"+filename);
  } catch(ResponseStatusException ex){
   throw ex;
  } catch(IOException ex){
   throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR,"Could not save product image");
  }
 }

 private String validatedExtension(MultipartFile file) throws IOException {
  String type=file.getContentType();
  byte[] header;
  try(InputStream input=file.getInputStream()){header=input.readNBytes(12);}
  if("image/jpeg".equalsIgnoreCase(type)&&header.length>=3&&(header[0]&255)==0xff&&(header[1]&255)==0xd8&&(header[2]&255)==0xff)return ".jpg";
  if("image/png".equalsIgnoreCase(type)&&header.length>=8&&(header[0]&255)==0x89&&header[1]=='P'&&header[2]=='N'&&header[3]=='G')return ".png";
  if("image/webp".equalsIgnoreCase(type)&&header.length>=12&&header[0]=='R'&&header[1]=='I'&&header[2]=='F'&&header[3]=='F'&&header[8]=='W'&&header[9]=='E'&&header[10]=='B'&&header[11]=='P')return ".webp";
  throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Only valid JPEG, PNG, and WebP images are supported");
 }
}
