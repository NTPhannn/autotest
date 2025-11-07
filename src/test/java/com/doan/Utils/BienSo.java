package com.doan.Utils;
import java.util.regex.Pattern;
import java.text.Normalizer;
public class BienSo {
    private static final String PLATE_REGEX = "^[0-9]{2}(?:[A-Z]\\d|[A-Z]{2})-[0-9]{4,5}$";
    private static final Pattern PLATE_PATTERN = Pattern.compile(PLATE_REGEX);

    public static boolean isValidPlate(String plate) {
        if (plate == null) return false;

        // 1) Normalize unicode (loại ký tự kết hợp), remove dots/spaces, uppercase, trim
        String normalized = Normalizer.normalize(plate, Normalizer.Form.NFC)
                .replaceAll("[\\.\\s]", "") // loại . và khoảng trắng
                .toUpperCase()
                .trim();

        // 2) Nếu người dùng nhập thiếu dấu '-', cố gắng chèn ở vị trí phù hợp
        //    (prefix length = 4: 2 digits + (letter+digit) OR 2 digits + 2 letters)
        if (!normalized.contains("-")) {
            if (normalized.matches("^[0-9]{2}[A-Z]\\d[0-9]{4,5}$") ||
                    normalized.matches("^[0-9]{2}[A-Z]{2}[0-9]{4,5}$")) {
                normalized = normalized.substring(0, 4) + "-" + normalized.substring(4);
            }
        }
        return PLATE_PATTERN.matcher(normalized).matches();
    }
}
