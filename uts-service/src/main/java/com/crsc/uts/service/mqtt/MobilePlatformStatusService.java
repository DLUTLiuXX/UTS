package com.crsc.uts.service.mqtt;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.alibaba.fastjson.TypeReference;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.crsc.uts.bean.business.BusinessTask;
import com.crsc.uts.bean.business.BusinessTaskStep;
import com.crsc.uts.bean.mqtt.*;
import com.crsc.uts.common.BeanUtil;
import com.crsc.uts.common.DateTimeUtil;
import com.crsc.uts.common.invoke.CrscService;
import com.crsc.uts.common.invoke.Operation;
import com.crsc.uts.controller.UtsGisWsServer;
import com.crsc.uts.entity.UtsAgvGisInfo;
import com.crsc.uts.entity.UtsMobilePlatform;
import com.crsc.uts.entity.UtsParkpoint;
import com.crsc.uts.service.IUtsAgvGisInfoService;
import com.crsc.uts.service.IUtsMobilePlatformService;
import com.crsc.uts.service.TaskProcessor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;

/**
 * @author chenliangming
 * @description 运力资源状态管理
 */
@CrscService
@Component
@Slf4j
public class MobilePlatformStatusService {

    @Autowired
    @Qualifier("utsMobilePlatformServiceImpl")
    private IUtsMobilePlatformService utsMobilePlatformService;


    @Autowired
    @Qualifier("utsAgvGisInfoServiceImpl")
    private IUtsAgvGisInfoService utsAgvGisInfoService;


    @Autowired
    private TaskProcessor taskProcessor;

    @Autowired
    private UtsGisWsServer utsGisWsServer;

    /**
     * 车辆上线
     *
     * @param mqttMsg
     */
    @Operation(code = "1")
    public void vehicleOnline(MqttMsg mqttMsg) {
        String content = mqttMsg.getMsgBody();
        log.info("车辆上线信息：" + content);
        VehicleOnlineOffline bean = JSON.parseObject(content, VehicleOnlineOffline.class);
        if (!StringUtils.hasText(bean.getCapacityResourceObjectId())) {
            return;
        }
        UtsMobilePlatform utsMobilePlatform = new UtsMobilePlatform();
        utsMobilePlatform.setCapacityresourceobjectid(bean.getCapacityResourceObjectId());
        UtsMobilePlatform utsMobilePlatformDB = utsMobilePlatformService.getOne(new QueryWrapper<>(utsMobilePlatform));
        // 0：上线，1：故障，2：锁定；3：下线，7:无线充电中,8:充电中,9:任务中,10:空闲
        utsMobilePlatformDB.setShowstatus(0);
        utsMobilePlatformService.saveOrUpdate(utsMobilePlatformDB);
    }

    /**
     * 车辆下线
     *
     * @param mqttMsg
     */
    @Operation(code = "2")
    public void vehicleOffline(MqttMsg mqttMsg) {
        String content = mqttMsg.getMsgBody();
        log.info("车辆下线信息：" + content);
        VehicleOnlineOffline bean = JSON.parseObject(content, VehicleOnlineOffline.class);
        if (!StringUtils.hasText(bean.getCapacityResourceObjectId())) {
            return;
        }
        UtsMobilePlatform utsMobilePlatform = new UtsMobilePlatform();
        utsMobilePlatform.setCapacityresourceobjectid(bean.getCapacityResourceObjectId());
        UtsMobilePlatform utsMobilePlatformDB = utsMobilePlatformService.getOne(new QueryWrapper<>(utsMobilePlatform));
        // 0：上线，1：故障，2：锁定；3：下线，7:无线充电中,8:充电中,9:任务中,10:空闲
        utsMobilePlatformDB.setShowstatus(3);
        utsMobilePlatformService.saveOrUpdate(utsMobilePlatformDB);
    }

    /**
     * 电量状态
     *
     * @param mqttMsg
     */
    @Operation(code = "3")
    public void fuelState(MqttMsg mqttMsg) {
        String content = mqttMsg.getMsgBody();
        log.debug("电量状态信息：" + content);
        // 直接将JSON转换为Map
        JSONObject root = JSON.parseObject(content);
        // 获取运力资源对象ID
        String capacityResourceObjectId = root.getString("capacityResourceObjectId");
        if (!StringUtils.hasText(capacityResourceObjectId)) {
            return;
        }
        // 查找数据库中的记录
        UtsMobilePlatform utsMobilePlatform = new UtsMobilePlatform();
        utsMobilePlatform.setCapacityresourceobjectid(capacityResourceObjectId);
        UtsMobilePlatform utsMobilePlatformDB = utsMobilePlatformService.getOne(new QueryWrapper<>(utsMobilePlatform));
        
        if (utsMobilePlatformDB != null) {
            // 设置基本信息
            if (root.containsKey("messageId")) {
                log.debug("消息ID: {}", root.getLong("messageId"));
            }
            if (root.containsKey("serialNumber")) {
                log.debug("序列号: {}", root.getLong("serialNumber"));
            }
            if (root.containsKey("capacityResourceId")) {
                utsMobilePlatformDB.setCapacityresourceid(String.valueOf(root.getLong("capacityResourceId")));
            }
            if (root.containsKey("dateTime")) {
                utsMobilePlatformDB.setFueldatetime(root.getLong("dateTime"));
            }
            if (root.containsKey("msgSource")) {
                log.debug("消息来源: {}", root.getInteger("msgSource"));
            }
            
            // 获取data字段
            JSONObject data = root.getJSONObject("data");
            if (data != null) {
                // 设置电量相关字段
                if (data.containsKey("voltage")) {
                    utsMobilePlatformDB.setVoltage(BigDecimal.valueOf(data.getDouble("voltage")));
                }
                if (data.containsKey("temperature")) {
                    utsMobilePlatformDB.setTemperature(data.getInteger("temperature"));
                }
                if (data.containsKey("residualFuel")) {
                    utsMobilePlatformDB.setResidualfuel(BigDecimal.valueOf(data.getDouble("residualFuel")));
                }
                if (data.containsKey("isCharging")) {
                    boolean isCharging = data.getBoolean("isCharging");
                    utsMobilePlatformDB.setIscharging(isCharging ? 1 : 0);
                    // 根据充电状态更新车辆状态
                    if (isCharging) {
                        utsMobilePlatformDB.setShowstatus(8); // 8:充电中
                    }
                }
                if (data.containsKey("endurance")) {
                    try {
                        utsMobilePlatformDB.setEndurance(BigDecimal.valueOf(data.getDouble("endurance")));
                    } catch (NumberFormatException e) {
                        log.error("解析续航里程失败: " + data.get("endurance"), e);
                    }
                }
                if (data.containsKey("ammeter")) {
                    try {
                        utsMobilePlatformDB.setAmmeter(data.getInteger("ammeter"));
                    } catch (NumberFormatException e) {
                        log.error("解析电流失败: " + data.get("ammeter"), e);
                    }
                }
                if (data.containsKey("odometer")) {
                    try {
                        double odometerValue = data.getDouble("odometer");
                        utsMobilePlatformDB.setOdometer((int) odometerValue);
                    } catch (NumberFormatException e) {
                        log.error("解析里程失败: " + data.get("odometer"), e);
                    }
                }

                // 设置新增的字段
                if (data.containsKey("rfCharge")) {
                    log.debug("无线充电状态: {}", data.getBoolean("rfCharge"));
                }
                if (data.containsKey("chargerConn")) {
                    log.debug("充电器连接状态: {}", data.getBoolean("chargerConn"));
                }
                if (data.containsKey("onlineTime")) {
                    log.debug("在线时间: {}", data.getString("onlineTime"));
                }
            }
            
            // 如果没有设置时间戳，则使用当前时间
            if (utsMobilePlatformDB.getFueldatetime() == null) {
                utsMobilePlatformDB.setFueldatetime(System.currentTimeMillis());
            }
            
            // 保存更新
            utsMobilePlatformService.saveOrUpdate(utsMobilePlatformDB);
        }
    }

