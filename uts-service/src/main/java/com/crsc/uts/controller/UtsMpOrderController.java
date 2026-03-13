package com.crsc.uts.controller;

import java.security.SecureRandom;
import java.util.*;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.crsc.uts.bean.business.BusinessTask;
import com.crsc.uts.bean.business.BusinessTaskStep;
import com.crsc.uts.bean.mp.StoragePosition;
import com.crsc.uts.bean.robot.RobotResponse;
import com.crsc.uts.common.BeanUtil;
import com.crsc.uts.common.DateTimeUtil;
import com.crsc.uts.common.RobotRequestService;
import com.crsc.uts.common.UtsConstants;
import com.crsc.uts.entity.UtsMpOrder;
import com.crsc.uts.entity.UtsRobotDevice;
import com.crsc.uts.entity.UtsTask;
import com.crsc.uts.service.IUtsMpOrderService;
import com.crsc.uts.service.IUtsRobotDeviceService;
import com.crsc.uts.service.IUtsTaskService;
import com.crsc.uts.service.TaskProcessor;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.jeecg.common.api.vo.Result;
import org.jeecg.common.system.query.QueryGenerator;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import lombok.extern.slf4j.Slf4j;

import org.jeecg.common.system.base.controller.JeecgController;
import org.jeecg.common.system.util.JwtUtil;
import org.jeecg.common.util.ContextBeanUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.ModelAndView;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.Operation;
import org.jeecg.common.aspect.annotation.AutoLog;
import org.apache.shiro.authz.annotation.RequiresPermissions;

import static com.crsc.uts.common.UtsConstants.*;

/**
 * @Description: 移动平台订单
 * @Author: jeecg-boot
 * @Date: 2026-01-19
 * @Version: V1.0
 */
@Tag(name = "移动平台订单")
@RestController
@RequestMapping("/utsMpOrder")
@Slf4j
@EnableScheduling
public class UtsMpOrderController extends JeecgController<UtsMpOrder, IUtsMpOrderService> {
    @Autowired
    @Qualifier("utsMpOrderServiceImpl")
    private IUtsMpOrderService utsMpOrderService;

    @Autowired
    private TaskProcessor taskProcessor;

    @Autowired
    @Qualifier("utsTaskServiceImpl")
    private IUtsTaskService utsTaskService;

    @Autowired
    private RobotRequestService robotRequestService;

    @Value("${uts-robot.storeId}")
    private String storeId;

    /**
     * 分页列表查询
     *
     * @param utsMpOrder
     * @param pageNo
     * @param pageSize
     * @param req
     * @return
     */
    //@AutoLog(value = "移动平台订单-分页列表查询")
    @Operation(summary = "移动平台订单-分页列表查询")
    @GetMapping(value = "/list")
    public Result<IPage<UtsMpOrder>> queryPageList(UtsMpOrder utsMpOrder,
                                                   @RequestParam(name = "pageNo", defaultValue = "1") Integer pageNo,
                                                   @RequestParam(name = "pageSize", defaultValue = "10") Integer pageSize,
                                                   HttpServletRequest req) {
        String username = JwtUtil.getUserNameByToken(req);
        // 管理员可以查看所有订单信息
        if (!"admin".equals(username)) {
            utsMpOrder.setCreateBy(username);
        }
        QueryWrapper<UtsMpOrder> queryWrapper = QueryGenerator.initQueryWrapper(utsMpOrder, req.getParameterMap());
        Page<UtsMpOrder> page = new Page<UtsMpOrder>(pageNo, pageSize);
        IPage<UtsMpOrder> pageList = utsMpOrderService.page(page, queryWrapper);
        return Result.OK(pageList);
    }

