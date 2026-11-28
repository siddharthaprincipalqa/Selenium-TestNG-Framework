package com.framework.tests;

import com.framework.data.JsonDataReader;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.testng.annotations.Test;


public class JsonReaderVerificationTest {
    private static final Logger LOG = LoggerFactory.getLogger(JsonReaderVerificationTest.class);
    @Test(groups = {"smoke", "regression"})
    public void shouldReadJsonData(){
        JsonArray records = JsonDataReader.readArray("testdata/sample-data.json");
        JsonObject firstRecord = records.get(0).getAsJsonObject();
        LOG.info(firstRecord.get("name").getAsString());
        LOG.info(firstRecord.get("quantity").getAsString());
        LOG.info(String.valueOf(firstRecord.get("address").getAsJsonObject()));
        JsonObject address = firstRecord.getAsJsonObject("address");
        LOG.info(address.get("Building").getAsString());
        LOG.info(address.get("Location").getAsString());
        LOG.info(address.get("City").getAsString());
        LOG.info(address.get("Pin").getAsString());
    }
}
