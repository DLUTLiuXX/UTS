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
 * @Description: 机器人设备信息
 * @Author: jeecg-boot
 * @Date:   2025-12-25
 * @Version: V1.0
 */
@Data
@TableName("uts_robot_device")
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
@Schema(description="机器人设备信息")
public class UtsRobotDevice implements Serializable {
    private static final long serialVersionUID = 1L;

	/**主键*/
	@TableId(type = IdType.ASSIGN_ID)
    @Schema(description = "主键")
    private String id;
	/**设备ID*/
	@Excel(name = "设备ID", width = 15)
    @Schema(description = "设备ID")
    private String deviceId;
	/**设备名称*/
	@Excel(name = "设备名称", width = 15)
    @Schema(description = "设备名称")
    private String deviceName;
	/**设备序列号*/
	@Excel(name = "设备序列号", width = 15)
    @Schema(description = "设备序列号")
    private String deviceSerialNumber;
	/**设备类型*/
	@Excel(name = "设备类型", width = 15)
    @Schema(description = "设备类型")
    private String deviceType;
	/**产品ID*/
	@Excel(name = "产品ID", width = 15)
    @Schema(description = "产品ID")
    private String productId;
	/**产品名称*/
	@Excel(name = "产品名称", width = 15)
    @Schema(description = "产品名称")
    private String productName;
	/**门店ID*/
	@Excel(name = "门店ID", width = 15)
    @Schema(description = "门店ID")
    private String storeId;
	/**建筑*/
	@Excel(name = "建筑", width = 15)
    @Schema(description = "建筑")
    private String building;
	/**区域*/
	@Excel(name = "区域", width = 15)
    @Schema(description = "区域")
    private String area;
	/**状态*/
	@Excel(name = "状态", width = 15)
    @Schema(description = "状态")
    private Integer status;
	/**是否离线*/
	@Excel(name = "是否离线", width = 15)
    @Schema(description = "是否离线")
    private String isOffline;
	/**是否空闲*/
	@Excel(name = "是否空闲", width = 15)
    @Schema(description = "是否空闲")
    private String isIdle;
	/**是否在充电*/
	@Excel(name = "是否在充电", width = 15)
    @Schema(description = "是否在充电")
    private String isCharging;
	/**是否急停*/
	@Excel(name = "是否急停", width = 15)
    @Schema(description = "是否急停")
    private String isEmergentStop;
	/**关联ID*/
	@Excel(name = "关联ID", width = 15)
    @Schema(description = "关联ID")
    private String relevanceId;
	/**关联key*/
	@Excel(name = "关联key", width = 15)
    @Schema(description = "关联key")
    private String relevanceKey;
	/**当前位置标识*/
	@Excel(name = "当前位置标识", width = 15)
    @Schema(description = "当前位置标识")
    private String currentPositionMarker;
	/**电量*/
	@Excel(name = "电量", width = 15)
    @Schema(description = "电量")
    private Integer powerPercent;
	/**楼层*/
	@Excel(name = "楼层", width = 15)
    @Schema(description = "楼层")
    private String floor;
	/**最大格数*/
	@Excel(name = "最大格数", width = 15)
    @Schema(description = "最大格数")
    private Integer maxGrid;
	/**储物柜信息*/
	@Excel(name = "储物柜信息", width = 15)
    @Schema(description = "储物柜信息")
    private String lockers;
	/**更新时间*/
	@Excel(name = "更新时间", width = 20, format = "yyyy-MM-dd HH:mm:ss")
	@JsonFormat(timezone = "GMT+8",pattern = "yyyy-MM-dd HH:mm:ss")
    @DateTimeFormat(pattern="yyyy-MM-dd HH:mm:ss")
    @Schema(description = "更新时间")
    private Date updated;
}
