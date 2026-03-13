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
 * @Description: 移动平台的gis信息
 * @Author: jeecg-boot
 * @Date:   2026-01-28
 * @Version: V1.0
 */
@Data
@TableName("uts_agv_gis_info")
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
@Schema(description="移动平台的gis信息")
public class UtsAgvGisInfo implements Serializable {
    private static final long serialVersionUID = 1L;

    /**主键*/
    @TableId(type = IdType.ASSIGN_ID)
    @Schema(description = "主键")
    private java.lang.String id;
    /**设备ID*/
    @Excel(name = "设备ID", width = 15)
    @Schema(description = "设备ID")
    private java.lang.String capacityresourceobjectid;
    /**海拔*/
    @Excel(name = "海拔", width = 15)
    @Schema(description = "海拔")
    private java.lang.Double altitude;
    /**纬度*/
    @Excel(name = "纬度", width = 15)
    @Schema(description = "纬度")
    private java.math.BigDecimal latitude;
    /**经度*/
    @Excel(name = "经度", width = 15)
    @Schema(description = "经度")
    private java.math.BigDecimal longitude;
    /**时间戳*/
    @Excel(name = "时间戳", width = 20, format = "yyyy-MM-dd HH:mm:ss")
    @JsonFormat(timezone = "GMT+8",pattern = "yyyy-MM-dd HH:mm:ss")
    @DateTimeFormat(pattern="yyyy-MM-dd HH:mm:ss")
    @Schema(description = "时间戳")
    private java.util.Date datetime;
    /**设备名称*/
    @Excel(name = "设备名称", width = 15)
    @Schema(description = "设备名称")
    private java.lang.String sitename;
}
