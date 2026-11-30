package com.framework.tests;

import com.framework.base.BaseTest;
import com.framework.config.ConfigReader;
import com.framework.data.JsonDataReader;
import com.framework.driver.DriverManager;
import com.framework.pages.LoginPage;
import com.google.gson.JsonObject;
import org.testng.annotations.Test;

public class LoginTest extends BaseTest {

    @Test
    public void loginToTheApplication(){
        JsonObject records = JsonDataReader.readObject("testdata/credentials.json");
        DriverManager.getDriver().get(ConfigReader.get("base.url"));
        LoginPage lp = new LoginPage(DriverManager.getDriver());
        lp.login(records.get("userName").getAsString(), records.get("password").getAsString());
    }
}
