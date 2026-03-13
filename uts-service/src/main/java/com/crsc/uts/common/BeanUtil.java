package com.crsc.uts.common;

import com.alibaba.fastjson.JSON;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.lang.reflect.Field;
import java.util.HashMap;
import java.util.Map;

/**
 * @author chenliangming
 * @description Map和Bean转换的工具类
 */
public class BeanUtil {
    private static final Logger logger = LoggerFactory.getLogger(BeanUtil.class);

    /**
     * 将bean转换为map,key全部转为大写，用于生成数据库SQL
     *
     * @param bean
     * @return
     */
    public static Map<String, Object> beanToDbMap(Object bean) {
        Map<String, Object> map = new HashMap<>();
        Class<?> clazz = bean.getClass();
        for (Field field : clazz.getDeclaredFields()) {
            field.setAccessible(true);
            try {
                map.put(field.getName().toUpperCase(), field.get(bean));
            } catch (Exception e) {
                logger.error(e.getMessage(), e);
            }
        }
        return map;
    }

    /**
     * 将bean转换为map
     *
     * @param bean
     * @return
     */
    public static Map<String, Object> beanToMap(Object bean) {
        Map<String, Object> map = new HashMap<>();
        Class<?> clazz = bean.getClass();
        for (Field field : clazz.getDeclaredFields()) {
            field.setAccessible(true);
            try {
                map.put(field.getName(), field.get(bean));
            } catch (Exception e) {
                logger.error(e.getMessage(), e);
            }
        }
        return map;
    }


    /**
     * 将map转换为bean，key和字段名的映射忽略大小写
     *
     * @param map
     * @param beanClass
     * @param ignore_   是否忽略下划线，用于将数据库中的字段映射到bean
     * @param <T>
     * @return
     */
    public static <T> T mapToBean(Map<String, Object> map, Class<T> beanClass, boolean ignore_) {
        T entity = null;
        Field[] declaredFields = beanClass.getDeclaredFields();
        try {
            entity = beanClass.newInstance();
            if (map == null || map.isEmpty()) {
                return entity;
            }
            T finalEntity = entity;
            map.forEach((key, value) -> {
                boolean machedField = false;
                for (int i = 0; i < declaredFields.length; i++) {
                    Field field = declaredFields[i];
                    String localKey = new String(key);
                    if (ignore_) {
                        localKey = localKey.replace("_", "");
                    }
                    if (declaredFields[i].getName().equalsIgnoreCase(localKey)) {
                        field.setAccessible(true); // 使私有字段也可以访问
                        try {
                            field.set(finalEntity, value);
                        } catch (Exception e) {
                            logger.error(e.getMessage(), e);
                        }
                        machedField = true;
                        break;
                    }
                }
                if (!machedField) {
                    logger.debug("类{}中没有定义属性{}，忽略", beanClass.getName(), key);
                }
            });
        } catch (Exception e) {
            logger.error(e.getMessage(), e);
        }
        return entity;
    }

    /**
     * 将object转换为bean对象，精确转换，字段大小写敏感
     *
     * @param object
     * @param beanClass
     * @param <T>
     * @return
     */
    public static <T> T objectTobean(Object object, Class<T> beanClass) {
        return JSON.parseObject(JSON.toJSONString(object), beanClass);
    }

    /**
     * 将对象bean的字段拷贝到类型为targetBeanClass的对象中
     *
     * @param bean
     * @param targetBeanClass
     * @param <T>
     * @return
     */
    public static <T> T beanCopy(Object bean, Class<T> targetBeanClass) {
        Map<String, Object> objectMap = beanToMap(bean);
        return mapToBean(objectMap, targetBeanClass, false);
    }

}