    /**
     * 状态信息
     *
     * @param mqttMsg
     */
    @Operation(code = "4")
    public void vehicleState(MqttMsg mqttMsg) {
        String content = mqttMsg.getMsgBody();
        log.debug("运力资源对象状态信息：" + content);
        
        // 直接将JSON转换为Map
        JSONObject root = JSON.parseObject(content);
        
        // 获取运力资源对象ID
        String capacityResourceObjectId = root.getString("capacityResourceObjectId");
        if (!StringUtils.hasText(capacityResourceObjectId)) {
            return;
        }
        
        // 查找数据库中的记录
        UtsMobilePlatform utsMobilePlatform = new UtsMobilePlatform();
        utsMobilePlatform.setCapacityresourceobjectid(capacityResourceObjectId);
        UtsMobilePlatform utsMobilePlatformDB = utsMobilePlatformService.getOne(new QueryWrapper<>(utsMobilePlatform));
        
        if (utsMobilePlatformDB != null) {
            // 设置基本信息
            if (root.containsKey("messageId")) {
                log.debug("消息ID: {}", root.getLong("messageId"));
            }
            if (root.containsKey("serialNumber")) {
                log.debug("序列号: {}", root.getLong("serialNumber"));
            }
            if (root.containsKey("capacityResourceId")) {
                utsMobilePlatformDB.setCapacityresourceid(String.valueOf(root.getLong("capacityResourceId")));
            }
            if (root.containsKey("dateTime")) {
                utsMobilePlatformDB.setStatusdatetime(root.getLong("dateTime"));
            }
            if (root.containsKey("msgSource")) {
                log.debug("消息来源: {}", root.getInteger("msgSource"));
            }
            
            // 获取data字段
            JSONObject data = root.getJSONObject("data");
            if (data != null) {
                // 设置位置信息
                if (data.containsKey("latitude")) {
                    utsMobilePlatformDB.setLatitude(BigDecimal.valueOf(data.getDouble("latitude")));
                }
                if (data.containsKey("longitude")) {
                    utsMobilePlatformDB.setLongitude(BigDecimal.valueOf(data.getDouble("longitude")));
                }
                if (data.containsKey("altitude")) {
                    utsMobilePlatformDB.setAltitude(BigDecimal.valueOf(data.getDouble("altitude")));
                }
                if (data.containsKey("azimuth")) {
                    utsMobilePlatformDB.setAzimuth(BigDecimal.valueOf(data.getDouble("azimuth")));
                }
                if (data.containsKey("locationState")) {
                    utsMobilePlatformDB.setLocationstate(data.getString("locationState"));
                }

                if (data.containsKey("steerAngle")) {
                    try {
                        double steerAngleValue = Double.parseDouble(data.getString("steerAngle"));
                        utsMobilePlatformDB.setSteerangle((int) steerAngleValue);
                    } catch (NumberFormatException e) {
                        log.error("解析前轮摆角失败: " + data.get("steerAngle"), e);
                    }
                }


                // 设置车辆状态信息
                if (data.containsKey("speed")) {
                    try {
                        double speedValue = data.getDouble("speed");
                        utsMobilePlatformDB.setOdometer((int) speedValue);
                    } catch (NumberFormatException e) {
                        log.error("解析速度失败: " + data.get("speed"), e);
                    }
                }
                if (data.containsKey("throttle")) {
                    try {
                        utsMobilePlatformDB.setThrottle(data.getInteger("throttle"));
                    } catch (NumberFormatException e) {
                        log.error("解析油门开度失败: " + data.get("throttle"), e);
                    }
                }
                if (data.containsKey("brake")) {
                    try {
                        utsMobilePlatformDB.setBrake(data.getInteger("brake"));
                    } catch (NumberFormatException e) {
                        log.error("解析刹车力度失败: " + data.get("brake"), e);
                    }
                }
                if (data.containsKey("driveMode")) {
                    utsMobilePlatformDB.setDrivemode(data.getString("driveMode"));
                }
                if (data.containsKey("shift")) {
                    //R = 0、P = 1、N = 2、D = 3
                    try {
                        String shift = data.getString("shift");
                        switch (shift) {
                            case "R":
                                utsMobilePlatformDB.setShift(0);
                                break;
                            case "P":
                                utsMobilePlatformDB.setShift(1);
                                break;
                            case "N":
                                utsMobilePlatformDB.setShift(2);
                                break;
                            case "D":
                                utsMobilePlatformDB.setShift(3);
                                break;
                            default:
                                log.error("未知档位: " + shift);
                        }
                    } catch (Exception e) {
                        log.error("解析档位失败: " + data.get("shift"), e);
                    }
                }
                
                // 根据速度判断车辆是否移动中
                if (data.containsKey("speed")) {
                    try {
                        double speed = data.getDouble("speed");
                        if (speed > 0) {
                            utsMobilePlatformDB.setTaskstate(1); // 1：移动中
                        } else {
                            utsMobilePlatformDB.setTaskstate(0); // 0：静止
                        }
                    } catch (NumberFormatException e) {
                        log.error("解析速度失败: " + data.get("speed"), e);
                        // 解析失败时默认设置为静止
                        utsMobilePlatformDB.setTaskstate(0);
                    }
                } else {
                    utsMobilePlatformDB.setTaskstate(0); // 0：静止
                }
                
                // 记录其他重要信息到日志
                if (data.containsKey("errorStatus")) {
                    log.debug("错误状态: {}", data.getString("errorStatus"));
                }
                if (data.containsKey("faultMode")) {
                    log.debug("故障模式: {}", data.getInteger("faultMode"));
                }
                if (data.containsKey("quality")) {
                    log.debug("定位质量: {}", data.getDouble("quality"));
                }
                if (data.containsKey("totalMileage")) {
                    try {
                        double mileageValue = data.getDouble("totalMileage");
                        utsMobilePlatformDB.setOdometer((int) mileageValue);
                    } catch (NumberFormatException e) {
                        log.error("解析总里程失败: " + data.get("totalMileage"), e);
                    }
                }
            }
            // 如果没有设置时间戳，则使用当前时间
            if (utsMobilePlatformDB.getStatusdatetime() == null) {
                utsMobilePlatformDB.setStatusdatetime(System.currentTimeMillis());
            }
            utsMobilePlatformDB.setUpdateTime(new Date());
            // 保存更新
            utsMobilePlatformService.saveOrUpdate(utsMobilePlatformDB);
            //通过ws发送GIS数据至前端
            AgvGisWsMsg agvGisWsMsgBean = new AgvGisWsMsg();
            agvGisWsMsgBean.setCapacityResourceObjectId(utsMobilePlatformDB.getCapacityresourceobjectid());
            agvGisWsMsgBean.setLongitude(Double.valueOf(String.valueOf(utsMobilePlatformDB.getLongitude())));
            agvGisWsMsgBean.setLatitude(Double.valueOf(String.valueOf(utsMobilePlatformDB.getLatitude())));
            agvGisWsMsgBean.setAzimuth(Double.valueOf(String.valueOf(utsMobilePlatformDB.getAzimuth())));
            agvGisWsMsgBean.setDateTime(DateTimeUtil.dateTime_s_now());
            agvGisWsMsgBean.setSiteName(utsMobilePlatformDB.getSitename());
            utsGisWsServer.sendAllMessage(JSON.toJSONString(BeanUtil.beanToMap(agvGisWsMsgBean), true));
            //上传GIS数据至数据库
            UtsAgvGisInfo utsAgvGisInfo = new UtsAgvGisInfo();
            utsAgvGisInfo.setCapacityresourceobjectid(utsMobilePlatformDB.getCapacityresourceobjectid());
            utsAgvGisInfo.setAltitude(Double.valueOf(String.valueOf(utsMobilePlatformDB.getAltitude())));
            utsAgvGisInfo.setDatetime(new Date());
            utsAgvGisInfo.setLatitude(BigDecimal.valueOf(Double.valueOf(String.valueOf(utsMobilePlatformDB.getLatitude()))));
            utsAgvGisInfo.setLongitude(BigDecimal.valueOf(Double.valueOf(String.valueOf(utsMobilePlatformDB.getLongitude()))));
            utsAgvGisInfoService.saveOrUpdate(utsAgvGisInfo);
        }
    }
    /**
     * 停止事件
     *
     * @param mqttMsg
     */
    @Operation(code = "5")
    public void runningState(MqttMsg mqttMsg) {
        String content = mqttMsg.getMsgBody();
        log.debug("运力资源对象运行状态：" + content);
        // 直接将JSON转换为Map
        JSONObject root = JSON.parseObject(content);
        // 获取运力资源对象ID
        String capacityResourceObjectId = root.getString("capacityResourceObjectId");
        if (!StringUtils.hasText(capacityResourceObjectId)) {
            return;
        }
        // 查找数据库中的记录
        UtsMobilePlatform utsMobilePlatform = new UtsMobilePlatform();
        utsMobilePlatform.setCapacityresourceobjectid(capacityResourceObjectId);
        UtsMobilePlatform utsMobilePlatformDB = utsMobilePlatformService.getOne(new QueryWrapper<>(utsMobilePlatform));

        if (utsMobilePlatformDB != null) {
            // 设置基本信息
            if (root.containsKey("messageId")) {
                log.debug("消息ID: {}", root.getLong("messageId"));
            }
            if (root.containsKey("serialNumber")) {
                log.debug("序列号: {}", root.getLong("serialNumber"));
            }
            if (root.containsKey("capacityResourceId")) {
                utsMobilePlatformDB.setCapacityresourceid(String.valueOf(root.getLong("capacityResourceId")));
            }
            if (root.containsKey("dateTime")) {
                utsMobilePlatformDB.setStatusdatetime(root.getLong("dateTime"));
            }
            if (root.containsKey("msgSource")) {
                log.debug("消息来源: {}", root.getInteger("msgSource"));
            }

            // 获取data字段
            JSONObject data = root.getJSONObject("data");
            if (data != null) {
                // 设置运行状态
                utsMobilePlatformDB.setTaskstate(1); // 1：移动中
            }

            // 如果没有设置时间戳，则使用当前时间
            if (utsMobilePlatformDB.getStatusdatetime() == null) {
                utsMobilePlatformDB.setStatusdatetime(System.currentTimeMillis());
            }

            // 保存更新
            utsMobilePlatformService.saveOrUpdate(utsMobilePlatformDB);
        }
    }
    
