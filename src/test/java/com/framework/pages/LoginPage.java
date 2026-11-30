package com.framework.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

public class LoginPage extends BasePage{
    private final By usernameInput = By.id("user-name");
    private final By passwordInput = By.id("password");
    private final By loginButton = By.id("login-button");
    public LoginPage(WebDriver driver){
        super(driver);
    }
    public void login(String username, String password){
        type(usernameInput, username);
        type(passwordInput, password);
        click(loginButton);
    }
}
