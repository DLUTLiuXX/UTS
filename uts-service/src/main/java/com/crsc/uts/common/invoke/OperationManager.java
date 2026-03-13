package com.crsc.uts.common.invoke;

import com.alibaba.fastjson.JSON;
import com.crsc.uts.bean.mqtt.MqttMsg;
import org.jeecg.common.util.ContextBeanUtil;
import org.reflections.Reflections;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.SmartInitializingSingleton;
import org.springframework.stereotype.Component;

import java.lang.reflect.Method;
import java.util.Arrays;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

/**
 * @author chenliangming
 * @description 业务操作入口类
 */
@Component
public class OperationManager implements SmartInitializingSingleton {
    private static final Logger logger = LoggerFactory.getLogger(OperationManager.class);
    // key:操作编码，value:方法对象
    private static Map<String, Method> operationMethods = new ConcurrentHashMap<>();

    private static final String packagePrefix = "com.crsc";

    @Override
    public void afterSingletonsInstantiated() {
        Reflections reflections = new Reflections(packagePrefix);
        Set<Class<?>> allClasses = reflections.getTypesAnnotatedWith(CrscService.class);
        allClasses.forEach(oneClass -> {
            Method[] methods = oneClass.getMethods();
            Arrays.asList(methods).forEach(method -> {
                Operation annotation = method.getAnnotation(Operation.class);
                if (annotation == null) {
                    return;
                }
                if (operationMethods.containsKey(annotation.code())) {
                    logger.error("操作编码重复！重复的操作编码为：{}，系统停止运行！", annotation.code());
                    System.exit(0);
                }
                Class<?>[] parameterTypes = method.getParameterTypes();
                if (parameterTypes.length != 1) {
                    logger.error("Operation方法参数必须为一个，且类型必须是{}，定义错误的操作编码为：{}，系统停止运行！", MqttMsg.class.getCanonicalName(), annotation.code());
                    System.exit(0);
                }
                if (parameterTypes[0] != MqttMsg.class){
                    logger.error("Operation方法参数必须为一个，且类型必须是{}，定义错误的操作编码为：{}，系统停止运行！", MqttMsg.class.getCanonicalName(), annotation.code());
                    System.exit(0);
                }
                operationMethods.put(annotation.code(), method);
            });
        });
        logger.info("注册到系统的Operation列表：{}", JSON.toJSONString(operationMethods));
    }

    private static boolean checkOperationCode(String operationCode) {
        if (!operationMethods.containsKey(operationCode)) {
            logger.debug("忽略消息类型：" + operationCode);
            return false;
        }
        return true;
    }

    private static void invokeOperation(MqttMsg mqttMsg) {
        Method method = operationMethods.get(mqttMsg.getMsgType());
        Class<?> crscServiceClass = method.getDeclaringClass();
        Object service = ContextBeanUtil.getBean(crscServiceClass);
        if (service == null){
            return;
        }
        try {
            method.invoke(service, mqttMsg);
        } catch (Exception e) {
            logger.error("Operation " + mqttMsg.getMsgType() + " 调用失败：", e);
        }
    }

    public static void invokeApi(MqttMsg mqttMsg) {
        String operationCode = mqttMsg.getMsgType();
        if (!OperationManager.checkOperationCode(operationCode)) {
            return;
        }
        OperationManager.invokeOperation(mqttMsg);
    }
}
