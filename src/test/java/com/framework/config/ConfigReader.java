package com.framework.config;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

public final class ConfigReader {
    private static final Properties CONFIG = new Properties();
    private static final Logger LOG = LoggerFactory.getLogger(ConfigReader.class);
    static{
        try (InputStream input = ConfigReader
                .class
                .getClassLoader()
                .getResourceAsStream("config.properties")){
            if(input == null){
                throw new IllegalStateException("config.properties not found");
            }
            CONFIG.load(input);
            LOG.info("CONFIG is loaded {}",CONFIG);
        }catch (IOException e){
            throw new IllegalStateException("unable to load: "+e);
        }
    }
    private ConfigReader(){}
    public static String get(String key){
        String value = System.getProperty(key);
        if(value==null){
            value = CONFIG.getProperty(key);
        }
        if(value==null || value.isBlank()){
            throw new IllegalArgumentException("Missing value: "+key);
        }
        LOG.info("value is {}",value);
        return value.trim();
    }
}
