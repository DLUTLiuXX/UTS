package com.crsc.uts.controller;

import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import java.io.IOException;
import java.io.UnsupportedEncodingException;
import java.net.URLDecoder;

import com.crsc.uts.entity.UtsSite;
import com.crsc.uts.service.IUtsSiteService;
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
 * @Description: 站点信息
 * @Author: jeecg-boot
 * @Date:   2025-12-20
 * @Version: V1.0
 */
@Tag(name="站点信息")
@RestController
@RequestMapping("/utsSite")
@Slf4j
public class UtsSiteController extends JeecgController<UtsSite, IUtsSiteService> {
	 @Qualifier("utsSiteServiceImpl")
	 @Autowired
	private IUtsSiteService utsSiteService;
	
	/**
	 * 分页列表查询
	 *
	 * @param utsSite
	 * @param pageNo
	 * @param pageSize
	 * @param req
	 * @return
	 */
	//@AutoLog(value = "站点信息-分页列表查询")
	@Operation(summary="站点信息-分页列表查询")
	@GetMapping(value = "/list")
	public Result<IPage<UtsSite>> queryPageList(UtsSite utsSite,
								   @RequestParam(name="pageNo", defaultValue="1") Integer pageNo,
								   @RequestParam(name="pageSize", defaultValue="10") Integer pageSize,
								   HttpServletRequest req) {


        QueryWrapper<UtsSite> queryWrapper = QueryGenerator.initQueryWrapper(utsSite, req.getParameterMap());
		Page<UtsSite> page = new Page<UtsSite>(pageNo, pageSize);
		IPage<UtsSite> pageList = utsSiteService.page(page, queryWrapper);
		return Result.OK(pageList);
	}
	
	/**
	 *   添加
	 *
	 * @param utsSite
	 * @return
	 */
	@AutoLog(value = "站点信息-添加")
	@Operation(summary="站点信息-添加")
	@RequiresPermissions("uts:uts_site:add")
	@PostMapping(value = "/add")
	public Result<String> add(@RequestBody UtsSite utsSite) {
		utsSiteService.save(utsSite);

		return Result.OK("添加成功！");
	}
	
	/**
	 *  编辑
	 *
	 * @param utsSite
	 * @return
	 */
	@AutoLog(value = "站点信息-编辑")
	@Operation(summary="站点信息-编辑")
	@RequiresPermissions("uts:uts_site:edit")
	@RequestMapping(value = "/edit", method = {RequestMethod.PUT,RequestMethod.POST})
	public Result<String> edit(@RequestBody UtsSite utsSite) {
		utsSiteService.updateById(utsSite);
		return Result.OK("编辑成功!");
	}
	
	/**
	 *   通过id删除
	 *
	 * @param id
	 * @return
	 */
	@AutoLog(value = "站点信息-通过id删除")
	@Operation(summary="站点信息-通过id删除")
	@RequiresPermissions("uts:uts_site:delete")
	@DeleteMapping(value = "/delete")
	public Result<String> delete(@RequestParam(name="id",required=true) String id) {
		utsSiteService.removeById(id);
		return Result.OK("删除成功!");
	}
	
	/**
	 *  批量删除
	 *
	 * @param ids
	 * @return
	 */
	@AutoLog(value = "站点信息-批量删除")
	@Operation(summary="站点信息-批量删除")
	@RequiresPermissions("uts:uts_site:deleteBatch")
	@DeleteMapping(value = "/deleteBatch")
	public Result<String> deleteBatch(@RequestParam(name="ids",required=true) String ids) {
		this.utsSiteService.removeByIds(Arrays.asList(ids.split(",")));
		return Result.OK("批量删除成功!");
	}
	
	/**
	 * 通过id查询
	 *
	 * @param id
	 * @return
	 */
	//@AutoLog(value = "站点信息-通过id查询")
	@Operation(summary="站点信息-通过id查询")
	@GetMapping(value = "/queryById")
	public Result<UtsSite> queryById(@RequestParam(name="id",required=true) String id) {
		UtsSite utsSite = utsSiteService.getById(id);
		if(utsSite==null) {
			return Result.error("未找到对应数据");
		}
		return Result.OK(utsSite);
	}

    /**
    * 导出excel
    *
    * @param request
    * @param utsSite
    */
    @RequiresPermissions("uts:uts_site:exportXls")
    @RequestMapping(value = "/exportXls")
    public ModelAndView exportXls(HttpServletRequest request, UtsSite utsSite) {
        return super.exportXls(request, utsSite, UtsSite.class, "站点信息");
    }

    /**
      * 通过excel导入数据
    *
    * @param request
    * @param response
    * @return
    */
    @RequiresPermissions("uts:uts_site:importExcel")
    @RequestMapping(value = "/importExcel", method = RequestMethod.POST)
    public Result<?> importExcel(HttpServletRequest request, HttpServletResponse response) {
        return super.importExcel(request, response, UtsSite.class);
    }

}
