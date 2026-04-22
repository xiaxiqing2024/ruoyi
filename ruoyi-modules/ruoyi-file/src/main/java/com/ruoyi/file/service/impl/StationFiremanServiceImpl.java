package com.ruoyi.file.service.impl;

import com.alibaba.excel.EasyExcel;
import com.ruoyi.file.dto.ExcelStationFiremanDTO;
import com.ruoyi.file.listener.ExcelStationFiremanListener;
import com.ruoyi.file.service.FileUploadService;
import com.ruoyi.file.service.ISysFileService;
import com.ruoyi.file.service.StationFiremanService;
import com.ruoyi.file.util.WpsDispImgUtil;
import com.ruoyi.file.utils.ByteArrayMultipartFile;
import lombok.extern.slf4j.Slf4j;
import org.apache.poi.openxml4j.opc.OPCPackage;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import javax.annotation.Resource;
import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.util.List;
import java.util.UUID;

/**
 * 导入服务实现
 *
 * @author mashb
 */
@Slf4j
@Service
public class StationFiremanServiceImpl implements StationFiremanService {

    @Resource
    private WpsDispImgUtil wpsDispImgUtil;
    @Resource
    private FileUploadService fileUploadService;
    @Resource
    private ISysFileService sysFileService;

    @Override
    public boolean importFiremanExcel(MultipartFile file) {
        try {
            byte[] excelBytes = file.getBytes();
            try (InputStream inputStream = new ByteArrayInputStream(excelBytes);
                 OPCPackage pkg = OPCPackage.open(inputStream)) {

                InputStream streamForExcel = new ByteArrayInputStream(excelBytes);
                ExcelStationFiremanListener listener = new ExcelStationFiremanListener(
                        this, wpsDispImgUtil, fileUploadService, pkg
                );

                EasyExcel.read(streamForExcel, ExcelStationFiremanDTO.class, listener)
                        .sheet()
                        .doRead();
            }
            return true;
        } catch (Exception e) {
            log.error("Excel导入失败", e);
            return false;
        }
    }

    @Override
    public void batchInsert(List<ExcelStationFiremanDTO> dataList) {
        log.info("✅ 批量插入数据，总条数：{}", dataList.size());

        // 上传所有图片并设置URL
        for (ExcelStationFiremanDTO dto : dataList) {
            if (dto.getImageBytes() == null || dto.getImageSuffix() == null) {
                continue;
            }
            try {
                // 生成随机文件名
                String fileName = UUID.randomUUID() + "." + dto.getImageSuffix();
                // 获取ContentType
                String contentType = ByteArrayMultipartFile.getContentType(dto.getImageSuffix());
                // 转换为MultipartFile
                MultipartFile multipartFile = new ByteArrayMultipartFile(
                        dto.getImageBytes(),
                        "file",
                        fileName,
                        contentType
                );
                // 调用上传接口
                String imageUrl = sysFileService.uploadFile(multipartFile);
                dto.setImageUrl(imageUrl);
                log.info("🖼️ 图片上传成功：{}", imageUrl);
            } catch (Exception e) {
                log.error("图片上传失败", e);
            }
        }
    }
}