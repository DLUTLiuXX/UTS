package com.crsc.uts.service;

import com.alibaba.fastjson.JSON;
import com.crsc.uts.entity.UtsMobilePlatform;
import com.crsc.uts.entity.UtsRobotDevice;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * @author chenliangming
 * @description
 */
@Component
@EnableScheduling
@Slf4j
public class PortalDataService {

    @Qualifier("utsRobotDeviceServiceImpl")
    @Autowired
    private IUtsRobotDeviceService utsRobotDeviceService;

    @Qualifier("utsMobilePlatformServiceImpl")
    @Autowired
    private IUtsMobilePlatformService utsMobilePlatformService;

    /**
     * 组织待发送的首页ws数据
     */
    public String portalMsgGet()
    {
        Map<String, Object> portalMsgMap = new HashMap<>();
        portalMsgMap.put("mobilePlatform", getMobilePlatformMsgMap());
        portalMsgMap.put("agv", getAgvMsgMap());
        portalMsgMap.put("cabin", getCabinMsgMap());
        return JSON.toJSONString(portalMsgMap, true);
    }


    private Map<String, Object> getMobilePlatformMsgMap() {
        Map<String, Object> mobilePlatformMsgMap = new HashMap<>();

        // Get all mobile platforms (AGV)
        List<UtsMobilePlatform> mobilePlatformList = utsMobilePlatformService.list();

        // Initialize AGV counters
        int mpOnlineCount = 0;
        int mpIdleCount = 0;
        int mpInTaskCount = 0;
        int mpFaultCount = 0;
        int mpOfflineCount = 0;
        int mpLowBatteryCount = 0;
        int mpLockCount = 0;
        int mpChargeCount = 0;


        // 0：上线，1：故障，2：锁定；3：下线，7:无线充电中,8:充电中,9:任务中,10:空闲
        for (UtsMobilePlatform platform : mobilePlatformList) {
            Integer showStatus = platform.getShowstatus();
            Integer isOpen = platform.getIsopen();
            BigDecimal residualFuel = platform.getResidualfuel();

            // online status: showstatus = 0 online
            if (showStatus != null && showStatus == 0) {
                mpOnlineCount++;
            }

            // Fault status: showstatus = 1 means fault
            if (showStatus != null && showStatus == 1) {
                mpFaultCount++;
            }

            // lock status: showstatus = 2 means lock
            if (showStatus != null && showStatus == 2) {
                mpOfflineCount++;
            }


            // offline status: showstatus = 3 means offline
            if (showStatus != null && showStatus == 3) {
                mpLockCount++;
            }


            // charge status: showstatus = 7/8 charge offline
            if (showStatus != null && (showStatus == 7 || showStatus == 8)) {
                mpChargeCount++;
            }

            // In task status: showstatus = 9 means in task
            if (showStatus != null && showStatus == 9) {
                mpInTaskCount++;
            }

            // Idle status: showstatus = 10 means idle
            if (showStatus != null && showStatus == 10) {
                mpIdleCount++;
            }

            // Low battery: residualfuel < 20% (assuming 20% as low battery threshold)
            if (residualFuel != null && ((BigDecimal) residualFuel).compareTo(BigDecimal.valueOf(20)) < 0) {
                mpLowBatteryCount++;
            }
        }

        // Put AGV status counts into agvMsgMap
        mobilePlatformMsgMap.put("online", mpOnlineCount);
        mobilePlatformMsgMap.put("idle", mpIdleCount);
        mobilePlatformMsgMap.put("inTask", mpInTaskCount);
        mobilePlatformMsgMap.put("fault", mpFaultCount);
        mobilePlatformMsgMap.put("offline", mpOfflineCount);
        mobilePlatformMsgMap.put("lowBattery", mpLowBatteryCount);
        mobilePlatformMsgMap.put("lock", mpLockCount);
        mobilePlatformMsgMap.put("charge", mpChargeCount);

        return mobilePlatformMsgMap;

    }




    private Map<String, Object> getCabinMsgMap() {


        Map<String, Object> cabinMsgMap = new HashMap<>();

        // Get all robot devices
        List<UtsRobotDevice> deviceList = utsRobotDeviceService.list();

        // Initialize counters
        int onlineCount = 0;
        int idleCount = 0;
        int chargingCount = 0;
        int lowBatteryCount = 0;
        int offlineCount = 0;
        int emergencyStopCount = 0;

        // Count devices by status
        for (UtsRobotDevice device : deviceList) {
            if(device.getProductId().equals("1425430576290074692"))  //根据 ProductId筛选
            {
                // Online status: isOffline = "0" means online, "1" means offline
                if ("false".equals(device.getIsOffline())) {
                    onlineCount++;
                } else {
                    offlineCount++;
                }

                // Idle status: isIdle = "1" means idle
                if ("true".equals(device.getIsIdle())) {
                    idleCount++;
                }

                // Charging status: isCharging = "1" means charging
                if ("true".equals(device.getIsCharging())) {
                    chargingCount++;
                }

                // Low battery: powerPercent < 20% (assuming 20% as low battery threshold)
                if (device.getPowerPercent() != null && device.getPowerPercent() < 20) {
                    lowBatteryCount++;
                }

                // Emergency stop: isEmergentStop = "1" means emergency stop
                if ("true".equals(device.getIsEmergentStop())) {
                    emergencyStopCount++;
                }

            }

        }

        // Put status counts into robortMsgMap
        cabinMsgMap.put("online", onlineCount);
        cabinMsgMap.put("idle", idleCount);
        cabinMsgMap.put("charging", chargingCount);
        cabinMsgMap.put("lowBattery", lowBatteryCount);
        cabinMsgMap.put("offline", offlineCount);
        cabinMsgMap.put("emergencyStop", emergencyStopCount);

        return cabinMsgMap;
    }

    private Map<String, Object> getAgvMsgMap() {


        Map<String, Object> agvMsgMap = new HashMap<>();

        // Get all robot devices
        List<UtsRobotDevice> deviceList = utsRobotDeviceService.list();

        // Initialize counters
        int onlineCount = 0;
        int idleCount = 0;
        int chargingCount = 0;
        int lowBatteryCount = 0;
        int offlineCount = 0;
        int emergencyStopCount = 0;

        // Count devices by status
        for (UtsRobotDevice device : deviceList) {
            if(device.getProductId().equals("988136834041253888"))  //根据 ProductId筛选
            {
                // Online status: isOffline = "0" means online, "1" means offline
                if ("false".equals(device.getIsOffline())) {
                    onlineCount++;
                } else {
                    offlineCount++;
                }

                // Idle status: isIdle = "1" means idle
                if ("true".equals(device.getIsIdle())) {
                    idleCount++;
                }

                // Charging status: isCharging = "1" means charging
                if ("true".equals(device.getIsCharging())) {
                    chargingCount++;
                }

                // Low battery: powerPercent < 20% (assuming 20% as low battery threshold)
                if (device.getPowerPercent() != null && device.getPowerPercent() < 20) {
                    lowBatteryCount++;
                }

                // Emergency stop: isEmergentStop = "1" means emergency stop
                if ("true".equals(device.getIsEmergentStop())) {
                    emergencyStopCount++;
                }

            }

        }

        // Put status counts into robortMsgMap
        agvMsgMap.put("online", onlineCount);
        agvMsgMap.put("idle", idleCount);
        agvMsgMap.put("charging", chargingCount);
        agvMsgMap.put("lowBattery", lowBatteryCount);
        agvMsgMap.put("offline", offlineCount);
        agvMsgMap.put("emergencyStop", emergencyStopCount);

        return agvMsgMap;
    }
}
