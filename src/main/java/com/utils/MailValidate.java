
package com.utils;
import jakarta.mail.*;
import jakarta.mail.internet.MimeMultipart;
import jakarta.mail.search.SubjectTerm;
import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;

import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.Properties;
import java.util.regex.Matcher;
import java.util.regex.Pattern;


public class MailValidate {

    public static Object checkServiceMail(
            String host, String user, String password,
            String titleSV,
            String customername, String jobcardnumber, String service_date, String system_name) {

        StringBuilder errors = new StringBuilder();
        try {

            Properties props = new Properties();
            props.put("mail.store.protocol", "imaps");
            props.put("mail.imaps.ssl.enable", "true");
            props.put("mail.imaps.port", "993");

            Session session = Session.getInstance(props);
            Store store = session.getStore("imaps");
            store.connect(host, user, password);

            Folder inbox = store.getFolder("INBOX");
            inbox.open(Folder.READ_ONLY);

            Message[] messages = null;
            long startTime = System.currentTimeMillis();

            while ((System.currentTimeMillis() - startTime) < 30000) {
                messages = inbox.search(new SubjectTerm(titleSV));
                if (messages != null && messages.length > 0) break;
                System.out.println("Chưa thấy email, chờ thêm 5s...");
                Thread.sleep(5000);
            }

            if (messages == null || messages.length == 0) {
                errors.append("Không tìm thấy email có tiêu đề: ").append(titleSV);
                inbox.close(false);
                store.close();
                return errors.toString();
            }

            // 3️⃣ Lấy mail mới nhất
            Message message = messages[messages.length - 1];
            String htmlContent = safeReadMailContent(message);

            if (htmlContent.isEmpty()) {
                errors.append("Không đọc được nội dung mail.");
            }

            System.out.println("HTML gốc đọc được:\n" + htmlContent);

            // 4️⃣ Trích xuất nội dung có cấu trúc
            MailNote mailNote = extractMailNoteFromHtml(htmlContent);

            System.out.println("MailNote trích xuất được:");
            System.out.println("Header: " + mailNote.getHeader());
            System.out.println("Text: " + mailNote.getText());
            System.out.println("Attach: " + mailNote.getAttach());

            // 5️⃣ Kiểm tra placeholder & dữ liệu
            String mailText = mailNote.getText().replaceAll("\\s+", " ").trim();

            if (mailText.contains("{Customer_name}") ||
                    mailText.contains("{jobcard_number}") ||
                    mailText.contains("{service_date}") ||
                    mailText.contains("{system_name}")) {
                errors.append("Placeholder chưa được thay thế dữ liệu. ");
            }

            if (!mailText.contains(customername))
                errors.append("Không chứa Customer_name: ").append(customername).append(". ");
            if (!mailText.contains(jobcardnumber))
                errors.append("Không chứa Jobcard_number: ").append(jobcardnumber).append(". ");
            if (!mailText.contains(service_date))
                errors.append("Không chứa Service_date: ").append(service_date).append(". ");
            if (!mailText.contains(system_name))
                errors.append("Không chứa System_name: ").append(system_name).append(". ");

            inbox.close(false);
            store.close();

        } catch (Exception e) {
            errors.append("Lỗi khi kiểm tra mail: ").append(e.getClass().getSimpleName())
                    .append(" - ").append(e.getMessage());
        }

        return errors.length() > 0 ? errors.toString() : true;
    }


    private static String safeReadMailContent(Message message) {
        try {
            Object content = message.getContent();
            return parseMailContent(content).trim();
        } catch (Exception e) {
            try (InputStream is = message.getInputStream()) {
                return new String(is.readAllBytes(), StandardCharsets.UTF_8);
            } catch (Exception ex) {
                ex.printStackTrace();
                return "";
            }
        }
    }

    private static String parseMailContent(Object content) throws Exception {
        if (content instanceof String) return (String) content;

        if (content instanceof Multipart) {
            Multipart multipart = (Multipart) content;
            StringBuilder result = new StringBuilder();

            for (int i = 0; i < multipart.getCount(); i++) {
                BodyPart part = multipart.getBodyPart(i);

                if (part.isMimeType("text/plain")) {
                    result.append(part.getContent().toString()).append("\n");
                } else if (part.isMimeType("text/html")) {
                    Object htmlObj = part.getContent();
                    if (htmlObj instanceof String) {
                        result.append((String) htmlObj).append("\n");
                    } else {
                        try (InputStream is = part.getInputStream()) {
                            result.append(new String(is.readAllBytes(), StandardCharsets.UTF_8)).append("\n");
                        }
                    }
                } else if (part.getContent() instanceof Multipart) {
                    result.append(parseMailContent(part.getContent()));
                }
            }
            return result.toString();
        }

        return content.toString();
    }


    private static MailNote extractMailNoteFromHtml(String html) {
        Document doc = Jsoup.parse(html);
        String header = doc.select("h4").text();
        String text = doc.select("div[class*=note-card], p").text();
        String attach = extractTagContent(html, "attachment-info");
        return new MailNote(header, text, attach);
    }

    private static String extractTagContent(String html, String className) {
        Pattern pattern = Pattern.compile("<div[^>]*class=[\"']" + className + "[\"'][^>]*>(.*?)</div>", Pattern.DOTALL);
        Matcher matcher = pattern.matcher(html);
        if (matcher.find()) {
            return matcher.group(1).trim().replaceAll("\\s+", " ");
        }
        return "";
    }


    public static class MailNote {
        private String header;
        private String text;
        private String attach;
        private String subject;

        public MailNote(String header, String text, String attach) {
            this.header = header;
            this.text = text;
            this.attach = attach;
        }

        public String getHeader() { return header; }
        public String getText() { return text; }
        public String getAttach() { return attach; }
        public String getSubject() { return subject; }

        public void setSubject(String subject) { this.subject = subject; }

        @Override
        public String toString() {
            return "MailNote{" +
                    "header='" + header + '\'' +
                    ", text='" + text + '\'' +
                    ", attach='" + attach + '\'' +
                    '}';
        }
    }
}
