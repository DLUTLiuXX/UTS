package com.crsc.uts.entity;

import java.io.Serializable;
import java.io.UnsupportedEncodingException;
import java.util.Date;
import java.math.BigDecimal;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.annotation.TableLogic;
import org.jeecg.common.constant.ProvinceCityArea;
import org.jeecg.common.util.SpringContextUtils;
import lombok.Data;
import com.fasterxml.jackson.annotation.JsonFormat;
import org.springframework.format.annotation.DateTimeFormat;
import org.jeecgframework.poi.excel.annotation.Excel;
import org.jeecg.common.aspect.annotation.Dict;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

/**
 * @Description: 任务状态列表
 * @Author: jeecg-boot
 * @Date:   2026-01-22
 * @Version: V1.0
 */
@Data
@TableName("uts_task_status_list")
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
@Schema(description="任务状态列表")
public class UtsTaskStatusList implements Serializable {
    private static final long serialVersionUID = 1L;

    /**主键*/
    @TableId(type = IdType.ASSIGN_ID)
    @Schema(description = "主键")
    private java.lang.String id;
    /**状态id*/
    @Excel(name = "状态id", width = 15)
    @Schema(description = "状态id")
    private java.lang.String statusId;
    /**状态*/
    @Excel(name = "状态", width = 15)
    @Schema(description = "状态")
    private java.lang.String status;
    /**有效性*/
    @Excel(name = "有效性", width = 15)
    @Schema(description = "有效性")
    private java.lang.String effective;
    /**更新时间*/
    @Excel(name = "更新时间", width = 15)
    @Schema(description = "更新时间")
    private java.lang.String updatedAt;
}

