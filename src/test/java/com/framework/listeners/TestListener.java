package com.framework.listeners;

import com.framework.utils.ScreenshotUtils;
import io.qameta.allure.Allure;
import io.qameta.allure.AttachmentOptions;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.testng.ITestListener;
import org.testng.ITestResult;

import java.io.ByteArrayInputStream;

public class TestListener implements ITestListener {
    private static final Logger LOG = LoggerFactory.getLogger(TestListener.class);
    @Override
    public void onTestFailure(ITestResult result){
        try{
            Allure.attachment("Failure - "+result.getName(),
                    "image/png",
                    new ByteArrayInputStream(ScreenshotUtils.capture()),
                    AttachmentOptions.withFileExtension(".png"));
        }catch(RuntimeException e){
            LOG.warn("Unable to capture failure screenshot", e);
        }
    }
}
