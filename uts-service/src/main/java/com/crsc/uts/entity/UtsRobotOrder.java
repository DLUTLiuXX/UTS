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
 * @Description: AGV-订单
 * @Author: jeecg-boot
 * @Date:   2026-01-20
 * @Version: V1.0
 */
@Data
@TableName("uts_robot_order")
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
@Schema(description="AGV-订单")
public class UtsRobotOrder implements Serializable {
    private static final long serialVersionUID = 1L;

	/**主键ID*/
	@TableId(type = IdType.ASSIGN_ID)
    @Schema(description = "主键ID")
    private java.lang.String id;
	/**门店ID*/
	@Excel(name = "门店ID", width = 15)
    @Schema(description = "门店ID")
    private java.lang.String storeId;
	/**任务ID*/
	@Excel(name = "任务ID", width = 15)
    @Schema(description = "任务ID")
    private java.lang.String outTaskId;
	/**配送目的地*/
	@Excel(name = "配送目的地", width = 15, dictTable = "uts_agv_point_list", dicText = "name", dicCode = "id")
	@Dict(dictTable = "uts_agv_point_list", dicText = "name", dicCode = "id")
    @Schema(description = "配送目的地")
    private java.lang.String target;
	/**配送人电话*/
	@Excel(name = "配送人电话", width = 15)
    @Schema(description = "配送人电话")
    private java.lang.String phone;
	/**机器人ID*/
	@Excel(name = "机器人ID", width = 15)
    @Schema(description = "机器人ID")
    private java.lang.String deviceId;
	/**舱门ID*/
	@Excel(name = "舱门ID", width = 15)
    @Schema(description = "舱门ID")
    private java.lang.String lockerId;
	/**配送验证码*/
	@Excel(name = "配送验证码", width = 15)
    @Schema(description = "配送验证码")
    private java.lang.String withdrawPinCode;
	/**取货目的地*/
	@Excel(name = "取货目的地", width = 15, dictTable = "uts_agv_point_list", dicText = "name", dicCode = "id")
	@Dict(dictTable = "uts_agv_point_list", dicText = "name", dicCode = "id")
    @Schema(description = "取货目的地")
    private java.lang.String via;
	/**取货人号码*/
	@Excel(name = "取货人号码", width = 15)
    @Schema(description = "取货人号码")
    private java.lang.String viaPhone;
	/**取货验证码*/
	@Excel(name = "取货验证码", width = 15)
    @Schema(description = "取货验证码")
    private java.lang.String depositPinCode;
	/**附加信息*/
	@Excel(name = "附加信息", width = 15)
    @Schema(description = "附加信息")
    private java.lang.String attach;
	/**是否允许生成随机码, 默认允许*/
	@Excel(name = "是否允许生成随机码, 默认允许", width = 15)
    @Schema(description = "是否允许生成随机码, 默认允许")
    private java.lang.Integer allowRandomCode;
	/**默认开舱门超时时间（秒）*/
	@Excel(name = "默认开舱门超时时间（秒）", width = 15)
    @Schema(description = "默认开舱门超时时间（秒）")
    private java.lang.Integer waitOpenLockerTimeout;
	/**任务状态*/
	@Excel(name = "任务状态", width = 15)
    @Schema(description = "任务状态")
    private java.lang.String status;
	/**创建日期*/
	@JsonFormat(timezone = "GMT+8",pattern = "yyyy-MM-dd HH:mm:ss")
    @DateTimeFormat(pattern="yyyy-MM-dd HH:mm:ss")
    @Schema(description = "创建日期")
    private java.util.Date createTime;
	/**	 更新日期*/
	@JsonFormat(timezone = "GMT+8",pattern = "yyyy-MM-dd HH:mm:ss")
    @DateTimeFormat(pattern="yyyy-MM-dd HH:mm:ss")
    @Schema(description = "	 更新日期")
    private java.util.Date updateTime;
	/**详情*/
	@Excel(name = "详情", width = 15)
    @Schema(description = "详情")
    private java.lang.String detail;
	/**创建人*/
    @Schema(description = "创建人")
    private java.lang.String createBy;
	/**异常原因*/
	@Excel(name = "异常原因", width = 15)
    @Schema(description = "异常原因")
    private java.lang.String causation;
	/**任务简易状态*/
	@Excel(name = "任务简易状态", width = 15)
    @Schema(description = "任务简易状态")
    private java.lang.String simpleState;
}
