package com.doan.base;

import com.aventstack.extentreports.ExtentReports;
import com.aventstack.extentreports.ExtentTest;
import com.utils.ExtentManager;
import org.testng.ITestResult;
import org.testng.annotations.*;

import java.lang.reflect.Method;

public class TestBase {
    protected ExtentReports extent;

    @BeforeClass
    public void setupReport() {
        String className = this.getClass().getSimpleName();
        extent = ExtentManager.getInstance(className);
    }

    @BeforeMethod
    public void startTest(Method method) {
        ExtentManager.createTest(method.getName());
    }

    @AfterMethod
    public void tearDownTest(ITestResult result) {
        ExtentTest test = ExtentManager.getTest();
        if (test != null) {
            switch (result.getStatus()) {
                case ITestResult.FAILURE:
                    test.fail("Test Failed: " + result.getThrowable());
                    break;
//                case ITestResult.SUCCESS:
//                    test.pass("Test Completed");
//                    break;
                case ITestResult.SKIP:
                    test.skip("Test Skipped: " + result.getThrowable());
                    break;
            }
        } else {
            System.out.println("Warning: ExtentTest was null for " + result.getName());
        }
    }

    @AfterClass
    public void flushReport() {
        if (extent != null) {
            extent.flush();
        }
        ExtentManager.unload();
    }
}

//    @AfterClass
//    public void flushReport() {
//        if (extent != null) {
//            extent.flush();
//        }
//        ExtentManager.unload();
//    }


//    public ExtentTest getTest() {
//        return ExtentManager.getTest();
//    }


//    public String captureScreenshot(String fileName) {
//        try {
//            File srcFile = ((TakesScreenshot) driver).getScreenshotAs(OutputType.FILE);
//
//            // Tạo thư mục screenshots nếu chưa có
//            Files.createDirectories(Paths.get("screenshots"));
//
//            String destPath = "screenshots/" + fileName;
//            File destFile = new File(destPath);
//
//            Files.copy(srcFile.toPath(), destFile.toPath());
//
//            System.out.println("Screenshot saved at: " + destFile.getAbsolutePath());
//            return destFile.getAbsolutePath();
//
//        } catch (IOException e) {
//            e.printStackTrace();
//            return null;
//        }
//    }