    @Operation(code = "6")
    public void positionReport(MqttMsg mqttMsg) {
        String content = mqttMsg.getMsgBody();
        log.debug("运力资源对象位置上报：" + content);
        
        // 直接将JSON转换为Map
        JSONObject root = JSON.parseObject(content);
        
        // 获取运力资源对象ID
        String capacityResourceObjectId = root.getString("capacityResourceObjectId");
        if (!StringUtils.hasText(capacityResourceObjectId)) {
            return;
        }
        
        // 查找数据库中的记录
        UtsMobilePlatform utsMobilePlatform = new UtsMobilePlatform();
        utsMobilePlatform.setCapacityresourceobjectid(capacityResourceObjectId);
        UtsMobilePlatform utsMobilePlatformDB = utsMobilePlatformService.getOne(new QueryWrapper<>(utsMobilePlatform));
        
        if (utsMobilePlatformDB != null) {
            // 设置基本信息
            if (root.containsKey("messageId")) {
                log.debug("消息ID: {}", root.getLong("messageId"));
            }
            if (root.containsKey("serialNumber")) {
                log.debug("序列号: {}", root.getLong("serialNumber"));
            }
            if (root.containsKey("capacityResourceId")) {
                utsMobilePlatformDB.setCapacityresourceid(String.valueOf(root.getLong("capacityResourceId")));
            }
            if (root.containsKey("dateTime")) {
                utsMobilePlatformDB.setStatusdatetime(root.getLong("dateTime"));
            }
            if (root.containsKey("msgSource")) {
                log.debug("消息来源: {}", root.getInteger("msgSource"));
            }
            
            // 获取data字段
            JSONObject data = root.getJSONObject("data");
            if (data != null) {
                // 设置运行状态
                utsMobilePlatformDB.setTaskstate(1); // 1：移动中
            }
            
            // 如果没有设置时间戳，则使用当前时间
            if (utsMobilePlatformDB.getStatusdatetime() == null) {
                utsMobilePlatformDB.setStatusdatetime(System.currentTimeMillis());
            }
            
            // 保存更新
            utsMobilePlatformService.saveOrUpdate(utsMobilePlatformDB);
        }
    }
    
