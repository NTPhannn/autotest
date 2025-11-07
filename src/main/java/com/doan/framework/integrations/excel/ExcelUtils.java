package com.doan.framework.integrations.excel;


import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

import java.io.*;
import java.util.ArrayList;
import java.util.List;
import java.text.SimpleDateFormat;
import java.util.Date;
public class ExcelUtils {
//    private static final String excelPath = "src\\test\\resources\\data\\Login.xlsx"; // file Excel của bạn
    private static Workbook workbook;
    private static Sheet sheet;
    public static int rowCounter = 1;

    public static void loadWorkbook(String excelPath) {
        if (workbook != null) return; // đã load rồi
        try {
            File file = new File(excelPath);
            if (!file.exists()) {
                throw new FileNotFoundException("File Excel không tồn tại: " + excelPath);
            }
            FileInputStream fis = new FileInputStream(file);
            workbook = new XSSFWorkbook(fis);
            fis.close(); // đóng input stream sau khi load workbook
        } catch (Exception e) {
            System.err.println("Lỗi load Excel: " + e.getMessage());
            e.printStackTrace();
        }
    }

    /**
     * 📖 Lấy dữ liệu test từ sheet Excel
     */
//    public static Object[][] getTestData(String sheetName) {
//        loadWorkbook();
//        sheet = workbook.getSheet(sheetName);
//        int rowCount = sheet.getPhysicalNumberOfRows();
//
//        List<Object[]> dataList = new ArrayList<>(); // dùng List để lọc dòng hợp lệ
//
//        for (int i = 1; i < rowCount; i++) { // bỏ header
//            Row row = sheet.getRow(i);
//            if (row == null) continue;
//
//            // 1. Step ở cột 0
//            Cell stepCell = row.getCell(0, Row.MissingCellPolicy.CREATE_NULL_AS_BLANK);
//            String step = stepCell.toString().trim();
//
//            // 2. Data (email/password) ở cột 1
//            Cell dataCell = row.getCell(1, Row.MissingCellPolicy.CREATE_NULL_AS_BLANK);
//            String data1 = dataCell.toString().trim();
//            // 3. Expect ở cột 2
//            Cell expectCell = row.getCell(2, Row.MissingCellPolicy.CREATE_NULL_AS_BLANK);
//            String expect = expectCell.toString().trim();
//
//            int rowNum = i + 1;
//
//            // ⚡ Chỉ thêm dòng nào có dữ liệu thật sự
//            if (!step.isEmpty() || !data1.isEmpty()  || !expect.isEmpty()) {
//                dataList.add(new Object[]{ step, data1, expect, rowNum });
//            }
//        }
//
//        // Chuyển List thành mảng 2 chiều Object[][]
//        Object[][] data = new Object[dataList.size()][4];
//        for (int i = 0; i < dataList.size(); i++) {
//            data[i] = dataList.get(i);
//        }
//
//        return data;
//    }
    public static Object[][] getTestData(String excelPath,String sheetName) {
        loadWorkbook(excelPath);
        sheet = workbook.getSheet(sheetName);
        int rowCount = sheet.getPhysicalNumberOfRows();

        List<Object[]> dataList = new ArrayList<>(); // dùng List để lọc dòng hợp lệ

        for (int i = 1; i < rowCount; i++) { // bỏ header
            Row row = sheet.getRow(i);
            if (row == null) continue;

            // 1. Category ở cột 2 (index 1)
            Cell categoryCell = row.getCell(1, Row.MissingCellPolicy.CREATE_NULL_AS_BLANK);
            String category = categoryCell.toString().trim();

            // 2. Step ở cột 3 (index 2)
            Cell stepCell = row.getCell(2, Row.MissingCellPolicy.CREATE_NULL_AS_BLANK);
            String step = stepCell.toString().trim();

            // 3. Data ở cột 4 (index 3)
            Cell dataCell = row.getCell(3, Row.MissingCellPolicy.CREATE_NULL_AS_BLANK);
            String data1 = dataCell.toString().trim();

            // 4. Expect ở cột 5 (index 4)
            Cell expectCell = row.getCell(4, Row.MissingCellPolicy.CREATE_NULL_AS_BLANK);
            String expect = expectCell.toString().trim();

            int rowNum = i + 1;

            // ⚡ Chỉ thêm dòng nào có dữ liệu thật sự
            if (!category.isEmpty() || !step.isEmpty() || !data1.isEmpty() || !expect.isEmpty()) {
                dataList.add(new Object[]{ category, step, data1, expect, rowNum });
            }
        }

        // Chuyển List thành mảng 2 chiều Object[][]
        Object[][] data = new Object[dataList.size()][5];
        for (int i = 0; i < dataList.size(); i++) {
            data[i] = dataList.get(i);
        }

        return data;
    }

