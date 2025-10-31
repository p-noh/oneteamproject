package com.example.oneteamproject.global.config;


import com.example.oneteamproject.global.config.FileConfig;
import com.example.oneteamproject.global.exception.BusinessException;
import com.example.oneteamproject.global.exception.ErrorCode;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;
import net.coobird.thumbnailator.Thumbnails;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.*;

@Service
@RequiredArgsConstructor
@Slf4j
public class FileService {

    private final FileConfig fileConfig;
    private Path profileLocation;
    private Path postLocation;

    private static final int THUMBNAIL_WIDTH = 100; //
    private static final int THUMBNAIL_HEIGHT = 100; //
    private static final String THUMBNAIL_PREFIX = "thumb_"; //


    public enum UploadTarget {
        PROFILE,
        POST
    }


    @PostConstruct
    public void init() {
        try {
            this.profileLocation = Paths.get(fileConfig.getProfileImages());
            this.postLocation = Paths.get(fileConfig.getPostImages());

            if (!Files.exists(profileLocation)) {
                Files.createDirectories(profileLocation);
                log.info("[FileService] 프로필 업로드 폴더 생성: {}", profileLocation);
            }
            if (!Files.exists(postLocation)) {
                Files.createDirectories(postLocation);
                log.info("[FileService] 게시글 업로드 폴더 생성: {}", postLocation);
            }
        } catch (IOException e) {
            log.error("[FileService] 업로드 폴더 생성 실패", e);
            throw new BusinessException(ErrorCode.FILE_OPERATION_FAILED, "서버 시작 중 업로드 폴더 생성에 실패했습니다.");
        }
    }


    public List<Map<String, String>> saveFiles(List<MultipartFile> files, UploadTarget target) throws IOException {
        List<Map<String, String>> storedFilePaths = new ArrayList<>();
        if (files == null || files.isEmpty()) {
            return storedFilePaths;
        }

        for (MultipartFile file : files) {
            Map<String, String> fileInfo = saveFile(file, target);
            if (fileInfo != null) {
                storedFilePaths.add(fileInfo);
            }
        }
        return storedFilePaths;
    }


    public Map<String, String> saveFile(MultipartFile file, UploadTarget target) throws IOException {
        if (file == null || file.isEmpty()) {
            return null;
        }

        PathInfo pathInfo = getPathInfo(target);
        Path rootLocation = pathInfo.fileSystemPath;
        String webPathPrefix = pathInfo.webAccessPath;

        String extension = StringUtils.getFilenameExtension(file.getOriginalFilename());
        String filename = UUID.randomUUID().toString() + "." + extension;

        Path targetPath = rootLocation.resolve(filename);
        try {
            Files.copy(file.getInputStream(), targetPath, StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException e) {
            log.error("파일 저장 실패: {}", targetPath, e);
            throw new BusinessException(ErrorCode.FILE_OPERATION_FAILED);
        }

        String thumbWebPath = null;
        if (target == UploadTarget.PROFILE) {
            try {
                String thumbFilename = THUMBNAIL_PREFIX + filename;
                Path thumbPath = rootLocation.resolve(thumbFilename);

                Thumbnails.of(targetPath.toFile())
                        .size(THUMBNAIL_WIDTH, THUMBNAIL_HEIGHT)
                        .toFile(thumbPath.toFile());

                thumbWebPath = webPathPrefix + thumbFilename;
            } catch (Exception e) {
                log.error("썸네일 생성 실패 (원본 파일은 저장됨): {}", targetPath, e);
            }
        }
        Map<String, String> fileInfo = new HashMap<>();
        fileInfo.put("fileName", file.getOriginalFilename());
        fileInfo.put("filePath", webPathPrefix + filename);
        fileInfo.put("thumbPath", thumbWebPath);
        return fileInfo;
    }


    public void deleteFile(String webPath) {
        if (webPath == null || webPath.isBlank()) return;

        try {
            PathInfo pathInfo;
            String filename;
            UploadTarget target;

            if (webPath.startsWith("/uploads/profileImages/")) {
                pathInfo = getPathInfo(UploadTarget.PROFILE);
                filename = webPath.substring("/uploads/profileImages/".length());
            } else if (webPath.startsWith("/uploads/postImages/")) {
                pathInfo = getPathInfo(UploadTarget.POST);
                filename = webPath.substring("/uploads/postImages/".length());
            } else {
                log.warn("관리 대상이 아닌 파일 경로입니다: {}", webPath);
                return;
            }

            // 2. 실제 파일 경로를 조합하여 삭제
            Path filePath = pathInfo.fileSystemPath.resolve(filename);
            if (Files.exists(filePath)) {
                Files.delete(filePath);
                log.info("파일 삭제 완료: {}", filePath);
            }


        } catch (Exception e) {
            log.error("파일 삭제 중 오류 발생: {}", webPath, e);
        }
    }

    private PathInfo getPathInfo(UploadTarget target) {
        return switch (target) {
            case PROFILE -> new PathInfo(this.profileLocation, "/uploads/profileImages/");
            case POST -> new PathInfo(this.postLocation, "/uploads/postImages/");
        };
    }

    private record PathInfo(Path fileSystemPath, String webAccessPath) {}
}