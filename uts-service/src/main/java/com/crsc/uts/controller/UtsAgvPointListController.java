package com.crsc.uts.controller;

import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import java.io.IOException;
import java.io.UnsupportedEncodingException;
import java.net.URLDecoder;

import com.crsc.uts.entity.UtsAgvPointList;
import com.crsc.uts.service.IUtsAgvPointListService;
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
import org.springframework.beans.factory.annotation.Qualifier;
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
 * @Description: 机器人点位
 * @Author: jeecg-boot
 * @Date:   2025-12-25
 * @Version: V1.0
 */
@Tag(name="机器人点位")
@RestController
@RequestMapping("/uts/agvpoint/utsAgvPointList")
@Slf4j
public class UtsAgvPointListController extends JeecgController<UtsAgvPointList, IUtsAgvPointListService> {
	 @Qualifier("utsAgvPointListServiceImpl")
	 @Autowired
	private IUtsAgvPointListService utsAgvPointListService;
	
	/**
	 * 分页列表查询
	 *
	 * @param utsAgvPointList
	 * @param pageNo
	 * @param pageSize
	 * @param req
	 * @return
	 */
	//@AutoLog(value = "机器人点位-分页列表查询")
	@Operation(summary="机器人点位-分页列表查询")
	@GetMapping(value = "/list")
	public Result<IPage<UtsAgvPointList>> queryPageList(UtsAgvPointList utsAgvPointList,
								   @RequestParam(name="pageNo", defaultValue="1") Integer pageNo,
								   @RequestParam(name="pageSize", defaultValue="10") Integer pageSize,
								   HttpServletRequest req) {


        QueryWrapper<UtsAgvPointList> queryWrapper = QueryGenerator.initQueryWrapper(utsAgvPointList, req.getParameterMap());
		Page<UtsAgvPointList> page = new Page<UtsAgvPointList>(pageNo, pageSize);
		IPage<UtsAgvPointList> pageList = utsAgvPointListService.page(page, queryWrapper);
		return Result.OK(pageList);
	}
	
	/**
	 *   添加
	 *
	 * @param utsAgvPointList
	 * @return
	 */
	@AutoLog(value = "机器人点位-添加")
	@Operation(summary="机器人点位-添加")
	@RequiresPermissions("uts.agvpoint:uts_agv_point_list:add")
	@PostMapping(value = "/add")
	public Result<String> add(@RequestBody UtsAgvPointList utsAgvPointList) {
		utsAgvPointListService.save(utsAgvPointList);

		return Result.OK("添加成功！");
	}
	
	/**
	 *  编辑
	 *
	 * @param utsAgvPointList
	 * @return
	 */
	@AutoLog(value = "机器人点位-编辑")
	@Operation(summary="机器人点位-编辑")
	@RequiresPermissions("uts.agvpoint:uts_agv_point_list:edit")
	@RequestMapping(value = "/edit", method = {RequestMethod.PUT,RequestMethod.POST})
	public Result<String> edit(@RequestBody UtsAgvPointList utsAgvPointList) {
		utsAgvPointListService.updateById(utsAgvPointList);
		return Result.OK("编辑成功!");
	}
	
	/**
	 *   通过id删除
	 *
	 * @param id
	 * @return
	 */
	@AutoLog(value = "机器人点位-通过id删除")
	@Operation(summary="机器人点位-通过id删除")
	@RequiresPermissions("uts.agvpoint:uts_agv_point_list:delete")
	@DeleteMapping(value = "/delete")
	public Result<String> delete(@RequestParam(name="id",required=true) String id) {
		utsAgvPointListService.removeById(id);
		return Result.OK("删除成功!");
	}
	
	/**
	 *  批量删除
	 *
	 * @param ids
	 * @return
	 */
	@AutoLog(value = "机器人点位-批量删除")
	@Operation(summary="机器人点位-批量删除")
	@RequiresPermissions("uts.agvpoint:uts_agv_point_list:deleteBatch")
	@DeleteMapping(value = "/deleteBatch")
	public Result<String> deleteBatch(@RequestParam(name="ids",required=true) String ids) {
		this.utsAgvPointListService.removeByIds(Arrays.asList(ids.split(",")));
		return Result.OK("批量删除成功!");
	}
	
	/**
	 * 通过id查询
	 *
	 * @param id
	 * @return
	 */
	//@AutoLog(value = "机器人点位-通过id查询")
	@Operation(summary="机器人点位-通过id查询")
	@GetMapping(value = "/queryById")
	public Result<UtsAgvPointList> queryById(@RequestParam(name="id",required=true) String id) {
		UtsAgvPointList utsAgvPointList = utsAgvPointListService.getById(id);
		if(utsAgvPointList==null) {
			return Result.error("未找到对应数据");
		}
		return Result.OK(utsAgvPointList);
	}

    /**
    * 导出excel
    *
    * @param request
    * @param utsAgvPointList
    */
    @RequiresPermissions("uts.agvpoint:uts_agv_point_list:exportXls")
    @RequestMapping(value = "/exportXls")
    public ModelAndView exportXls(HttpServletRequest request, UtsAgvPointList utsAgvPointList) {
        return super.exportXls(request, utsAgvPointList, UtsAgvPointList.class, "机器人点位");
    }

    /**
      * 通过excel导入数据
    *
    * @param request
    * @param response
    * @return
    */
    @RequiresPermissions("uts.agvpoint:uts_agv_point_list:importExcel")
    @RequestMapping(value = "/importExcel", method = RequestMethod.POST)
    public Result<?> importExcel(HttpServletRequest request, HttpServletResponse response) {
        return super.importExcel(request, response, UtsAgvPointList.class);
    }

}
