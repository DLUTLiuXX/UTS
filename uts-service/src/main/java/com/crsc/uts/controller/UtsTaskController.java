package com.crsc.uts.controller;

import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.*;

import com.alibaba.fastjson.JSON;
import com.crsc.uts.bean.business.BusinessTask;
import com.crsc.uts.bean.business.BusinessTaskStep;
import com.crsc.uts.bean.mp.TaskChart;
import com.crsc.uts.common.DateTimeUtil;
import com.crsc.uts.common.UtsConstants;
import com.crsc.uts.entity.UtsMpOrder;
import com.crsc.uts.entity.UtsTask;
import com.crsc.uts.service.DevService;
import com.crsc.uts.service.IUtsMpOrderService;
import com.crsc.uts.service.IUtsTaskService;
import com.crsc.uts.service.TaskProcessor;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.jeecg.common.api.vo.Result;
import org.jeecg.common.system.query.QueryGenerator;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;

import lombok.extern.slf4j.Slf4j;

import org.jeecg.common.system.base.controller.JeecgController;
import org.jeecg.common.util.RedisUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.ModelAndView;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.Operation;
import org.jeecg.common.aspect.annotation.AutoLog;
import org.apache.shiro.authz.annotation.RequiresPermissions;
import com.crsc.uts.service.IUtsRobotDeliveryTasksService;
import com.crsc.uts.entity.UtsRobotDeliveryTasks;

/**
 * @Description: 任务指令
 * @Author: jeecg-boot
 * @Date: 2025-12-22
 * @Version: V1.0
 */
@Tag(name = "任务指令")
@RestController
@RequestMapping("/task/mobilePlatform/utsTask")
@Slf4j
@EnableScheduling
public class UtsTaskController extends JeecgController<UtsTask, IUtsTaskService> {
    @Autowired
    @Qualifier("utsTaskServiceImpl")
    private IUtsTaskService utsTaskService;

    @Autowired
    private IUtsRobotDeliveryTasksService UtsRobotDeliveryTasksService;

    @Value("${uts-device.enableTest}")
    private Boolean enableTest;

    @Autowired
    private DevService devService;

    @Autowired
    private RedisUtil redisUtil;

    @Autowired
    private TaskProcessor taskProcessor;

    @Autowired
    @Qualifier("utsMpOrderServiceImpl")
    private IUtsMpOrderService utsMpOrderService;

    /**
     * 分页列表查询
     *
     * @param utsTask
     * @param pageNo
     * @param pageSize
     * @param req
     * @return
     */
    //@AutoLog(value = "任务指令-分页列表查询")
    @Operation(summary = "任务指令-分页列表查询")
    @GetMapping(value = "/list")
    public Result<IPage<UtsTask>> queryPageList(UtsTask utsTask,
                                                @RequestParam(name = "pageNo", defaultValue = "1") Integer pageNo,
                                                @RequestParam(name = "pageSize", defaultValue = "10") Integer pageSize,
                                                HttpServletRequest req) {


        QueryWrapper<UtsTask> queryWrapper = QueryGenerator.initQueryWrapper(utsTask, req.getParameterMap());
        Page<UtsTask> page = new Page<UtsTask>(pageNo, pageSize);
        IPage<UtsTask> pageList = utsTaskService.page(page, queryWrapper);
        return Result.OK(pageList);
    }

    /**
     * 添加
     *
     * @param utsTask
     * @return
     */
    @AutoLog(value = "任务指令-添加")
    @Operation(summary = "任务指令-添加")
    @RequiresPermissions("uts.task:uts_task:add")
    @PostMapping(value = "/add")
    public Result<String> add(@RequestBody UtsTask utsTask) {
        utsTask.setCreateTime(new Date());
        try {
            devService.createAndRunWithTargetParkPoint(utsTask);
        } catch (Exception e) {
            log.error(e.getMessage(), e);
            return Result.error(e.getMessage());
        }

        utsTaskService.saveOrUpdate(utsTask);
        return Result.OK("添加成功！");
    }

