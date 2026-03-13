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
 * @Description: 运力资源
 * @Author: jeecg-boot
 * @Date:   2025-12-23
 * @Version: V1.0
 */
@Data
@TableName("uts_mobile_platform")
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
@Schema(description="运力资源")
public class UtsMobilePlatform implements Serializable {
    private static final long serialVersionUID = 1L;

	/**运力单元id*/
	@TableId(type = IdType.ASSIGN_ID)
    @Schema(description = "运力单元id")
    private String id;
	/**运力单元id*/
	@Excel(name = "运力单元id", width = 15)
    @Schema(description = "运力单元id")
    private String capacityresourceid;
	/**运力资源对象编号*/
	@Excel(name = "运力资源对象编号", width = 15)
    @Schema(description = "运力资源对象编号")
    private String capacityresourceobjectid;
	/**运力资源名称*/
	@Excel(name = "运力资源名称", width = 15)
    @Schema(description = "运力资源名称")
    private String capacityresourcename;
	/**运力资源对象名称*/
	@Excel(name = "运力资源对象名称", width = 15)
    @Schema(description = "运力资源对象名称")
    private String capacityresourceobjectname;
	/**车辆状态*/
	@Excel(name = "车辆状态", width = 15)
    @Schema(description = "车辆状态")
    private Integer status;
	/**车辆状态（1：故障，2：锁定；3：下线，7:无线充电中,8:充电中,9:任务中,10:空闲）*/
	@Excel(name = "车辆状态（1：故障，2：锁定；3：下线，7:无线充电中,8:充电中,9:任务中,10:空闲）", width = 15)
    @Schema(description = "车辆状态（1：故障，2：锁定；3：下线，7:无线充电中,8:充电中,9:任务中,10:空闲）")
    private Integer showstatus;
	/**车辆状态中文名称*/
	@Excel(name = "车辆状态中文名称", width = 15)
    @Schema(description = "车辆状态中文名称")
    private String showstatusname;
	/**0 ,1移动中*/
	@Excel(name = "0 ,1移动中", width = 15)
    @Schema(description = "0 ,1移动中")
    private Integer taskstate;
	/**状态 0：正常 1：关闭*/
	@Excel(name = "状态 0：正常 1：关闭", width = 15)
    @Schema(description = "状态 0：正常 1：关闭")
    private Integer isopen;
	/**删除标记*/
	@Excel(name = "删除标记", width = 15)
    @Schema(description = "删除标记")
    private String delflag;
	/**纬度*/
	@Excel(name = "纬度", width = 15)
    @Schema(description = "纬度")
    private BigDecimal latitude;
	/**经度*/
	@Excel(name = "经度", width = 15)
    @Schema(description = "经度")
    private BigDecimal longitude;
	/**方向*/
	@Excel(name = "方向", width = 15)
    @Schema(description = "方向")
    private BigDecimal altitude;
	/**车头朝向（正东为零度，逆时针0-360度）*/
	@Excel(name = "车头朝向（正东为零度，逆时针0-360度）", width = 15)
    @Schema(description = "车头朝向（正东为零度，逆时针0-360度）")
    private BigDecimal azimuth;
	/**定位状态*/
	@Excel(name = "定位状态", width = 15)
    @Schema(description = "定位状态")
    private String locationstate;
	/**楼层*/
	@Excel(name = "楼层", width = 15)
    @Schema(description = "楼层")
    private Integer regionid;
	/**一级地图名称*/
	@Excel(name = "一级地图名称", width = 15)
    @Schema(description = "一级地图名称")
    private String mapname;
	/**站点ID*/
	@Excel(name = "站点ID", width = 15)
    @Schema(description = "站点ID")
    private String siteid;
	/**站点名称*/
	@Excel(name = "站点名称", width = 15)
    @Schema(description = "站点名称")
    private String sitename;
	/**场域ID*/
	@Excel(name = "场域ID", width = 15)
    @Schema(description = "场域ID")
    private String squareid;
	/**场域名称*/
	@Excel(name = "场域名称", width = 15)
    @Schema(description = "场域名称")
    private String squarename;
	/**待命楼宇*/
	@Excel(name = "待命楼宇", width = 15)
    @Schema(description = "待命楼宇")
    private String standbyareaid;
	/**待命点ID*/
	@Excel(name = "待命点ID", width = 15)
    @Schema(description = "待命点ID")
    private String standbypoint;
	/**停靠点id*/
	@Excel(name = "停靠点id", width = 15)
    @Schema(description = "停靠点id")
    private String parkpointid;
	/**电池电压*/
	@Excel(name = "电池电压", width = 15)
    @Schema(description = "电池电压")
    private BigDecimal voltage;
	/**油门开度（0-100）%*/
	@Excel(name = "油门开度（0-100）%", width = 15)
    @Schema(description = "油门开度（0-100）%")
    private Integer throttle;
	/**电池温度*/
	@Excel(name = "电池温度", width = 15)
    @Schema(description = "电池温度")
    private Integer temperature;
	/**前轮摆角*/
	@Excel(name = "前轮摆角", width = 15)
    @Schema(description = "前轮摆角")
    private Integer steerangle;
	/**速度*/
	@Excel(name = "速度", width = 15)
    @Schema(description = "速度")
    private Integer speed;
	/**档位：R = 0、P = 1、N = 2、D = 3*/
	@Excel(name = "档位：R = 0、P = 1、N = 2、D = 3", width = 15)
    @Schema(description = "档位：R = 0、P = 1、N = 2、D = 3")
    private Integer shift;
	/**剩余电量*/
	@Excel(name = "剩余电量", width = 15)
    @Schema(description = "剩余电量")
    private BigDecimal residualfuel;
	/**里程*/
	@Excel(name = "里程", width = 15)
    @Schema(description = "里程")
    private Integer odometer;
	/**续航里程*/
	@Excel(name = "续航里程", width = 15)
    @Schema(description = "续航里程")
    private BigDecimal endurance;
	/**刹车力度（0-100）%*/
	@Excel(name = "刹车力度（0-100）%", width = 15)
    @Schema(description = "刹车力度（0-100）%")
    private Integer brake;
	/**电流*/
	@Excel(name = "电流", width = 15)
    @Schema(description = "电流")
    private Integer ammeter;
	/**是否在充电（1：是：0否）*/
	@Excel(name = "是否在充电（1：是：0否）", width = 15)
    @Schema(description = "是否在充电（1：是：0否）")
    private Integer ischarging;
	/**车辆正在执行的任务ID*/
	@Excel(name = "车辆正在执行的任务ID", width = 15)
    @Schema(description = "车辆正在执行的任务ID")
    private String executetaskid;
	/**任务ID*/
	@Excel(name = "任务ID", width = 15)
    @Schema(description = "任务ID")
    private String robottaskid;
	/**控制类型：1-装车，2-卸车，3-停止*/
	@Excel(name = "控制类型：1-装车，2-卸车，3-停止", width = 15)
    @Schema(description = "控制类型：1-装车，2-卸车，3-停止")
    private Integer controltype;
	/**驾驶模式：Standby、Manual-手动、 Auto-自动*/
	@Excel(name = "驾驶模式：Standby、Manual-手动、 Auto-自动", width = 15)
    @Schema(description = "驾驶模式：Standby、Manual-手动、 Auto-自动")
    private String drivemode;
	/**运力资源对象类型：0-无人车、1-柜子、2-地图，3-BIF接驳车 4-云迹上仓 5-云迹底盘*/
	@Excel(name = "运力资源对象类型：0-无人车、1-柜子、2-地图，3-BIF接驳车 4-云迹上仓 5-云迹底盘", width = 15)
    @Schema(description = "运力资源对象类型：0-无人车、1-柜子、2-地图，3-BIF接驳车 4-云迹上仓 5-云迹底盘")
    private Integer capacityresourceobjecttype;
	/**运力资源对象型号编号*/
	@Excel(name = "运力资源对象型号编号", width = 15)
    @Schema(description = "运力资源对象型号编号")
    private String capacityresourceobjectmodelid;
	/**运力资源对象型号名称*/
	@Excel(name = "运力资源对象型号名称", width = 15)
    @Schema(description = "运力资源对象型号名称")
    private String capacityresourceobjectmodelname;
	/**业务类型*/
	@Excel(name = "业务类型", width = 15)
    @Schema(description = "业务类型")
    private Integer businesstype;
	/**货位信息*/
	@Excel(name = "货位信息", width = 15)
    @Schema(description = "货位信息")
    private String cargospaceinfo;
	/**运力资源对象状态信息消息最后一次时间*/
	@Excel(name = "运力资源对象状态信息消息最后一次时间", width = 15)
    @Schema(description = "运力资源对象状态信息消息最后一次时间")
    private Long statusdatetime;
	/**运力资源对象电量信息消息最后一次时间*/
	@Excel(name = "运力资源对象电量信息消息最后一次时间", width = 15)
    @Schema(description = "运力资源对象电量信息消息最后一次时间")
    private Long fueldatetime;
	/**更新时间*/
	@JsonFormat(timezone = "GMT+8",pattern = "yyyy-MM-dd HH:mm:ss")
    @DateTimeFormat(pattern="yyyy-MM-dd HH:mm:ss")
    @Schema(description = "更新时间")
    private Date updateTime;
	/**创建时间*/
	@JsonFormat(timezone = "GMT+8",pattern = "yyyy-MM-dd HH:mm:ss")
    @DateTimeFormat(pattern="yyyy-MM-dd HH:mm:ss")
    @Schema(description = "创建时间")
    private Date createTime;
	/**服务开始时间*/
	@Excel(name = "服务开始时间", width = 15)
    @Schema(description = "服务开始时间")
    private Long servicestarttime;
	/**服务结束时间*/
	@Excel(name = "服务结束时间", width = 15)
    @Schema(description = "服务结束时间")
    private Long serviceendtime;
	/**更新人*/
    @Schema(description = "更新人")
    private String updateBy;
	/**创建人*/
    @Schema(description = "创建人")
    private String createBy;
	/**合理备注*/
	@Excel(name = "合理备注", width = 15)
    @Schema(description = "合理备注")
    private String capacityresourceremark;
	/**是否查询车辆位置信息 0 否 1是*/
	@Excel(name = "是否查询车辆位置信息 0 否 1是", width = 15)
    @Schema(description = "是否查询车辆位置信息 0 否 1是")
    private Integer statusdetailshow;
	/**是否需要开启视频录制 0 否 1是*/
	@Excel(name = "是否需要开启视频录制 0 否 1是", width = 15)
    @Schema(description = "是否需要开启视频录制 0 否 1是")
    private Integer needrecordvideo;
    /**升降机位置*/
    @Excel(name = "升降机位置", width = 15)
    @Schema(description = "升降机位置")
    private java.lang.String elevatorstate;
}