    @Operation(code = "7")
    public void stopIncident(MqttMsg mqttMsg) {
        String content = mqttMsg.getMsgBody();
        log.debug("运力资源对象停止事件：" + content);
        
        // 直接将JSON转换为Map
        JSONObject root = JSON.parseObject(content);
        
        // 获取运力资源对象ID
        String capacityResourceObjectId = root.getString("capacityResourceObjectId");
        if (!StringUtils.hasText(capacityResourceObjectId)) {
            return;
        }
        
        // 查找数据库中的记录
        UtsMobilePlatform utsMobilePlatform = new UtsMobilePlatform();
        utsMobilePlatform.setCapacityresourceobjectid(capacityResourceObjectId);
        UtsMobilePlatform utsMobilePlatformDB = utsMobilePlatformService.getOne(new QueryWrapper<>(utsMobilePlatform));

        if (utsMobilePlatformDB != null) {
            // 获取data字段
            JSONObject data = root.getJSONObject("data");
            if (data != null) {
                // 设置状态信息消息最后一次时间
                if (data.containsKey("dateTime")) {
                    try {
                        utsMobilePlatformDB.setStatusdatetime(Long.parseLong(data.getString("dateTime")));
                    } catch (Exception e) {
                        log.error("解析时间失败: " + data.get("dateTime"), e);
                    }
                }
            }
            
            // 设置基本信息
            if (root.containsKey("dateTime")) {
                utsMobilePlatformDB.setStatusdatetime(root.getLong("dateTime"));
            }
            
            // 停止时车辆状态设为静止
            utsMobilePlatformDB.setTaskstate(0); // 0：静止
            utsMobilePlatformDB.setShowstatus(0); // 0：上线但静止
            
            // 如果没有设置时间戳，则使用当前时间
            if (utsMobilePlatformDB.getStatusdatetime() == null) {
                utsMobilePlatformDB.setStatusdatetime(System.currentTimeMillis());
            }
            
            // 保存更新
            utsMobilePlatformService.saveOrUpdate(utsMobilePlatformDB);
        }
    }


