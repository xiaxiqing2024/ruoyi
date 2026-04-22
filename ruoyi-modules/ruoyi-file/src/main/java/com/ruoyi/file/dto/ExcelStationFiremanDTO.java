package com.ruoyi.file.dto;

import com.alibaba.excel.annotation.ExcelIgnore;
import com.alibaba.excel.annotation.ExcelProperty;
import lombok.Data;

@Data
public class ExcelStationFiremanDTO {
    @ExcelProperty("站点名称")
    private String stationName;

    @ExcelProperty("姓名")
    private String name;

    @ExcelProperty("身份证号")
    private String idCard;

    @ExcelProperty("手机号")
    private String phone;

    // ===================== 新增：图片字节数组（核心） =====================
    @ExcelIgnore
    private byte[] imageBytes;
    // 图片后缀（jpg/png）
    @ExcelIgnore
    private String imageSuffix;
    // 图片上传后的URL
    @ExcelIgnore
    private String imageUrl;
}