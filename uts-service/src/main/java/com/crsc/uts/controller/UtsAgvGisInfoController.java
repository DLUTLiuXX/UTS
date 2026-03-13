package com.crsc.uts.controller;

import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import java.io.IOException;
import java.io.UnsupportedEncodingException;
import java.net.URLDecoder;

import com.crsc.uts.entity.UtsAgvGisInfo;
import com.crsc.uts.service.IUtsAgvGisInfoService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.jeecg.common.api.vo.Result;
import org.jeecg.common.system.query.QueryGenerator;
import org.jeecg.common.system.query.QueryRuleEnum;
import org.jeecg.common.util.oConvertUtils;


import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import lombok.extern.slf4j.Slf4j;

import org.jeecgframework.poi.excel.ExcelImportUtil;
import org.jeecgframework.poi.excel.def.NormalExcelConstants;
import org.jeecgframework.poi.excel.entity.ExportParams;
import org.jeecgframework.poi.excel.entity.ImportParams;
import org.jeecgframework.poi.excel.view.JeecgEntityExcelView;
import org.jeecg.common.system.base.controller.JeecgController;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.multipart.MultipartHttpServletRequest;
import org.springframework.web.servlet.ModelAndView;
import com.alibaba.fastjson.JSON;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.Operation;
import org.jeecg.common.aspect.annotation.AutoLog;
import org.apache.shiro.authz.annotation.RequiresPermissions;
 /**
 * @Description: agv的gis信息
 * @Author: jeecg-boot
 * @Date:   2026-01-13
 * @Version: V1.0
 */
@Tag(name="agv的gis信息")
@RestController
@RequestMapping("/task/agv/utsAgvGisInfo")
@Slf4j
public class UtsAgvGisInfoController extends JeecgController<UtsAgvGisInfo, IUtsAgvGisInfoService> {
	@Autowired
	private IUtsAgvGisInfoService utsAgvGisInfoService;
	
	/**
	 * 分页列表查询
	 *
	 * @param utsAgvGisInfo
	 * @param pageNo
	 * @param pageSize
	 * @param req
	 * @return
	 */
	//@AutoLog(value = "agv的gis信息-分页列表查询")
	@Operation(summary="agv的gis信息-分页列表查询")
	@GetMapping(value = "/list")
	public Result<IPage<UtsAgvGisInfo>> queryPageList(UtsAgvGisInfo utsAgvGisInfo,
								   @RequestParam(name="pageNo", defaultValue="1") Integer pageNo,
								   @RequestParam(name="pageSize", defaultValue="10") Integer pageSize,
								   HttpServletRequest req) {


        QueryWrapper<UtsAgvGisInfo> queryWrapper = QueryGenerator.initQueryWrapper(utsAgvGisInfo, req.getParameterMap());
		Page<UtsAgvGisInfo> page = new Page<UtsAgvGisInfo>(pageNo, pageSize);
		IPage<UtsAgvGisInfo> pageList = utsAgvGisInfoService.page(page, queryWrapper);
		return Result.OK(pageList);
	}
	
	/**
	 *   添加
	 *
	 * @param utsAgvGisInfo
	 * @return
	 */
	@AutoLog(value = "agv的gis信息-添加")
	@Operation(summary="agv的gis信息-添加")
	@RequiresPermissions("task.agv:uts_agv_gis_info:add")
	@PostMapping(value = "/add")
	public Result<String> add(@RequestBody UtsAgvGisInfo utsAgvGisInfo) {
		utsAgvGisInfoService.save(utsAgvGisInfo);

		return Result.OK("添加成功！");
	}
	
	/**
	 *  编辑
	 *
	 * @param utsAgvGisInfo
	 * @return
	 */
	@AutoLog(value = "agv的gis信息-编辑")
	@Operation(summary="agv的gis信息-编辑")
	@RequiresPermissions("task.agv:uts_agv_gis_info:edit")
	@RequestMapping(value = "/edit", method = {RequestMethod.PUT,RequestMethod.POST})
	public Result<String> edit(@RequestBody UtsAgvGisInfo utsAgvGisInfo) {
		utsAgvGisInfoService.updateById(utsAgvGisInfo);
		return Result.OK("编辑成功!");
	}
	
	/**
	 *   通过id删除
	 *
	 * @param id
	 * @return
	 */
	@AutoLog(value = "agv的gis信息-通过id删除")
	@Operation(summary="agv的gis信息-通过id删除")
	@RequiresPermissions("task.agv:uts_agv_gis_info:delete")
	@DeleteMapping(value = "/delete")
	public Result<String> delete(@RequestParam(name="id",required=true) String id) {
		utsAgvGisInfoService.removeById(id);
		return Result.OK("删除成功!");
	}
	
	/**
	 *  批量删除
	 *
	 * @param ids
	 * @return
	 */
	@AutoLog(value = "agv的gis信息-批量删除")
	@Operation(summary="agv的gis信息-批量删除")
	@RequiresPermissions("task.agv:uts_agv_gis_info:deleteBatch")
	@DeleteMapping(value = "/deleteBatch")
	public Result<String> deleteBatch(@RequestParam(name="ids",required=true) String ids) {
		this.utsAgvGisInfoService.removeByIds(Arrays.asList(ids.split(",")));
		return Result.OK("批量删除成功!");
	}
	
	/**
	 * 通过id查询
	 *
	 * @param id
	 * @return
	 */
	//@AutoLog(value = "agv的gis信息-通过id查询")
	@Operation(summary="agv的gis信息-通过id查询")
	@GetMapping(value = "/queryById")
	public Result<UtsAgvGisInfo> queryById(@RequestParam(name="id",required=true) String id) {
		UtsAgvGisInfo utsAgvGisInfo = utsAgvGisInfoService.getById(id);
		if(utsAgvGisInfo==null) {
			return Result.error("未找到对应数据");
		}
		return Result.OK(utsAgvGisInfo);
	}

    /**
    * 导出excel
    *
    * @param request
    * @param utsAgvGisInfo
    */
    @RequiresPermissions("task.agv:uts_agv_gis_info:exportXls")
    @RequestMapping(value = "/exportXls")
    public ModelAndView exportXls(HttpServletRequest request, UtsAgvGisInfo utsAgvGisInfo) {
        return super.exportXls(request, utsAgvGisInfo, UtsAgvGisInfo.class, "agv的gis信息");
    }

    /**
      * 通过excel导入数据
    *
    * @param request
    * @param response
    * @return
    */
    @RequiresPermissions("task.agv:uts_agv_gis_info:importExcel")
    @RequestMapping(value = "/importExcel", method = RequestMethod.POST)
    public Result<?> importExcel(HttpServletRequest request, HttpServletResponse response) {
        return super.importExcel(request, response, UtsAgvGisInfo.class);
    }

}
