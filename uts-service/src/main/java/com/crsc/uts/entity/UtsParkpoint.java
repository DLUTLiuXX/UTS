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
 * @Description: UTS-停靠点
 * @Author: jeecg-boot
 * @Date:   2025-12-21
 * @Version: V1.0
 */
@Data
@TableName("uts_parkpoint")
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
@Schema(description="UTS-停靠点")
public class UtsParkpoint implements Serializable {
    private static final long serialVersionUID = 1L;

	/**数据标识*/
	@TableId(type = IdType.ASSIGN_ID)
    @Schema(description = "数据标识")
    private String id;
	/**停靠点ID*/
	@Excel(name = "停靠点ID", width = 15)
    @Schema(description = "停靠点ID")
    private String parkPointId;
	/**停靠点名称*/
	@Excel(name = "停靠点名称", width = 15)
    @Schema(description = "停靠点名称")
    private String dockName;
	/**停靠点展示名称*/
	@Excel(name = "停靠点展示名称", width = 15)
    @Schema(description = "停靠点展示名称")
    private String dockShowName;
	/**经度*/
	@Excel(name = "经度", width = 15)
    @Schema(description = "经度")
    private BigDecimal longitude;
	/**纬度*/
	@Excel(name = "纬度", width = 15)
    @Schema(description = "纬度")
    private BigDecimal latitude;
	/**航向*/
	@Excel(name = "航向", width = 15)
    @Schema(description = "航向")
    private BigDecimal azimuth;
	/**方向角*/
	@Excel(name = "方向角", width = 15)
    @Schema(description = "方向角")
    private Integer directionAngle;
	/**停靠范围*/
	@Excel(name = "停靠范围", width = 15)
    @Schema(description = "停靠范围")
    private Integer parkRange;
	/**是否为充电点：0-是、1-否*/
	@Excel(name = "是否为充电点：0-是、1-否", width = 15)
    @Schema(description = "是否为充电点：0-是、1-否")
    private Integer isCharge;
	/**是否为home点：0-是、1-否*/
	@Excel(name = "是否为home点：0-是、1-否", width = 15)
    @Schema(description = "是否为home点：0-是、1-否")
    private Integer isHome;
	/**是否为装载点：0-是、1-否*/
	@Excel(name = "是否为装载点：0-是、1-否", width = 15)
    @Schema(description = "是否为装载点：0-是、1-否")
    private Integer isLoad;
	/**是否为精准停靠点：0-是、1-否*/
	@Excel(name = "是否为精准停靠点：0-是、1-否", width = 15)
    @Schema(description = "是否为精准停靠点：0-是、1-否")
    private Integer isPrecisePark;
	/**站点ID*/
	@Excel(name = "站点ID", width = 15)
    @Schema(description = "站点ID")
    private String siteId;
	/**楼层*/
	@Excel(name = "楼层", width = 15)
    @Schema(description = "楼层")
    private Integer regionId;
	/**停靠点编号*/
	@Excel(name = "停靠点编号", width = 15)
    @Schema(description = "停靠点编号")
    private Integer parkPointNum;
	/**区域ID*/
	@Excel(name = "区域ID", width = 15)
    @Schema(description = "区域ID")
    private String areaId;
	/**区域名称*/
	@Excel(name = "区域名称", width = 15)
    @Schema(description = "区域名称")
    private String areaName;
	/**全区域ID*/
	@Excel(name = "全区域ID", width = 15)
    @Schema(description = "全区域ID")
    private String allAreaId;
	/**全区域名称*/
	@Excel(name = "全区域名称", width = 15)
    @Schema(description = "全区域名称")
    private String allAreaName;
	/**停靠点类型：elevator_wait-候梯点*/
	@Excel(name = "停靠点类型：elevator_wait-候梯点", width = 15)
    @Schema(description = "停靠点类型：elevator_wait-候梯点")
    private String type;
	/**业务类型*/
	@Excel(name = "业务类型", width = 15)
    @Schema(description = "业务类型")
    private Integer businessType;
	/**创建人*/
    @Schema(description = "创建人")
    private String createBy;
	/**创建时间*/
	@JsonFormat(timezone = "GMT+8",pattern = "yyyy-MM-dd HH:mm:ss")
    @DateTimeFormat(pattern="yyyy-MM-dd HH:mm:ss")
    @Schema(description = "创建时间")
    private Date createTime;
	/**修改人*/
    @Schema(description = "修改人")
    private String updateBy;
	/**修改时间*/
	@JsonFormat(timezone = "GMT+8",pattern = "yyyy-MM-dd HH:mm:ss")
    @DateTimeFormat(pattern="yyyy-MM-dd HH:mm:ss")
    @Schema(description = "修改时间")
    private Date updateTime;
	/**删除标识（0-正常,1-删除）*/
	@Excel(name = "删除标识（0-正常,1-删除）", width = 15)
    @Schema(description = "删除标识（0-正常,1-删除）")
    @TableLogic
    private String delFlag;
}
