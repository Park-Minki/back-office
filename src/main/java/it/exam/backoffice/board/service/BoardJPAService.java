package it.exam.backoffice.board.service;

import java.io.File;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.HashMap;
import java.util.Map;

import org.apache.ibatis.javassist.NotFoundException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import it.exam.backoffice.board.dto.BoardDTO;
import it.exam.backoffice.board.dto.BoardFileDTO;
import it.exam.backoffice.board.entity.BoardEntity;
import it.exam.backoffice.board.entity.BoardFileEntity;
import it.exam.backoffice.board.repository.BoardFileRepository;
import it.exam.backoffice.board.repository.BoardRepository;
import it.exam.backoffice.common.files.FileUtils;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class BoardJPAService {

    @Value("${server.file.upload.path}")
    private String filePath;

    private final BoardRepository boardRepository;
    private final BoardFileRepository fileRepository;
    private final FileUtils fileUtils;

    @Transactional
    public Map<String, Object> getBoard(int brdId) throws Exception{
        Map<String, Object> resultMap = new HashMap<>();

        BoardEntity entity = boardRepository.findById(brdId)
                      .orElseThrow(() -> new RuntimeException("게시글 없음"));
        BoardDTO.Detail  detail = BoardDTO.Detail.of(entity);

        resultMap.put("vo", detail);

        return resultMap;
    }

    @Transactional
    public Map<String, Object> writeBoard(BoardDTO.Request request) throws Exception{
        Map<String, Object> resultMap = new HashMap<>();

        Map<String, Object> fileMap = fileUtils.uploadFiles(request.getFile(), filePath);
        BoardEntity entity = new BoardEntity();
        entity.setTitle(request.getTitle());
        entity.setContents(request.getContents());
        entity.setWriter(request.getWriter());
        
        if(fileMap != null) {
            BoardFileEntity fileEntity = new BoardFileEntity();
            fileEntity.setFileName(fileMap.get("fileName").toString());
            fileEntity.setStoredName(fileMap.get("storedFileName").toString());
            fileEntity.setFilePath(fileMap.get("filePath").toString());
            entity.addFiles(fileEntity);
        }
        boardRepository.save(entity);

        resultMap.put("resultCode", 200);
        resultMap.put("resultMsg", "OK");   
        
        return resultMap;
    }

    @Transactional
    public Map<String, Object> updateBoard(BoardDTO.Request request) throws Exception{
        
        BoardEntity entity = boardRepository.findById(request.getBrdId())
                      .orElseThrow(() -> new RuntimeException("게시글 없음"));

        BoardDTO.Detail detail = BoardDTO.Detail.of(entity);

        entity.setTitle(request.getTitle());
        entity.setContents(request.getContents());
        
        if(!request.getFile().isEmpty()) {

            Map<String, Object> fileMap = fileUtils.uploadFiles(request.getFile(), filePath);

            entity.getFileList().clear();

            if(fileMap != null) {
                BoardFileEntity fileEntity = new BoardFileEntity();
                fileEntity.setFileName(fileMap.get("fileName").toString());
                fileEntity.setStoredName(fileMap.get("storedFileName").toString());
                fileEntity.setFilePath(fileMap.get("filePath").toString());
                entity.addFiles(fileEntity);
            }else {
                throw new RuntimeException("파일 업로드 실패");
            }   
        } 

        boardRepository.save(entity);
        if(!request.getFile().isEmpty()) {

            if(detail.getFileList() != null && detail.getFileList().size() > 0) {
                for(BoardFileDTO fileDTO : detail.getFileList()) {
                    String oldFilePath = fileDTO.getFilePath() + fileDTO.getStoredName();
                    //파일 삭제 
                    fileUtils.deleteFile(oldFilePath);
                }
            }
        }
        Map<String, Object> resultMap = new HashMap<>();

        resultMap.put("resultCode", 200);
        resultMap.put("resultMsg", "OK");   
        return resultMap;
    }


    @Transactional
    public Map<String, Object> deleteBoard(int brdId) throws Exception {

        BoardEntity entity = boardRepository.findById(brdId)
                      .orElseThrow(() -> new RuntimeException("게시글 없음"));


        boardRepository.delete(entity);
       
        if( entity.getFileList() != null && entity.getFileList().size() > 0) {
            for(BoardFileEntity fileDTO : entity.getFileList()) {
                String oldFilePath = fileDTO.getFilePath() + fileDTO.getStoredName();
                //파일 삭제 
                fileUtils.deleteFile(oldFilePath);
            }
        }
       
        Map<String, Object> resultMap = new HashMap<>();
        resultMap.put("resultCode", 200);
        resultMap.put("resultMsg", "OK");   
        return resultMap;
    }

    @Transactional
    public Map<String, Object> deleteFile(int bfId) throws Exception {

        BoardFileEntity fileEntity= fileRepository.findById(bfId)
                                    .orElseThrow(()-> new NotFoundException("파일정보 없음"));
        
        fileRepository.delete(fileEntity);

        String oldFilePath = fileEntity.getFilePath() + fileEntity.getStoredName();
        fileUtils.deleteFile(oldFilePath);

        Map<String, Object> resultMap = new HashMap<>();

        resultMap.put("resultCode", 200);
        resultMap.put("resultMsg", "OK");   
        return resultMap;
    }

    public ResponseEntity<Resource> downLoadFile(int bfId) throws Exception {

        HttpHeaders header = new HttpHeaders();
        Resource resource = null;
    
        BoardFileDTO fileDTO = 
            BoardFileDTO.of(
                fileRepository
                .findById(bfId)
                .orElseThrow(()-> new NotFoundException("파일정보 없음"))
            );
        
        String fullPath = fileDTO.getFilePath() +  fileDTO.getStoredName();
        String fileName = fileDTO.getFileName();

        File f = new File(fullPath);

        if(!f.exists()) {
            throw new NotFoundException("파일정보 없음");
        }

        String mimeType = Files.probeContentType(Paths.get(f.getAbsolutePath()));

        if(mimeType == null) {
            mimeType = "application/octet-stream";
        }

        resource = new FileSystemResource(f);
       
        header.setContentDisposition(
            ContentDisposition
            .builder("attachment")
            .filename(fileName, StandardCharsets.UTF_8)
            .build()
        );

        header.setCacheControl("no-cache, no-store, must-revalidate");
        header.set("Pragma", "no-cache");
        header.set("Expires", "0");

        return new ResponseEntity<>(resource, header, HttpStatus.OK);
    }
}