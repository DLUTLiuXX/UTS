package com.crsc.uts.common;

import com.alibaba.fastjson.JSON;
import com.crsc.uts.bean.mp.DevResponse;
import com.crsc.uts.bean.mp.TokenResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.util.MultiValueMap;
import org.springframework.util.StringUtils;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;

import java.util.HashMap;
import java.util.Map;

/**
 * @author chenliangming
 * @description 获取无人车(大车)平台http请求工具类
 */
@Component
@EnableScheduling
@Slf4j
public class DeviceRequestService {

    @Value("${uts-device.userName}")
    private String userName;

    @Value("${uts-device.password}")
    private String password;

    @Value("${uts-device.baseUrl}")
    private String baseUrl;

    @Value("${uts-device.getToken}")
    private String getToken;

    @Autowired
    private RestTemplate restTemplate;

    private static volatile String token = null;


    /**
     * 定期获取token，周期：2小时
     */
    @Scheduled(fixedRate = DateTimeUtil.HOUR * 2)
    private void getAccessToken() {
        String url = baseUrl + getToken + "?userName=" + userName + "&password=" + password;
        DevResponse devResponse = restTemplate.getForObject(url, DevResponse.class);
        if (devResponse.getStatus()) {
            log.info("获取到设备平台的token信息：" + JSON.toJSONString(devResponse.getData()));
            TokenResponse tokenResponse = BeanUtil.objectTobean(devResponse.getData(), TokenResponse.class);
            if (StringUtils.hasText(tokenResponse.getToken())) {
                token = tokenResponse.getToken();
            }
        } else {
            log.error("获取设备平台token失败：" + JSON.toJSONString(devResponse));
        }
    }

    public <T> T get(String url, Map<String, ?> uriVariables, Class<T> responseClass) {
        String requestUrl = baseUrl + url;

        if (uriVariables != null && !uriVariables.isEmpty()) {
            requestUrl += "?";
            for (String key : uriVariables.keySet()) {
                Object value = uriVariables.get(key);
                requestUrl += (key + "=" + value.toString() + "&");
            }
            requestUrl = requestUrl.substring(0, requestUrl.length() - 1);
        }
        HttpHeaders headers = new HttpHeaders();
        headers.add("token", token);
        // 封装请求头
        HttpEntity<MultiValueMap<String, Object>> requestEntity = new HttpEntity<>(headers);
        try {
            ResponseEntity<T> responseEntity = restTemplate.exchange(requestUrl, HttpMethod.GET, requestEntity, responseClass, uriVariables);
            T result = responseEntity.getBody();
            log.debug("调用远程接口：" + requestUrl + "的返回结果为：" + JSON.toJSONString(result));
            return result;
        } catch (RestClientException e) {
            log.error("调用远程接口失败：" + e);
            throw new RuntimeException(e);
        }
    }

    public <T> T post(Object requestBody, String url, Class<T> responseClass) {
        HttpHeaders headers = new HttpHeaders();
        headers.add("token", token);
        HttpEntity<Object> httpEntity = new HttpEntity<>(requestBody, headers);
        String requestUrl = baseUrl + url;
        try {
            T result = restTemplate.postForObject(requestUrl, httpEntity, responseClass);
            log.debug("调用远程接口：" + url + "的返回结果为：" + result);
            return result;
        } catch (RestClientException e) {
            log.error("调用远程接口失败：" + e);
            throw new RuntimeException(e);
        }
    }

    public <T> T put(Object requestBody, String url, Class<T> responseClass) {
        HttpHeaders headers = new HttpHeaders();
        headers.add("token", token);
        HttpEntity<Object> httpEntity = new HttpEntity<>(requestBody, headers);
        String requestUrl = baseUrl + url;
        try {
            ResponseEntity<T> responseEntity = restTemplate.exchange(requestUrl, HttpMethod.PUT, httpEntity, responseClass, new HashMap<>());
            log.info("调用远程接口：" + url + "的返回结果为：" + responseEntity.getBody());
            return responseEntity.getBody();
        } catch (RestClientException e) {
            log.error("调用远程接口失败：" + e);
            throw new RuntimeException(e);
        }
    }

}
