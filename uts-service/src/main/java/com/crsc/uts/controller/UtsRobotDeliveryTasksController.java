package com.crsc.uts.controller;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;
import java.io.IOException;
import java.io.UnsupportedEncodingException;
import java.net.URLDecoder;

import com.crsc.uts.entity.UtsRobotDeliveryTasks;
import com.crsc.uts.service.IUtsRobotDeliveryTasksService;
import com.crsc.uts.service.RobotDeliveryTasksService;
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
import org.springframework.beans.factory.annotation.Value;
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
 * @Description: AGV-任务
 * @Author: jeecg-boot
 * @Date:   2026-01-21
 * @Version: V1.0
 */
@Tag(name="AGV-任务")
@RestController
@RequestMapping("/task/agv/utsRobotDeliveryTasks")
@Slf4j
public class UtsRobotDeliveryTasksController extends JeecgController<UtsRobotDeliveryTasks, IUtsRobotDeliveryTasksService> {
	@Qualifier("utsRobotDeliveryTasksServiceImpl")
	@Autowired
	private IUtsRobotDeliveryTasksService utsRobotDeliveryTasksService;

	 @Autowired
	 private RobotDeliveryTasksService robotDeliveryTasksService;

	 @Value("${uts-robot.storeId}")
	 private String storeId;

	/**
	 * 分页列表查询
	 *
	 * @param utsRobotDeliveryTasks
	 * @param pageNo
	 * @param pageSize
	 * @param req
	 * @return
	 */
	//@AutoLog(value = "AGV-任务-分页列表查询")
	@Operation(summary="AGV-任务-分页列表查询")
	@GetMapping(value = "/list")
	public Result<IPage<UtsRobotDeliveryTasks>> queryPageList(UtsRobotDeliveryTasks utsRobotDeliveryTasks,
								   @RequestParam(name="pageNo", defaultValue="1") Integer pageNo,
								   @RequestParam(name="pageSize", defaultValue="10") Integer pageSize,
								   HttpServletRequest req) {


        QueryWrapper<UtsRobotDeliveryTasks> queryWrapper = QueryGenerator.initQueryWrapper(utsRobotDeliveryTasks, req.getParameterMap());
		Page<UtsRobotDeliveryTasks> page = new Page<UtsRobotDeliveryTasks>(pageNo, pageSize);
		IPage<UtsRobotDeliveryTasks> pageList = utsRobotDeliveryTasksService.page(page, queryWrapper);
		return Result.OK(pageList);
	}
	
	/**
	 *   添加
	 *
	 * @param utsRobotDeliveryTasks
	 * @return
	 */
	@AutoLog(value = "AGV-任务-添加")
	@Operation(summary="AGV-任务-添加")
	@RequiresPermissions("task.agv:uts_robot_delivery_tasks:add")
	@PostMapping(value = "/add")
	public Result<String> add(@RequestBody UtsRobotDeliveryTasks utsRobotDeliveryTasks) {
		log.info("向机器人下订单 开始 ");
		int robotAvailableCount = robotDeliveryTasksService.robotAvailable();
		if(robotAvailableCount > 0)
		{
			Random random = new Random();
			UUID uuid = UUID.randomUUID();
			utsRobotDeliveryTasks.setId(uuid.toString());
			utsRobotDeliveryTasks.setStoreId(storeId);
			utsRobotDeliveryTasks.setOutTaskId(uuid.toString());
			utsRobotDeliveryTasks.setWithdrawPinCode(String.format("%04d", (1000 + random.nextInt(9000))));
			utsRobotDeliveryTasks.setDepositPinCode(String.format("%04d", (1000 + random.nextInt(9000))));
			utsRobotDeliveryTasks.setAllowRandomCode(1);
			utsRobotDeliveryTasks.setWaitOpenLockerTimeout(90);
			utsRobotDeliveryTasks.setCreateTime(new Date());
			utsRobotDeliveryTasks.setUpdateTime(new Date());
			utsRobotDeliveryTasks.setSimpleState("0");
            utsRobotDeliveryTasks.setDetail("[]");
			try {
				boolean ifSuccess = robotDeliveryTasksService.createAndRunWithTargetRobotDeliveryTsak(utsRobotDeliveryTasks);
				if(ifSuccess)
				{
					utsRobotDeliveryTasksService.saveOrUpdate(utsRobotDeliveryTasks);
					return Result.OK("添加成功！");
				}
				else
				{
					return Result.error("添加任务失败!");
				}
			} catch (Exception e) {
				log.error(e.getMessage(), e);
				return Result.error(e.getMessage());
			}
		}
		else
		{
			return Result.error("目前无可用的agv，请稍后再试");
		}
	}
	
