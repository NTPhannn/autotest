package com.doan.pages;

import org.openqa.selenium.*;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.Select;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.text.PDFTextStripper;
import java.io.File;
import java.io.IOException;
import java.sql.*;
import java.time.Duration;
import java.util.*;
import java.util.NoSuchElementException;

public class GatePassPage extends BasePage {
    private WebDriver driver;
    private WebDriverWait wait;
    private By addBtn= By.xpath("//img[@src='http://localhost/garage/public/img/icons/plus Button.png']");
    private By name=By.xpath("//input[@id='name']");
    private By branch=By.xpath("select[name='branch']");
    private By manufacturer=By.xpath("//select[@id='p_type']");
    private By price=By.xpath("//input[@id='price']");
    private By unit=By.xpath("//select[@name='unit']");
    private By supplier=By.xpath("//select[@id='pro_sup_id']");
    private By submit=By.xpath("//button[normalize-space()='SUBMIT']");
    private static final String DB_URL = "jdbc:mysql://localhost:3306/gara";
    private static final String DB_USER = "root";
    private static final String DB_PASS = "";
    private static Connection conn = null;
    private static final String DOWNLOAD_DIR = "D:\\downloads";
    public GatePassPage(WebDriver driver){
        super(driver);
        this.driver=driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(10));
    }
   public Object select(By locator) {
        WebElement selectElement = driver.findElement(locator);
        Select select = new Select(selectElement);
        List<WebElement> options = select.getOptions();
        options.removeIf(option -> option.getAttribute("value").trim().isEmpty());

        if (options.isEmpty()) {
            System.out.println("No options with non-empty value found!");
            return null;
        }
        Random rand = new Random();
        int randomIndex = rand.nextInt(options.size());
        WebElement randomOption = options.get(randomIndex);

        select.selectByValue(randomOption.getAttribute("value"));

        String selectedText = select.getFirstSelectedOption().getText().trim();

        boolean isDisplayedCorrectly = selectedText.equals(randomOption.getText().trim());

        String fontWeight = randomOption.getCssValue("font-weight");
        boolean isBold = fontWeight.equals("bold") || fontWeight.equals("400");
        if (isDisplayedCorrectly && isBold) {
            return true;
        } else {
            return selectedText + " | bold=" + isBold;
        }
    }

    public void selectOptionByText(WebDriver driver, By by, String optionText) {
        Select dropdown = new Select(driver.findElement(by));
        dropdown.selectByVisibleText(optionText);
    }
    public List<String> clickPanel(WebDriver driver, String panelName, int numberOfChecks) {
        List<String> clickedIds = new ArrayList<>();

        try {
            String target = panelName.trim().toLowerCase();
            List<WebElement> panels = driver.findElements(By.xpath("//a"));
            WebElement matchedPanel = null;

            for (WebElement panel : panels) {
                String text = panel.getText().trim().toLowerCase();
                if (text.contains(target)) {
                    matchedPanel = panel;
                    break;
                }
            }

            if (matchedPanel == null) {
                System.err.println("Không tìm thấy panel gần giống: '" + panelName + "'");
                return clickedIds;
            }

            matchedPanel.click();
            System.out.println("Đã click panel: " + matchedPanel.getText().trim());
            WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));
            wait.until(ExpectedConditions.visibilityOfElementLocated(By.cssSelector("table.table tbody")));
            List<WebElement> checkboxes = driver.findElements(By.cssSelector("input.check_pt"));

            if (checkboxes.isEmpty()) {
                System.err.println("Không tìm thấy ô checkbox nào trong bảng!");
                return clickedIds;
            }
            int total = checkboxes.size();
            if (numberOfChecks > total) numberOfChecks = total;

            List<Integer> indices = new ArrayList<>();
            for (int i = 0; i < total; i++) indices.add(i);
            Collections.shuffle(indices);

            for (int i = 0; i < numberOfChecks; i++) {
                WebElement checkbox = checkboxes.get(indices.get(i));
                ((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView({block:'center'});", checkbox);
                Thread.sleep(200);

                // Dùng JS click để tránh lỗi “not interactable”
                ((JavascriptExecutor) driver).executeScript("arguments[0].click();", checkbox);

                String checkId = checkbox.getAttribute("check_id");
                if (checkId != null && !checkId.isEmpty()) {
                    clickedIds.add(checkId);
                    System.out.println("Clicked checkbox ID: " + checkId);
                }
            }

            System.out.println("Tổng số checkbox đã click: " + clickedIds.size());

        } catch (TimeoutException e) {
            System.err.println("Hết thời gian chờ bảng hiển thị sau khi click panel!");
        } catch (Exception e) {
            System.err.println("Lỗi khi click panel và chọn checkbox: " + e.getMessage());
        }

        return clickedIds;
    }


    public List<String> getServiceIds(WebDriver driver) {
        List<String> serviceIds = new ArrayList<>();
        List<WebElement> parentBlocks = driver.findElements(By.cssSelector(".obs_point_data"));

        for (WebElement block : parentBlocks) {
            List<WebElement> tdElements = block.findElements(By.cssSelector("td.text-center"));

            for (WebElement td : tdElements) {
                try {
                    WebElement icon = td.findElement(By.cssSelector("i.delete"));
                    String serviceId = icon.getAttribute("service_id");
                    if (serviceId != null && !serviceId.isEmpty()) {
                        serviceIds.add(serviceId.trim());
                    }
                } catch (NoSuchElementException e) {
                }
            }
        }

        return serviceIds;
    }

    public String selectProduct(WebDriver driver, int quantityValue) {
        try {
            WebElement row = driver.findElement(By.cssSelector("tr.obs_point_data"));
            WebElement td4 = row.findElement(By.xpath("./td[4]"));
            Select dropdown = new Select(td4.findElement(By.tagName("select")));
            List<WebElement> options = dropdown.getOptions();
            int startIndex = 0;
            if (options.get(0).getText().toLowerCase().contains("select")) startIndex = 1;
            int randomIndex = new Random().nextInt(options.size() - startIndex) + startIndex;
            dropdown.selectByIndex(randomIndex);
            WebElement td6 = row.findElement(By.xpath("./td[6]//input"));
            td6.clear();
            td6.sendKeys(String.valueOf(quantityValue));
            Thread.sleep(800);
            Thread.sleep(500);
            WebElement td7 = row.findElement(By.xpath("./td[7]"));
            String totalPrice = td7.getText().trim();

            System.out.println("Đã chọn option và quantity. Tổng tiền: " + totalPrice);
            return totalPrice;

        } catch (NoSuchElementException e) {
            return "Không tìm thấy phần tử: " + e.getMessage();
        } catch (Exception e) {
            return "Lỗi không xác định: " + e.getMessage();
        }
    }

    public void selectOption(WebDriver driver, String optionName) {
        try {
            WebElement table = driver.findElement(By.cssSelector("table#tbd.obs_point_data"));
            WebElement firstRow = table.findElement(By.xpath(".//tbody/tr[1]"));
            WebElement selectCell = firstRow.findElement(By.xpath("./td[4]//select"));
            WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(5));
            wait.until(ExpectedConditions.elementToBeClickable(selectCell));
            ((JavascriptExecutor) driver).executeScript(
                    "arguments[0].scrollIntoView({behavior:'smooth', block:'center'});", selectCell
            );

            Select dropdown = new Select(selectCell);
            dropdown.selectByVisibleText(optionName);

            System.out.println("Đã chọn option: " + optionName);

        } catch (NoSuchElementException e) {
            System.out.println("Không tìm thấy phần tử trong bảng hoặc option không tồn tại: " + e.getMessage());
        } catch (Exception e) {
            System.out.println("Lỗi khi chọn option: " + e.getMessage());
        }
    }
    public void selectByValue(WebDriver driver, String value) {
        try {
            WebElement selectElement = driver.findElement(By.cssSelector("select.paymentStatusSelect"));
            Select dropdown = new Select(selectElement);
            dropdown.selectByValue(value);

            System.out.println("Đã chọn option có value = " + value);
        } catch (NoSuchElementException e) {
            System.err.println("Không tìm thấy option có value = " + value);
        } catch (Exception e) {
            System.err.println("Lỗi khi chọn option: " + e.getMessage());
        }
    }
    public void selectVehicle(WebDriver driver) {
        try {
            WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(5));

            // Tìm phần tử select
            WebElement selectElement = wait.until(ExpectedConditions.elementToBeClickable(By.id("vhi")));

            // Tạo đối tượng Select
            Select dropdown = new Select(selectElement);

            // Kiểm tra có ít nhất 2 option không
            List<WebElement> options = dropdown.getOptions();
            if (options.size() > 1) {
                dropdown.selectByIndex(1); // chọn option thứ 2
                System.out.println("✅ Đã chọn option: " + options.get(1).getText().trim());
            } else {
                System.out.println("⚠️ Không có option thứ 2 để chọn.");
            }

        } catch (Exception e) {
            System.err.println("Lỗi khi chọn option thứ 2: " + e.getMessage());
        }
    }
    public void selectPayment(WebDriver driver, String value) {
        try {
            // Tìm phần tử select
            WebElement statusSelect = driver.findElement(By.cssSelector("div[id='myModal1'] select[name='Status']"));

            // Tạo đối tượng Select
            Select dropdown = new Select(statusSelect);

            // Chọn option theo value
            dropdown.selectByValue(value);

            // In ra console để kiểm tra
            System.out.println("✅ Đã chọn Payment Status với value = " + value);

        } catch (NoSuchElementException e) {
            System.err.println("❌ Không tìm thấy phần tử select Payment Status hoặc value không hợp lệ: " + value);
        } catch (Exception e) {
            System.err.println("⚠️ Lỗi khi chọn Payment Status: " + e.getMessage());
        }
    }
    private static void initConnection() throws SQLException {
        if (conn == null || conn.isClosed()) {
            conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASS);
        }
    }
