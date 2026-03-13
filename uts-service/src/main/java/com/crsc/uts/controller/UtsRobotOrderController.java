package com.crsc.uts.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.crsc.uts.entity.UtsRobotOrder;
import com.crsc.uts.service.IUtsRobotOrderService;
import com.crsc.uts.service.RobotDeliveryTasksService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.apache.shiro.authz.annotation.RequiresPermissions;
import org.jeecg.common.api.vo.Result;
import org.jeecg.common.aspect.annotation.AutoLog;
import org.jeecg.common.system.base.controller.JeecgController;
import org.jeecg.common.system.query.QueryGenerator;
import org.jeecg.common.system.util.JwtUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.ModelAndView;

import java.util.Arrays;
import java.util.Date;
import java.util.Random;
import java.util.UUID;

/**
 * @Description: AGV-订单
 * @Author: jeecg-boot
 * @Date: 2026-01-20
 * @Version: V1.0
 */
@Tag(name = "AGV-订单")
@RestController
@RequestMapping("/task/agv/utsRobotOrder")
@Slf4j
public class UtsRobotOrderController extends JeecgController<UtsRobotOrder, IUtsRobotOrderService> {
    @Autowired
    private IUtsRobotOrderService utsRobotOrderService;
    @Autowired
    private RobotDeliveryTasksService robotDeliveryTasksService;


    @Value("${uts-robot.storeId}")
    private String storeId;


    /**
     * 分页列表查询
     *
     * @param utsRobotOrder
     * @param pageNo
     * @param pageSize
     * @param req
     * @return
     */
    //@AutoLog(value = "AGV-订单-分页列表查询")
    @Operation(summary = "AGV-订单-分页列表查询")
    @GetMapping(value = "/list")
    public Result<IPage<UtsRobotOrder>> queryPageList(UtsRobotOrder utsRobotOrder,
                                                      @RequestParam(name = "pageNo", defaultValue = "1") Integer pageNo,
                                                      @RequestParam(name = "pageSize", defaultValue = "10") Integer pageSize,
                                                      HttpServletRequest req) {
        String username = JwtUtil.getUserNameByToken(req);
        // 管理员可以查看所有订单信息
        if (!"admin".equals(username)) {
            utsRobotOrder.setCreateBy(username);
        }
        QueryWrapper<UtsRobotOrder> queryWrapper = QueryGenerator.initQueryWrapper(utsRobotOrder, req.getParameterMap());
        Page<UtsRobotOrder> page = new Page<UtsRobotOrder>(pageNo, pageSize);
        IPage<UtsRobotOrder> pageList = utsRobotOrderService.page(page, queryWrapper);
        return Result.OK(pageList);
    }

