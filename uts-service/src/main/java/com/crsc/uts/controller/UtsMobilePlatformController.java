package com.crsc.uts.controller;

import java.util.*;
import java.util.stream.Collectors;
import java.io.IOException;
import java.io.UnsupportedEncodingException;
import java.net.URLDecoder;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.crsc.uts.bean.business.BusinessTask;
import com.crsc.uts.bean.business.BusinessTaskStep;
import com.crsc.uts.bean.mp.DevResponse;
import com.crsc.uts.common.DateTimeUtil;
import com.crsc.uts.common.DeviceRequestService;
import com.crsc.uts.common.UtsConstants;
import com.crsc.uts.entity.UtsMobilePlatform;
import com.crsc.uts.service.IUtsMobilePlatformService;
import com.crsc.uts.service.TaskProcessor;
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
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.multipart.MultipartHttpServletRequest;
import org.springframework.web.servlet.ModelAndView;
import com.alibaba.fastjson.JSON;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.Operation;
import org.jeecg.common.aspect.annotation.AutoLog;
import org.apache.shiro.authz.annotation.RequiresPermissions;

import static com.crsc.uts.common.UtsConstants.*;

/**
 * @Description: 运力资源
 * @Author: jeecg-boot
 * @Date: 2025-12-23
 * @Version: V1.0
 */
@Tag(name = "运力资源")
@RestController
@RequestMapping("/deviceManager/mobilePlatform/utsMobilePlatform")
@Slf4j
@EnableScheduling
public class UtsMobilePlatformController extends JeecgController<UtsMobilePlatform, IUtsMobilePlatformService> {
    @Autowired
    @Qualifier("utsMobilePlatformServiceImpl")
    private IUtsMobilePlatformService utsMobilePlatformService;

    @Autowired
    private DeviceRequestService deviceRequestService;

    // 移动平台-移动的接口

    @Value("${uts-device.createAndRunWithTargetParkPoint}")
    private String createAndRunWithTargetParkPoint;

    @Autowired
    private TaskProcessor taskProcessor;

    /**
     * 分页列表查询
     *
     * @param utsMobilePlatform
     * @param pageNo
     * @param pageSize
     * @param req
     * @return
     */
    //@AutoLog(value = "运力资源-分页列表查询")
    @Operation(summary = "运力资源-分页列表查询")
    @GetMapping(value = "/list")
    public Result<IPage<UtsMobilePlatform>> queryPageList(UtsMobilePlatform utsMobilePlatform,
                                                          @RequestParam(name = "pageNo", defaultValue = "1") Integer pageNo,
                                                          @RequestParam(name = "pageSize", defaultValue = "10") Integer pageSize,
                                                          HttpServletRequest req) {


        QueryWrapper<UtsMobilePlatform> queryWrapper = QueryGenerator.initQueryWrapper(utsMobilePlatform, req.getParameterMap());
        Page<UtsMobilePlatform> page = new Page<UtsMobilePlatform>(pageNo, pageSize);
        IPage<UtsMobilePlatform> pageList = utsMobilePlatformService.page(page, queryWrapper);
        return Result.OK(pageList);
    }

    /**
     * 添加
     *
     * @param utsMobilePlatform
     * @return
     */
    @AutoLog(value = "运力资源-添加")
    @Operation(summary = "运力资源-添加")
    @RequiresPermissions("uts.deviceManager.mobilePlatform:uts_mobile_platform:add")
    @PostMapping(value = "/add")
    public Result<String> add(@RequestBody UtsMobilePlatform utsMobilePlatform) {
        utsMobilePlatformService.save(utsMobilePlatform);

        return Result.OK("添加成功！");
    }

    /**
     * 编辑
     *
     * @param utsMobilePlatform
     * @return
     */
    @AutoLog(value = "运力资源-编辑")
    @Operation(summary = "运力资源-编辑")
    @RequiresPermissions("uts.deviceManager.mobilePlatform:uts_mobile_platform:edit")
    @RequestMapping(value = "/edit", method = {RequestMethod.PUT, RequestMethod.POST})
    public Result<String> edit(@RequestBody UtsMobilePlatform utsMobilePlatform) {
        utsMobilePlatformService.updateById(utsMobilePlatform);
        return Result.OK("编辑成功!");
    }

    /**
     * 通过id删除
     *
     * @param id
     * @return
     */
    @AutoLog(value = "运力资源-通过id删除")
    @Operation(summary = "运力资源-通过id删除")
    @RequiresPermissions("uts.deviceManager.mobilePlatform:uts_mobile_platform:delete")
    @DeleteMapping(value = "/delete")
    public Result<String> delete(@RequestParam(name = "id", required = true) String id) {
        utsMobilePlatformService.removeById(id);
        return Result.OK("删除成功!");
    }