    @PostMapping(value = "/test")
    public Result<String> test(@RequestBody UtsTask utsTask) {
        if (!StringUtils.hasText(utsTask.getCapacityresourceid())) {
            return Result.OK("数据不全，未输入设备ID！");
        }
        utsTask.setCreateTime(new Date());
        BusinessTask businessTask = new BusinessTask();
        businessTask.setTaskStep(BusinessTaskStep.STEP_1);
        businessTask.setUtsTask(utsTask);
        String taskInfo = JSON.toJSONString(businessTask);
        log.info("taskInfo: " + taskInfo);
        redisUtil.set(UtsConstants.MP_TASK_PREFIX + utsTask.getCapacityresourceid(), taskInfo);
        Object taskInfoObj = redisUtil.get(UtsConstants.MP_TASK_PREFIX + utsTask.getCapacityresourceid());
        if (taskInfoObj != null) {
            BusinessTask businessTaskRedis = JSON.parseObject(taskInfoObj.toString(), BusinessTask.class);
            log.info("businessTaskRedis: " + JSON.toJSONString(businessTaskRedis));
        }

        return Result.OK("测试成功！");
    }

    /**
     * 编辑
     *
     * @param utsTask
     * @return
     */
    @AutoLog(value = "任务指令-编辑")
    @Operation(summary = "任务指令-编辑")
    @RequiresPermissions("uts.task:uts_task:edit")
    @RequestMapping(value = "/edit", method = {RequestMethod.PUT, RequestMethod.POST})
    public Result<String> edit(@RequestBody UtsTask utsTask) {
        utsTaskService.updateById(utsTask);
        return Result.OK("编辑成功!");
    }

    /**
     * 通过id删除
     *
     * @param id
     * @return
     */
    @AutoLog(value = "任务指令-通过id删除")
    @Operation(summary = "任务指令-通过id删除")
    @RequiresPermissions("uts.task:uts_task:delete")
    @DeleteMapping(value = "/delete")
    public Result<String> delete(@RequestParam(name = "id", required = true) String id) {
        utsTaskService.removeById(id);
        return Result.OK("删除成功!");
    }

    /**
     * 任务取消
     *
     * @param id
     * @return
     */
    @PostMapping(value = "/cancel")
    public Result<String> cancel(@RequestParam(name = "id") String id) {
        BusinessTask taskInfo = taskProcessor.getTaskInfo();
        if (taskInfo == null) {
            return Result.error("当前没有未执行完成的任务，任务取消失败");
        }
        if (!id.equals(taskInfo.getUtsTask().getId())) {
            return Result.error("该任务非当前未完成的任务，任务取消失败");
        }
        taskInfo.getUtsTask().setStatus(UtsConstants.MP_TASK_CANCEL);
        taskInfo.getUtsTask().setFinishtime(new Date());
        taskInfo.getDetail().add(DateTimeUtil.dateTime_s_now() + " " + "任务已取消");
        taskInfo.getUtsTask().setDetail(JSON.toJSONString(taskInfo.getDetail()));
        utsTaskService.saveOrUpdate(taskInfo.getUtsTask());

        String mpOrderId = taskInfo.getMpOrderId();
        taskProcessor.clearTaskInfo(taskInfo.getUtsTask().getCapacityresourceid());
        if (StringUtils.hasText(mpOrderId)) {
            UtsMpOrder mpOrder = utsMpOrderService.getById(mpOrderId);
            if (mpOrder != null) {
                mpOrder.setExceptionDetail("管理员取消移动平台配送任务");
                mpOrder.setOrderStatus(UtsConstants.MP_ORDER_CANCEL);
                utsMpOrderService.saveOrUpdate(mpOrder);
            }
        }
        return Result.OK("任务取消成功!");
    }

    /**
     * 任务中断
     *
     * @param id
     * @return
     */
    @PostMapping(value = "/suspend")
    public Result<String> suspend(@RequestParam(name = "id") String id) {
        BusinessTask taskInfo = taskProcessor.getTaskInfo();
        if (taskInfo == null) {
            return Result.error("当前没有未执行完成的任务，任务中断失败");
        }
        if (!id.equals(taskInfo.getUtsTask().getId())) {
            return Result.error("该任务非当前未完成的任务，任务中断失败");
        }
        taskInfo.getUtsTask().setStatus(UtsConstants.MP_TASK_SUSPEND);
        taskInfo.getUtsTask().setFinishtime(new Date());
        taskProcessor.updateTaskInfo(taskInfo);
        utsTaskService.saveOrUpdate(taskInfo.getUtsTask());
        return Result.OK("任务中断成功!");
    }

