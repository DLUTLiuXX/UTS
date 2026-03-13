package org.jeecg.common.util;

import org.springframework.beans.BeansException;
import org.springframework.context.ConfigurableApplicationContext;

/**
 * 通过Spring上下文获取bean对象
 * @author chenliangming
 */
public class ContextBeanUtil {
    private static ConfigurableApplicationContext applicationContext;

    public static void setApplicationContext(ConfigurableApplicationContext context) {
        applicationContext = context;
    }

    public static <T> T getBean(Class<T> requiredType) {
        if (applicationContext == null){
            return null;
        }
        try {
            T bean = applicationContext.getBean(requiredType);
            return bean;
        } catch (BeansException e) {
            return null;
        }
    }
}
