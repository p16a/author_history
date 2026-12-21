package com.dhruv;

import org.json.JSONArray;
import org.json.JSONObject;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

public class authorHistory {
    static JSONObject getJson(String url) throws Exception {
        HttpClient client = HttpClient.newHttpClient();
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(url))
                .GET()
                .build();
        HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
        return new JSONObject(response.body());
    }
    static  String text (JSONObject obj, String key){
        if (obj.isNull(key)) return "";
        return obj.optString(key, "");
    }
    public static List<String> getAuthorHistory(String author) throws Exception{
        List<String> history = new ArrayList<>();
        String name  = URLEncoder.encode(author, StandardCharsets.UTF_8);
        JSONObject userResponse = getJson("https://jsonmock.hackerrank.com/api/article_users?username=" + name);
        JSONArray userData = userResponse.getJSONArray("data");

        if(userData != null && userData.length() > 0){
            String about = text(userData.getJSONObject(0), "about");
            if(!about.isEmpty()){
                history.add(about);
            }
        }
        int page = 1;
        int totalPages = 1;
        while(page <= totalPages){
            JSONObject response = getJson("https://jsonmock.hackerrank.com/api/articles?author=" + name + "&page=" + page);
            totalPages = response.optInt("total_pages", 1);

            JSONArray articles = response.getJSONArray("data");
            if(articles != null){
                for (int i=0; i < articles.length(); i++){
                    JSONObject article = articles.getJSONObject(i);
                    String title = text(article, "title");
                    if(title.isEmpty()){
                        title = text(article, "story_title");
                    }
                    if(!title.isEmpty()) {
                        history.add(title);
                    }
                    }
                }
            page++;
            }
        return history;
    }
    public static void main(String[] args) throws Exception {
      System.out.println(getAuthorHistory("epaga"));
        }
    }


