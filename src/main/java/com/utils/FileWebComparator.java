package com.utils;

import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.text.PDFTextStripper;
import org.apache.poi.ss.usermodel.*;
import org.openqa.selenium.*;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.io.*;
import java.text.DecimalFormat;
import java.text.SimpleDateFormat;
import java.time.Duration;
import java.util.*;

public class FileWebComparator {

    // --- 1️⃣ Lấy file PDF mới nhất trong folder, chờ tải xong ---
    public static File getLatestPDFFile(String downloadDir, int waitSeconds) throws InterruptedException {
        File dir = new File(downloadDir);
        File latestFile = null;
        long now = System.currentTimeMillis();
        long toleranceMillis = 30 * 1000; // ±30 giây

        int waited = 0;
        while (waited < waitSeconds) {
            File[] files = dir.listFiles((d, name) -> name.toLowerCase().endsWith(".pdf"));
            if (files != null && files.length > 0) {
                List<File> recentFiles = new ArrayList<>();
                for (File f : files) {
                    long diff = Math.abs(now - f.lastModified());
                    if (diff <= toleranceMillis) {
                        recentFiles.add(f);
                    }
                }

                if (!recentFiles.isEmpty()) {
                    recentFiles.sort(Comparator.comparingLong(File::lastModified).reversed());
                    latestFile = recentFiles.get(0);

                    long initialSize = latestFile.length();
                    Thread.sleep(500);
                    long newSize = latestFile.length();
                    if (initialSize == newSize) {
                        return latestFile; // file tải xong
                    }
                }
            }
            Thread.sleep(500);
            waited += 0.5;
        }

        return latestFile;
    }

    // --- 2️⃣ Lấy file Excel mới nhất ---
    public static File getLatestExcelFile(String downloadDir, int waitSeconds) throws InterruptedException {
        File dir = new File(downloadDir);
        File latestFile = null;
        long now = System.currentTimeMillis();
        long toleranceMillis = 30 * 1000;

        int waited = 0;
        while (waited < waitSeconds) {
            File[] files = dir.listFiles((d, name) -> name.toLowerCase().endsWith(".xlsx") || name.toLowerCase().endsWith(".xls"));
            if (files != null && files.length > 0) {
                List<File> recentFiles = new ArrayList<>();
                for (File f : files) {
                    long diff = Math.abs(now - f.lastModified());
                    if (diff <= toleranceMillis) {
                        recentFiles.add(f);
                    }
                }

                if (!recentFiles.isEmpty()) {
                    recentFiles.sort(Comparator.comparingLong(File::lastModified).reversed());
                    latestFile = recentFiles.get(0);

                    long initialSize = latestFile.length();
                    Thread.sleep(500);
                    long newSize = latestFile.length();
                    if (initialSize == newSize) {
                        return latestFile;
                    }
                }
            }
            Thread.sleep(500);
            waited += 0.5;
        }

        return latestFile;
    }

    // --- 3️⃣ Đọc dữ liệu PDF ---
    public static List<List<String>> extractTableFromPDF(File pdfFile) throws IOException {
        List<List<String>> pdfData = new ArrayList<>();
        try (PDDocument document = PDDocument.load(pdfFile)) {
            PDFTextStripper stripper = new PDFTextStripper();
            String text = stripper.getText(document);
            String[] lines = text.split("\\r?\\n");

            for (int i = 2; i < lines.length; i++) { // bắt đầu từ dòng thứ 3
                String line = lines[i].trim();
                if (line.isEmpty()) continue;

                String[] parts = line.split("\\s+");
                List<String> cols = new ArrayList<>();
                int idx = 0;

                try {
                    // cột 1 → số thứ tự
                    cols.add(parts[idx++]);

                    // cột 2 → mã Jxxxx
                    cols.add(parts[idx++]);

                    // cột 3 → tên khách (1-2 từ)
                    String customerName = parts[idx];
                    if (idx + 1 < parts.length && !parts[idx + 1].matches("\\d{4}-\\d{2}-\\d{2}")) {
                        customerName += " " + parts[idx + 1];
                        idx++;
                    }
                    cols.add(customerName);
                    idx++;

                    // cột 4 → ngày
                    cols.add(parts[idx++]);

                    // cột 5 → xe (ghép đến 3 từ)
                    String car = parts[idx++];
                    for (int j = 0; j < 2 && idx < parts.length && !parts[idx].equalsIgnoreCase("Paid") && !parts[idx].equalsIgnoreCase("Free"); j++) {
                        car += " " + parts[idx++];
                    }
                    cols.add(car);

                    // cột 6 → Paid/Free
                    if (idx < parts.length) cols.add(parts[idx++]);

                    // cột 7 → số tiền
                    if (idx < parts.length) cols.add(parts[idx++]);

                    // cột 8 → tên người xử lý (2 từ nếu còn)
                    String handler = "";
                    if (idx < parts.length) handler = parts[idx++];
                    if (idx < parts.length) handler += " " + parts[idx++];
                    cols.add(handler.trim());

                } catch (Exception e) {
                    System.out.println("⚠️ Lỗi khi xử lý dòng PDF: " + line);
                }
                pdfData.add(cols);
            }
        }
        return pdfData;
    }

