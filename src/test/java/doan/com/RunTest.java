package doan.com;

import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;

public class RunTest {
    public static void main(String[] args){
        System.out.println("nguyen thi phan co len");
        WebDriver driver=new ChromeDriver();
        driver.get("https://anhtester.com/");
    }
}