    /**
     * 运力资源对象错误信息（类型8）
     *
     * @param mqttMsg
     */
    @Operation(code = "8")
    public void errorInfo8(MqttMsg mqttMsg) {
        String content = mqttMsg.getMsgBody();
        log.debug("运力资源对象错误信息（类型8）：" + content);
        
        // 直接将JSON转换为Map
        JSONObject root = JSON.parseObject(content);
        
        // 获取运力资源对象ID
        String capacityResourceObjectId = root.getString("capacityResourceObjectId");
        if (!StringUtils.hasText(capacityResourceObjectId)) {
            return;
        }
        
        // 查找数据库中的记录
        UtsMobilePlatform utsMobilePlatform = new UtsMobilePlatform();
        utsMobilePlatform.setCapacityresourceobjectid(capacityResourceObjectId);
        UtsMobilePlatform utsMobilePlatformDB = utsMobilePlatformService.getOne(new QueryWrapper<>(utsMobilePlatform));
        
        if (utsMobilePlatformDB != null) {
            // 设置基本信息
            if (root.containsKey("messageId")) {
                log.debug("消息ID: {}", root.getLong("messageId"));
            }
            if (root.containsKey("serialNumber")) {
                log.debug("序列号: {}", root.getLong("serialNumber"));
            }
            if (root.containsKey("capacityResourceId")) {
                utsMobilePlatformDB.setCapacityresourceid(String.valueOf(root.getLong("capacityResourceId")));
            }
            if (root.containsKey("dateTime")) {
                utsMobilePlatformDB.setStatusdatetime(root.getLong("dateTime"));
            }
            if (root.containsKey("msgSource")) {
                log.debug("消息来源: {}", root.getInteger("msgSource"));
            }
            
            // 获取data字段
            JSONObject data = root.getJSONObject("data");
            if (data != null) {
                // 设置位置信息
                if (data.containsKey("latitude")) {
                    utsMobilePlatformDB.setLatitude(BigDecimal.valueOf(data.getDouble("latitude")));
                }
                if (data.containsKey("longitude")) {
                    utsMobilePlatformDB.setLongitude(BigDecimal.valueOf(data.getDouble("longitude")));
                }
                if (data.containsKey("azimuth")) {
                    utsMobilePlatformDB.setAzimuth(BigDecimal.valueOf(data.getDouble("azimuth")));
                }
                if (data.containsKey("altitude")) {
                    utsMobilePlatformDB.setAltitude(BigDecimal.valueOf(data.getDouble("altitude")));
                }
                
                // 设置状态信息消息最后一次时间
                if (data.containsKey("dateTime")) {
                    try {
                        utsMobilePlatformDB.setStatusdatetime(Long.parseLong(data.getString("dateTime")));
                    } catch (Exception e) {
                        log.error("解析时间失败: " + data.get("dateTime"), e);
                    }
                }
                
                // 处理错误信息
                String faultLevel = data.getString("faultLevel");
                String faultType = data.getString("faultType");
                
                // 根据错误级别和类型设置车辆状态
                if ("ERROR".equals(faultLevel) && "TRIGGER".equals(faultType)) {
                    utsMobilePlatformDB.setShowstatus(1); // 1：故障/急停
                } else if ("RELIEVE".equals(faultType)) {
                    // 错误解除，根据情况设置状态
                    // 这里可以根据实际业务逻辑调整
                }
                
                // 记录错误日志
                if (data.containsKey("faultMessage")) {
                    log.error("车辆故障信息: {} - {}", data.getString("faultCode"), data.getString("faultMessage"));
                }
            }
            
            // 如果没有设置时间戳，则使用当前时间
            if (utsMobilePlatformDB.getStatusdatetime() == null) {
                utsMobilePlatformDB.setStatusdatetime(System.currentTimeMillis());
            }
            
            // 保存更新
            utsMobilePlatformService.saveOrUpdate(utsMobilePlatformDB);
        }
    }
    
    /**
     * 运力资源对象错误信息（类型10）
     *
     * @param mqttMsg
     */
    @Operation(code = "10")
    public void errorInfo10(MqttMsg mqttMsg) {
        String content = mqttMsg.getMsgBody();
        log.debug("运力资源对象错误信息（类型10）：" + content);
        
        // 直接将JSON转换为Map
        JSONObject root = JSON.parseObject(content);
        
        // 获取运力资源对象ID
        String capacityResourceObjectId = root.getString("capacityResourceObjectId");
        if (!StringUtils.hasText(capacityResourceObjectId)) {
            return;
        }
        
        // 查找数据库中的记录
        UtsMobilePlatform utsMobilePlatform = new UtsMobilePlatform();
        utsMobilePlatform.setCapacityresourceobjectid(capacityResourceObjectId);
        UtsMobilePlatform utsMobilePlatformDB = utsMobilePlatformService.getOne(new QueryWrapper<>(utsMobilePlatform));
        
        if (utsMobilePlatformDB != null) {
            // 设置基本信息
            if (root.containsKey("messageId")) {
                log.debug("消息ID: {}", root.getLong("messageId"));
            }
            if (root.containsKey("serialNumber")) {
                log.debug("序列号: {}", root.getLong("serialNumber"));
            }
            if (root.containsKey("capacityResourceId")) {
                utsMobilePlatformDB.setCapacityresourceid(String.valueOf(root.getLong("capacityResourceId")));
            }
            if (root.containsKey("dateTime")) {
                utsMobilePlatformDB.setStatusdatetime(root.getLong("dateTime"));
            }
            if (root.containsKey("msgSource")) {
                log.debug("消息来源: {}", root.getInteger("msgSource"));
            }
            
            // 获取data字段
            JSONObject data = root.getJSONObject("data");
            if (data != null) {
                // 设置位置信息
                if (data.containsKey("latitude")) {
                    utsMobilePlatformDB.setLatitude(BigDecimal.valueOf(data.getDouble("latitude")));
                }
                if (data.containsKey("longitude")) {
                    utsMobilePlatformDB.setLongitude(BigDecimal.valueOf(data.getDouble("longitude")));
                }
                if (data.containsKey("azimuth")) {
                    utsMobilePlatformDB.setAzimuth(BigDecimal.valueOf(data.getDouble("azimuth")));
                }
                
                // 设置状态信息消息最后一次时间
                if (data.containsKey("dateTime")) {
                    try {
                        utsMobilePlatformDB.setStatusdatetime(Long.parseLong(data.getString("dateTime")));
                    } catch (Exception e) {
                        log.error("解析时间失败: " + data.get("dateTime"), e);
                    }
                }
                
                // 处理错误信息
                String state = data.getString("state");
                
                // 根据错误状态设置车辆状态
                if ("TRIGGER".equals(state)) {
                    // 错误触发，设置为故障状态
                    utsMobilePlatformDB.setShowstatus(1); // 1：故障/急停
                    
                    // 如果是定位错误，可以更新定位状态
                    if (data.containsKey("errorCode") && data.containsKey("errorMessage")) {
                        String errorMessage = data.getString("errorMessage");
                        if (errorMessage.contains("定位")) {
                            utsMobilePlatformDB.setLocationstate("ERROR"); // 设置定位状态为错误
                        }
                    }
                } else if ("RELIEVE".equals(state)) {
                    // 错误解除，根据情况设置状态
                    // 这里可以根据实际业务逻辑调整
                    utsMobilePlatformDB.setLocationstate("NORMAL"); // 设置定位状态为正常
                }
                
                // 记录错误日志
                if (data.containsKey("errorMessage")) {
                    log.error("车辆错误信息: {} - {}", data.getString("errorCode"), data.getString("errorMessage"));
                }
            }
            
            // 如果没有设置时间戳，则使用当前时间
            if (utsMobilePlatformDB.getStatusdatetime() == null) {
                utsMobilePlatformDB.setStatusdatetime(System.currentTimeMillis());
            }
            
            // 保存更新
            utsMobilePlatformService.saveOrUpdate(utsMobilePlatformDB);
        }
    }