    // --- 4️⃣ Đọc dữ liệu Excel ---
    public static List<List<String>> extractTableFromExcel(File excelFile) throws Exception {
        List<List<String>> excelData = new ArrayList<>();

        try (FileInputStream fis = new FileInputStream(excelFile);
             Workbook workbook = WorkbookFactory.create(fis)) {

            Sheet sheet = workbook.getSheetAt(0);

            for (int i = 2; i <= sheet.getLastRowNum(); i++) { // bắt đầu từ dòng thứ 3
                Row row = sheet.getRow(i);
                if (row == null) continue;

                List<String> rowData = new ArrayList<>();

                for (int j = 0; j < row.getLastCellNum(); j++) {
                    Cell cell = row.getCell(j, Row.MissingCellPolicy.CREATE_NULL_AS_BLANK);
                    String value = "";

                    if (j == 0) { // Cột 1 giữ nguyên số nguyên
                        if (cell.getCellType() == CellType.NUMERIC) {
                            value = String.valueOf((int) cell.getNumericCellValue());
                        } else {
                            value = cell.toString().trim();
                        }
                    } else if (j == 6) { // Chỉ cột 7 giữ 2 chữ số thập phân
                        if (cell.getCellType() == CellType.NUMERIC) {
                            value = new DecimalFormat("0.00").format(cell.getNumericCellValue());
                        } else if (cell.getCellType() == CellType.FORMULA) {
                            FormulaEvaluator evaluator = workbook.getCreationHelper().createFormulaEvaluator();
                            CellValue cellValue = evaluator.evaluate(cell);
                            if (cellValue.getCellType() == CellType.NUMERIC) {
                                value = new DecimalFormat("0.00").format(cellValue.getNumberValue());
                            } else {
                                value = cellValue.formatAsString();
                            }
                        } else {
                            value = cell.toString().trim();
                        }
                    } else { // Các cột còn lại
                        switch (cell.getCellType()) {
                            case STRING:
                                value = cell.getStringCellValue().trim();
                                break;
                            case NUMERIC:
                                if (DateUtil.isCellDateFormatted(cell)) {
                                    value = new SimpleDateFormat("yyyy-MM-dd").format(cell.getDateCellValue());
                                } else {
                                    value = String.valueOf(cell.getNumericCellValue());
                                }
                                break;
                            case BOOLEAN:
                                value = String.valueOf(cell.getBooleanCellValue());
                                break;
                            case FORMULA:
                                FormulaEvaluator evaluator = workbook.getCreationHelper().createFormulaEvaluator();
                                CellValue cellValue = evaluator.evaluate(cell);
                                value = cellValue.formatAsString();
                                break;
                            default:
                                value = "";
                        }
                    }

                    rowData.add(value);
                }

                excelData.add(rowData);
            }
        }

        return excelData;
    }

    // --- 5️⃣ Lấy dữ liệu web phân trang ---
    public static List<List<String>> extractTableFromWebWithPagination(WebDriver driver, By tableRowsLocator, By nextPageButtonLocator) throws InterruptedException {
        List<List<String>> webData = new ArrayList<>();
        JavascriptExecutor js = (JavascriptExecutor) driver;
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(5));

        while (true) {
            List<WebElement> rows = wait.until(ExpectedConditions.presenceOfAllElementsLocatedBy(tableRowsLocator));
            for (WebElement row : rows) {
                List<WebElement> cells = row.findElements(By.tagName("td"));
                List<String> rowData = new ArrayList<>();
                for (WebElement cell : cells) {
                    rowData.add(cell.getText().trim());
                }
                webData.add(rowData);
            }

            List<WebElement> nextButtons = driver.findElements(nextPageButtonLocator);
            if (nextButtons.isEmpty()) break;

            WebElement nextBtn = nextButtons.get(0);
            if (!nextBtn.isDisplayed() || !nextBtn.isEnabled() || nextBtn.getAttribute("class").contains("disabled")) break;

            js.executeScript("arguments[0].scrollIntoView({block: 'center'});", nextBtn);
            Thread.sleep(300);
            js.executeScript("arguments[0].click();", nextBtn);

            try {
                wait.until(ExpectedConditions.stalenessOf(rows.get(0)));
            } catch (TimeoutException e) {
                break;
            }
        }
        return webData;
    }

