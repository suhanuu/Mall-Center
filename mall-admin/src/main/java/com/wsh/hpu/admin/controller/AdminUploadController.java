package com.wsh.hpu.admin.controller;

import com.wsh.hpu.common.Api.Result;
import com.wsh.hpu.common.constant.MessageConstant;
import com.wsh.hpu.common.utils.AliOssUtil;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.UUID;

/**
 * 通用接口
 */
@Slf4j
@RestController
@RequestMapping("/admin/common")
@Tag(name = "通用接口")
public class AdminUploadController {

    @Autowired
    private AliOssUtil aliOssUtil;
    /**
     * 文件上传
     * @param file
     * @return
     */
    @PostMapping("/upload")
    @Operation(summary = "文件上传")
    public Result upload(MultipartFile file) {
        log.info("文件上传：{}", file);

        //1. 文件名生成策略
        // 原始文件名
        String originalFilename = file.getOriginalFilename();
        //文件名截取
        String suffix = null;
        if (originalFilename != null) {
            suffix = originalFilename.substring(originalFilename.lastIndexOf("."));
        }
        //文件名
        String objectName = UUID.randomUUID() + suffix;
        //2. 文件上传
        try {
            String filepath = aliOssUtil.upload(file.getBytes(), objectName);
            //3. 返回结果
            return Result.success(filepath);
        } catch (IOException e) {
            log.error("文件上传失败", e);
        }
        return Result.error(MessageConstant.UPLOAD_FAILED);
    }

}
