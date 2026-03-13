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
 * @Description: 任务指令-大车
 * @Author: jeecg-boot
 * @Date:   2026-01-13
 * @Version: V1.0
 */
@Data
@TableName("uts_task")
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
@Schema(description="任务指令-大车")
public class UtsTask implements Serializable {
    private static final long serialVersionUID = 1L;

	/**主键*/
	@TableId(type = IdType.ASSIGN_ID)
    @Schema(description = "主键")
    private String id;
	/**创建日期*/
	@JsonFormat(timezone = "GMT+8",pattern = "yyyy-MM-dd HH:mm:ss")
    @DateTimeFormat(pattern="yyyy-MM-dd HH:mm:ss")
    @Schema(description = "创建日期")
    private Date createTime;
	/**任务ID*/
	@Excel(name = "任务ID", width = 15)
    @Schema(description = "任务ID")
    private String drivingmissionid;
	/**运力资源*/
	@Excel(name = "运力资源", width = 15, dictTable = "uts_mobile_platform", dicText = "capacityresourceobjectname", dicCode = "capacityresourceid")
	@Dict(dictTable = "uts_mobile_platform", dicText = "capacityresourceobjectname", dicCode = "capacityresourceid")
    @Schema(description = "运力资源")
    private String capacityresourceid;
	/**任务名称*/
	@Excel(name = "任务名称", width = 15)
    @Schema(description = "任务名称")
    private String drivingmissionname;
	/**停靠点*/
	@Excel(name = "停靠点", width = 15, dictTable = "uts_parkpoint", dicText = "dock_name", dicCode = "park_point_id")
	@Dict(dictTable = "uts_parkpoint", dicText = "dock_name", dicCode = "park_point_id")
    @Schema(description = "停靠点")
    private String targetparkpointid;
	/**到达范围*/
	@Excel(name = "到达范围", width = 15)
    @Schema(description = "到达范围")
    private String arrivedrange;
	/**停靠点编号*/
	@Excel(name = "停靠点编号", width = 15)
    @Schema(description = "停靠点编号")
    private Integer parkpointnum;
	/**车辆id*/
	@Excel(name = "车辆id", width = 15)
    @Schema(description = "车辆id")
    private String capacityresourceobjectid;
	/**停靠点名称*/
	@Excel(name = "停靠点名称", width = 15)
    @Schema(description = "停靠点名称")
    private String dockname;
	/**任务状态 0:进行中，1:成功，2：取消，3：失败，4：中断，5：已创建*/
	@Excel(name = "任务状态", width = 15, dicCode = "uts_task_status")
	@Dict(dicCode = "uts_task_status")
    @Schema(description = "任务状态")
    private String status;
	/**完成日期*/
	@Excel(name = "完成日期", width = 20, format = "yyyy-MM-dd HH:mm:ss")
	@JsonFormat(timezone = "GMT+8",pattern = "yyyy-MM-dd HH:mm:ss")
    @DateTimeFormat(pattern="yyyy-MM-dd HH:mm:ss")
    @Schema(description = "完成日期")
    private Date finishtime;
	/**任务详情*/
	@Excel(name = "任务详情", width = 15)
    @Schema(description = "任务详情")
    private String detail;
}
