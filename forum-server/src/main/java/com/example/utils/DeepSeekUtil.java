package com.example.utils;

import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONArray;
import cn.hutool.http.HttpRequest;
import cn.hutool.http.HttpResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
public class DeepSeekUtil {

    private static final String API_URL = "https://api.deepseek.com/v1/chat/completions";

    @Value("${deepseek.api-key:}")
    private String apiKey;

    public String summarize(String title, String content) {
        // 构建请求体
        JSONObject requestBody = new JSONObject();
        requestBody.set("model", "deepseek-chat");

        JSONArray messages = new JSONArray();
        messages.add(new JSONObject()
                .set("role", "system")
                .set("content", "你是一个论坛助手，请用一句话总结以下帖子的核心内容。"));
        messages.add(new JSONObject()
                .set("role", "user")
                .set("content", "标题：" + title + "\n内容：" + content));

        requestBody.set("messages", messages);
        requestBody.set("max_tokens", 200);

        // 发送请求
        HttpResponse response = HttpRequest.post(API_URL)
                .header("Authorization", "Bearer " + apiKey)
                .header("Content-Type", "application/json")
                .body(requestBody.toString())
                .timeout(15000)
                .execute();

        // 解析响应
        JSONObject json = new JSONObject(response.body());
        return json.getJSONArray("choices")
                .getJSONObject(0)
                .getJSONObject("message")
                .getStr("content");
    }
}
