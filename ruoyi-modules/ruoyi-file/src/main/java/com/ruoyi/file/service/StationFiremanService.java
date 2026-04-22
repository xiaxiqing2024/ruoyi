package com.ruoyi.file.service;

import com.ruoyi.file.dto.ExcelStationFiremanDTO;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

/**
 * 导入服务接口
 *
 * @author mashb
 */
public interface StationFiremanService {
    /**
     * 导入Excel
     */
    boolean importFiremanExcel(MultipartFile file);

    /**
     * 批量插入数据（含图片保存）
     */
    void batchInsert(List<ExcelStationFiremanDTO> dataList);
}