    /**
     * 运力资源对象上报辅助请求
     *
     * @param mqttMsg
     */
    @Operation(code = "11")
    public void reportRequest(MqttMsg mqttMsg) {
        String content = mqttMsg.getMsgBody();
        log.debug("运力资源对象上报辅助请求：" + content);
        JSONObject jsonObject = JSON.parseObject(content);
        String capacityResourceObjectId = jsonObject.getString("capacityResourceObjectId");
        if (!StringUtils.hasText(capacityResourceObjectId)) {
            return;
        }
        JSONObject dataJson = jsonObject.getJSONObject("data");
        if (dataJson == null) {
            return;
        }
        UtsMobilePlatform utsMobilePlatform = new UtsMobilePlatform();
        utsMobilePlatform.setCapacityresourceobjectid(capacityResourceObjectId);
        UtsMobilePlatform utsMobilePlatformDB = utsMobilePlatformService.getOne(new QueryWrapper<>(utsMobilePlatform));
        if (utsMobilePlatformDB != null) {
            // 设置位置信息

            // 设置方向信息

            // 设置状态信息消息最后一次时间
            if (dataJson.containsKey("dateTime")) {
                try {
                    utsMobilePlatformDB.setStatusdatetime(Long.parseLong(dataJson.getString("dateTime")));
                } catch (Exception e) {
                    log.error("解析时间失败: " + dataJson.getString("dateTime"), e);
                }
            }
            // 根据辅助请求类型和状态设置车辆状态
            String state = dataJson.getString("state");
            String type = dataJson.getString("type");
            // 触发
            if ("TRIGGER".equals(state)) {
                // 根据辅助请求类型设置不同的状态
                /*
                //辅助上报消息类型
                NO_PATH - 无路可通行
                COLLISION_DETECT - 防撞触发
                ICAN_30 - ICAN_30
                SOFTWARE_STOP - 软件急停
                MANUAL_CONTROL_LIMIT - 禁止遥控
                VEHICLE_BUTTON_STOP - 车端按键急停
                 */
                if ("SOFTWARE_STOP".equals(type) || "VEHICLE_BUTTON_STOP".equals(type)) {
                    utsMobilePlatformDB.setShowstatus(20); // 20：急停
                }
            }
            // 解除
            if ("RELIEVE".equals(state)) {
                utsMobilePlatformDB.setShowstatus(0); // 0：在线
            }
            utsMobilePlatformService.saveOrUpdate(utsMobilePlatformDB);
        }
    }


    /**
     * 运力资源对象自检
     *
     * @param mqttMsg
     */
    @Operation(code = "12")
    public void selfCheck(MqttMsg mqttMsg) {
        String content = mqttMsg.getMsgBody();
        log.debug("运力资源对象自检：" + content);
        JSONObject jsonObject = JSON.parseObject(content);
        String capacityResourceObjectId = jsonObject.getString("capacityResourceObjectId");
        if (!StringUtils.hasText(capacityResourceObjectId)) {
            return;
        }
        JSONObject dataJson = jsonObject.getJSONObject("data");
        if (dataJson == null) {
            return;
        }
        UtsMobilePlatform utsMobilePlatform = new UtsMobilePlatform();
        utsMobilePlatform.setCapacityresourceobjectid(capacityResourceObjectId);
        UtsMobilePlatform utsMobilePlatformDB = utsMobilePlatformService.getOne(new QueryWrapper<>(utsMobilePlatform));
        if (utsMobilePlatformDB != null) {
            // 设置位置信息
            if (dataJson.containsKey("latitude")) {
                try {
                    utsMobilePlatformDB.setLatitude(BigDecimal.valueOf(dataJson.getDouble("latitude")));
                } catch (Exception e) {
                    // 处理字符串类型的经纬度
                    try {
                        utsMobilePlatformDB.setLatitude(BigDecimal.valueOf(Double.parseDouble(dataJson.getString("latitude"))));
                    } catch (Exception ex) {
                        log.error("解析纬度失败: " + dataJson.getString("latitude"), ex);
                    }
                }
            }
            if (dataJson.containsKey("longitude")) {
                try {
                    utsMobilePlatformDB.setLongitude(BigDecimal.valueOf(dataJson.getDouble("longitude")));
                } catch (Exception e) {
                    // 处理字符串类型的经纬度
                    try {
                        utsMobilePlatformDB.setLongitude(BigDecimal.valueOf(Double.parseDouble(dataJson.getString("longitude"))));
                    } catch (Exception ex) {
                        log.error("解析经度失败: " + dataJson.getString("longitude"), ex);
                    }
                }
            }
            // 设置方向信息
            if (dataJson.containsKey("azimuth")) {
                try {
                    utsMobilePlatformDB.setAzimuth(BigDecimal.valueOf(dataJson.getDouble("azimuth")));
                } catch (Exception e) {
                    // 处理字符串类型的方位角
                    try {
                        utsMobilePlatformDB.setAzimuth(BigDecimal.valueOf(Double.parseDouble(dataJson.getString("azimuth"))));
                    } catch (Exception ex) {
                        log.error("解析方位角失败: " + dataJson.getString("azimuth"), ex);
                    }
                }
            }
            utsMobilePlatformService.saveOrUpdate(utsMobilePlatformDB);
        }
    }


