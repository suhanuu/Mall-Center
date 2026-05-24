package com.wsh.hpu.pojo.dto;

import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class PmsProductCategoryDTO {
    /**
     * 主键ID
     */
    private Long id;

    /**
     * 父分类ID (0表示一级分类)
     */
    @NotNull
    @Min(value = 0L, message = "父分类ID不能小于0")
    private Long parentId;

    /**
     * 分类名称
     */
    @NotBlank
    private String name;

    /**
     * 分类级别: 0->1级 1->2级
     */
    @NotNull
    @Min(value = 0, message = "分类级别不能小于0")
    @Max(value = 1, message = "分类级别不能大于1")
    private Integer level;

    /**
     * 分类图标
     */
    private String icon;

    /**
     * 显示状态：0->不显示 1->显示
     */
    private Integer showStatus;

    /**
     * 排序
     */
    private Integer sort;

    /**
     * 创建时间
     */
    private LocalDateTime createTime;

}
