package com.ruoyi.file.listener;

import com.alibaba.excel.context.AnalysisContext;
import com.alibaba.excel.event.AnalysisEventListener;
import com.ruoyi.file.dto.ExcelStationFiremanDTO;
import com.ruoyi.file.service.FileUploadService;
import com.ruoyi.file.service.StationFiremanService;
import com.ruoyi.file.util.WpsDispImgUtil;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.compress.utils.IOUtils;
import org.apache.poi.openxml4j.opc.OPCPackage;
import org.apache.poi.openxml4j.opc.PackagePart;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * Excel解析监听器
 *
 * @author mashb
 */
@Slf4j
public class ExcelStationFiremanListener extends AnalysisEventListener<ExcelStationFiremanDTO> {

    private final List<ExcelStationFiremanDTO> dataList = new ArrayList<>();
    private final StationFiremanService stationFiremanService;
    private final WpsDispImgUtil wpsDispImgUtil;
    private final FileUploadService fileUploadService;
    private final OPCPackage pkg;

    public ExcelStationFiremanListener(StationFiremanService stationFiremanService,
                                       WpsDispImgUtil wpsDispImgUtil,
                                       FileUploadService fileUploadService,
                                       OPCPackage pkg) {
        this.stationFiremanService = stationFiremanService;
        this.wpsDispImgUtil = wpsDispImgUtil;
        this.fileUploadService = fileUploadService;
        this.pkg = pkg;
    }

    @Override
    public void invoke(ExcelStationFiremanDTO data, AnalysisContext context) {
        dataList.add(data);
        log.info("📝 读取数据：{}", data);
    }

    @Override
    public void doAfterAllAnalysed(AnalysisContext context) {
        log.info("==================== 开始解析WPS嵌入图片 ====================");
        try {
            Map<Integer, List<PackagePart>> pictureMap = wpsDispImgUtil.getEmbedPictures(pkg.getParts());
            log.info("✅ 解析完成，总Sheet数：{}", pictureMap.size());

            // 遍历Sheet，绑定图片
            pictureMap.forEach((sheetNo, rowParts) -> {
                log.info("📊 Sheet{} 图片行数：{}", sheetNo, rowParts.size());

                // 行号匹配：Excel第1行→数据0条，第2行→数据1条
                for (int excelRow = 0; excelRow < rowParts.size(); excelRow++) {
                    PackagePart part = rowParts.get(excelRow);
                    if (part == null) {
                        continue;
                    }

                    try {
                        // 读取图片字节流
                        byte[] imageBytes = IOUtils.toByteArray(part.getInputStream());
                        String suffix = part.getContentType().split("/")[1];
                        // 数据索引匹配
                        int dataIndex = excelRow - 1;

                        if (dataIndex >= 0 && dataIndex < dataList.size()) {
                            ExcelStationFiremanDTO dto = dataList.get(dataIndex);
                            dto.setImageBytes(imageBytes);
                            dto.setImageSuffix(suffix);
                            log.info("✅ 第{}行图片 → 绑定第{}条数据 | 大小：{}字节", excelRow, dataIndex, imageBytes.length);
                        }
                    } catch (Exception e) {
                        log.error("图片流读取失败", e);
                    }
                }
            });

        } catch (Exception e) {
            log.error("WPS图片解析失败", e);
        }

        // 批量入库+保存图片
        stationFiremanService.batchInsert(dataList);
        log.info("==================== Excel解析完成，总数据：{} ====================", dataList.size());
    }
}