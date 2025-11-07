package com.doan.pages;

import org.openqa.selenium.*;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;
import java.util.List;
import java.util.Random;

public class BasePage {
    protected WebDriver driver;
    private WebDriverWait wait;

    //ham khoi tao
    public BasePage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(10));
    }

    public BasePage() {
    }


    // tim element
    protected WebElement find(By locator) {
        WebElement element = driver.findElement(locator);
        ((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView({behavior:'smooth', block:'center'});", element);
        return element;
    }

public void click(By locator) {
    try {
        WebElement element = wait.until(ExpectedConditions.presenceOfElementLocated(locator));
        wait.until(ExpectedConditions.visibilityOf(element));
        ((JavascriptExecutor) driver).executeScript(
                "window.scrollTo(0, arguments[0].getBoundingClientRect().top + window.scrollY - (window.innerHeight / 2));",
                element
        );

        ((JavascriptExecutor) driver).executeScript(
                "arguments[0].scrollIntoView({block:'center', inline:'center'});", element
        );

        Thread.sleep(300);

        try {
            element.click();
        } catch (Exception ex) {
            ((JavascriptExecutor) driver).executeScript("arguments[0].click();", element);
        }

        System.out.println("Đã scroll & click: " + locator);

    } catch (Exception e) {
        System.err.println("Lỗi khi scroll & click: " + locator + " → " + e.getMessage());
    }
}


    public void an(By locator) {
        click(locator);
    }

    public void clickJavaScript(By locator){
        ((JavascriptExecutor) driver).executeScript("arguments[0].click();", locator);
    }
    public void clearInput(WebDriver driver, By inputBy) {
        try {
            WebElement input = driver.findElement(inputBy);
            input.clear(); // xóa text
        } catch (Exception e) {
            System.err.println("Xóa dữ liệu thất bại: " + e.getMessage());
        }
    }
//    public Object validate(WebDriver driver, By messageEl, String expectedMsg) {
//        StringBuilder errors = new StringBuilder();
//        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(3));
//        String actualMsg = "";
//        boolean isMsgDisplayed = false;
//
//        try {
//            // Chờ message xuất hiện
//            WebElement msgElement = wait.until(ExpectedConditions.presenceOfElementLocated(messageEl));
//
//            // Kiểm tra có hiển thị không
//            isMsgDisplayed = msgElement.isDisplayed();
//
//            // Lấy nội dung message
//            actualMsg = msgElement.getText().trim();
//
//        } catch (TimeoutException e) {
//            // Nếu expectedMsg rỗng, bỏ qua lỗi không hiển thị
//            if (!expectedMsg.isEmpty()) {
//                errors.append("❌ Message không hiển thị trong thời gian chờ; ");
//            }
//        } catch (Exception e) {
//            errors.append("❌ Lỗi khi tìm message element: ").append(e.getMessage()).append("; ");
//        }
//
//        // Nếu message hiển thị và expectedMsg không rỗng, kiểm tra nội dung
//        if (isMsgDisplayed && !expectedMsg.isEmpty()) {
//            if (actualMsg.isEmpty()) {
//                errors.append("❌ Message rỗng; ");
//            } else if (!actualMsg.equals(expectedMsg)) {
//                errors.append("❌ Sai nội dung message. Expected: '")
//                        .append(expectedMsg)
//                        .append("' | Actual: '")
//                        .append(actualMsg)
//                        .append("'; ");
//            }
//        }
//
//        // ✅ Kết quả cuối cùng
//        if (errors.length() == 0) {
//            return true;  // Pass
//        } else {
//            return errors.toString().trim();
//        }
//    }
public Object validate(WebDriver driver, By messageEl, String expectedMsg) {
    if (expectedMsg == "") {
        return true;
    }

    StringBuilder errors = new StringBuilder();
    WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(3));
    String actualMsg = "";
    boolean isMsgDisplayed = false;

    try {
        WebElement msgElement = wait.until(ExpectedConditions.presenceOfElementLocated(messageEl));
        isMsgDisplayed = msgElement.isDisplayed();

        actualMsg = msgElement.getText().trim();

    } catch (TimeoutException e) {
        errors.append("Message không hiển thị trong thời gian chờ; ");
    } catch (Exception e) {
        errors.append("Lỗi khi tìm message element: ").append(e.getMessage()).append("; ");
    }

    if (isMsgDisplayed) {
        if (actualMsg.isEmpty()) {
            errors.append("Message rỗng; ");
        } else if (!actualMsg.equals(expectedMsg)) {
            errors.append("Sai nội dung message. Expected: '")
                    .append(expectedMsg)
                    .append("' | Actual: '")
                    .append(actualMsg)
                    .append("'; ");
        }
    } else {
        errors.append("Message không hiển thị; ");
    }
    return errors.length() == 0 ? true : errors.toString().trim();
}

    public String getPlaceholder(WebDriver driver, By inputBy) {
        try {
            WebElement input = driver.findElement(inputBy);
            String placeholder = input.getAttribute("placeholder");
            if (placeholder == null || placeholder.isEmpty()) {
                return "Không tìm thấy placeholder của ô input";
            }
            return placeholder;
        } catch (Exception e) {
            return "Lỗi khi lấy placeholder: " + e.getMessage();
        }
    }

    public void type(By locator, String text) {
        WebElement el = find(locator);
        el.click();
        el.sendKeys(Keys.CONTROL, "a");
        el.sendKeys(Keys.DELETE);

        new WebDriverWait(driver, Duration.ofSeconds(2))
                .until(ExpectedConditions.attributeToBe(el, "value", ""));

        el.sendKeys(text);
    }
    public void type2(By locator, String text) {
        WebElement el = find(locator);
        el.sendKeys(text);
    }

    public void delete(By locator){
        WebElement el = find(locator);
        el.sendKeys(Keys.CONTROL+"a");
        el.sendKeys(Keys.DELETE);
    }

    //lay text
    public String getText(By locator) {
        return find(locator).getText();
    }

    public String getValue(By locator) {
        return find(locator).getAttribute("value");
    }

    public String getUrl() {
        return driver.getCurrentUrl();
    }

    // kiem tra hien thi
    public boolean isDisplayed(By locator) {
        try {
            return find(locator).isDisplayed();
        } catch (TimeoutException | NoSuchElementException e) {
            return false;
        }
    }

    public boolean isSeleted(By locator) {
        try {
            return find(locator).isSelected();
        } catch (TimeoutException | NoSuchElementException e) {
            return false;
        }
    }
    //Click bang JavaScript do 1 so element bi che
    public void clickWithJS(By locator) {
        WebElement el = find(locator);
        JavascriptExecutor js = (JavascriptExecutor) driver;
        js.executeScript("arguments[0].click();", el);
    }

    //truyen tham so dong theo Xpath
    public By xpathWith(String template, String... params) {
        // helper: String.format-like for xpath templates
        return By.xpath(String.format(template, (Object[]) params));
    }

    //chon random 1 item trong Droplist
    public void selectDropdown(By dropdownLocator, By listItemLocator) {
        // Click mở dropdown
        WebElement dropdown = wait.until(ExpectedConditions.elementToBeClickable(dropdownLocator));
        dropdown.click();

        // Lấy toàn bộ option trong dropdown
        List<WebElement> options = wait.until(
                ExpectedConditions.visibilityOfAllElementsLocatedBy(listItemLocator)
        );

        if (!options.isEmpty()) {
            Random rand = new Random();
            int index = rand.nextInt(options.size());
            WebElement selected = options.get(index);
            selected.click();
            System.out.println("Đã chọn option random: " + selected.getText());
        } else {
            throw new RuntimeException("Không có item nào trong dropdown!");
        }
    }
    public static WebElement scrollToElement(WebDriver driver, By locator) {
        WebElement element = driver.findElement(locator);
        ((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView({behavior:'smooth', block:'center'});", element);
        return element;
    }
    public static void scrollToElementAndClick(WebDriver driver, By locator) {
        WebElement element = scrollToElement(driver, locator);
        element.click();
    }

    public void waitForMessage(WebDriver driver, By locator, int timeoutSeconds) {
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(timeoutSeconds));
        wait.until(ExpectedConditions.visibilityOfElementLocated(locator));
    }

}