    /**
     * 添加
     *
     * @param utsMpOrder
     * @return
     */
    @AutoLog(value = "移动平台订单-添加")
    @Operation(summary = "移动平台订单-添加")
    @RequiresPermissions("com.crsc.uts:uts_mp_order:add")
    @PostMapping(value = "/add")
    public Result<String> add(@RequestBody UtsMpOrder utsMpOrder) {
        BusinessTask taskInfo = taskProcessor.getTaskInfo();
        if (taskInfo != null) {
            return Result.error("移动平台当前有未完成的订单，请稍后再试！");
        }
        UtsMpOrder query = new UtsMpOrder();
        query.setOrderStatus(UtsConstants.MP_ORDER_CREATED);
        List<UtsMpOrder> list = utsMpOrderService.list(new QueryWrapper<>(query));
        if (list != null && !list.isEmpty()) {
            return Result.error("当前有未执行的订单，请稍后再试！");
        }
        utsMpOrder.setOrderStatus(UtsConstants.MP_ORDER_CREATED);
        utsMpOrder.setCreateTime(new Date());
        utsMpOrder.setId(UUID.randomUUID().toString());
        if (utsMpOrder.getDeliveryTime() == null) {
            utsMpOrder.setDeliveryTime(utsMpOrder.getCreateTime());
        }
        Integer storageCount = calculateStorageCount(new BusinessTask(), utsMpOrder);
        if (storageCount == 0) {
            return Result.error("暂无空闲的货仓，请稍后再试！");
        }
        utsMpOrderService.save(utsMpOrder);
        new Thread(() -> createTaskByOrder(utsMpOrder)).start();
        return Result.OK("操作成功！");
    }

    /**
     * 编辑
     *
     * @param utsMpOrder
     * @return
     */
    @AutoLog(value = "移动平台订单-编辑")
    @Operation(summary = "移动平台订单-编辑")
    @RequiresPermissions("com.crsc.uts:uts_mp_order:edit")
    @RequestMapping(value = "/edit", method = {RequestMethod.PUT, RequestMethod.POST})
    public Result<String> edit(@RequestBody UtsMpOrder utsMpOrder) {
        utsMpOrderService.updateById(utsMpOrder);
        return Result.OK("编辑成功!");
    }

    /**
     * 通过id删除
     *
     * @param id
     * @return
     */
    @AutoLog(value = "移动平台订单-通过id删除")
    @Operation(summary = "移动平台订单-通过id删除")
    @RequiresPermissions("com.crsc.uts:uts_mp_order:delete")
    @DeleteMapping(value = "/delete")
    public Result<String> delete(@RequestParam(name = "id", required = true) String id) {
        utsMpOrderService.removeById(id);
        return Result.OK("删除成功!");
    }

    /**
     * 批量删除
     *
     * @param ids
     * @return
     */
    @AutoLog(value = "移动平台订单-批量删除")
    @Operation(summary = "移动平台订单-批量删除")
    @RequiresPermissions("com.crsc.uts:uts_mp_order:deleteBatch")
    @DeleteMapping(value = "/deleteBatch")
    public Result<String> deleteBatch(@RequestParam(name = "ids", required = true) String ids) {
        this.utsMpOrderService.removeByIds(Arrays.asList(ids.split(",")));
        return Result.OK("批量删除成功!");
    }

    /**
     * 通过id查询
     *
     * @param id
     * @return
     */
    //@AutoLog(value = "移动平台订单-通过id查询")
    @Operation(summary = "移动平台订单-通过id查询")
    @GetMapping(value = "/queryById")
    public Result<UtsMpOrder> queryById(@RequestParam(name = "id", required = true) String id) {
        UtsMpOrder utsMpOrder = utsMpOrderService.getById(id);
        if (utsMpOrder == null) {
            return Result.error("未找到对应数据");
        }
        return Result.OK(utsMpOrder);
    }

    /**
     * 导出excel
     *
     * @param request
     * @param utsMpOrder
     */
    @RequiresPermissions("com.crsc.uts:uts_mp_order:exportXls")
    @RequestMapping(value = "/exportXls")
    public ModelAndView exportXls(HttpServletRequest request, UtsMpOrder utsMpOrder) {
        return super.exportXls(request, utsMpOrder, UtsMpOrder.class, "移动平台订单");
    }

    /**
     * 通过excel导入数据
     *
     * @param request
     * @param response
     * @return
     */
    @RequiresPermissions("com.crsc.uts:uts_mp_order:importExcel")
    @RequestMapping(value = "/importExcel", method = RequestMethod.POST)
    public Result<?> importExcel(HttpServletRequest request, HttpServletResponse response) {
        return super.importExcel(request, response, UtsMpOrder.class);
    }

