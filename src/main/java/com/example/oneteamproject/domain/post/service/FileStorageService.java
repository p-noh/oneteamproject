package com.example.oneteamproject.domain.post.service;

import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

@Service
public class FileStorageService {  //경로만 PostRepository가 DB랑 연결하고 여기엔 업로드된 파일을 서버나 클라우드에 보관
                                   //업로드된 파일을 서버의 특정 폴더(uploads)에 저장하는 역할
    private final String uploadFolder = "uploads";  //폴더 이름까지 설정

    public String storeFile(MultipartFile file){
        try {
            Path folder = Paths.get(uploadFolder);
            if(!Files.exists(folder)){
                Files.createDirectories(folder);
            }

            String fileName = System.currentTimeMillis() + "_" + file.getOriginalFilename();
            Path filePath = folder.resolve(fileName);
            file.transferTo(filePath); // 실제 파일 저장

            return filePath.toString(); // 저장 경로 반환
        } catch (IOException e) {
            throw new RuntimeException("파일 저장 실패", e);
        }
    }
}

