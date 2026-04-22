package com.ruoyi.file.util;

import lombok.extern.slf4j.Slf4j;
import org.apache.poi.openxml4j.opc.PackagePart;
import org.dom4j.Document;
import org.dom4j.Element;
import org.dom4j.io.SAXReader;
import org.springframework.stereotype.Component;

import javax.xml.parsers.SAXParser;
import javax.xml.parsers.SAXParserFactory;
import java.util.*;

/**
 * WPS DISPIMG 嵌入图片解析工具
 *
 * @author mashb
 */
@Slf4j
@Component
public class WpsDispImgUtil {
    public static final int START_ROW_INDEX = 2;

    public Map<Integer, List<PackagePart>> getEmbedPictures(List<PackagePart> parts) throws Exception {
        Map<String, Set<String>> mapImg = new HashMap<>();
        Map<String, String> mapImgPath = new HashMap<>();
        Map<Integer, List<String>> dataMap = new HashMap<>();

        for (PackagePart part : parts) {
            String name = part.getPartName().getName();

            // 解析图片ID
            if ("/xl/cellimages.xml".equals(name)) {
                SAXReader reader = new SAXReader();
                Document doc = reader.read(part.getInputStream());
                List<Element> cellImageList = doc.getRootElement().elements();

                for (Element imgEle : cellImageList) {
                    Element xdrPic = imgEle.element("pic");
                    if (xdrPic == null) {
                        continue;
                    }
                    Element cNvPr = xdrPic.element("nvPicPr").element("cNvPr");
                    Element blip = xdrPic.element("blipFill").element("blip");

                    String imgId = cNvPr.attributeValue("name");
                    String rEmbed = blip.attributeValue("embed");

                    mapImg.computeIfAbsent(rEmbed, k -> new HashSet<>()).add(imgId);
                }
            }

            // 解析图片路径
            else if ("/xl/_rels/cellimages.xml.rels".equals(name)) {
                SAXReader reader = new SAXReader();
                Document doc = reader.read(part.getInputStream());
                List<Element> relationshipList = doc.getRootElement().elements();

                for (Element rel : relationshipList) {
                    String id = rel.attributeValue("Id");
                    String target = rel.attributeValue("Target");
                    // 路径标准化
                    if (target.startsWith("../")) {
                        target = target.replace("../", "/xl/");
                    }
                    mapImgPath.put(id, target);
                }
            }

            // 解析工作表行
            else if (name.contains("/xl/worksheets/sheet")) {
                String sheetNoStr = name.replaceAll("[^0-9]", "");
                Integer sheetNo = Integer.parseInt(sheetNoStr) - 1;

                SAXParserFactory factory = SAXParserFactory.newInstance();
                SAXParser parser = factory.newSAXParser();
                MySAXParserHandler handler = new MySAXParserHandler();
                parser.parse(part.getInputStream(), handler);

                dataMap.put(sheetNo, handler.getRows());
            }
        }

        // 路径映射组装
        Map<String, String> imgMap = new HashMap<>();
        mapImg.forEach((rEmbed, imgIds) -> {
            String path = mapImgPath.get(rEmbed);
            imgIds.forEach(imgId -> imgMap.put(imgId, path));
        });

        // 替换行数据
        dataMap.values().forEach(rows -> {
            for (int i = 0; i < rows.size(); i++) {
                String imgId = rows.get(i);
                if (imgMap.containsKey(imgId)) {
                    rows.set(i, imgMap.get(imgId));
                }
            }
        });

        // 匹配图片PackagePart
        Map<Integer, List<PackagePart>> resultMap = new HashMap<>();
        dataMap.forEach((sheetNo, pathList) -> {
            List<PackagePart> partList = new ArrayList<>();
            resultMap.put(sheetNo, partList);

            pathList.forEach(path -> {
                PackagePart findPart = null;
                if (path != null) {
                    for (PackagePart part : parts) {
                        if (part.getPartName().getName().endsWith(path)) {
                            findPart = part;
                            break;
                        }
                    }
                }
                partList.add(findPart);
            });
        });

        return resultMap;
    }
}