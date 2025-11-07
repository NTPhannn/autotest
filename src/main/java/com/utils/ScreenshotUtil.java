package com.utils;

import org.openqa.selenium.*;
import org.openqa.selenium.Dimension;
import org.openqa.selenium.Point;

import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.File;
import java.util.Map;

public class ScreenshotUtil {
    public static String captureElementScreenshot(WebDriver driver, By locator, String fileName)  throws  Exception{
        WebElement element = driver.findElement(locator);


        ((JavascriptExecutor) driver).executeScript(
                "arguments[0].scrollIntoView({block: 'center', inline: 'nearest'});", element);
        Thread.sleep(500); // đợi scroll ổn định

        // Chụp toàn màn hình
        File screenshot = ((TakesScreenshot) driver).getScreenshotAs(OutputType.FILE);
        BufferedImage fullImg = ImageIO.read(screenshot);

        // Lấy vị trí element trong viewport (boundingClientRect)
        Number dpr = (Number) ((JavascriptExecutor) driver).executeScript("return window.devicePixelRatio;");
        Map<String, Number> rect = (Map<String, Number>) ((JavascriptExecutor) driver)
                .executeScript("var r = arguments[0].getBoundingClientRect();" +
                        "return {x: r.left, y: r.top, width: r.width, height: r.height};", element);

        int x = (int) (rect.get("x").doubleValue() * dpr.doubleValue());
        int y = (int) (rect.get("y").doubleValue() * dpr.doubleValue());
        int width = (int) (rect.get("width").doubleValue() * dpr.doubleValue());
        int height = (int) (rect.get("height").doubleValue() * dpr.doubleValue());

        // Vẽ highlight lên ảnh
        Graphics2D g2d = fullImg.createGraphics();
        g2d.setColor(Color.RED);
        g2d.setStroke(new BasicStroke(3));
        g2d.drawRect(x, y, width, height);
        g2d.dispose();

        // Lưu file
        File dest = new File(fileName);
        ImageIO.write(fullImg, "png", dest);

        return dest.getAbsolutePath();
    }
}
