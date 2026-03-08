package com.room_rental.com.stha.util;

import com.cloudinary.Cloudinary;
import com.cloudinary.utils.ObjectUtils;
import com.room_rental.com.stha.DTO.ImageDto;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.annotation.AccessType;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Map;
import java.util.UUID;

/**
 * @author pritam shrestha
 * @version v1.0
 * @date 2024-12-27
 **/

@Component
public class ImageUtil {
    @Autowired
    private Cloudinary cloudinary;

    public ImageDto saveImage(MultipartFile file, String path) throws IOException {

        String uniqueFileName = UUID.randomUUID().toString() + "_" + file.getOriginalFilename();
        File newFile = new File(path);
        if(!newFile.exists()){
            newFile.mkdirs();
        }
        Path filePath = Paths.get(path, uniqueFileName);

        Files.copy(file.getInputStream(), filePath);
        return ImageDto.builder()
                .fileName(uniqueFileName)
                .filePath(filePath.toString())
                .build();
    }

    public String saveImageCloud(MultipartFile file , String type){
       try {
           Map uploadResult = cloudinary.uploader().upload(
                   file.getBytes(),
                   ObjectUtils.asMap("folder", type));
           return uploadResult.get("url").toString();
       } catch (IOException e) {
           throw new RuntimeException(e);
       }
    }

}
