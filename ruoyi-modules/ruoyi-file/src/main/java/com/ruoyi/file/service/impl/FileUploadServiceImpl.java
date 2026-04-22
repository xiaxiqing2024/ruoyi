package com.ruoyi.file.service.impl;

import com.ruoyi.file.common.ResultWrapper;
import com.ruoyi.file.service.FileUploadService;
import com.ruoyi.file.vo.UploadImageVO;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * 文件上传实现类（解决Bean缺失问题）
 */
@Service
public class FileUploadServiceImpl implements FileUploadService {

    /**
     * 模拟文件上传（测试用，后续可对接若依真实上传逻辑）
     */
    @Override
    public ResultWrapper<List<UploadImageVO>> uploadImage(MultipartFile[] file, String type, String folder) {
        ResultWrapper<List<UploadImageVO>> result = new ResultWrapper<>();
        List<UploadImageVO> voList = new ArrayList<>();

        // 模拟上传成功，返回随机ID
        for (MultipartFile multipartFile : file) {
            UploadImageVO vo = new UploadImageVO();
            vo.setId(UUID.randomUUID().toString());
            vo.setFileName(multipartFile.getOriginalFilename());
            vo.setUrl("/test/upload/" + vo.getId());
            voList.add(vo);
        }

        result.setSuccess(true);
        result.setData(voList);
        result.setMsg("上传成功");
        return result;
    }
}