    /**
     * 立即配送
     */
    @PostMapping(value = "/deliveryNow")
    public Result<String> createTaskByOrder(@RequestBody UtsMpOrder orderInfo) {
        UtsMpOrder utsMpOrder = utsMpOrderService.getById(orderInfo.getId());
        if (utsMpOrder == null) {
            return Result.error("未查询到订单信息");
        }
        if (!UtsConstants.MP_ORDER_CREATED.equals(utsMpOrder.getOrderStatus())) {
            return Result.error("当前订单状态不支持立即配送");
        }
        BusinessTask taskInfo = taskProcessor.getTaskInfo();
        if (taskInfo != null) {
            log.warn("移动平台正在执行任务，不创建新的任务");
            return Result.error("移动平台正在执行其他任务，请稍后再试");
        }
        UtsTask utsTask = new UtsTask();
        utsTask.setId(UUID.randomUUID().toString());
        utsTask.setTargetparkpointid(utsMpOrder.getBuildingNum());
        // 当前只有一个移动平台，先固定为该设备
        utsTask.setCapacityresourceid("2002941339276419073");
        utsTask.setDrivingmissionname("订单任务-" + DateTimeUtil.date_yyyyMMddHHmmss(System.currentTimeMillis()));
        BusinessTask businessTask = new BusinessTask();
        businessTask.setTaskStep(BusinessTaskStep.STEP_1);
        businessTask.setUtsTask(utsTask);
        businessTask.setGoodsCount(0);
        businessTask.setLastDeliverTime(-1L);
        businessTask.setNeedStorageCount(calculateStorageCount(businessTask, orderInfo));
        utsTask.setStatus(UtsConstants.MP_TASK_RUNNING);
        utsTaskService.saveOrUpdate(utsTask);
        utsMpOrder.setTaskId(utsTask.getId());
        utsMpOrder.setOrderStatus(MP_ORDER_RUNNING);
        utsMpOrderService.saveOrUpdate(utsMpOrder);
        businessTask.setMpOrderId(utsMpOrder.getId());
        taskProcessor.updateTaskInfo(businessTask);
        new Thread(() -> taskProcessor.processTask()).start();
        return Result.OK("操作成功");
    }

    /**
     * 取消订单
     */
    @PostMapping(value = "/cancel")
    public Result<String> cancel(@RequestBody UtsMpOrder orderInfo) {
        UtsMpOrder utsMpOrder = utsMpOrderService.getById(orderInfo.getId());
        if (utsMpOrder == null) {
            return Result.error("未查询到订单信息");
        }
        if (!UtsConstants.MP_ORDER_CREATED.equals(utsMpOrder.getOrderStatus())) {
            return Result.error("当前订单状态不支持取消");
        }
        utsMpOrder.setOrderStatus(UtsConstants.MP_ORDER_CANCEL);
        utsMpOrderService.saveOrUpdate(utsMpOrder);
        return Result.OK("操作成功");
    }

    /**
     * 获取空闲的储物柜数量，按照大小区分
     *
     * @return
     */
    @GetMapping(value = "/getIdleLockerCount")
    public Map<String, Integer> getIdleLockerCount() {
        HashMap<String, Integer> result = new HashMap<>();
        Integer bigLockerCount = 0;
        for (int i = 0; i < STORAGE_POSITION_BIG.size(); i++) {
            StoragePosition storagePosition = STORAGE_POSITION_BIG.get(i);
            boolean isIdle = isIdleStorage(storagePosition);
            if (isIdle) {
                bigLockerCount += idleLockerCount(storagePosition.getStorage());
            }
        }
        result.put("bigLockerCount", bigLockerCount);

        Integer smallLockerCount = 0;
        for (int i = 0; i < STORAGE_POSITION_SMALL.size(); i++) {
            StoragePosition storagePosition = STORAGE_POSITION_SMALL.get(i);
            boolean isIdle = isIdleStorage(storagePosition);
            if (isIdle) {
                smallLockerCount += idleLockerCount(storagePosition.getStorage());
            }
        }
        result.put("smallLockerCount", smallLockerCount);
        return result;
    }

    /**
     * 判断当前货仓是否为空闲
     *
     * @param storagePosition
     * @return
     */
    private boolean isIdleStorage(StoragePosition storagePosition) {
        HashMap<String, String> params = new HashMap<>();
        params.put("storeId", storeId);
        params.put("deviceId", storagePosition.getStorage());
        boolean isIdle = true;
        try {
            RobotResponse robotResponse = robotRequestService.get(taskList, params, RobotResponse.class);
            log.info("调用货仓任务列表查询接口返回的内容：" + JSON.toJSONString(robotResponse));
            if (200 == robotResponse.getCode()) {
                JSONObject jsonObject = JSON.parseObject(JSON.toJSONString(robotResponse));
                JSONArray data = jsonObject.getJSONArray("data");
                for (int j = 0; j < data.size(); j++) {
                    JSONObject task = data.getJSONObject(j);
                    String status = task.getString("status");
                    if (!"SUCCESS_KEEP_GOODS".equals(status) && !"SUCCESS_NOT_PUTIN".equals(status)) {
                        isIdle = false;
                        break;
                    }
                }
            }
        } catch (Exception e) {
            log.error("调用大货仓任务列表查询接口出错：", e);
        }
        return isIdle;
    }

