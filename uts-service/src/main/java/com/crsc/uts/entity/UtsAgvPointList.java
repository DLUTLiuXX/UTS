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
 * @Description: 机器人点位
 * @Author: jeecg-boot
 * @Date:   2025-12-25
 * @Version: V1.0
 */
@Data
@TableName("uts_agv_point_list")
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
@Schema(description="机器人点位")
public class UtsAgvPointList implements Serializable {
    private static final long serialVersionUID = 1L;

	/**id*/
	@TableId(type = IdType.ASSIGN_ID)
    @Schema(description = "id")
    private String id;
	/**name*/
	@Excel(name = "name", width = 15)
    @Schema(description = "name")
    private String name;
	/**floor*/
	@Excel(name = "floor", width = 15)
    @Schema(description = "floor")
    private Integer floor;
	/**type*/
	@Excel(name = "type", width = 15)
    @Schema(description = "type")
    private String type;
	/**status*/
	@Excel(name = "status", width = 15)
    @Schema(description = "status")
    private Integer status;
	/**updatedAt*/
	@Excel(name = "updatedAt", width = 15, format = "yyyy-MM-dd")
	@JsonFormat(timezone = "GMT+8",pattern = "yyyy-MM-dd")
    @DateTimeFormat(pattern="yyyy-MM-dd")
    @Schema(description = "updatedAt")
    private Date updatedAt;
}
