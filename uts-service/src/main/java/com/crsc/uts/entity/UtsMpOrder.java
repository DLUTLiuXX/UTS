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
 * @Description: 移动平台订单
 * @Author: jeecg-boot
 * @Date:   2026-03-07
 * @Version: V1.0
 */
@Data
@TableName("uts_mp_order")
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
@Schema(description="移动平台订单")
public class UtsMpOrder implements Serializable {
    private static final long serialVersionUID = 1L;

	/**主键*/
	@TableId(type = IdType.ASSIGN_ID)
    @Schema(description = "主键")
    private String id;
	/**创建人*/
    @Schema(description = "创建人")
    private String createBy;
	/**所需储物柜数量*/
	@Excel(name = "所需储物柜数量", width = 15)
    @Schema(description = "所需储物柜数量")
    private Integer lockerCount;
	/**楼栋编号*/
	@Excel(name = "楼栋编号", width = 15)
    @Schema(description = "楼栋编号")
    private String buildingNum;
	/**配送时间*/
	@Excel(name = "配送时间", width = 20, format = "yyyy-MM-dd HH:mm:ss")
	@JsonFormat(timezone = "GMT+8",pattern = "yyyy-MM-dd HH:mm:ss")
    @DateTimeFormat(pattern="yyyy-MM-dd HH:mm:ss")
    @Schema(description = "配送时间")
    private Date deliveryTime;
	/**订单状态*/
	@Excel(name = "订单状态", width = 15)
    @Schema(description = "订单状态")
    private Integer orderStatus;
	/**异常详情*/
	@Excel(name = "异常详情", width = 15)
    @Schema(description = "异常详情")
    private String exceptionDetail;
	/**任务ID*/
	@Excel(name = "任务ID", width = 15)
    @Schema(description = "任务ID")
    private String taskId;
	/**创建日期*/
	@JsonFormat(timezone = "GMT+8",pattern = "yyyy-MM-dd HH:mm:ss")
    @DateTimeFormat(pattern="yyyy-MM-dd HH:mm:ss")
    @Schema(description = "创建日期")
    private Date createTime;
	/**更新人*/
    @Schema(description = "更新人")
    private String updateBy;
	/**更新日期*/
	@JsonFormat(timezone = "GMT+8",pattern = "yyyy-MM-dd HH:mm:ss")
    @DateTimeFormat(pattern="yyyy-MM-dd HH:mm:ss")
    @Schema(description = "更新日期")
    private Date updateTime;
	/**所需大储物柜数量*/
	@Excel(name = "所需大储物柜数量", width = 15)
    @Schema(description = "所需大储物柜数量")
    private Integer lockerCountBig;
	/**所需小储物柜数量*/
	@Excel(name = "所需小储物柜数量", width = 15)
    @Schema(description = "所需小储物柜数量")
    private Integer lockerCountSmall;
}