    /**
     * 运力资源对象停车状态
     *
     * @param mqttMsg
     */
    @Operation(code = "13")
    public void stopStatus(MqttMsg mqttMsg) {
        String content = mqttMsg.getMsgBody();
        log.info("运力资源对象停车状态：" + content);
        JSONObject jsonObject = JSON.parseObject(content);
        String capacityResourceObjectId = jsonObject.getString("capacityResourceObjectId");

        if (!StringUtils.hasText(capacityResourceObjectId)) {
            return;
        }
        JSONObject dataJson = jsonObject.getJSONObject("data");
        if (dataJson == null) {
            return;
        }
        UtsMobilePlatform utsMobilePlatform = new UtsMobilePlatform();
        utsMobilePlatform.setCapacityresourceobjectid(capacityResourceObjectId);
        UtsMobilePlatform utsMobilePlatformDB = utsMobilePlatformService.getOne(new QueryWrapper<>(utsMobilePlatform));
        if (utsMobilePlatformDB != null) {
            // 设置停车状态
            String status = dataJson.getString("status");
            if (StringUtils.hasText(status)) {
                if ("PARKING".equals(status)) {
                    // 正在停车
                    utsMobilePlatformDB.setTaskstate(10); // 10：正在停车
                } else if ("PARKED".equals(status)) {
                    // 已停车
                    utsMobilePlatformDB.setTaskstate(11); // 11：已停车
                }
            }
            utsMobilePlatformService.saveOrUpdate(utsMobilePlatformDB);
        }
    }

    /**
     * 运力资源对象停车状态
     *
     * @param mqttMsg
     */
    @Operation(code = "14")
    public void normalStatus(MqttMsg mqttMsg) {
        String content = mqttMsg.getMsgBody();
        log.debug("运力资源对象上报普通事件：" + content);
        JSONObject jsonObject = JSON.parseObject(content);
        String capacityResourceObjectId = jsonObject.getString("capacityResourceObjectId");
        if (!StringUtils.hasText(capacityResourceObjectId)) {
            return;
        }
        JSONObject dataJson = jsonObject.getJSONObject("data");
        if (dataJson == null) {
            return;
        }
        UtsMobilePlatform utsMobilePlatform = new UtsMobilePlatform();
        utsMobilePlatform.setCapacityresourceobjectid(capacityResourceObjectId);
        UtsMobilePlatform utsMobilePlatformDB = utsMobilePlatformService.getOne(new QueryWrapper<>(utsMobilePlatform));
        if (utsMobilePlatformDB != null) {
            // 设置位置信息
            if (dataJson.containsKey("latitude")) {
                try {
                    utsMobilePlatformDB.setLatitude(BigDecimal.valueOf(dataJson.getDouble("latitude")));
                } catch (Exception e) {
                    // 处理字符串类型的经纬度
                    try {
                        utsMobilePlatformDB.setLatitude(BigDecimal.valueOf(Double.parseDouble(dataJson.getString("latitude"))));
                    } catch (Exception ex) {
                        log.error("解析纬度失败: " + dataJson.getString("latitude"), ex);
                    }
                }
            }
            if (dataJson.containsKey("longitude")) {
                try {
                    utsMobilePlatformDB.setLongitude(BigDecimal.valueOf(dataJson.getDouble("longitude")));
                } catch (Exception e) {
                    // 处理字符串类型的经纬度
                    try {
                        utsMobilePlatformDB.setLongitude(BigDecimal.valueOf(Double.parseDouble(dataJson.getString("longitude"))));
                    } catch (Exception ex) {
                        log.error("解析经度失败: " + dataJson.getString("longitude"), ex);
                    }
                }
            }
            // 设置方向信息
            if (dataJson.containsKey("azimuth")) {
                try {
                    utsMobilePlatformDB.setAzimuth(BigDecimal.valueOf(dataJson.getDouble("azimuth")));
                } catch (Exception e) {
                    // 处理字符串类型的方位角
                    try {
                        utsMobilePlatformDB.setAzimuth(BigDecimal.valueOf(Double.parseDouble(dataJson.getString("azimuth"))));
                    } catch (Exception ex) {
                        log.error("解析方位角失败: " + dataJson.getString("azimuth"), ex);
                    }
                }
            }
            utsMobilePlatformService.saveOrUpdate(utsMobilePlatformDB);
        }
    }

    /**
     * 大车到达停靠点
     *
     * @param mqttMsg
     */
    @Operation(code = "19")
    public void arrivePartPoint(MqttMsg mqttMsg) {
        String content = mqttMsg.getMsgBody();
        log.info("车辆到达停靠点信息：" + content);
        JSONObject jsonObject = JSON.parseObject(content);
        String capacityResourceObjectId = jsonObject.getString("capacityResourceObjectId");
        BusinessTask businessTask = taskProcessor.getTaskInfo();
        if (businessTask == null){
            log.info("未获取到任务信息，忽略该车辆到达停靠点的信息");
            return;
        }
        if (!businessTask.getUtsTask().getCapacityresourceobjectid().equals(capacityResourceObjectId)){
            return;
        }
        String stationId = jsonObject.getJSONObject("data").getJSONObject("station").getString("stationId");
        if (businessTask.getTaskStep() == BusinessTaskStep.STEP_1 && TaskProcessor.transferPoint_.equals(stationId)){
            businessTask.setTaskStep(BusinessTaskStep.STEP_2);
            taskProcessor.updateTaskInfo(businessTask);
            taskProcessor.processTask();
        }

        if (businessTask.getTaskStep() == BusinessTaskStep.STEP_6 && TaskProcessor.outdoor_.equals(stationId)){
            businessTask.setTaskStep(BusinessTaskStep.STEP_7);
            taskProcessor.updateTaskInfo(businessTask);
            taskProcessor.processTask();
        }

        if (businessTask.getTaskStep() == BusinessTaskStep.STEP_8 && TaskProcessor.transferPoint_.equals(stationId)){
            businessTask.setTaskStep(BusinessTaskStep.STEP_9);
            taskProcessor.updateTaskInfo(businessTask);
            taskProcessor.processTask();
        }
//        if (businessTask.getTaskStep() == BusinessTaskStep.STEP_12 && TaskProcessor.chargingPile_.equals(stationId)){
//            businessTask.setTaskStep(BusinessTaskStep.STEP_13);
//            taskProcessor.updateTaskInfo(businessTask);
//            taskProcessor.processTask();
//        }
    }