    /**
     * 批量删除
     *
     * @param ids
     * @return
     */
    @AutoLog(value = "运力资源-批量删除")
    @Operation(summary = "运力资源-批量删除")
    @RequiresPermissions("uts.deviceManager.mobilePlatform:uts_mobile_platform:deleteBatch")
    @DeleteMapping(value = "/deleteBatch")
    public Result<String> deleteBatch(@RequestParam(name = "ids", required = true) String ids) {
        this.utsMobilePlatformService.removeByIds(Arrays.asList(ids.split(",")));
        return Result.OK("批量删除成功!");
    }

    /**
     * 通过id查询
     *
     * @param id
     * @return
     */
    //@AutoLog(value = "运力资源-通过id查询")
    @Operation(summary = "运力资源-通过id查询")
    @GetMapping(value = "/queryById")
    public Result<UtsMobilePlatform> queryById(@RequestParam(name = "id", required = true) String id) {
        UtsMobilePlatform utsMobilePlatform = utsMobilePlatformService.getById(id);
        if (utsMobilePlatform == null) {
            return Result.error("未找到对应数据");
        }
        return Result.OK(utsMobilePlatform);
    }

    /**
     * 导出excel
     *
     * @param request
     * @param utsMobilePlatform
     */
    @RequiresPermissions("uts.deviceManager.mobilePlatform:uts_mobile_platform:exportXls")
    @RequestMapping(value = "/exportXls")
    public ModelAndView exportXls(HttpServletRequest request, UtsMobilePlatform utsMobilePlatform) {
        return super.exportXls(request, utsMobilePlatform, UtsMobilePlatform.class, "运力资源");
    }

    /**
     * 通过excel导入数据
     *
     * @param request
     * @param response
     * @return
     */
    @RequiresPermissions("uts.deviceManager.mobilePlatform:uts_mobile_platform:importExcel")
    @RequestMapping(value = "/importExcel", method = RequestMethod.POST)
    public Result<?> importExcel(HttpServletRequest request, HttpServletResponse response) {
        return super.importExcel(request, response, UtsMobilePlatform.class);
    }


    /**
     * 升降机上升
     *
     * @param id
     * @return
     */
    @PostMapping(value = "/elevatorRise")
    public Result<String> elevatorRise(@RequestParam(name = "id") String id) {
        Map<String, String> param = new HashMap<>();
        param.put("capacityResourceId", id);
        DevResponse response = deviceRequestService.post(param, elevatorRise, DevResponse.class);
        log.info("通过前端调用大车升降机上升接口返回数据：" + JSON.toJSONString(response));
        if (!response.getStatus()) {
            return Result.error("指令下发失败，请稍后重试！");
        }
        return Result.OK("指令下发成功!");
    }

    /**
     * 升降机下降
     *
     * @param id
     * @return
     */
    @PostMapping(value = "/elevatorDecline")
    public Result<String> elevatorDecline(@RequestParam(name = "id") String id) {
        Map<String, String> param = new HashMap<>();
        param.put("capacityResourceId", id);
        DevResponse response = deviceRequestService.post(param, elevatorDecline, DevResponse.class);
        log.info("通过前端调用大车升降机下降接口返回数据：" + JSON.toJSONString(response));
        if (!response.getStatus()) {
            return Result.error("指令下发失败，请稍后重试！");
        }
        return Result.OK("指令下发成功!");
    }

    /**
     * 触发急停
     *
     * @param id
     * @return
     */
    @PostMapping(value = "/triggerICAN")
    public Result<String> triggerICAN(@RequestParam(name = "id") String id) {
        Map<String, String> param = new HashMap<>();
        param.put("capacityResourceId", id);
        Object response = deviceRequestService.get(triggerICAN, param, Object.class);
        log.info("通过前端调用移动平台急停接口返回数据：" + JSON.toJSONString(response));
        return Result.OK("急停指令下发成功!");
    }

    /**
     * 解除急停
     *
     * @param id
     * @return
     */
    @PostMapping(value = "/relieveICAN")
    public Result<String> relieveICAN(@RequestParam(name = "id") String id) {
        Map<String, String> param = new HashMap<>();
        param.put("capacityResourceId", id);
        Object response = deviceRequestService.get(relieveICAN, param, Object.class);
        log.info("通过前端调用移动平台解除急停接口返回数据：" + JSON.toJSONString(response));
        return Result.OK("解除急停指令下发成功!");
    }