    public static Object[] parseCustomerData(String rawData) {
        String name = "";
        String phone = "";
        String email = "";
        String address = "";

        if (rawData != null && !rawData.trim().isEmpty()) {
            String[] lines = rawData.split("\\r?\\n"); // tách theo từng dòng
            for (String line : lines) {
                if (line == null || line.trim().isEmpty()) continue;

                String[] parts = line.split(":", 2); // chỉ tách 1 lần
                if (parts.length < 2) continue;

                String key = parts[0].trim().toLowerCase(); // key = "name", "phone", ...
                String value = parts[1];
                if (value.startsWith(" ")) {
                    value = value.substring(1); // bỏ đúng 1 dấu cách đầu
                }

                switch (key) {
                    case "name":
                        name = value;
                        break;
                    case "phone":
                        phone = value;
                        break;
                    case "email":
                        email = value;
                        break;
                    case "address":
                        address = value;
                        break;
                }
            }
        }

        return new Object[]{name, phone, email, address};
    }

    public static List<Object[]> getRowsByCategory(String excelPath, String sheetName, String category) {
        List<Object[]> list = new ArrayList<>();
        Object[][] allData = getTestData(excelPath, sheetName);
        for (Object[] row : allData) {
            if (row[0].toString().equalsIgnoreCase(category)) {
                list.add(row);
            }
        }
        return list;
    }

