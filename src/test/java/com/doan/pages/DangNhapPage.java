package com.doan.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;

public class DangNhapPage extends BasePage  {
    private static final By emailField= By.cssSelector("#user_login");
    private static final By passwordField=By.cssSelector("#user_pass");
    private static final By loginBtn=By.cssSelector("#wp-submit");
    private By errorMessage = By.id("errorMsg");
    public DangNhapPage(WebDriver driver){
        super(driver);
    }
    public void enterEmail(String email){
        type(emailField,email);
    }
    public void enterPassword(String password){
        type(passwordField,password);
    }
    public void clickLogin(){
        click(loginBtn);
    }
    public PhieuSuaChuaPage dn(String email, String password) {
        enterEmail(email);
        enterPassword(password);
        clickLogin();
        click(By.xpath("//button[normalize-space()='OK']"));
        click(By.cssSelector("a[href='/orders']"));
        click(By.xpath("//span[contains(text(),'Thêm phiếu mới')]"));
        return new PhieuSuaChuaPage(this.driver);// sau khi login xong tra ve page ke tiep
    }

    public ProductPage dn1(String email, String password) {
        enterEmail(email);
        enterPassword(password);
        clickLogin();
        click(By.cssSelector("#dropdownMenuButtonAction"));
        click(By.cssSelector("a[href='http://localhost/garage/product/add']"));
        return new ProductPage(this.driver);// sau khi login xong tra ve page ke tiep
    }

    public CreateProductPage dn2(String email, String password){
        enterEmail(email);
        enterPassword(password);
        clickLogin();
        click(By.cssSelector("#dropdownMenuButtonAction"));
        click(By.cssSelector("a[href='http://localhost/garage/product/add']"));
        return new CreateProductPage(this.driver);// sau khi login xong tra ve page ke tiep
    }

    public CreateProductPage dn3(String email, String password){
        enterEmail(email);
        enterPassword(password);
        clickLogin();
        click(By.xpath("//a[normalize-space()='Inventory']"));
        click(By.xpath("//a[@href='http://localhost/garage/product/list']"));
        return new CreateProductPage(this.driver);// sau khi login xong tra ve page ke tiep
    }

    public DashboardPage dn4(String email, String password){
        enterEmail(email);
        enterPassword(password);
        clickLogin();
        return new DashboardPage(this.driver);// sau khi login xong tra ve page ke tiep
    }
    public DashboardPage dn5(String email, String password){
        enterEmail(email);
        enterPassword(password);
        clickLogin();
        return new DashboardPage(this.driver);// sau khi login xong tra ve page ke tiep
    }

    public GatePassPage gatePass(String email, String password){
        enterEmail(email);
        enterPassword(password);
        clickLogin();
        return new GatePassPage(this.driver);// sau khi login xong tra ve page ke tiep
    }

    public JobCardPage jobCard(String email, String password){
        enterEmail(email);
        enterPassword(password);
        clickLogin();
        return new JobCardPage(this.driver);// sau khi login xong tra ve page ke tiep
    }
    public ServiceReportPage serviceReport(String email, String password){
        enterEmail(email);
        enterPassword(password);
        clickLogin();
        return new ServiceReportPage(this.driver);// sau khi login xong tra ve page ke tiep
    }



    private By dashboardLocator = By.xpath("//a[contains(text(),'Tổng quan')]"); // thay id đúng với hệ thống của bạn

    public boolean isLoginSuccess() {
        try {
            WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(5));
            WebElement dashboard = wait.until(ExpectedConditions.visibilityOfElementLocated(dashboardLocator));
            return dashboard.isDisplayed();
        } catch (TimeoutException e) {
            return false;
        }
    }

    public PhieuSuaChuaDashboardPage db(String email, String password) throws InterruptedException {
        enterEmail(email);
        Thread.sleep(1000);
        enterPassword(password);
        Thread.sleep(2000);
        clickLogin();
        Thread.sleep(1000);
        click(By.xpath("//button[normalize-space()='OK']"));
        Thread.sleep(1000);
        click(By.cssSelector("a[href='/orders']"));
        Thread.sleep(1000);
        return new PhieuSuaChuaDashboardPage(this.driver);// sau khi login xong tra ve page ke tiep
    }

}