//    public static Map<String, Object> compareGatepassData(
//            WebDriver driver,
//            String getPassId
//    ) throws SQLException {
//        Map<String, Object> result = new HashMap<>();
//        List<String> errors = new ArrayList<>();
//        List<String> webData = new ArrayList<>();
//        List<String> dbData = new ArrayList<>();
//        boolean valid = true;
//
//        // --- 1️⃣ Lấy dữ liệu từ Web ---
//        try {
//            String xpath = String.format("//tr[.//a[@getpassid='%s']]", getPassId);
//            WebElement row = driver.findElement(By.xpath(xpath));
//            List<WebElement> cols = row.findElements(By.tagName("td"));
//
//            for (int i = 1; i <= 4 && i < cols.size(); i++) { // cột 2 -> 5
//                String cellText = cols.get(i).getText().trim().replaceAll("\\s+", " ");
//                webData.add(cellText);
//            }
//        } catch (NoSuchElementException e) {
//            valid = false;
//            errors.add("Không tìm thấy dòng trên Web với getPassId = " + getPassId);
//        } catch (Exception e) {
//            valid = false;
//            errors.add("Lỗi khi lấy dữ liệu từ Web: " + e.getMessage());
//        }
//
//        initConnection();
//        // --- 2️⃣ Lấy dữ liệu từ DB ---
//        String sql = "SELECT gp.gatepass_no, gp.jobcard_id, " +
//                "CONCAT(u.name, ' ', u.lastname) AS customer_name, " +
//                "CONCAT(vb.vehicle_brand, ' ', v.modelname) AS vehicle_name " +
//                "FROM tbl_gatepasses gp " +
//                "JOIN users u ON gp.customer_id = u.id " +
//                "JOIN tbl_vehicles v ON gp.vehicle_id = v.id " +
//                "JOIN tbl_vehicle_brands vb ON v.vehiclebrand_id = vb.id " +
//                "WHERE gp.jobcard_id = ?";
//
//        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
//            stmt.setString(1, getPassId);
//            try (ResultSet rs = stmt.executeQuery()) {
//                if (rs.next()) {
//                    dbData.add(rs.getString("gatepass_no"));
//                    dbData.add(rs.getString("jobcard_id"));
//                    dbData.add(rs.getString("customer_name"));
//                    dbData.add(rs.getString("vehicle_name"));
//                    System.out.println(dbData.get(0) + dbData.get(1)+ dbData.get(2)+ dbData.get(3)+ "data UI ");
//                } else {
//                    valid = false;
//                    errors.add("Không tìm thấy dữ liệu DB với jobcard_id = " + getPassId);
//                }
//            }
//        } catch (SQLException e) {
//            valid = false;
//            errors.add("Lỗi khi query DB: " + e.getMessage());
//        }
//
//        // --- 3️⃣ So sánh dữ liệu ---
//        if (!webData.equals(dbData)) {
//            valid = false;
//            errors.add("Dữ liệu Web và DB không khớp!");
//            errors.add("Web: " + webData);
//            errors.add("DB: " + dbData);
//        }
//
//        // --- 4️⃣ Trả về kết quả ---
//        result.put("valid", valid);      // true nếu mọi thứ đúng
//        result.put("errors", errors);    // list lỗi nếu có
//        result.put("webData", webData);
//        result.put("dbData", dbData);
//
//        return result;
//    }
//
public static Map<String, Object> compareGatepassData(
        WebDriver driver,
        String getPassId,
        double webSum,
        double dbSum
) throws SQLException {
    Map<String, Object> result = new HashMap<>();
    List<String> errors = new ArrayList<>();
    List<String> webData = new ArrayList<>();
    List<String> dbData = new ArrayList<>();
    boolean valid = true;

    // --- 1️⃣ Lấy dữ liệu từ Web ---
    try {
        String xpath = String.format("//tr[.//a[@getpassid='%s']]", getPassId);
        WebElement row = driver.findElement(By.xpath(xpath));
        List<WebElement> cols = row.findElements(By.tagName("td"));

        for (int i = 1; i <= 4 && i < cols.size(); i++) { // cột 2 -> 5
            String cellText = cols.get(i).getText().trim().replaceAll("\\s+", " ");
            webData.add(cellText);
        }
    } catch (NoSuchElementException e) {
        valid = false;
        errors.add("Không tìm thấy dòng trên Web với getPassId = " + getPassId);
    } catch (Exception e) {
        valid = false;
        errors.add("Lỗi khi lấy dữ liệu từ Web: " + e.getMessage());
    }

    initConnection();

    String sql = "SELECT gp.gatepass_no, gp.jobcard_id, " +
            "CONCAT(u.name, ' ', u.lastname) AS customer_name, " +
            "CONCAT(vb.vehicle_brand, ' ', v.modelname) AS vehicle_name " +
            "FROM tbl_gatepasses gp " +
            "JOIN users u ON gp.customer_id = u.id " +
            "JOIN tbl_vehicles v ON gp.vehicle_id = v.id " +
            "JOIN tbl_vehicle_brands vb ON v.vehiclebrand_id = vb.id " +
            "WHERE gp.jobcard_id = ?";

    try (PreparedStatement stmt = conn.prepareStatement(sql)) {
        stmt.setString(1, getPassId);
        try (ResultSet rs = stmt.executeQuery()) {
            if (rs.next()) {
                dbData.add(rs.getString("gatepass_no"));
                dbData.add(rs.getString("jobcard_id"));
                dbData.add(rs.getString("customer_name"));
                dbData.add(rs.getString("vehicle_name"));
            } else {
                valid = false;
                errors.add("Không tìm thấy dữ liệu DB với jobcard_id = " + getPassId);
                System.out.println("Không tìm thấy dữ liệu DB với jobcard_id = ");
            }
        }
    } catch (SQLException e) {
        valid = false;
        System.out.println("Lỗi khi query DB:");
        errors.add("Lỗi khi query DB: " + e.getMessage());
    }

    // --- 3️⃣ So sánh dữ liệu Web và DB ---
    if (!webData.equals(dbData)) {
        valid = false;
        System.out.println("Dữ liệu Web và DB không khớp!");
        errors.add("❌ Dữ liệu Web và DB không khớp!");
        errors.add("Web: " + webData);
        errors.add("DB: " + dbData);
    }

    // --- 4️⃣ So sánh giá trị sum và total ---
    if (Double.compare(webSum, dbSum) != 0) {
        valid = false;
        errors.add(String.format("❌ Giá trị tổng khác nhau! WebSum=%.2f, DBSum=%.2f", webSum, dbSum));
        System.out.println("❌ Giá trị tổng khác nhau");
    }

    // --- 5️⃣ Trả về kết quả ---
    result.put("valid", valid);
    result.put("errors", errors);
    result.put("webData", webData);
    result.put("dbData", dbData);
    result.put("webSum", webSum);
    result.put("dbSum", dbSum);

    return result;
}

    public static Map<String, Object> gatePass(
            double sum,
            double total,
            List<String> getGP,
            List<String> getDB
    ) {
        Map<String, Object> result = new HashMap<>();
        boolean valid = true;
        List<String> errors = new ArrayList<>();
        if (sum != total) {
            valid = false;
            errors.add("Tổng tiền không bằng nhau: sum=" + sum + ", total=" + total);
        }
        if (!getGP.equals(getDB)) {
            valid = false;
            errors.add("Dữ liệu GP và DB không khớp!");
            errors.add("GP: " + getGP);
            errors.add("DB: " + getDB);
        }

        result.put("valid", valid);
        result.put("errors", errors);

        return result;
    }


    public double getChargeByJobNo( String jc) throws SQLException {
        initConnection();
        String sql = "SELECT charge FROM tbl_services WHERE job_no = ?";
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, jc);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    String chargeStr = rs.getString("charge"); // lấy giá trị VARCHAR
                    if (chargeStr != null && !chargeStr.isEmpty()) {
                        try {
                            return Double.parseDouble(chargeStr); // parse sang double
                        } catch (NumberFormatException e) {
                            e.printStackTrace();
                        }
                    }
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return -1; // trả về -1 nếu không tìm thấy hoặc lỗi
    }
    public static double sumPrice(WebDriver driver, By table) {
        double total = 0.0;
        List<WebElement> rows = driver.findElements(table);

        for (WebElement row : rows) {
            try {
                WebElement cell = row.findElement(By.cssSelector("td:nth-child(7) input"));
                String value = cell.getAttribute("value");

                if (value != null && !value.trim().isEmpty()) {
                    total += Double.parseDouble(value.trim());
                }
            } catch (NoSuchElementException | NumberFormatException e) {

            }
        }

        return total;
    }


    public static void safeClick(WebDriver driver, By locator) {
        WebElement element = driver.findElement(locator);
        ((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView({behavior: 'smooth', block: 'center'});", element);
        new WebDriverWait(driver, Duration.ofSeconds(5))
                .until(ExpectedConditions.elementToBeClickable(element));
        element.click();
    }

    public static Object comparePdfWithWebData(WebDriver driver, By pdfBtn) {
        List<String> errors = new ArrayList<>();

        try {
            // 1️⃣ Lấy dữ liệu hiển thị trên web
            String jobcardNo   = driver.findElement(By.xpath("(//table[@class='halfpaymentview'])[1]//tbody/tr/td[1]")).getText().trim();
            String vehicleName = driver.findElement(By.xpath("(//table[@class='halfpaymentview'])[1]//tbody/tr/td[3]")).getText().trim();
            String numberPlate = driver.findElement(By.xpath("(//table[@class='halfpaymentview'])[1]//tbody/tr/td[4]")).getText().trim();
            String inDate      = driver.findElement(By.xpath("(//table[@class='halfpaymentview'])[1]//tbody/tr/td[5]")).getText().trim();
            String outDate     = driver.findElement(By.xpath("(//table[@class='halfpaymentview'])[1]//tbody/tr/td[6]")).getText().trim();
            String assignTo    = driver.findElement(By.xpath("(//table[@class='halfpaymentview'])[2]//tbody/tr/td[1]")).getText().trim();
            String category    = driver.findElement(By.xpath("(//table[@class='halfpaymentview'])[2]//tbody/tr/td[2]")).getText().trim();
            String serviceType = driver.findElement(By.xpath("(//table[@class='halfpaymentview'])[2]//tbody/tr/td[3]")).getText().trim();
            String totalAmount = driver.findElement(By.xpath("//*[contains(text(),'Grand Total')]/following::td[1]")).getText().trim();

            // 2️⃣ Click nút tải PDF

            WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));
            WebElement modal = wait.until(ExpectedConditions.visibilityOfElementLocated(By.cssSelector(".modal-content")));

// Tìm nút PDF bên trong modal
            WebElement pdfButton = modal.findElement(By.cssSelector("button.pdfButton.btn-outline-secondary.btn-sm.mx-0"));

// Cuộn bên trong modal (nếu modal có vùng cuộn riêng)
            ((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView({block: 'center'});", pdfButton);

// Đợi một chút cho cuộn xong
            Thread.sleep(500);

// Click nút PDF
            pdfButton.click();
            // 3️⃣ Chờ file PDF tải về
            File latestPdf = waitForFile(DOWNLOAD_DIR, ".pdf", 30);

            // 4️⃣ Đọc nội dung PDF
            String pdfText = readPdfContent(latestPdf);
            String[] lines = pdfText.split("\r?\n");

            // 5️⃣ Parse PDF thành Map<label, value> (vì data nằm dòng dưới)
            Map<String, String> pdfData = new HashMap<>();
            for (int i = 0; i < lines.length - 1; i++) {
                String line = lines[i].trim();
                String next = lines[i + 1].trim();

                if (line.matches("(?i).*Jobcard Number.*")) pdfData.put("Jobcard Number", next);
                if (line.matches("(?i).*Vehicle Name.*")) pdfData.put("Vehicle Name", next);
                if (line.matches("(?i).*Number Plate.*")) pdfData.put("Number Plate", next);
                if (line.matches("(?i).*In Date.*")) pdfData.put("In Date", next);
                if (line.matches("(?i).*Out Date.*")) pdfData.put("Out Date", next);
                if (line.matches("(?i).*Assigned To.*")) pdfData.put("Assigned To", next);
                if (line.matches("(?i).*Repair Category.*")) pdfData.put("Repair Category", next);
                if (line.matches("(?i).*Service Type.*")) pdfData.put("Service Type", next);
                if (line.matches("(?i).*Grand Total.*")) pdfData.put("Grand Total", next);
            }

            // 6️⃣ So sánh từng field
            compareField(errors, "Jobcard Number", pdfData.get("Jobcard Number"), jobcardNo);
            compareField(errors, "Vehicle Name", pdfData.get("Vehicle Name"), vehicleName);
            compareField(errors, "Number Plate", pdfData.get("Number Plate"), numberPlate);
            compareField(errors, "In Date", pdfData.get("In Date"), inDate);
            compareField(errors, "Out Date", pdfData.get("Out Date"), outDate);
            compareField(errors, "Assigned To", pdfData.get("Assigned To"), assignTo);
            compareField(errors, "Repair Category", pdfData.get("Repair Category"), category);
            compareField(errors, "Service Type", pdfData.get("Service Type"), serviceType);
            compareField(errors, "Grand Total", pdfData.get("Grand Total"), totalAmount);

        } catch (Exception e) {
            errors.add("Exception: " + e.getMessage());
        }
        if (errors.isEmpty()) {
            return true;
        } else {
            return errors;
        }
    }

    private static File waitForFile(String dirPath, String ext, int timeoutSeconds) throws InterruptedException {
        File dir = new File(dirPath);
        int waited = 0;
        while (waited < timeoutSeconds) {
            File[] files = dir.listFiles((d, name) -> name.toLowerCase().endsWith(ext));
            if (files != null && files.length > 0) {
                Arrays.sort(files, Comparator.comparingLong(File::lastModified).reversed());
                return files[0];
            }
            Thread.sleep(1000);
            waited++;
        }
        throw new RuntimeException("Không tìm thấy file PDF sau " + timeoutSeconds + " giây.");
    }

    private static String readPdfContent(File pdfFile) throws IOException {
        try (PDDocument doc = PDDocument.load(pdfFile)) {
            PDFTextStripper stripper = new PDFTextStripper();
            return stripper.getText(doc);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }
    public void selectProduct(WebDriver driver, By select, String s) {
        WebElement dropdown = driver.findElement(select);
        Select selectElement = new Select(dropdown);
        selectElement.selectByVisibleText(" "+s);
    }
    public int getProductQuantity(String productName) throws SQLException {
        int quantity = -1;
        initConnection();
        String sql = "SELECT quantity FROM tbl_products WHERE name = ?";
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, productName);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    quantity = rs.getInt("quantity");
                }
            }
        } catch (SQLException e) {
            System.err.println("Lỗi khi truy vấn quantity theo tên sản phẩm: " + e.getMessage());
            throw e;
        }

        return quantity;
    }
    private static void compareField(List<String> errors, String fieldName, String pdfValue, String webValue) {
        if (pdfValue == null) {
            errors.add("Không tìm thấy field '" + fieldName + "' trong PDF.");
            return;
        }

        if (pdfValue.contains(webValue) || webValue.contains(pdfValue)) {
            System.out.println(fieldName + " khớp: " + webValue);
        } else {
            errors.add(fieldName + " KHÔNG KHỚP — PDF: [" + pdfValue + "] | WEB: [" + webValue + "]");
        }
    }

    public void typeByJs(WebDriver driver, By locator, String value) {
        WebElement el = driver.findElement(locator);

        JavascriptExecutor js = (JavascriptExecutor) driver;
        js.executeScript("arguments[0].value = arguments[1];", el, value);
        js.executeScript("arguments[0].dispatchEvent(new Event('input', { bubbles: true }));", el);
        js.executeScript("arguments[0].dispatchEvent(new Event('change', { bubbles: true }));", el);
    }

    public Object maxQuantity(String x, String y, int quantityUI, int quantityDB) {
        // Nếu khác nhau và quantityUI > quantityDB => lỗi
        if (!x.equals(y) && quantityUI > quantityDB) {
            System.err.println("❌ Lỗi: Giá trị x khác y và số lượng trên UI lớn hơn DB. " +
                    "x=" + x + ", y=" + y + ", quantityUI=" + quantityUI + ", quantityDB=" + quantityDB);
            return "Vẫn nhập giá trị nhiều hơn số lượng còn lại trong DB";
        }

        // Hợp lệ
        System.out.println("✅ Dữ liệu hợp lệ: x=" + x + ", y=" + y +
                ", quantityUI=" + quantityUI + ", quantityDB=" + quantityDB);
        return true;
    }

    public void selectByName(WebDriver driver, By selectLocator, String supplierName) {
        try {
            // Kiểm tra input đầu vào
            if (supplierName == null || supplierName.trim().isEmpty()) {
                System.out.println("⚠️ [CẢNH BÁO] supplierName bị null hoặc rỗng, bỏ qua thao tác chọn.");
                return;
            }

            // Đợi phần tử select hiển thị (nếu load chậm)
            WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));
            WebElement dropdown = wait.until(ExpectedConditions.presenceOfElementLocated(selectLocator));

            // Khởi tạo đối tượng Select
            Select select = new Select(dropdown);

            // In ra danh sách các option có sẵn để debug
            List<WebElement> options = select.getOptions();
            System.out.println("🧩 Các lựa chọn có sẵn trong dropdown:");
            for (WebElement option : options) {
                System.out.println("   - " + option.getText());
            }

            // Kiểm tra xem dropdown có chứa supplierName không
            boolean found = options.stream()
                    .anyMatch(opt -> opt.getText().trim().equalsIgnoreCase(supplierName.trim()));

            if (!found) {
                System.out.println("❌ Không tìm thấy supplier có tên: [" + supplierName + "]");
                return;
            }

            // Nếu tìm thấy thì chọn
            select.selectByVisibleText(supplierName.trim());
            System.out.println("✅ Đã chọn supplier: " + supplierName);

        } catch (NoSuchElementException e) {
            System.out.println("❌ Lỗi: Không tìm thấy phần tử select hoặc option có tên: " + supplierName);
            e.printStackTrace();
        } catch (Exception ex) {
            System.out.println("⚠️ Lỗi không xác định khi chọn supplier: " + supplierName);
            ex.printStackTrace();
        }
    }
    public static String getEmailDB(String companyName) {
        String email = null;

        String sql = "SELECT email FROM users WHERE CONCAT(name, ' ', lastname) = ? LIMIT 1";

        try (Connection conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASS);
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, companyName);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                email = rs.getString("email");
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return email;
    }
}
