package com.ruoyi.file.service;

import com.ruoyi.file.common.ResultWrapper;
import com.ruoyi.file.vo.UploadImageVO;
import org.springframework.web.multipart.MultipartFile;
import java.util.List;

public interface FileUploadService {
    ResultWrapper<List<UploadImageVO>> uploadImage(MultipartFile[] file, String type, String folder);
}