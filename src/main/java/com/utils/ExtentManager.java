package com.utils;

import com.aventstack.extentreports.ExtentReports;
import com.aventstack.extentreports.ExtentTest;
import com.aventstack.extentreports.reporter.ExtentSparkReporter;
import com.aventstack.extentreports.reporter.configuration.Theme;

public class ExtentManager {
    private static final ThreadLocal<ExtentReports> extentThread = new ThreadLocal<>();
    private static final ThreadLocal<ExtentTest> testThread = new ThreadLocal<>();

    // Singleton ExtentReports
    public synchronized static ExtentReports getInstance(String testClassName) {
        String reportDir = System.getProperty("user.dir") + "/reports/";
        String reportPath = reportDir + testClassName + "_Report.html";

        ExtentSparkReporter sparkReporter = new ExtentSparkReporter(reportPath);
        sparkReporter.config().setDocumentTitle("Automation Test Report - " + testClassName);
        sparkReporter.config().setReportName("Execution Summary for " + testClassName);
        sparkReporter.config().setTheme(Theme.STANDARD);

        ExtentReports extent = new ExtentReports();
        extent.attachReporter(sparkReporter);
        extent.setSystemInfo("Project", "Garage Management System");
        extent.setSystemInfo("Tester", "Phan Nguyen");
        extent.setSystemInfo("Environment", "Localhost");

        extentThread.set(extent);
        return extent;
    }

    public static ExtentReports getExtent() {
        return extentThread.get();
    }

    public static ExtentTest createTest(String testName) {
        ExtentTest test = getExtent().createTest(testName);
        testThread.set(test);
        return test;
    }

    // Thiết lập ExtentTest (cho từng method)
    public static void setTest(ExtentTest extentTest) {
        testThread.set(extentTest);
    }

    public static ExtentTest getTest() {
        return testThread.get();
    }

    // Dọn dẹp
    public static void unload() {
        testThread.remove();
        extentThread.remove();
    }
}

