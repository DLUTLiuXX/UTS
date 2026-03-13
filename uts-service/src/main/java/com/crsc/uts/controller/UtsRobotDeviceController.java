package com.crsc.uts.controller;

import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import java.io.IOException;
import java.io.UnsupportedEncodingException;
import java.net.URLDecoder;

import com.crsc.uts.entity.UtsRobotDevice;
import com.crsc.uts.service.IUtsRobotDeviceService;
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
 * @Description: 机器人设备信息
 * @Author: jeecg-boot
 * @Date:   2025-12-25
 * @Version: V1.0
 */
@Tag(name="机器人设备信息")
@RestController
@RequestMapping("/deviceManager/robot/utsRobotDevice")
@Slf4j
public class UtsRobotDeviceController extends JeecgController<UtsRobotDevice, IUtsRobotDeviceService> {
	@Qualifier("utsRobotDeviceServiceImpl")
	@Autowired
	private IUtsRobotDeviceService utsRobotDeviceService;
	
	/**
	 * 分页列表查询
	 *
	 * @param utsRobotDevice
	 * @param pageNo
	 * @param pageSize
	 * @param req
	 * @return
	 */
	//@AutoLog(value = "机器人设备信息-分页列表查询")
	@Operation(summary="机器人设备信息-分页列表查询")
	@GetMapping(value = "/list")
	public Result<IPage<UtsRobotDevice>> queryPageList(UtsRobotDevice utsRobotDevice,
								   @RequestParam(name="pageNo", defaultValue="1") Integer pageNo,
								   @RequestParam(name="pageSize", defaultValue="10") Integer pageSize,
								   HttpServletRequest req) {


        QueryWrapper<UtsRobotDevice> queryWrapper = QueryGenerator.initQueryWrapper(utsRobotDevice, req.getParameterMap());
		Page<UtsRobotDevice> page = new Page<UtsRobotDevice>(pageNo, pageSize);
		IPage<UtsRobotDevice> pageList = utsRobotDeviceService.page(page, queryWrapper);
		return Result.OK(pageList);
	}
	
	/**
	 *   添加
	 *
	 * @param utsRobotDevice
	 * @return
	 */
	@AutoLog(value = "机器人设备信息-添加")
	@Operation(summary="机器人设备信息-添加")
	@RequiresPermissions("uts.deviceManager.robot:uts_robot_device:add")
	@PostMapping(value = "/add")
	public Result<String> add(@RequestBody UtsRobotDevice utsRobotDevice) {
		utsRobotDeviceService.save(utsRobotDevice);

		return Result.OK("添加成功！");
	}
	
	/**
	 *  编辑
	 *
	 * @param utsRobotDevice
	 * @return
	 */
	@AutoLog(value = "机器人设备信息-编辑")
	@Operation(summary="机器人设备信息-编辑")
	@RequiresPermissions("uts.deviceManager.robot:uts_robot_device:edit")
	@RequestMapping(value = "/edit", method = {RequestMethod.PUT,RequestMethod.POST})
	public Result<String> edit(@RequestBody UtsRobotDevice utsRobotDevice) {
		utsRobotDeviceService.updateById(utsRobotDevice);
		return Result.OK("编辑成功!");
	}
	
	/**
	 *   通过id删除
	 *
	 * @param id
	 * @return
	 */
	@AutoLog(value = "机器人设备信息-通过id删除")
	@Operation(summary="机器人设备信息-通过id删除")
	@RequiresPermissions("uts.deviceManager.robot:uts_robot_device:delete")
	@DeleteMapping(value = "/delete")
	public Result<String> delete(@RequestParam(name="id",required=true) String id) {
		utsRobotDeviceService.removeById(id);
		return Result.OK("删除成功!");
	}
	
	/**
	 *  批量删除
	 *
	 * @param ids
	 * @return
	 */
	@AutoLog(value = "机器人设备信息-批量删除")
	@Operation(summary="机器人设备信息-批量删除")
	@RequiresPermissions("uts.deviceManager.robot:uts_robot_device:deleteBatch")
	@DeleteMapping(value = "/deleteBatch")
	public Result<String> deleteBatch(@RequestParam(name="ids",required=true) String ids) {
		this.utsRobotDeviceService.removeByIds(Arrays.asList(ids.split(",")));
		return Result.OK("批量删除成功!");
	}
	
	/**
	 * 通过id查询
	 *
	 * @param id
	 * @return
	 */
	//@AutoLog(value = "机器人设备信息-通过id查询")
	@Operation(summary="机器人设备信息-通过id查询")
	@GetMapping(value = "/queryById")
	public Result<UtsRobotDevice> queryById(@RequestParam(name="id",required=true) String id) {
		UtsRobotDevice utsRobotDevice = utsRobotDeviceService.getById(id);
		if(utsRobotDevice==null) {
			return Result.error("未找到对应数据");
		}
		return Result.OK(utsRobotDevice);
	}

    /**
    * 导出excel
    *
    * @param request
    * @param utsRobotDevice
    */
    @RequiresPermissions("uts.deviceManager.robot:uts_robot_device:exportXls")
    @RequestMapping(value = "/exportXls")
    public ModelAndView exportXls(HttpServletRequest request, UtsRobotDevice utsRobotDevice) {
        return super.exportXls(request, utsRobotDevice, UtsRobotDevice.class, "机器人设备信息");
    }

    /**
      * 通过excel导入数据
    *
    * @param request
    * @param response
    * @return
    */
    @RequiresPermissions("uts.deviceManager.robot:uts_robot_device:importExcel")
    @RequestMapping(value = "/importExcel", method = RequestMethod.POST)
    public Result<?> importExcel(HttpServletRequest request, HttpServletResponse response) {
        return super.importExcel(request, response, UtsRobotDevice.class);
    }

}
