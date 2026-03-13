package com.crsc.uts.common;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.security.InvalidKeyException;
import java.security.NoSuchAlgorithmException;
import java.util.*;
import java.util.stream.Collectors;
import java.util.Base64;

public class SignatureGenerator {

    /**
     * 生成签名
     *
     * @param params          参数映射表
     * @param accessKeySecret 用户的访问密钥
     * @return Base64编码的签名值
     */
    public static String generateSignature(Map<String, String> params, String accessKeySecret) {
        try {
            // 步骤1: 参数排序与拼接
            String sortedQueryString = sortAndConcatParams(params);

            // 步骤2: 准备HMAC密钥 (accessKeySecret + "&")
            String hmacKey = accessKeySecret + "&";

            // 步骤3: 计算HMAC-SHA1
            byte[] hmacBytes = calculateHMACSHA1(sortedQueryString, hmacKey);

            // 步骤4: Base64编码
            String signature = Base64.getEncoder().encodeToString(hmacBytes);
            return signature;

        } catch (Exception e) {
            throw new RuntimeException("生成签名失败", e);
        }
    }

    /**
     * 将参数按ASCII字典序排序并拼接成字符串
     * 格式: key1=value1&key2=value2
     */
    private static String sortAndConcatParams(Map<String, String> params) {
        return params.entrySet().stream()
                .sorted(Map.Entry.comparingByKey()) // 按Key的ASCII字典序排序
                .map(entry -> entry.getKey() + "=" + entry.getValue()) // 格式化为key=value
                .collect(Collectors.joining("&")); // 用&连接
    }

    /**
     * 计算HMAC-SHA1哈希值
     */
    private static byte[] calculateHMACSHA1(String data, String key)
            throws NoSuchAlgorithmException, InvalidKeyException {
        SecretKeySpec secretKey = new SecretKeySpec(key.getBytes(), "HmacSHA1");
        Mac mac = Mac.getInstance("HmacSHA1");
        mac.init(secretKey);
        return mac.doFinal(data.getBytes());
    }

    public static void main(String[] args) {
        String signatureNonce = UUID.randomUUID().toString();
        String accessKeyId = "adReJMxqydi9H0YO";
        String timestamp = DateTimeUtil.dateTime(System.currentTimeMillis(), "yyyy-MM-dd'T'HH:mm:ssXXX");
        // 示例参数（基于您提供的说明）
        Map<String, String> params = new HashMap<>();
        params.put("accessKeyId", accessKeyId);
        params.put("signatureNonce", signatureNonce);
        params.put("timestamp", timestamp);

        String accessKeySecret = "pnrIvWWrtDonwxKuhyE1vYMxw6GXiWHq";

        String signature = generateSignature(params, accessKeySecret);
        System.out.println("signature: " + signature);
        System.out.println("signatureNonce: " + signatureNonce);
        System.out.println("accessKeyId: " + accessKeyId);
        System.out.println("timestamp: " + timestamp);

    }

}