    /**
     * 任务恢复
     *
     * @param id
     * @return
     */
    @PostMapping(value = "/recover")
    public Result<String> retry(@RequestParam(name = "id") String id) {
        BusinessTask taskInfo = taskProcessor.getTaskInfo();
        if (taskInfo == null) {
            return Result.error("当前没有未执行完成的任务，无法恢复");
        }
        if (!id.equals(taskInfo.getUtsTask().getId())) {
            return Result.error("该任务非当前未完成的任务，恢复失败");
        }
        taskInfo.getUtsTask().setStatus(UtsConstants.MP_TASK_RUNNING);
        utsTaskService.saveOrUpdate(taskInfo.getUtsTask());
        taskProcessor.updateTaskInfo(taskInfo);
        taskProcessor.processTask();
        return Result.OK("任务恢复成功!");
    }

    /**
     * 移动平台在门外等待投递时，手动立即出发送货
     *
     * @param id
     * @return
     */
    @PostMapping(value = "/leaveNow")
    public Result<String> leaveNow(@RequestParam(name = "id") String id) {
        BusinessTask taskInfo = taskProcessor.getTaskInfo();
        if (taskInfo == null) {
            return Result.error("操作失败，当前没有正在执行的任务!");
        }
        if (!taskInfo.getMpOrderId().equals(id)) {
            return Result.error("操作失败，当前执行的任务不属于该订单!");
        }
        if (taskInfo.getTaskStep() != BusinessTaskStep.STEP_7_1) {
            return Result.error("操作失败，当前任务状态不支持此操作！");
        }
        taskInfo.setTaskStep(BusinessTaskStep.STEP_7_2);
        taskProcessor.updateTaskInfo(taskInfo);
        taskProcessor.processTask();
        return Result.OK("操作成功!");
    }

    /**
     * 批量删除
     *
     * @param ids
     * @return
     */
    @AutoLog(value = "任务指令-批量删除")
    @Operation(summary = "任务指令-批量删除")
    @RequiresPermissions("uts.task:uts_task:deleteBatch")
    @DeleteMapping(value = "/deleteBatch")
    public Result<String> deleteBatch(@RequestParam(name = "ids", required = true) String ids) {
        this.utsTaskService.removeByIds(Arrays.asList(ids.split(",")));
        return Result.OK("批量删除成功!");
    }

    /**
     * 通过id查询
     *
     * @param id
     * @return
     */
    //@AutoLog(value = "任务指令-通过id查询")
    @Operation(summary = "任务指令-通过id查询")
    @GetMapping(value = "/queryById")
    public Result<UtsTask> queryById(@RequestParam(name = "id", required = true) String id) {
        UtsTask utsTask = utsTaskService.getById(id);
        if (utsTask == null) {
            return Result.error("未找到对应数据");
        }
        return Result.OK(utsTask);
    }

    /**
     * 导出excel
     *
     * @param request
     * @param utsTask
     */
    @RequiresPermissions("uts.task:uts_task:exportXls")
    @RequestMapping(value = "/exportXls")
    public ModelAndView exportXls(HttpServletRequest request, UtsTask utsTask) {
        return super.exportXls(request, utsTask, UtsTask.class, "任务指令");
    }

    /**
     * 通过excel导入数据
     *
     * @param request
     * @param response
     * @return
     */
    @RequiresPermissions("uts.task:uts_task:importExcel")
    @RequestMapping(value = "/importExcel", method = RequestMethod.POST)
    public Result<?> importExcel(HttpServletRequest request, HttpServletResponse response) {
        return super.importExcel(request, response, UtsTask.class);
    }


    /**
         * fangwei modyfy 2026-03-05
         */
    /**
     * 任务指令 - 图表统计
     * 统计当天各小时段大车和小车成功完成任务的数量
     */
    @Operation(summary = "任务指令 - 图表统计")
    @GetMapping(value = "/chart")
    public Result<TaskChart> chart() {
        TaskChart result = new TaskChart();
        
        // 统计大车任务
        List<TaskChart.ChartItem> largeVehicle = countTasksByHour(
            utsTaskService, 
            "create_time",
            "大车"
        );
        
        // 统计小车任务
        List<TaskChart.ChartItem> smallVehicle = countTasksByHour(
            UtsRobotDeliveryTasksService, 
            "create_time",
            "小车"
        );
        
        result.setLargeVehicle(largeVehicle);
        result.setSmallVehicle(smallVehicle);
        return Result.OK(result);
    }

