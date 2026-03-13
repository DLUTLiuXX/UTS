package com.crsc.uts.common;

import com.crsc.uts.bean.mp.StoragePosition;
import com.crsc.uts.entity.UtsRobotDevice;
import com.crsc.uts.service.IUtsRobotDeviceService;
import org.jeecg.common.util.ContextBeanUtil;

import java.util.*;

/**
 * @author chenliangming
 * @description
 */
public class UtsConstants {

    // 移动平台任务redis换成key的前缀
    public static final String MP_TASK_PREFIX = "mp-task-";
    public static final String MP_TASK_CREATED = "5";
    public static final String MP_TASK_RUNNING = "0";
    public static final String MP_TASK_SUCCESS = "1";
    public static final String MP_TASK_CANCEL = "2";
    public static final String MP_TASK_FAIL = "3";
    public static final String MP_TASK_SUSPEND = "4";

    public static final Integer MP_ORDER_CREATED = 0;
    public static final Integer MP_ORDER_RUNNING = 1;
    public static final Integer MP_ORDER_DONE = 2;
    public static final Integer MP_ORDER_CANCEL = 3;
    public static final Integer MP_ORDER_EXCEPTION = 4;
    // 等待投递
    public static final Integer MP_ORDER_WAITING = 5;

    // 大车-升降机上升
    public static final String elevatorRise = "/task/interface/elevatorRise";
    // 大车-升降机下降
    public static final String elevatorDecline = "/task/interface/elevatorDecline";
    // 大车-升降机状态查询
    public static final String elevatorState = "/task/interface/elevatorState";
    // 大车-触发急停
    public static final String triggerICAN = "/task/interface/triggerICAN";
    // 大车-解除急停
    public static final String relieveICAN = "/task/interface/relieveICAN";

    // 小车-查询货仓的任务列表
    public static final String taskList = "/api/v2/task/list";

    // 小车-查询可用储物柜数量
    public static final String lockersWithTask = "/api/v2/device/lockersWithTask";

    // 接驳点
    public static final String transferPoint = "2016885419425406977";
    // 门外井盖
    public static final String outdoor = "2016885222377005057";
    // 充电桩
    public static final String chargingPile = "2016885601001021441";
    // 待命点
    public static final String standbyPoint = "2016885015769784321";

    // 货仓在大车上的挂载位置
    public static List<StoragePosition> STORAGE_POSITION = new ArrayList<>();
    public static List<StoragePosition> STORAGE_POSITION_SMALL = new ArrayList<>();
    public static List<StoragePosition> STORAGE_POSITION_BIG = new ArrayList<>();

    public static List<String> POSITION_ORDER = new ArrayList<>();
    public static Set<String> deviceIds = new HashSet<>();

    static {
        STORAGE_POSITION.add(new StoragePosition("tport1-4", "1311299213367316480"));// 8格
        STORAGE_POSITION.add(new StoragePosition("tport1-1", "1309562824812531712"));// 8格
        STORAGE_POSITION.add(new StoragePosition("tport1-2", "1309563125019840512"));// 4格
        STORAGE_POSITION.add(new StoragePosition("tport1-3", "1309563220029214720"));// 4格

        STORAGE_POSITION_SMALL.add(new StoragePosition("tport1-4", "1311299213367316480"));// 8格
        STORAGE_POSITION_SMALL.add(new StoragePosition("tport1-1", "1309562824812531712"));// 8格

        STORAGE_POSITION_BIG.add(new StoragePosition("tport1-2", "1309563125019840512"));// 4格
        STORAGE_POSITION_BIG.add(new StoragePosition("tport1-3", "1309563220029214720"));// 4格
        deviceIds.add("1309562824812531712");
        deviceIds.add("1309563125019840512");
        deviceIds.add("1309563220029214720");
        deviceIds.add("1311299213367316480");

        POSITION_ORDER.add("tport1-1");
        POSITION_ORDER.add("tport1-4");
        POSITION_ORDER.add("tport1-2");
        POSITION_ORDER.add("tport1-3");
    }

}
