package com.crsc.uts.common;

import com.alibaba.fastjson.JSON;
import com.crsc.uts.bean.mp.DevResponse;
import com.crsc.uts.bean.mp.TokenResponse;
import com.crsc.uts.bean.robot.RobotResponse;
import com.crsc.uts.bean.robot.RobotToken;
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
import java.util.UUID;

import static com.crsc.uts.common.SignatureGenerator.generateSignature;

/**
 * @author chenliangming
 * @description 获取无人车平台接入token
 */
@Component
@EnableScheduling
@Slf4j
public class RobotRequestService {

    @Value("${uts-robot.accessKeyId}")
    private String accessKeyId;
    @Value("${uts-robot.accessKeySecret}")
    private String accessKeySecret;
    @Value("${uts-robot.baseUrl}")
    private String baseUrl;
    @Value("${uts-robot.getToken}")
    private String getToken;

    @Autowired
    private RestTemplate restTemplate;

    private static volatile String token = null;
    private static volatile String signatureNonce = null;

    /**
     * 定期获取token，周期：2小时
     */
    @Scheduled(fixedRate = DateTimeUtil.HOUR * 2)
    private void getAccessToken() {
        String nonce = UUID.randomUUID().toString();
        String timestamp = DateTimeUtil.dateTime(System.currentTimeMillis(), "yyyy-MM-dd'T'HH:mm:ssXXX");
        Map<String, String> params = new HashMap<>();
        params.put("accessKeyId", accessKeyId);
        params.put("signatureNonce", nonce);
        params.put("timestamp", timestamp);
        String signature = generateSignature(params, accessKeySecret);
        Map<String, String> tokenRequestParam = new HashMap<>();
        tokenRequestParam.put("signature", signature);
        tokenRequestParam.put("signatureNonce", nonce);
        tokenRequestParam.put("accessKeyId", accessKeyId);
        tokenRequestParam.put("timestamp", timestamp);
        String url = baseUrl + getToken;

        RobotResponse robotResponse = restTemplate.postForObject(url, tokenRequestParam, RobotResponse.class);
        if (robotResponse.getCode() == 200) {
            Object data = robotResponse.getData();
            RobotToken robotToken = BeanUtil.objectTobean(data, RobotToken.class);
            log.info("获取到机器人平台token：" + JSON.toJSONString(robotToken));
            token = robotToken.getAccessToken();
            signatureNonce = nonce;
        } else {
            log.error("获取机器人平台token失败，接口返回内容：" + JSON.toJSONString(robotResponse));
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
        headers.add("accessKeyId", accessKeyId);
        headers.add("timestamp", DateTimeUtil.dateTime(System.currentTimeMillis(), "yyyy-MM-dd'T'HH:mm:ssXXX"));
        headers.add("signatureNonce", signatureNonce);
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
        headers.add("accessKeyId", accessKeyId);
        headers.add("timestamp", DateTimeUtil.dateTime(System.currentTimeMillis(), "yyyy-MM-dd'T'HH:mm:ssXXX"));
        headers.add("signatureNonce", signatureNonce);
        HttpEntity<Object> httpEntity = new HttpEntity<>(requestBody, headers);
        String requestUrl = baseUrl + url;
        try {
            T result = restTemplate.postForObject(requestUrl, httpEntity, responseClass);
            log.info("调用远程接口：" + url + "的返回结果为：" + result);
            return result;
        } catch (RestClientException e) {
            log.error("调用远程接口失败：" + e);
            throw new RuntimeException(e);
        }
    }

    public <T> T put(Object requestBody, String url, Class<T> responseClass) {
        HttpHeaders headers = new HttpHeaders();
        headers.add("token", token);
        headers.add("accessKeyId", accessKeyId);
        headers.add("timestamp", DateTimeUtil.dateTime(System.currentTimeMillis(), "yyyy-MM-dd'T'HH:mm:ssXXX"));
        headers.add("signatureNonce", signatureNonce);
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