    /**
     * 获取可用的储物柜数量
     *
     * @param deviceId
     * @return
     */
    private int idleLockerCount(String deviceId) {
        int result = 0;
        HashMap<String, String> param = new HashMap<>();
        param.put("deviceId", deviceId);
        try {
            RobotResponse robotResponse = robotRequestService.get(lockersWithTask, param, RobotResponse.class);
            if (200 == robotResponse.getCode()) {
                JSONObject jsonObject = JSON.parseObject(JSON.toJSONString(robotResponse));
                JSONObject data = jsonObject.getJSONObject("data");
                Integer small = data.getInteger("SMALL");
                small = small == null ? 0 : small;
                Integer medium = data.getInteger("MEDIUM");
                medium = medium == null ? 0 : medium;
                result = small + medium;
            }
        } catch (Exception e) {
            log.error(e.getMessage(), e);
        }
        return result;
    }


    private Integer calculateStorageCount(BusinessTask businessTask, UtsMpOrder utsMpOrder) {
        Integer gridCountBig = 0;
        int storageCount = 0;
        int bigStorageCount = 0;
        int index = 0;
        while (gridCountBig < utsMpOrder.getLockerCountBig() && index < STORAGE_POSITION_BIG.size()) {
            StoragePosition storagePosition = STORAGE_POSITION_BIG.get(index);
            index++;
            boolean idleStorage = isIdleStorage(storagePosition);
            if (idleStorage) {
                int idleLockerCount = idleLockerCount(storagePosition.getStorage());
                if (idleLockerCount == 0) {
                    continue;
                }
                gridCountBig += idleLockerCount;
                storageCount++;
                bigStorageCount++;
                businessTask.getStorages().add(storagePosition);
            }
        }
        Integer gridCountSmall = 0;
        int smallStorageCount = 0;
        index = 0;
        while (gridCountSmall < utsMpOrder.getLockerCountSmall() && index < STORAGE_POSITION_SMALL.size()) {
            StoragePosition storagePosition = STORAGE_POSITION_SMALL.get(index);
            index++;
            boolean idleStorage = isIdleStorage(storagePosition);
            if (idleStorage) {
                int idleLockerCount = idleLockerCount(storagePosition.getStorage());
                if (idleLockerCount == 0) {
                    continue;
                }
                gridCountSmall += idleLockerCount;
                storageCount++;
                smallStorageCount++;
                businessTask.getStorages().add(storagePosition);
            }
        }
        businessTask.setNeedStorageCount(storageCount);
        businessTask.getDetail().add(DateTimeUtil.dateTime_s_now() + " 用户需要" + utsMpOrder.getLockerCountBig() + "个大储物柜，"
                + utsMpOrder.getLockerCountSmall() + "个小储物柜，" + "移动平台将携带" + bigStorageCount + "个4格货仓，"
                + smallStorageCount + "个8格货仓");
        log.info(DateTimeUtil.dateTime_s_now() + " 用户需要" + utsMpOrder.getLockerCountBig() + "个大储物柜，"
                + utsMpOrder.getLockerCountSmall() + "个小储物柜，" + "移动平台将携带" + bigStorageCount + "个4格货仓，"
                + smallStorageCount + "个8格货仓");
        return storageCount;
    }

    //    @Scheduled(fixedRate = 3000)
    public void test() {
        UtsMpOrder utsMpOrder = new UtsMpOrder();
        int gridCount = new SecureRandom().nextInt(0, 30);
        int gridCountBig = new SecureRandom().nextInt(0, 12);
        int gridCountSmall = new SecureRandom().nextInt(0, 24);
        utsMpOrder.setLockerCount(gridCount);
        utsMpOrder.setLockerCountBig(gridCountBig);
        utsMpOrder.setLockerCountSmall(gridCountSmall);
        BusinessTask businessTask = new BusinessTask();
        log.info("需要" + gridCount + "个储物柜，" + "使用" + calculateStorageCount(businessTask, utsMpOrder) + "个货仓");
        log.info(JSON.toJSONString(businessTask));
    }

}
