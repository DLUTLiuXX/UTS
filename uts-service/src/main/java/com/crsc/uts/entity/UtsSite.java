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
 * @Description: 站点信息
 * @Author: jeecg-boot
 * @Date:   2025-12-20
 * @Version: V1.0
 */
@Data
@TableName("uts_site")
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
@Schema(description="站点信息")
public class UtsSite implements Serializable {
    private static final long serialVersionUID = 1L;

	/**主键*/
	@TableId(type = IdType.ASSIGN_ID)
    @Schema(description = "主键")
    private String id;
	/**创建人*/
    @Schema(description = "创建人")
    private String createBy;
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
	/**站点ID*/
	@Excel(name = "站点ID", width = 15)
    @Schema(description = "站点ID")
    private String siteid;
	/**x偏移量*/
	@Excel(name = "x偏移量", width = 15)
    @Schema(description = "x偏移量")
    private String deflectionx;
	/**y偏移量*/
	@Excel(name = "y偏移量", width = 15)
    @Schema(description = "y偏移量")
    private String deflectiony;
	/**站点高度*/
	@Excel(name = "站点高度", width = 15)
    @Schema(description = "站点高度")
    private String height;
	/**经度*/
	@Excel(name = "经度", width = 15)
    @Schema(description = "经度")
    private String longitude;
	/**纬度*/
	@Excel(name = "纬度", width = 15)
    @Schema(description = "纬度")
    private String latitude;
	/**所属服务片区编号*/
	@Excel(name = "所属服务片区编号", width = 15)
    @Schema(description = "所属服务片区编号")
    private String serviceareaid;
	/**站点所在市*/
	@Excel(name = "站点所在市", width = 15)
    @Schema(description = "站点所在市")
    private String sitecity;
	/**站点编码*/
	@Excel(name = "站点编码", width = 15)
    @Schema(description = "站点编码")
    private String sitecode;
	/**站点所在国家*/
	@Excel(name = "站点所在国家", width = 15)
    @Schema(description = "站点所在国家")
    private String sitecountry;
	/**站点所在区/县*/
	@Excel(name = "站点所在区/县", width = 15)
    @Schema(description = "站点所在区/县")
    private String sitecounty;
	/**站点所在省*/
	@Excel(name = "站点所在省", width = 15)
    @Schema(description = "站点所在省")
    private String siteprovince;
	/**站点所在详细地址*/
	@Excel(name = "站点所在详细地址", width = 15)
    @Schema(description = "站点所在详细地址")
    private String sitedetailaddress;
	/**站点所在名称*/
	@Excel(name = "站点所在名称", width = 15)
    @Schema(description = "站点所在名称")
    private String sitename;
	/**站点英文名称(拼音)*/
	@Excel(name = "站点英文名称(拼音)", width = 15)
    @Schema(description = "站点英文名称(拼音)")
    private String siteenname;
	/**备注*/
	@Excel(name = "备注", width = 15)
    @Schema(description = "备注")
    private String siteremark;
	/**站点状态*/
	@Excel(name = "站点状态", width = 15)
    @Schema(description = "站点状态")
    private Integer sitestatus;
	/**删除标识*/
	@Excel(name = "删除标识", width = 15)
    @Schema(description = "删除标识")
    private String delflag;
}