    /**
     * 公交车到站上报信息
     *
     * @param mqttMsg
     */
    @Operation(code = "38")
    public void arrivalReport(MqttMsg mqttMsg) {
        String content = mqttMsg.getMsgBody();
        log.debug("公交车到站上报信息：" + content);
        MissionState bean = JSON.parseObject(content, MissionState.class);
        if (!StringUtils.hasText(bean.getCapacityResourceObjectId())) {
            return;
        }
        /*
        UtsCapacityResource utsCapacityResource = new UtsCapacityResource();
        utsCapacityResource.setCapacityresourceobjectid(bean.getCapacityResourceObjectId());
        UtsCapacityResource utsCapacityResourceDB = utsCapacityResourceService.getOne(new QueryWrapper<>(utsCapacityResource));
        utsCapacityResourceService.saveOrUpdate(utsCapacityResourceDB);
         */
    }

    /**
     * 运力资源对象停车状态
     *
     * @param mqttMsg
     */
    /*
    @Operation(code = "603")
    public void coordinateInfo(MqttMsg mqttMsg) {
        String content = mqttMsg.getMsgBody();
        log.debug("地理位置坐标：" + content);
        AgvGisInfo bean = JSON.parseObject(content, AgvGisInfo.class);
        if (!StringUtils.hasText(bean.getCapacityResourceObjectId()) || bean.getData() == null) {
            return;
        }
        UtsMobilePlatform utsMobilePlatform = new UtsMobilePlatform();
        utsMobilePlatform.setCapacityresourceobjectid(bean.getCapacityResourceObjectId());
        UtsMobilePlatform utsMobilePlatformDB = utsMobilePlatformService.getOne(new QueryWrapper<>(utsMobilePlatform));
        //更新agv相关数据
        utsMobilePlatformDB.setLatitude(BigDecimal.valueOf(bean.getData().getLatitude()));
        utsMobilePlatformDB.setLongitude(BigDecimal.valueOf(bean.getData().getLongitude()));
        utsMobilePlatformDB.setAltitude(BigDecimal.valueOf(bean.getData().getAltitude()));
        utsMobilePlatformDB.setAzimuth(BigDecimal.valueOf(bean.getData().getAzimuth()));
        // 修复 speed 字段类型转换错误，将 "0.0" 这样的字符串先转换为 Double 再转换为 Integer
        if (bean.getData().getSpeed() != null) {
            try {
                utsMobilePlatformDB.setSpeed((int) Double.parseDouble(String.valueOf(bean.getData().getSpeed())));
            } catch (NumberFormatException e) {
                log.error("解析速度失败: " + bean.getData().getSpeed(), e);
            }
        }
        utsMobilePlatformDB.setSitename(bean.getData().getSiteName());
        // 修复 regionid 字段类型转换错误
        if (bean.getData().getMapInfo().getRegionId() != null) {
            try {
                utsMobilePlatformDB.setRegionid((int) Double.parseDouble(String.valueOf(bean.getData().getMapInfo().getRegionId())));
            } catch (NumberFormatException e) {
                log.error("解析区域ID失败: " + bean.getData().getMapInfo().getRegionId(), e);
            }
        }
        utsMobilePlatformDB.setMapname(bean.getData().getMapName());
        // 修复 statusdatetime 字段类型转换错误
        if (bean.getData().getDateTime() != null) {
            try {
                utsMobilePlatformDB.setStatusdatetime(Long.valueOf(bean.getData().getDateTime()));
            } catch (NumberFormatException e) {
                log.error("解析时间戳失败: " + bean.getData().getDateTime(), e);
            }
        }
        utsMobilePlatformService.saveOrUpdate(utsMobilePlatformDB);
        //通过ws发送GIS数据至前端
        AgvGisWsMsg agvGisWsMsgBean = new AgvGisWsMsg();
        agvGisWsMsgBean.setCapacityResourceObjectId(bean.getCapacityResourceObjectId());
        agvGisWsMsgBean.setLongitude(bean.getData().getLongitude());
        agvGisWsMsgBean.setLatitude(bean.getData().getLatitude());
        agvGisWsMsgBean.setAzimuth(bean.getData().getAzimuth());
        agvGisWsMsgBean.setDateTime(bean.getData().getDateTime());
        agvGisWsMsgBean.setSiteName(bean.getData().getSiteName());
        utsGisWsServer.sendAllMessage(JSON.toJSONString(BeanUtil.beanToMap(agvGisWsMsgBean), true));
        //上传GIS数据至数据库
        UtsAgvGisInfo utsAgvGisInfo = new UtsAgvGisInfo();
        utsAgvGisInfo.setCapacityresourceobjectid(bean.getCapacityResourceObjectId());
        utsAgvGisInfo.setAltitude(bean.getData().getAltitude());
        utsAgvGisInfo.setDatetime(bean.getData().getDateTime());
        utsAgvGisInfo.setLatitude(bean.getData().getLatitude());
        utsAgvGisInfo.setLongitude(bean.getData().getLongitude());
        utsAgvGisInfoService.saveOrUpdate(utsAgvGisInfo);

    }
    */


}

