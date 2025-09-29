package it.exam.backoffice.common.files;

import java.io.File;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;

@Component
public class FileUtils {

    public Map<String, Object> uploadFiles(MultipartFile file, String filePath) throws Exception { 
        Map<String, Object> resultMap = new HashMap<>();

        if(file == null || file.isEmpty()) {
            return null;
        }

        String fileName = file.getOriginalFilename();
        String extention = fileName.substring(fileName.lastIndexOf(".")+1) ;
        String randName = UUID.randomUUID().toString().replaceAll("-", "").substring(0, 16);
        String storedFileName = randName + "." + extention;

        String fullPath = filePath + storedFileName;
        
        File newFile = new File(fullPath);

        if(!newFile.getParentFile().exists()) {
            newFile.getParentFile().mkdirs();
        }

        newFile.createNewFile();
        file.transferTo(newFile);

        resultMap.put("fileName", fileName);
        resultMap.put("storedFileName", storedFileName);
        resultMap.put("filePath", filePath);

        return resultMap;
    }

    public void deleteFile(String filePath) throws Exception{
        File deleteFile = new File(filePath);

        if(deleteFile.exists()) {
            deleteFile.delete();
        }
    }
}
