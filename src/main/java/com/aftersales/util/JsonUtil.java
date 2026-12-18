package com.aftersales.util;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.reflect.TypeToken;

import java.lang.reflect.Type;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

public class JsonUtil {

    private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private static final Gson GSON = new GsonBuilder()
            .registerTypeAdapter(LocalDateTime.class,
                    new com.google.gson.JsonSerializer<LocalDateTime>() {
                        @Override
                        public com.google.gson.JsonElement serialize(LocalDateTime t, Type type, com.google.gson.JsonSerializationContext ctx) {
                            return new com.google.gson.JsonPrimitive(t.format(FMT));
                        }
                    })
            .registerTypeAdapter(LocalDateTime.class,
                    new com.google.gson.JsonDeserializer<LocalDateTime>() {
                        @Override
                        public LocalDateTime deserialize(com.google.gson.JsonElement je, Type type, com.google.gson.JsonDeserializationContext ctx) {
                            String s = je.getAsString();
                            if (s == null || s.isEmpty()) return null;
                            return LocalDateTime.parse(s, FMT);
                        }
                    })
            .create();

    public static String toJson(Object obj) {
        return GSON.toJson(obj);
    }

    public static <T> T fromJson(String json, Class<T> clazz) {
        return GSON.fromJson(json, clazz);
    }

    public static <T> List<T> fromJsonList(String json, Class<T> clazz) {
        Type type = TypeToken.getParameterized(List.class, clazz).getType();
        return GSON.fromJson(json, type);
    }
}