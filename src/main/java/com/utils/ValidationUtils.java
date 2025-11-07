package com.utils;
import org.openqa.selenium.*;
import org.openqa.selenium.support.ui.*;
import java.time.Duration;
import java.util.*;
public class ValidationUtils {
    public static class FieldValidation {
        private final String fieldName;
        private final By fieldLocator;
        private final By messageLocator;
        private final String expectedMessage;

        public FieldValidation(String fieldName, By fieldLocator, By messageLocator, String expectedMessage) {
            this.fieldName = fieldName;
            this.fieldLocator = fieldLocator;
            this.messageLocator = messageLocator;
            this.expectedMessage = expectedMessage;
        }

        public String getFieldName() { return fieldName; }
        public By getFieldLocator() { return fieldLocator; }
        public By getMessageLocator() { return messageLocator; }
        public String getExpectedMessage() { return expectedMessage; }
    }

    public static Object validateField(WebDriver driver, By field, By messageEl, String expectedMsg) {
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
                        .append(expectedMsg).append("' | Actual: '").append(actualMsg).append("'; ");
            }
        }

        return errors.length() == 0 ? true : errors.toString().trim();
    }

}
