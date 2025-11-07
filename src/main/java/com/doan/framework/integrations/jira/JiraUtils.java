package com.doan.framework.integrations.jira;


import com.doan.framework.integrations.excel.ExcelUtils;
import io.restassured.RestAssured;
import io.restassured.http.ContentType;
import io.restassured.response.Response;
import org.json.JSONArray;
import org.json.JSONObject;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import com.utils.ScreenshotUtil;
import com.aventstack.extentreports.ExtentTest;
import com.aventstack.extentreports.Status;
import io.restassured.RestAssured;
import io.restassured.http.ContentType;
import io.restassured.response.Response;
import org.json.JSONArray;
import org.json.JSONObject;
import org.openqa.selenium.*;
import java.io.*;
import java.net.*;
import java.nio.file.Files;
import java.util.*;
import java.util.function.Function;
import java.io.*;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.Base64;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Function;

import static com.utils.ScreenshotUtil.captureElementScreenshot;


public class JiraUtils extends ExcelUtils {

    // ⚙️ Cấu hình Jira
    private static String JIRA_URL  = "https://phanbvh.atlassian.net"; // Ví dụ: https://tienvt.atlassian.net
    private static String  JIRA_EMAIL= "phanbvh@gmail.com"; // email đăng ký Jira
    private static String JIRA_API_TOKEN= "";
    private static String JIRA_PROJECT_KEY = "MBA";
    private static final String BUG_MAP_FILE = "bug_map.json";
    public static Map<String, String> bugMap = new HashMap<>();
       static {
        loadBugMap();
    }

