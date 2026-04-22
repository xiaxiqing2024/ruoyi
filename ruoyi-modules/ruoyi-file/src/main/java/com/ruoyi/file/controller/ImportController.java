package com.ruoyi.file.controller;

import com.ruoyi.common.core.domain.R;
import com.ruoyi.file.service.StationFiremanService;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import javax.annotation.Resource;

/**
 * Excel导入控制器
 *
 * @author mashb
 */
@RestController
@RequestMapping("/excel")
public class ImportController {

    @Resource
    private StationFiremanService stationFiremanService;

    /**
     * 导入Excel（含WPS嵌入图片解析）
     */
    @PostMapping("/import")
    public R<?> importExcel(@RequestParam("file") MultipartFile file) {
        boolean success = stationFiremanService.importFiremanExcel(file);
        return success ? R.ok("导入成功") : R.fail("导入失败");
    }
}