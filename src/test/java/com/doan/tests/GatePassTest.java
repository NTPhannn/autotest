package com.doan.tests;

import com.doan.base.TestBase;
import com.doan.base.TestUtils;
import com.doan.framework.integrations.excel.ExcelUtils;
import com.doan.pages.DangNhapPage;
import com.doan.pages.GatePassPage;
import com.utils.MailValidate;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

import java.lang.reflect.Method;
import java.sql.SQLException;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class GatePassTest extends TestBase {
    private WebDriver driver;
    private GatePassPage gp;
    private WebDriverWait wait;
    private static int rowCounterCase = 0;

    private static final String excelPath = "src\\test\\resources\\data\\JobCard.xlsx";
    private static final String SHEET_NAME = "Sheet2";
    private static By jobCardTab=By.xpath("//a[@href='#'][normalize-space()='Job Card']");
    private static By jobCard=By.xpath("//a[@href='http://localhost/garage/jobcard/list']");
    private static By addJobCard=By.cssSelector(".mb-2");
    private static By customerName=By.cssSelector("#cust_id");
    private static By vehicleName=By.cssSelector("#vhi");
    private static By repair=By.cssSelector("select[name='repair_cat']");
    public static By assignTo=By.cssSelector("#AssigneTo");
    private static By serviceCharge=By.cssSelector("#charge_required");
    private static By saveAndContinueBtn=By.cssSelector("#submitButton");
    private static By kmsRun=By.cssSelector("#kms");
    private static By observationList=By.xpath("//button[normalize-space()='+']");
    private static By submitOB=By.xpath("//button[normalize-space(text())='Submit']");
    private static By submit=By.cssSelector("#submitButton");
    private static By moreBtn=By.xpath("//tbody/tr[1]/td[7]/div[1]/img[1]");
    private static By processJob=By.xpath("//a[contains(text(), 'Process Job')]");
    private static By createInvoice=By.cssSelector("ul[class='dropdown-menu heder-dropdown-menu action_dropdown shadow py-2 show'] button[type='button']");
    private static By date=By.cssSelector("#next_date");
    private static By today= By.cssSelector("div.datetimepicker-days table.table-sm tfoot th.today");
    private static By obPoints=By.cssSelector("a[class='ob_plus']");
    private static By submitJB=By.cssSelector("button[type='submit']");
    private static By grandTotal=By.id("grandtotal");
    private static By status=By.cssSelector("div[id='myModal1'] select[name='Status']");
    private static By paymentType=By.cssSelector("body > div:nth-child(1) > div:nth-child(1) > div:nth-child(2) > div:nth-child(2) > div:nth-child(4) > div:nth-child(1) > div:nth-child(1) > div:nth-child(2) > div:nth-child(1) > form:nth-child(1) > div:nth-child(3) > div:nth-child(2) > div:nth-child(5) > div:nth-child(2) > div:nth-child(2) > div:nth-child(1) > select:nth-child(1)");
    private static By submitEnd=By.cssSelector("div[id='myModal1'] button[type='submit']");
    private static By gatePass=By.cssSelector("a[href='http://localhost/garage/gatepass/list']");
    private static By jobNo=By.id("jobno");
    private static By jobCardNo=By.cssSelector("#selectjobcard");
    private static By submitGP=By.cssSelector("button[type='submit']");
    private static By search=By.cssSelector("input[placeholder='Search...']");
    private static By noRadionBtn=By.cssSelector("input[value='0'][name='yesno_[]1']");
    private static By addService=By.cssSelector("#add_new_product");
    private String emailPW="frqwdsyrwhecbubh";
    private static By otherProduct=By.xpath("//tr[@id='row_id_1']//input[@name='other_product[]']");;
    private static By priceProduct=By.xpath("//tr[@id='row_id_1']//input[@name='other_price[]']");
    private static By deleteOB=By.cssSelector(".fa.fa-trash.fa-2x.delete[data_id_trash='2']");
    private static By table=By.cssSelector("#tbd tr.obs_point_data");
    private static By viewInvoice=By.xpath("//button[contains(text(), 'View Invoice')]");
    private static By pdfBtn=By.cssSelector("button.pdfButton");
    private static By product=By.cssSelector("#product1s_1");
    private static By quantity=By.cssSelector("#qty_1");
    private static By share=By.cssSelector("input[name='notes[1][shared]']");
    @BeforeClass
    public void setUpClass() {
        driver = new ChromeDriver();
        driver.manage().window().maximize();
        driver.manage().timeouts().pageLoadTimeout(Duration.ofSeconds(10));
        driver.get("http://localhost/garage/");
        DangNhapPage dnPage = new DangNhapPage(driver);
        try {
            gp= dnPage.gatePass("phanbvh@gmail.com", "ntphan2003@");
        } catch (Exception e) {
            throw new RuntimeException("Đăng nhập thất bại: " + e.getMessage());
        }
    }

    @DataProvider(name = "Data")
    public Object[][] getData(Method m) {
        Object[][] allData = ExcelUtils.getTestData(excelPath,SHEET_NAME);

        // default 1 row
        int rowsToRead = 1;
        boolean returnAsList = false;

        if (rowCounterCase >= allData.length) {
            return new Object[0][0];
        }
        if (returnAsList) {
            List<Object[]> dataList = new ArrayList<>();
            for (int i = 0; i < rowsToRead && rowCounterCase < allData.length; i++, rowCounterCase++) {
                dataList.add(allData[rowCounterCase]);
            }
            return new Object[][] { { dataList } };
        } else {
            // chỉ lấy 1 row bình thường
            Object[] row = allData[rowCounterCase++];
            return new Object[][] { { row[0], row[1], row[2], row[3], row[4] } };
        }
    }
// neu co loi thi bo cai check sum di la dc
    @Test(dataProvider = "Data", priority = 1)
    public void case1(String category, String step, String data, String expect, Integer rowNum) {
        Object[] customer = ExcelUtils.data(data);
        String ten = (String) customer[0];
        String gia=(String) customer[1];
        String kilomet=(String) customer[2];
        gp.click(jobCardTab);
        gp.click(jobCard);
        gp.click(addJobCard);
        String s=gp.getValue(jobNo);
        gp.selectByName(driver,customerName,ten);
        gp.click(vehicleName);
        gp.select(vehicleName);
        gp.select(repair);
        gp.select(assignTo);
        gp.type(serviceCharge,gia);
        gp.click(share);
        gp.click(saveAndContinueBtn);
        gp.type(kmsRun, kilomet);
        String email=gp.getEmailDB(ten);
        gp.click(submit);
        System.out.println(email);
        String titleSV="Your recent Vehicle service request is successful and jobcard "+s+" is created for you.";
        System.out.println(titleSV+"                         "+s);
        Object result = MailValidate.checkServiceMail(
                "imap.gmail.com",
                email, emailPW,
                titleSV,
                ten, s, "2025-06-11", "garage"
        );
        TestUtils.checkAndUpdate(driver,result,true, new Object[]{category, step, data, expect, rowNum},null,SHEET_NAME,excelPath);
    }

    @Test(dataProvider = "Data", priority = 2)
    public void case2(String category, String step, String data, String expect, Integer rowNum) throws InterruptedException, SQLException {
        Object[] customer = ExcelUtils.dataJC(data);
        String price = (String) customer[0];
        String assign=(String) customer[1];
        String kms=(String)customer[2];
        String observationPoint=(String) customer[3];
        gp.click(addJobCard);
        gp.select(customerName);
        Thread.sleep(200);
        String jc=gp.getValue(jobNo);
        gp.click(vehicleName);
        System.out.println(jc+" nguyen t                                     phan");
        gp.type(serviceCharge,price);
        gp.selectVehicle(driver);
        gp.selectOptionByText(driver,assignTo,assign);
        gp.select(repair);
        gp.click(saveAndContinueBtn);
        gp.type(kmsRun,kms);
        gp.click(observationList);
        List<String> point=gp.clickPanel(driver,observationPoint,2);
        gp.click(submitOB);
        gp.click(submit);
        gp.click(moreBtn);
        gp.click(processJob);
        gp.type(kmsRun,kms);
        String x=gp.getText(assignTo);
        gp.type(date,"2025-12-20");
        gp.click(obPoints);
        List<String> point2=gp.getServiceIds(driver);
        // ham de so sanh point1 va poin2
        String ob=gp.selectProduct(driver,3);
        gp.click(submitJB);
        gp.click(moreBtn);
        gp.click(createInvoice);
        Thread.sleep(1000);
        double total = Double.parseDouble(gp.getValue(grandTotal));
        System.out.println(total+"      day la tong tien");
        double sum= total;
        gp.selectPayment(driver,"1");
        gp.select(paymentType);
        gp.click(submitEnd);
        Thread.sleep(300);
        gp.click(jobCardTab);
        gp.click(gatePass);
        gp.click(addJobCard);
        gp.selectOptionByText(driver,jobCardNo,jc);
        gp.click(submitGP);
        Map<String,Object> actual=gp.compareGatepassData(driver,jc,total,sum);
        Boolean expectedValid = (boolean) actual.get("valid");
        System.out.println(expectedValid);
        TestUtils.checkAndUpdate(driver,expectedValid,true, new Object[]{category, step, data, expect, rowNum},null,SHEET_NAME,excelPath);
    }

    @Test(dataProvider = "Data", priority = 3)
    public void case3(String category, String step, String data, String expect, Integer rowNum) throws InterruptedException, SQLException {
        Object[] customer = ExcelUtils.dataJC(data);
        String jc="J000121";//trang thai OPEN
        String price = (String) customer[0];
        String assign=(String) customer[1];
        String kms=(String)customer[2];
        String observationPoint=(String) customer[3];
       // tìm kiếm xong click button Ba chấm
        gp.click(jobCardTab);
        gp.click(jobCard);
        gp.type(search,jc);
        gp.click(moreBtn);
        gp.click(processJob);
        gp.type(kmsRun,kms);
        String x=gp.getText(assignTo);
        gp.type(date,"2025-12-20");
        gp.click(obPoints);
        List<String> point2=gp.getServiceIds(driver);
        // ham de so sanh point1 va poin2
        String ob=gp.selectProduct(driver,3);
        gp.click(submitJB);
        gp.type(search,jc);
        gp.click(moreBtn);
        gp.click(createInvoice);
        Thread.sleep(1000);
        double total = Double.parseDouble(gp.getValue(grandTotal));
        System.out.println(total+"      day la tong tien");
        double sum= total;
        gp.selectPayment(driver,"2");
        gp.select(paymentType);
        gp.click(submitEnd);
        gp.click(jobCardTab);
        gp.click(gatePass);
        gp.click(addJobCard);
        Thread.sleep(300);
        gp.selectOptionByText(driver,jobCardNo,jc);
        gp.click(submitGP);
        Thread.sleep(300);
        gp.type(search,jc);
        Map<String,Object> actual=gp.compareGatepassData(driver,jc,total,sum);
        Boolean expectedValid = (boolean) actual.get("valid");
        System.out.println(expectedValid);
        TestUtils.checkAndUpdate(driver,expectedValid,true, new Object[]{category, step, data, expect, rowNum},null,SHEET_NAME,excelPath);
    }

    @Test(dataProvider = "Data", priority = 4)
    public void case4(String category, String step, String data, String expect, Integer rowNum) throws InterruptedException, SQLException {
        Object[] customer = ExcelUtils.dataJC(data);
        String jc="J000120"; //trang thai COMPLETE nhung ch thanh toan
        String price = (String) customer[0];
        String assign=(String) customer[1];
        String kms=(String)customer[2];
        String observationPoint=(String) customer[3];
        // tìm kiếm xong click button Ba chấm
        gp.click(jobCardTab);
        gp.click(jobCard);
        gp.type(search,jc);
        gp.click(moreBtn);
        gp.click(createInvoice);
        Thread.sleep(1000);
        double total = Double.parseDouble(gp.getValue(grandTotal));
        System.out.println(total+"      day la tong tien");
        double sum=gp.getChargeByJobNo(jc);
        System.out.println(sum+"                                           day la tong tien");
        gp.selectPayment(driver,"0");
        gp.click(submitEnd);
        Thread.sleep(500);
        gp.click(jobCardTab);
        gp.click(gatePass);
        Thread.sleep(200);
        gp.click(addJobCard);
        Thread.sleep(200);
        gp.selectOptionByText(driver,jobCardNo,jc);
        gp.click(submitGP);
        gp.type(search,jc);
        Map<String,Object> actual=gp.compareGatepassData(driver,jc,total,sum);
        Boolean expectedValid = (boolean) actual.get("valid");
        System.out.println(expectedValid);
        TestUtils.checkAndUpdate(driver,expectedValid,true, new Object[]{category, step, data, expect, rowNum},null,SHEET_NAME,excelPath);
    }

    @Test(dataProvider = "Data", priority = 5)
    public void case5(String category, String step, String data, String expect, Integer rowNum) throws SQLException, InterruptedException {
        Object[] customer = ExcelUtils.dataJC(data);
        String jc="J000134";// CO IT NHAT 1 OBSERVATION DE DOI TRANG THAI VA PHAI CHUYEN TU TRANG THAI DA NHAP CAI DATE O CHO PRCOCESSJOB ROI
        String price = (String) customer[0];
        String nameSV=(String) customer[1];
        String priceSC=(String)customer[2];
        String observationPoint=(String) customer[3];
        // tìm kiếm xong click button Ba chấm
        gp.click(jobCardTab);
        gp.click(jobCard);
        gp.type(search,jc);
        gp.click(moreBtn);
        gp.click(processJob);
        double sum= gp.getChargeByJobNo(jc)+Double.parseDouble(priceSC);
        System.out.println(sum);
        gp.click(obPoints);
        gp.click(noRadionBtn);
        gp.click(addService);
        Thread.sleep(500);
        gp.type(otherProduct,nameSV);
        gp.type(priceProduct,priceSC);
        gp.click(submitJB);
        gp.type(search,jc);
        gp.click(moreBtn);
        gp.click(createInvoice);
        Thread.sleep(500);
        double total = Double.parseDouble(gp.getValue(grandTotal));
        System.out.println(total+"      day la tong tien");
        gp.selectPayment(driver,"1");
        gp.select(paymentType);
        gp.click(submitEnd);
        Thread.sleep(500);
        gp.click(jobCardTab);
        gp.click(gatePass);
        gp.click(addJobCard);
        gp.selectOptionByText(driver,jobCardNo,jc);
        gp.click(submitGP);
        Thread.sleep(500);
        Map<String,Object> actual=gp.compareGatepassData(driver,jc,total,sum);
        Boolean expectedValid = (boolean) actual.get("valid");
        System.out.println(expectedValid);
        TestUtils.checkAndUpdate(driver,expectedValid,true, new Object[]{category, step, data, expect, rowNum},null,SHEET_NAME,excelPath);
    }

    @Test(dataProvider = "Data", priority = 6)
    public void case6(String category, String step, String data, String expect, Integer rowNum) throws SQLException, InterruptedException {
        Object[] customer = ExcelUtils.dataJC(data);
        String jc="J000133";// cai nay phai co tren 2 OBservation List de xoa cai hang thu 2 di
        String price = (String) customer[0];
        String nameSV=(String) customer[1];
        String priceSC=(String)customer[2];
        String observationPoint=(String) customer[3];
        // tìm kiếm xong click button Ba chấm
        gp.click(jobCardTab);
        gp.click(jobCard);
        gp.type(search,jc);
        gp.click(moreBtn);
        gp.click(processJob);
        gp.click(obPoints);
        gp.click(deleteOB);
        double sum=gp.sumPrice(driver,table)+gp.getChargeByJobNo(jc);
        System.out.println(sum+"           day la tong luc tao");
        gp.click(submitJB);
        gp.type(search,jc);
        gp.click(moreBtn);
        gp.click(createInvoice);
        Thread.sleep(500);
        double total = Double.parseDouble(gp.getValue(grandTotal));
        System.out.println(total+"      day la tong tien");
        gp.selectPayment(driver,"1");
        gp.select(paymentType);
        gp.click(submitEnd);
        Thread.sleep(500);
        gp.click(jobCardTab);
        gp.click(gatePass);
        gp.click(addJobCard);
        gp.selectOptionByText(driver,jobCardNo,jc);
        gp.click(submitGP);
        gp.type(search,jc);
        Thread.sleep(500);
        Map<String,Object> actual=gp.compareGatepassData(driver,jc,total,sum);
        Boolean expectedValid = (boolean) actual.get("valid");
        System.out.println(expectedValid);
        TestUtils.checkAndUpdate(driver,expectedValid,true, new Object[]{category, step, data, expect, rowNum},null,SHEET_NAME,excelPath);
    }

    @Test(dataProvider = "Data", priority = 7)
    public void case7(String category, String step, String data, String expect, Integer rowNum) throws SQLException, InterruptedException {
        Object[] customer = ExcelUtils.dataJC(data);
        String jc="J000132";// cai nay phai co tren 2 OBservation List de xoa cai hang thu 2 di NHO CHON SAN JOBCARD nao co O 4="CYCLIC"
        String sl = (String) customer[0];
        String name=(String) customer[1];
        String priceSC=(String)customer[2];
        String observationPoint=(String) customer[3];
        // tìm kiếm xong click button Ba chấm
        gp.click(jobCardTab);
        gp.click(jobCard);
        gp.type(search,jc);
        gp.click(moreBtn);
        gp.click(processJob);
        gp.click(obPoints);
        String x=gp.getUrl();
        Thread.sleep(400);
        gp.typeByJs(driver,quantity,sl);
        int quantityUI=Integer.parseInt(sl);
        int quantityDB=gp.getProductQuantity(name);
        gp.click(submitJB);
        String y=gp.getUrl();
        Object actual=gp.maxQuantity(x,y,quantityUI,quantityDB);
        TestUtils.checkAndUpdate(driver,actual,true, new Object[]{category, step, data, expect, rowNum},null,SHEET_NAME,excelPath);
    }



    //case 6 van dang loi
//    @Test(dataProvider = "Data", priority = 6)
//    public void case6(String category, String step, String data, String expect, Integer rowNum) throws SQLException, InterruptedException {
//        Object[] customer = ExcelUtils.dataJC(data);
//        String jc="J000184";// cai nay phai co tren 2 OBservation List de xoa cai hang thu 2 di
//        // tìm kiếm xong click button Ba chấm
//        gp.click(jobCardTab);
//        gp.click(jobCard);
//        gp.type(search,jc);
//        gp.click(moreBtn);
//        gp.click(viewInvoice);
//        Object result = gp.comparePdfWithWebData(driver,pdfBtn);
//        TestUtils.checkAndUpdate(driver,result,true, new Object[]{category, step, data, expect, rowNum},null,SHEET_NAME,excelPath);
//    }
   // them 1 case Edit xong co gui MAIL

}