    public static void loadBugMap() {
        File file = new File(BUG_MAP_FILE);
        if (!file.exists()) {
            System.out.println("⚠️ Bug map file not found, starting with empty map.");
            return;
        }

        StringBuilder jsonContent = new StringBuilder();
        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = reader.readLine()) != null) {
                jsonContent.append(line);
            }

            JSONObject obj = new JSONObject(jsonContent.toString());
            for (String key : obj.keySet()) {
                bugMap.put(key, obj.getString(key));
            }
            System.out.println("✅ Loaded existing bug map (" + bugMap.size() + " entries)");

        } catch (Exception e) {
            System.err.println("❌ Error loading bug map: " + e.getMessage());
            e.printStackTrace();
        }
    }

    public static void saveBugMap() {
        try (FileWriter writer = new FileWriter(BUG_MAP_FILE)) {
            JSONObject obj = new JSONObject(bugMap);
            writer.write(obj.toString(2));
            System.out.println("💾 Saved bug map with " + bugMap.size() + " entries");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
    public static String createBug(WebDriver driver, Object[] testData, String actual, By locator, String sheetName) {
        String issueKey = null;
        try {
            String category = String.valueOf(testData[0]);
            String step = String.valueOf(testData[1]);
            String data = String.valueOf(testData[2]);
            String expect = String.valueOf(testData[3]);
            String id = sheetName + "-" + testData[4];

            String auth = Base64.getEncoder().encodeToString((JIRA_EMAIL + ":" + JIRA_API_TOKEN).getBytes());
            String safeSummary = id;

            Function<String, String> red = label ->
                    "{\"type\":\"paragraph\",\"content\":[{\"type\":\"text\",\"text\":\"" + label +
                            "\",\"marks\":[{\"type\":\"textColor\",\"attrs\":{\"color\":\"#FF0000\"}}]}]},";

            StringBuilder bodyContent = new StringBuilder();
            bodyContent.append(red.apply("Steps:")).append(toParagraph(step));
            bodyContent.append(red.apply("Data:")).append(toParagraph(data));
            bodyContent.append(red.apply("Expected:")).append(toParagraph(expect));
            bodyContent.append(red.apply("Actual:")).append(toParagraph(actual));

            String body = "{ \"fields\": { " +
                    "\"project\": { \"key\": \"" + JIRA_PROJECT_KEY + "\" }, " +
                    "\"summary\": \"" + safeSummary + "\", " +
                    "\"description\": { \"type\": \"doc\", \"version\": 1, \"content\": [ " + trimComma(bodyContent.toString()) + " ] }, " +
                    "\"issuetype\": { \"name\": \"Bug\" } } }";

            Response response = RestAssured.given()
                    .relaxedHTTPSValidation()
                    .baseUri(JIRA_URL)
                    .header("Authorization", "Basic " + auth)
                    .contentType(ContentType.JSON)
                    .body(body)
                    .post("/rest/api/3/issue");

            if (response.getStatusCode() == 201) {
                issueKey = response.jsonPath().getString("key");
                System.out.println("✅ Created bug: " + issueKey);

                // 📸 Chụp ảnh và upload
                String screenshotPath;
                if (locator != null) {
                    screenshotPath = captureElementScreenshot(driver, locator, "bug_highlight.png");
                } else {
                    screenshotPath = captureFullScreenshot(driver, "bug_full.png");
                }
                uploadAttachment(issueKey, screenshotPath, auth);

            } else {
                System.err.println("❌ Jira create bug failed: " + response.getBody().asString());
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
        return issueKey;
    }

    public static void updateBug(WebDriver driver, String issueKey, Object[] testData, String actual, By locator) {
        try {
            String step = String.valueOf(testData[1]);
            String data = String.valueOf(testData[2]);
            String expect = String.valueOf(testData[3]);
            String auth = Base64.getEncoder().encodeToString((JIRA_EMAIL + ":" + JIRA_API_TOKEN).getBytes());

            Function<String, String> red = label ->
                    "{\"type\":\"paragraph\",\"content\":[{\"type\":\"text\",\"text\":\"" + label +
                            "\",\"marks\":[{\"type\":\"textColor\",\"attrs\":{\"color\":\"#FF0000\"}}]}]},";

            StringBuilder desc = new StringBuilder();
            desc.append(red.apply("Steps:")).append(toParagraph(step));
            desc.append(red.apply("Data:")).append(toParagraph(data));
            desc.append(red.apply("Expected:")).append(toParagraph(expect));
            desc.append(red.apply("Actual:")).append(toParagraph(actual));

            String body = "{ \"fields\": { " +
                    "\"description\": { \"type\": \"doc\", \"version\": 1, \"content\": [ " + trimComma(desc.toString()) + " ] } } }";

            Response res = RestAssured.given()
                    .relaxedHTTPSValidation()
                    .baseUri(JIRA_URL)
                    .header("Authorization", "Basic " + auth)
                    .contentType(ContentType.JSON)
                    .body(body)
                    .put("/rest/api/3/issue/" + issueKey);

            if (res.getStatusCode() == 204) {
                System.out.println("🔁 Bug updated: " + issueKey);

                // 🔹 Xóa attachment cũ nếu có
                deleteOldAttachment(issueKey, locator != null ? "bug_highlight.png" : "bug_full.png", auth);

                // 📸 Chụp ảnh và upload
                String screenshotPath;
                if (locator != null) {
                    screenshotPath = captureElementScreenshot(driver, locator, "bug_highlight.png");
                } else {
                    screenshotPath = captureFullScreenshot(driver, "bug_full.png");
                }
                uploadAttachment(issueKey, screenshotPath, auth);

                addComment(issueKey, "🔄 Step failed again with new actual: " + actual, auth);

            } else {
                System.err.println("❌ Update bug failed: " + res.getBody().asString());
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // Hàm xóa attachment cũ theo tên
    public static void deleteOldAttachment(String issueKey, String fileName, String auth) {
        try {
            Response res = RestAssured.given()
                    .relaxedHTTPSValidation()
                    .baseUri(JIRA_URL)
                    .header("Authorization", "Basic " + auth)
                    .header("Accept", "application/json")
                    .get("/rest/api/3/issue/" + issueKey + "?fields=attachment");

            if (res.getStatusCode() == 200) {
                List<Map<String, Object>> attachments = res.jsonPath().getList("fields.attachment");
                for (Map<String, Object> attach : attachments) {
                    String name = (String) attach.get("filename");
                    String id = (String) attach.get("id");
                    if (name.equals(fileName)) {
                        RestAssured.given()
                                .relaxedHTTPSValidation()
                                .baseUri(JIRA_URL)
                                .header("Authorization", "Basic " + auth)
                                .delete("/rest/api/3/attachment/" + id);
                        System.out.println("🗑️ Deleted old attachment: " + fileName);
                    }
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // 📸 Chụp full màn hình
    public static String captureFullScreenshot(WebDriver driver, String fileName) throws Exception {
        File screenshot = ((TakesScreenshot) driver).getScreenshotAs(OutputType.FILE);
        File dest = new File(fileName);
        org.openqa.selenium.io.FileHandler.copy(screenshot, dest);
        return dest.getAbsolutePath();
    }

    // 📎 Upload attachment lên Jira
    public static void uploadAttachment(String issueKey, String filePath, String auth) {
        try {
            File file = new File(filePath);
            Response attachRes = RestAssured.given()
                    .relaxedHTTPSValidation()
                    .baseUri(JIRA_URL)
                    .header("Authorization", "Basic " + auth)
                    .header("X-Atlassian-Token", "no-check")
                    .multiPart("file", file)
                    .post("/rest/api/3/issue/" + issueKey + "/attachments");

            if (attachRes.statusCode() == 200) {
                System.out.println("📎 Screenshot attached to bug " + issueKey);
            } else {
                System.err.println("⚠️ Failed to attach screenshot. Response: " + attachRes.getBody().asString());
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // ====== 🔹 Helper ======

    public static void addComment(String issueKey, String text, String auth) {
        String comment = "{ \"body\": \"" + text.replace("\"", "\\\"") + "\" }";
        RestAssured.given()
                .relaxedHTTPSValidation()
                .baseUri(JIRA_URL)
                .header("Authorization", "Basic " + auth)
                .contentType(ContentType.JSON)
                .body(comment)
                .post("/rest/api/3/issue/" + issueKey + "/comment");
    }

    public static String toParagraph(String text) {
        StringBuilder sb = new StringBuilder();
        for (String line : text.split("\\r?\\n")) {
            sb.append("{\"type\":\"paragraph\",\"content\":[{\"type\":\"text\",\"text\":\"")
                    .append(line.replace("\"", "\\\""))
                    .append("\"}]},");

        }
        return sb.toString();
    }

    private static String trimComma(String s) {
        if (s.endsWith(",")) return s.substring(0, s.length() - 1);
        return s;
    }
}