    /**
     * 前往充电桩
     *
     * @param id
     * @return
     */
    @PostMapping(value = "/gotoChargingPile")
    public Result<String> gotoChargingPile(@RequestParam(name = "id") String id) throws InterruptedException {
        BusinessTask taskInfo = taskProcessor.getTaskInfo();
        if (taskInfo != null) {
            return Result.error("移动平台正在执行任务，指令下发失败！");
        }
        Map<String, String> taskParam = new HashMap<>();
        taskParam.put("capacityResourceId", id);
        taskParam.put("drivingMissionName", "前往充电桩");
        taskParam.put("targetParkPointId", chargingPile);
        taskParam.put("arrivedRange", "-1");
        boolean success = false;
        DevResponse response = null;
        int retryTime = 0;
        while (!success && retryTime <= 3) {
            retryTime++;
            try {
                response = deviceRequestService.post(taskParam, createAndRunWithTargetParkPoint, DevResponse.class);
            } catch (Exception e) {
                Thread.sleep(DateTimeUtil.SECOND * 3);
                continue;
            }
            log.info("创建移动平台前往充电桩任务返回的信息：" + JSON.toJSONString(response));
            if (!response.getStatus()) {
                log.warn("第" + retryTime + "次调用移动平台创建任务失败，3秒后重试");
                Thread.sleep(DateTimeUtil.SECOND * 3);
            } else {
                success = true;
            }
        }
        if (response == null || !response.getStatus()) {
            log.error("创建移动平台前往充电桩任务失败！");
            return Result.error("创建移动平台前往充电桩任务失败！");
        }
        return Result.OK("移动平台前往充电桩指令下发成功!");
    }

    /**
     * 前往接驳点
     *
     * @param id
     * @return
     */
    @PostMapping(value = "/gotoTransferPoint")
    public Result<String> gotoTransferPoint(@RequestParam(name = "id") String id) throws InterruptedException {
        BusinessTask taskInfo = taskProcessor.getTaskInfo();
        if (taskInfo != null) {
            return Result.error("移动平台正在执行任务，指令下发失败！");
        }
        Map<String, String> taskParam = new HashMap<>();
        taskParam.put("capacityResourceId", id);
        taskParam.put("drivingMissionName", "前往接驳点");
        taskParam.put("targetParkPointId", transferPoint);
        taskParam.put("arrivedRange", "-1");
        boolean success = false;
        DevResponse response = null;
        int retryTime = 0;
        while (!success && retryTime <= 3) {
            retryTime++;
            try {
                response = deviceRequestService.post(taskParam, createAndRunWithTargetParkPoint, DevResponse.class);
            } catch (Exception e) {
                Thread.sleep(DateTimeUtil.SECOND * 3);
                continue;
            }
            log.info("创建移动平台前往接驳点任务返回的信息：" + JSON.toJSONString(response));
            if (!response.getStatus()) {
                log.warn("第" + retryTime + "次调用移动平台创建任务失败，3秒后重试");
                Thread.sleep(DateTimeUtil.SECOND * 3);
            } else {
                success = true;
            }
        }
        if (response == null || !response.getStatus()) {
            log.error("创建移动平台前往接驳点任务失败！");
            return Result.error("创建移动平台前往接驳点任务失败！");
        }
        return Result.OK("移动平台前往接驳点指令下发成功!");
    }

    /**
     * 每10秒获取一次大车升降机状态
     */
    @Scheduled(fixedRate = DateTimeUtil.SECOND * 10)
    public void elevatorState() {
        List<UtsMobilePlatform> list = utsMobilePlatformService.list();
        list.forEach(utsMobilePlatform -> {
            String capacityresourceid = utsMobilePlatform.getCapacityresourceid();
            Map<String, String> param = new HashMap<>();
            param.put("capacityResourceId", capacityresourceid);
            DevResponse response = deviceRequestService.post(param, elevatorState, DevResponse.class);
            log.debug("调用移动平台升降机查询接口返回数据：" + JSON.toJSONString(response));
            if (response.getStatus()) {
                JSONObject jsonObject = JSON.parseObject(JSON.toJSONString(response.getData()));
                JSONArray elevatorStateList = jsonObject.getJSONArray("elevatorStateList");
                for (int i = 0; i < elevatorStateList.size(); i++) {
                    JSONObject object = elevatorStateList.getJSONObject(i);
                    String state = object.getString("elevatorState");
                    utsMobilePlatform.setElevatorstate(state);
                    utsMobilePlatformService.saveOrUpdate(utsMobilePlatform);
                }
            }
        });
    }

}