    /**
    * 按小时统计任务数量
    * @param service 任务服务
    * @param timeField 时间字段名
    * @param taskType 任务类型标识
    * @return 25 小时的 ChartItem 列表（00:00-24:00）
    */
    private <T> List<TaskChart.ChartItem> countTasksByHour(
            IService<T> service, 
            String timeField,
            String taskType) {
        
        List<TaskChart.ChartItem> chartItems = new ArrayList<>();
        Integer[] hourCount = new Integer[25];  
        Arrays.fill(hourCount, 0);
        
        // 查询当天成功状态的任务
        QueryWrapper<T> queryWrapper = new QueryWrapper<>();
        queryWrapper.gt(timeField, DateTimeUtil.dayTimeBegin(System.currentTimeMillis()));
        queryWrapper.lt(timeField, DateTimeUtil.dayTimeEnd(System.currentTimeMillis()));
        queryWrapper.eq("status", UtsConstants.MP_TASK_SUCCESS);
        
        List<T> taskList = service.list(queryWrapper);
        taskList.forEach(task -> {
            Date createTime = getTaskCreateTime(task);
            if (createTime == null) {
                log.warn("[{}] 任务创建时间为空", taskType);
                return;
            }
            
            int hour = DateTimeUtil.getHour(createTime);
            if (hour >= 0 && hour <= 24) { 
                hourCount[hour]++;
            }
        });
        
        // 转换为 ChartItem 列表，格式化为 HH:00（00:00-24:00）
        for (int i = 0; i <= 24; i++) {
            chartItems.add(new TaskChart.ChartItem(String.format("%02d:00", i), hourCount[i]));
        }
        
        return chartItems;
    }

    /**
     * 获取任务的创建时间（根据实际类型转换）
     */
    private Date getTaskCreateTime(Object task) {
        if (task instanceof UtsTask) {
            return ((UtsTask) task).getCreateTime();
        } else if (task instanceof UtsRobotDeliveryTasks) {
            return ((UtsRobotDeliveryTasks) task).getCreateTime();
        }
        return null;
    }
    
    @Scheduled(fixedRate = DateTimeUtil.MINUTE)
    public void generateTestData() {
        if (!enableTest) {
            return;
        }
        UtsTask utsTask = new UtsTask();
        Date date = getRandomTime();
        utsTask.setCreateTime(date);
        utsTask.setFinishtime(date);
        utsTask.setId(UUID.randomUUID().toString());
        utsTask.setArrivedrange("-1");
        utsTask.setDockname("停靠点" + DateTimeUtil.date_yyyyMMddHHmmss(System.currentTimeMillis()));
        utsTask.setCapacityresourceid("1000000001");
        utsTask.setStatus(new SecureRandom().nextInt(0, 5) + "");
        utsTask.setCapacityresourceobjectid("1000000001");
        utsTask.setDrivingmissionid("1000000001");
        utsTask.setParkpointnum(1);
        utsTask.setTargetparkpointid("1000000001");
        utsTask.setDrivingmissionname("任务" + DateTimeUtil.date_yyyyMMddHHmmss(System.currentTimeMillis()));
        utsTaskService.saveOrUpdate(utsTask);
    }

    public static Date getRandomTime() {
        String dayBeginStr = DateTimeUtil.dayTimeBegin(System.currentTimeMillis());
        String dayEndStr = DateTimeUtil.dayTimeEnd(System.currentTimeMillis());
        DateTimeFormatter dateTimeFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
        LocalDateTime dayBegin = LocalDateTime.parse(dayBeginStr, dateTimeFormatter);
        LocalDateTime dayEnd = LocalDateTime.parse(dayEndStr, dateTimeFormatter);

        // 计算两个日期之间的秒数
        long durationInSeconds = ChronoUnit.SECONDS.between(dayBegin, dayEnd);

        // 生成一个随机数（秒）在这个范围内
        Random random = new Random();
        long randomSeconds = random.nextLong(durationInSeconds);

        // 加上起始日期来得到随机时间点
        LocalDateTime randomDateTime = dayBegin.plusSeconds(randomSeconds);
        ZoneId zoneId = ZoneId.systemDefault();
        long milliseconds = randomDateTime.atZone(zoneId).toInstant().toEpochMilli();
        Date date = new Date(milliseconds);
        return date;
    }

}
