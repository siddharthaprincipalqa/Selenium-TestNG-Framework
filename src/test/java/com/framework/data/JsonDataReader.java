package com.framework.data;

import com.google.gson.*;

import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;

public final class JsonDataReader {
    private static final Gson GSON = new Gson();
    private JsonDataReader(){};
    public static JsonElement read(String resourcePath){
        try(InputStream input = JsonDataReader
                    .class
                    .getClassLoader()
                    .getResourceAsStream(resourcePath)){
            if(input == null){
                throw new IllegalArgumentException("JSON resource not found: " + resourcePath);
            }
            JsonElement data = JsonParser.parseReader(new InputStreamReader(input, StandardCharsets.UTF_8));
            if(data == null){
                throw new IllegalArgumentException("JSON resource contains no data: " + resourcePath);
            }
            return data;
        }catch (IOException | JsonParseException e){
            throw new IllegalStateException("Unable to read JSON resource: " + resourcePath, e);
        }
    }
    public static JsonObject readObject(String resourcePath){
        return read(resourcePath).getAsJsonObject();
    }

    public static JsonArray readArray(String resourcePath){
        return read(resourcePath).getAsJsonArray();
    }
}