//    // --- 6️⃣ So sánh dữ liệu ---
//    public static List<String> compareData(List<List<String>> fileData, List<List<String>> webData) {
//        List<String> diffs = new ArrayList<>();
//        int maxRows = Math.max(fileData.size(), webData.size());
//
//        for (int i = 0; i < maxRows; i++) {
//            String fileRow = i < fileData.size() ? fileData.get(i).toString() : "null";
//            String webRow = i < webData.size() ? webData.get(i).toString() : "null";
//            if (!fileRow.equals(webRow)) {
//                diffs.add("Row " + (i + 1) + " differs. File=" + fileRow + " | Web=" + webRow);
//            }
//        }
//        return diffs;
//    }

    // --- 7️⃣ Tổng hợp PDF so với Web ---
    public static Object comparePDFToWeb(WebDriver driver, String downloadDir, By tableRowsLocator, By nextPageButtonLocator) {
        try {
            File pdfFile = getLatestPDFFile(downloadDir, 10);
            if (pdfFile == null) return "❌ Không tìm thấy file PDF trong folder " + downloadDir;

            List<List<String>> pdfData = extractTableFromPDF(pdfFile);
            List<List<String>> webData = extractTableFromWebWithPagination(driver, tableRowsLocator, nextPageButtonLocator);
            List<String> diffs = compareData(pdfData, webData);

            if (diffs.isEmpty()) {
                System.out.println("✅ PDF và Web khớp hoàn toàn!");
                return true;
            } else {
                System.out.println("❌ Có khác nhau:");
                diffs.forEach(System.out::println);
                return diffs;
            }
        } catch (Exception e) {
            e.printStackTrace();
            return "❌ Exception: " + e.getMessage();
        }
    }

//    // --- 8️⃣ Tổng hợp Excel so với Web ---
//    public static Object compareExcelToWeb(WebDriver driver, String downloadDir, By tableRowsLocator, By nextPageButtonLocator) {
//        try {
//            File excelFile = getLatestExcelFile(downloadDir, 10);
//            if (excelFile == null) return "❌ Không tìm thấy file Excel trong folder " + downloadDir;
//
//            List<List<String>> excelData = extractTableFromExcel(excelFile);
//            List<List<String>> webData = extractTableFromWebWithPagination(driver, tableRowsLocator, nextPageButtonLocator);
//            List<String> diffs = compareData(excelData, webData);
//
//            if (diffs.isEmpty()) {
//                System.out.println("✅ Excel và Web khớp hoàn toàn!");
//                return true;
//            } else {
//                System.out.println("❌ Có khác nhau:");
//                diffs.forEach(System.out::println);
//                return diffs;
//            }
//        } catch (Exception e) {
//            e.printStackTrace();
//            return "❌ Exception: " + e.getMessage();
//        }
//    }
public static List<String> compareData(List<List<String>> fileData, List<List<String>> webData) {
    List<String> diffs = new ArrayList<>();
    int maxRows = Math.max(fileData.size(), webData.size());

    for (int i = 0; i < maxRows; i++) {
        List<String> fileRow = i < fileData.size() ? fileData.get(i) : null;
        List<String> webRow = i < webData.size() ? webData.get(i) : null;

        if (fileRow == null || webRow == null) {
            diffs.add("Row " + (i + 1) + " missing in one source. File=" + fileRow + " | Web=" + webRow);
            continue;
        }

        int maxCols = Math.max(fileRow.size(), webRow.size());
        for (int j = 0; j < maxCols; j++) {
            String fileValue = j < fileRow.size() ? normalizeValue(fileRow.get(j)) : "null";
            String webValue = j < webRow.size() ? normalizeValue(webRow.get(j)) : "null";

            if (!fileValue.equals(webValue)) {
                diffs.add("Row " + (i + 1) + " - Col " + (j + 1)
                        + " differs. File=" + fileValue + " | Web=" + webValue);
            }
        }
    }
    return diffs;
}

    // Chuẩn hóa giá trị để so sánh (bỏ dấu phẩy, chuẩn số, cắt khoảng trắng)
    private static String normalizeValue(String value) {
        if (value == null) return "";

        value = value.trim();

        // Nếu là số có thể chứa dấu phẩy phân tách hàng nghìn
        if (value.matches("^[0-9,]+(\\.[0-9]+)?$")) {
            value = value.replace(",", ""); // bỏ dấu phẩy
            try {
                double number = Double.parseDouble(value);
                return String.format("%.2f", number); // giữ định dạng 2 chữ số thập phân
            } catch (NumberFormatException e) {
                return value;
            }
        }

        // Không phải số thì so sánh dạng chữ thường
        return value.toLowerCase();
    }


    public static Object compareExcelToWeb(WebDriver driver, String downloadDir, By tableRowsLocator, By nextPageButtonLocator) {
        try {
            File excelFile = getLatestExcelFile(downloadDir, 10);
            if (excelFile == null) return "❌ Không tìm thấy file Excel trong folder " + downloadDir;

            List<List<String>> excelData = extractTableFromExcel(excelFile);
            List<List<String>> webData = extractTableFromWebWithPagination(driver, tableRowsLocator, nextPageButtonLocator);
            List<String> diffs = compareData(excelData, webData);

            if (diffs.isEmpty()) {
                System.out.println("✅ Excel và Web khớp hoàn toàn!");
                return true;
            } else {
                System.out.println("❌ Có khác nhau:");
                diffs.forEach(System.out::println);
                return diffs;
            }
        } catch (Exception e) {
            e.printStackTrace();
            return "❌ Exception: " + e.getMessage();
        }
    }


}
