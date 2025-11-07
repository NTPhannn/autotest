package com.doan.base;

import com.aventstack.extentreports.ExtentTest;
import com.aventstack.extentreports.Status;
import com.doan.framework.integrations.excel.ExcelUtils;
import com.doan.framework.integrations.jira.*;
import com.utils.ExtentManager;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.testng.Assert;

import java.util.Objects;

import static com.doan.framework.integrations.jira.JiraUtils.*;

public class TestUtils extends TestBase {

    private static String JIRA_URL  = "https://phanbvh.atlassian.net";
    public static void checkAndUpdate(WebDriver driver, Object actual, Object expected,
                                      Object[] testData, By locator, String sheetName, String excelPath) {

        int rowNum = testData.length > 4 && testData[4] != null ? (Integer) testData[4] : 1;
        String category = String.valueOf(testData[0]);
        String step = String.valueOf(testData[1]);
        String data = String.valueOf(testData[2]);
        String expect = String.valueOf(testData[3]);
        String num = String.valueOf(testData[4]);
        String id = sheetName + "-" + num;

        String actualStr = actual != null ? actual.toString().trim() : "null";
        ExtentTest test = ExtentManager.getTest();

        try {
            boolean isMatch = Objects.equals(actualStr, String.valueOf(expected).trim());

            if (isMatch) {
                ExcelUtils.setResult("Pass", rowNum, sheetName, "Ntphan", excelPath,"");
                test.log(Status.PASS, "Step passed: " + step +
                        "<br><b>Expected:</b> " + expect +
                        "<br><b>Actual:</b> " + actualStr);
                return;
            }


            String issueKey = bugMap.get(id);
            String jiraLink = "";

            if (issueKey != null) {
                System.out.println("Found existing bug in cache: " + issueKey + " → updating...");
                updateBug(driver, issueKey, testData, actualStr, locator);
                jiraLink = JIRA_URL + "/browse/" + issueKey;
            } else {
                System.out.println("Creating new bug for ID: " + id);
                issueKey = createBug(driver, testData, actualStr, locator, sheetName);
                if (issueKey != null) {
                    bugMap.put(id, issueKey);
                    saveBugMap();
                    jiraLink = JIRA_URL + "/browse/" + issueKey;
                }
            }

            test.log(Status.FAIL, "Step failed: <b>" + step + "</b>" +
                    "<br><b>Expected:</b> " + expect +
                    "<br><b>Actual:</b> " + actualStr +
                    "<br><b>Jira:</b> <a href='" + jiraLink + "' target='_blank'>" + jiraLink + "</a>");

            ExcelUtils.setResult("Fail", rowNum, sheetName, "Ntphan", excelPath, jiraLink);

        } catch (Exception e) {
            ExcelUtils.setResult("Error", rowNum, sheetName, "Ntphan", excelPath,"");
            test.log(Status.WARNING, "Lỗi khi kiểm tra step: " + step +
                    "<br><b>Chi tiết:</b> " + e.getMessage());
            e.printStackTrace();
        }
    }

}
