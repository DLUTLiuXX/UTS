package com.crsc.uts.controller;

import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import java.io.IOException;
import java.io.UnsupportedEncodingException;
import java.net.URLDecoder;

import com.crsc.uts.entity.UtsTaskStatusList;
import com.crsc.uts.service.IUtsTaskStatusListService;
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
 * @Description: 任务状态列表
 * @Author: jeecg-boot
 * @Date:   2026-01-20
 * @Version: V1.0
 */
@Tag(name="任务状态列表")
@RestController
@RequestMapping("/task/agv/utsTaskStatusList")
@Slf4j
public class UtsTaskStatusListController extends JeecgController<UtsTaskStatusList, IUtsTaskStatusListService> {
	@Autowired
	private IUtsTaskStatusListService utsTaskStatusListService;
	
	/**
	 * 分页列表查询
	 *
	 * @param utsTaskStatusList
	 * @param pageNo
	 * @param pageSize
	 * @param req
	 * @return
	 */
	//@AutoLog(value = "任务状态列表-分页列表查询")
	@Operation(summary="任务状态列表-分页列表查询")
	@GetMapping(value = "/list")
	public Result<IPage<UtsTaskStatusList>> queryPageList(UtsTaskStatusList utsTaskStatusList,
								   @RequestParam(name="pageNo", defaultValue="1") Integer pageNo,
								   @RequestParam(name="pageSize", defaultValue="10") Integer pageSize,
								   HttpServletRequest req) {


        QueryWrapper<UtsTaskStatusList> queryWrapper = QueryGenerator.initQueryWrapper(utsTaskStatusList, req.getParameterMap());
		Page<UtsTaskStatusList> page = new Page<UtsTaskStatusList>(pageNo, pageSize);
		IPage<UtsTaskStatusList> pageList = utsTaskStatusListService.page(page, queryWrapper);
		return Result.OK(pageList);
	}
	
	/**
	 *   添加
	 *
	 * @param utsTaskStatusList
	 * @return
	 */
	@AutoLog(value = "任务状态列表-添加")
	@Operation(summary="任务状态列表-添加")
	@RequiresPermissions("task.agv:uts_task_status_list:add")
	@PostMapping(value = "/add")
	public Result<String> add(@RequestBody UtsTaskStatusList utsTaskStatusList) {
		utsTaskStatusListService.save(utsTaskStatusList);

		return Result.OK("添加成功！");
	}
	
	/**
	 *  编辑
	 *
	 * @param utsTaskStatusList
	 * @return
	 */
	@AutoLog(value = "任务状态列表-编辑")
	@Operation(summary="任务状态列表-编辑")
	@RequiresPermissions("task.agv:uts_task_status_list:edit")
	@RequestMapping(value = "/edit", method = {RequestMethod.PUT,RequestMethod.POST})
	public Result<String> edit(@RequestBody UtsTaskStatusList utsTaskStatusList) {
		utsTaskStatusListService.updateById(utsTaskStatusList);
		return Result.OK("编辑成功!");
	}
	
	/**
	 *   通过id删除
	 *
	 * @param id
	 * @return
	 */
	@AutoLog(value = "任务状态列表-通过id删除")
	@Operation(summary="任务状态列表-通过id删除")
	@RequiresPermissions("task.agv:uts_task_status_list:delete")
	@DeleteMapping(value = "/delete")
	public Result<String> delete(@RequestParam(name="id",required=true) String id) {
		utsTaskStatusListService.removeById(id);
		return Result.OK("删除成功!");
	}
	
	/**
	 *  批量删除
	 *
	 * @param ids
	 * @return
	 */
	@AutoLog(value = "任务状态列表-批量删除")
	@Operation(summary="任务状态列表-批量删除")
	@RequiresPermissions("task.agv:uts_task_status_list:deleteBatch")
	@DeleteMapping(value = "/deleteBatch")
	public Result<String> deleteBatch(@RequestParam(name="ids",required=true) String ids) {
		this.utsTaskStatusListService.removeByIds(Arrays.asList(ids.split(",")));
		return Result.OK("批量删除成功!");
	}
	
	/**
	 * 通过id查询
	 *
	 * @param id
	 * @return
	 */
	//@AutoLog(value = "任务状态列表-通过id查询")
	@Operation(summary="任务状态列表-通过id查询")
	@GetMapping(value = "/queryById")
	public Result<UtsTaskStatusList> queryById(@RequestParam(name="id",required=true) String id) {
		UtsTaskStatusList utsTaskStatusList = utsTaskStatusListService.getById(id);
		if(utsTaskStatusList==null) {
			return Result.error("未找到对应数据");
		}
		return Result.OK(utsTaskStatusList);
	}

    /**
    * 导出excel
    *
    * @param request
    * @param utsTaskStatusList
    */
    @RequiresPermissions("task.agv:uts_task_status_list:exportXls")
    @RequestMapping(value = "/exportXls")
    public ModelAndView exportXls(HttpServletRequest request, UtsTaskStatusList utsTaskStatusList) {
        return super.exportXls(request, utsTaskStatusList, UtsTaskStatusList.class, "任务状态列表");
    }

    /**
      * 通过excel导入数据
    *
    * @param request
    * @param response
    * @return
    */
    @RequiresPermissions("task.agv:uts_task_status_list:importExcel")
    @RequestMapping(value = "/importExcel", method = RequestMethod.POST)
    public Result<?> importExcel(HttpServletRequest request, HttpServletResponse response) {
        return super.importExcel(request, response, UtsTaskStatusList.class);
    }

}