    public static void setResult(String result, int rowNum, String sheetName, String testerName, String excelPath, String jiraLink) {
        try {
            Sheet sheet = workbook.getSheet(sheetName);
            Row row = sheet.getRow(rowNum - 1);
            if (row == null) {
                row = sheet.createRow(rowNum - 1);
            }

            int resultColIndex = 5;
            Cell cellResult = row.getCell(resultColIndex, Row.MissingCellPolicy.CREATE_NULL_AS_BLANK);
            cellResult.setCellValue(result);

            int timeColIndex = 6;
            Cell cellTime = row.getCell(timeColIndex, Row.MissingCellPolicy.CREATE_NULL_AS_BLANK);
            String currentTime = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(new Date());
            cellTime.setCellValue(currentTime);

            int testerColIndex = 7;
            Cell cellTester = row.getCell(testerColIndex, Row.MissingCellPolicy.CREATE_NULL_AS_BLANK);
            cellTester.setCellValue(testerName);

            if (jiraLink != null && !jiraLink.isEmpty()) {
                int jiraColIndex = 8;
                Cell cellJira = row.getCell(jiraColIndex, Row.MissingCellPolicy.CREATE_NULL_AS_BLANK);
                cellJira.setCellValue(jiraLink);
            }

            try (FileOutputStream fos = new FileOutputStream(excelPath)) {
                workbook.write(fos);
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }


    public static Object[] data1(String rawData) {
        String data = "";

        if (rawData != null && !rawData.trim().isEmpty()) {
            rawData = rawData.replaceFirst("(?i)^data:\\s*", "").trim();

            data = rawData;
        }

        return new Object[]{data};
    }
    public static Object[] data2(String rawData) {
        String name = "";
        String message = "";

        if (rawData != null && !rawData.trim().isEmpty()) {
            // Tách theo dòng (\n hoặc \r\n)
            String[] lines = rawData.split("\\r?\\n");

            for (String line : lines) {
                if (line == null || line.trim().isEmpty()) continue;
                line = line.replaceFirst("(?i)^data:\\s*", "").trim();
                String[] parts = line.split(":", 2);
                if (parts.length < 2) continue;

                String key = parts[0].trim().toLowerCase();
                String value = parts[1].trim();

                switch (key) {
                    case "name":
                        name = value;
                        break;
                    case "message":
                        message = value;
                        break;
                }
            }
        }

        return new Object[]{name, message};
    }

    public static Object[] data(String rawData) {
        String name = "";
        String price = "";
        String supplier = "";
        String warranty = "";
        String image = "";
        String note1 = "";
        String imageNote1 = "";
        String note2 = "";
        String imageNote2 = "";

        if (rawData != null && !rawData.trim().isEmpty()) {
            String[] lines = rawData.split("\\r?\\n");

            for (String line : lines) {
                if (line == null || line.trim().isEmpty()) continue;

                line = line.replaceFirst("(?i)^data:\\s*", "").trim();

                String[] parts = line.split(":", 2);
                if (parts.length < 2) continue;

                String key = parts[0].trim().toLowerCase();
                String value = parts[1].trim();

                switch (key) {
                    case "name":
                        name = value;
                        break;
                    case "price":
                        price = value;
                        break;
                    case "supplier":
                        supplier = value;
                        break;
                    case "warranty":
                        warranty = value;
                        break;
                    case "image":
                        image = value;
                        break;
                    case "note1":
                        note1 = value;
                        break;
                    case "imagenote1":
                        imageNote1 = value;
                        break;
                    case "note2":
                        note2 = value;
                        break;
                    case "imagenote2":
                        imageNote2 = value;
                        break;
                }
            }
        }

        // Trả về đúng thứ tự các cột
        return new Object[]{
                name, price, supplier, warranty, image,
                note1, imageNote1, note2, imageNote2
        };
    }

    public static Object[] dataE(String rawData) {
        String name = "";
        String link = "";
        String sup = "";

        if (rawData != null && !rawData.trim().isEmpty()) {
            // Tách theo dòng (\n hoặc \r\n)
            String[] lines = rawData.split("\\r?\\n");

            for (String line : lines) {
                if (line == null || line.trim().isEmpty()) continue;

                // Bỏ tiền tố "Data:" nếu có
                line = line.replaceFirst("(?i)^data:\\s*", "").trim();

                // Tách key và value theo dấu ":"
                String[] parts = line.split(":", 2);
                if (parts.length < 2) continue;

                String key = parts[0].trim().toLowerCase();
                String value = parts[1].trim();

                switch (key) {
                    case "name":
                        name = value;
                        break;
                    case "link":
                        link = value;
                        break;
                    case "sup":
                    case "supplier":
                        sup = value;
                        break;
                }
            }
        }

        // Trả về theo thứ tự name, link, sup
        return new Object[]{name, link, sup};
    }



    public static Object[] dataJC(String rawData) {
        String price = "";
        String assign = "";
        String kms = "";
        String observationPoint = "";

        if (rawData != null && !rawData.trim().isEmpty()) {
            // Tách dữ liệu theo từng dòng (hỗ trợ cả \n và \r\n)
            String[] lines = rawData.split("\\r?\\n");

            for (String line : lines) {
                if (line == null || line.trim().isEmpty()) continue;

                // Bỏ tiền tố "Data:" nếu có
                line = line.replaceFirst("(?i)^data:\\s*", "").trim();

                // Tách key và value theo dấu ":"
                String[] parts = line.split(":", 2);
                if (parts.length < 2) continue;

                String key = parts[0].trim().toLowerCase();
                String value = parts[1].trim();

                switch (key) {
                    case "price":
                        price = value;
                        break;
                    case "assign":
                        assign = value;
                        break;
                    case "kms":
                        kms = value;
                        break;
                    case "observationpoint":
                        observationPoint = value;
                        break;
                }
            }
        }

        // Trả về theo thứ tự: price, assign, kms, observationPoint
        return new Object[]{price, assign, kms, observationPoint};
    }

    public static Object[] dataD(String rawData){
        String place = "";

        if (rawData != null && !rawData.trim().isEmpty()) {
            // Tách theo dòng (\n hoặc \r\n)
            String[] lines = rawData.split("\\r?\\n");

            for (String line : lines) {
                if (line == null || line.trim().isEmpty()) continue;

                // Bỏ tiền tố "Data:" nếu có
                line = line.replaceFirst("(?i)^data:\\s*", "").trim();

                // Tách key và value theo dấu ":"
                String[] parts = line.split(":", 2);
                if (parts.length < 2) continue;

                String key = parts[0].trim().toLowerCase();
                String value = parts[1].trim();

                switch (key) {
                    case "place":
                        place = value;
                        break;
                }
            }
        }

        return new Object[]{place};
    }


}