	/**
	 *  编辑
	 *
	 * @param utsRobotDeliveryTasks
	 * @return
	 */
	@AutoLog(value = "AGV-任务-编辑")
	@Operation(summary="AGV-任务-编辑")
	@RequiresPermissions("task.agv:uts_robot_delivery_tasks:edit")
	@RequestMapping(value = "/edit", method = {RequestMethod.PUT,RequestMethod.POST})
	public Result<String> edit(@RequestBody UtsRobotDeliveryTasks utsRobotDeliveryTasks) {
		utsRobotDeliveryTasksService.updateById(utsRobotDeliveryTasks);
		return Result.OK("编辑成功!");
	}
	
	/**
	 *   通过id删除
	 *
	 * @param id
	 * @return
	 */
	@AutoLog(value = "AGV-任务-通过id删除")
	@Operation(summary="AGV-任务-通过id删除")
	@RequiresPermissions("task.agv:uts_robot_delivery_tasks:delete")
	@DeleteMapping(value = "/delete")
	public Result<String> delete(@RequestParam(name="id",required=true) String id) {
		utsRobotDeliveryTasksService.removeById(id);
		return Result.OK("删除成功!");
	}
	
	/**
	 *  批量删除
	 *
	 * @param ids
	 * @return
	 */
	@AutoLog(value = "AGV-任务-批量删除")
	@Operation(summary="AGV-任务-批量删除")
	@RequiresPermissions("task.agv:uts_robot_delivery_tasks:deleteBatch")
	@DeleteMapping(value = "/deleteBatch")
	public Result<String> deleteBatch(@RequestParam(name="ids",required=true) String ids) {
		this.utsRobotDeliveryTasksService.removeByIds(Arrays.asList(ids.split(",")));
		return Result.OK("批量删除成功!");
	}
	
	/**
	 * 通过id查询
	 *
	 * @param id
	 * @return
	 */
	//@AutoLog(value = "AGV-任务-通过id查询")
	@Operation(summary="AGV-任务-通过id查询")
	@GetMapping(value = "/queryById")
	public Result<UtsRobotDeliveryTasks> queryById(@RequestParam(name="id",required=true) String id) {
		UtsRobotDeliveryTasks utsRobotDeliveryTasks = utsRobotDeliveryTasksService.getById(id);
		if(utsRobotDeliveryTasks==null) {
			return Result.error("未找到对应数据");
		}
		return Result.OK(utsRobotDeliveryTasks);
	}

    /**
    * 导出excel
    *
    * @param request
    * @param utsRobotDeliveryTasks
    */
    @RequiresPermissions("task.agv:uts_robot_delivery_tasks:exportXls")
    @RequestMapping(value = "/exportXls")
    public ModelAndView exportXls(HttpServletRequest request, UtsRobotDeliveryTasks utsRobotDeliveryTasks) {
        return super.exportXls(request, utsRobotDeliveryTasks, UtsRobotDeliveryTasks.class, "AGV-任务");
    }

    /**
      * 通过excel导入数据
    *
    * @param request
    * @param response
    * @return
    */
    @RequiresPermissions("task.agv:uts_robot_delivery_tasks:importExcel")
    @RequestMapping(value = "/importExcel", method = RequestMethod.POST)
    public Result<?> importExcel(HttpServletRequest request, HttpServletResponse response) {
        return super.importExcel(request, response, UtsRobotDeliveryTasks.class);
    }

}