    /**
     * 添加
     *
     * @param utsRobotOrder
     * @return
     */
    @AutoLog(value = "AGV-订单-添加")
    @Operation(summary = "AGV-订单-添加")
    @RequiresPermissions("task.agv:uts_robot_order:add")
    @PostMapping(value = "/add")
    public Result<String> add(@RequestBody UtsRobotOrder utsRobotOrder) {
        int robotAvailableCount = robotDeliveryTasksService.robotAvailable();
        // 构建订单信息
        if (!utsRobotOrder.getPhone().isEmpty() && !utsRobotOrder.getTarget().isEmpty() &&
				!utsRobotOrder.getViaPhone().isEmpty() && !utsRobotOrder.getVia().isEmpty()) {
            if(robotAvailableCount > 0)
            {
                Random random = new Random();
                UUID uuid = UUID.randomUUID();
                utsRobotOrder.setId(uuid.toString());
                utsRobotOrder.setStoreId(storeId);
                utsRobotOrder.setOutTaskId(uuid.toString());
                utsRobotOrder.setWithdrawPinCode(String.format("%04d", (1000 + random.nextInt(9000))));
                utsRobotOrder.setDepositPinCode(String.format("%04d", (1000 + random.nextInt(9000))));
                utsRobotOrder.setAllowRandomCode(1);
                utsRobotOrder.setWaitOpenLockerTimeout(90);
                utsRobotOrder.setCreateTime(new Date());
                utsRobotOrder.setUpdateTime(new Date());
                utsRobotOrder.setSimpleState("0");
                utsRobotOrder.setDetail("[]");
                try {
                    boolean ifSuccess = robotDeliveryTasksService.createAndRunWithTargetRobotDeliveryOrder(utsRobotOrder);
                    if(ifSuccess)
                    {
                        utsRobotOrderService.saveOrUpdate(utsRobotOrder);
                        return Result.OK("订单添加成功！");
                    }
                    else
                    {
                        return Result.error("订单添加任务失败!任务未创建成果!");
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
		else
		{
			log.warn("取件地点、取件人电话、收件人地址、收件人电话不能为空");
			return Result.error("取件地点、取件人电话、收件人地址、收件人电话不能为空");
		}

    }

    /**
     * 编辑
     *
     * @param utsRobotOrder
     * @return
     */
    @AutoLog(value = "AGV-订单-编辑")
    @Operation(summary = "AGV-订单-编辑")
    @RequiresPermissions("task.agv:uts_robot_order:edit")
    @RequestMapping(value = "/edit", method = {RequestMethod.PUT, RequestMethod.POST})
    public Result<String> edit(@RequestBody UtsRobotOrder utsRobotOrder) {
        utsRobotOrderService.updateById(utsRobotOrder);
        return Result.OK("编辑成功!");
    }

    /**
     * 通过id删除
     *
     * @param id
     * @return
     */
    @AutoLog(value = "AGV-订单-通过id删除")
    @Operation(summary = "AGV-订单-通过id删除")
    @RequiresPermissions("task.agv:uts_robot_order:delete")
    @DeleteMapping(value = "/delete")
    public Result<String> delete(@RequestParam(name = "id", required = true) String id) {
        utsRobotOrderService.removeById(id);
        return Result.OK("删除成功!");
    }

    /**
     * 批量删除
     *
     * @param ids
     * @return
     */
    @AutoLog(value = "AGV-订单-批量删除")
    @Operation(summary = "AGV-订单-批量删除")
    @RequiresPermissions("task.agv:uts_robot_order:deleteBatch")
    @DeleteMapping(value = "/deleteBatch")
    public Result<String> deleteBatch(@RequestParam(name = "ids", required = true) String ids) {
        this.utsRobotOrderService.removeByIds(Arrays.asList(ids.split(",")));
        return Result.OK("批量删除成功!");
    }

    /**
     * 通过id查询
     *
     * @param id
     * @return
     */
    //@AutoLog(value = "AGV-订单-通过id查询")
    @Operation(summary = "AGV-订单-通过id查询")
    @GetMapping(value = "/queryById")
    public Result<UtsRobotOrder> queryById(@RequestParam(name = "id", required = true) String id) {
        UtsRobotOrder utsRobotOrder = utsRobotOrderService.getById(id);
        if (utsRobotOrder == null) {
            return Result.error("未找到对应数据");
        }
        return Result.OK(utsRobotOrder);
    }

    /**
     * 导出excel
     *
     * @param request
     * @param utsRobotOrder
     */
    @RequiresPermissions("task.agv:uts_robot_order:exportXls")
    @RequestMapping(value = "/exportXls")
    public ModelAndView exportXls(HttpServletRequest request, UtsRobotOrder utsRobotOrder) {
        return super.exportXls(request, utsRobotOrder, UtsRobotOrder.class, "AGV-订单");
    }

    /**
     * 通过excel导入数据
     *
     * @param request
     * @param response
     * @return
     */
    @RequiresPermissions("task.agv:uts_robot_order:importExcel")
    @RequestMapping(value = "/importExcel", method = RequestMethod.POST)
    public Result<?> importExcel(HttpServletRequest request, HttpServletResponse response) {
        return super.importExcel(request, response, UtsRobotOrder.class);
    }


    /**
     * 机器人重新发起订单
     *
     * @param storeId,deviceId,outTaskId
     * @return
     */
    //@AutoLog(value = "AGV-订单-通过id查询")
    @Operation(summary = "AGV-订单-重新发起订单")
    @GetMapping(value = "/again")
    public Result<UtsRobotOrder> again(@RequestParam(name = "storeId", required = true) String storeId,
                                       @RequestParam(name = "deviceId", required = true) String deviceId,
                                       @RequestParam(name = "outTaskId", required = true) String outTaskId) {
        boolean ifSuccess= robotDeliveryTasksService.runDeliveryTsakAgain(storeId,deviceId,outTaskId);
        if (!ifSuccess) {
            return Result.error("未找到对应数据");
        }
        return Result.OK("重新下单完成");
    }




}
