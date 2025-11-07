package doan.com;

import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.testng.annotations.Test;

import java.util.concurrent.TimeUnit;

public class TestNG {
    WebDriver driver;
    @Test
    public void Test01(){
        driver=new ChromeDriver();
        driver.get("https://anhtester.com/");
        driver.manage().window().maximize();
        driver.manage().timeouts().implicitlyWait(30, TimeUnit.SECONDS);
        driver.get("https://anhtester.com/");
    }
}
