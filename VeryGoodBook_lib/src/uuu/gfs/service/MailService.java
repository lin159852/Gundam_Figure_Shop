package uuu.gfs.service;

import java.io.File;
import java.io.StringWriter;
import java.net.URL;
import java.util.HashMap;
import java.util.Map;
import java.util.MissingResourceException;
import java.util.Properties;
import java.util.ResourceBundle;
import java.util.logging.Level;
import java.util.logging.Logger;

import javax.activation.DataHandler;
import javax.activation.DataSource;
import javax.activation.FileDataSource;
import javax.mail.BodyPart;
import javax.mail.Message;
import javax.mail.PasswordAuthentication;
import javax.mail.Session;
import javax.mail.Transport;
import javax.mail.internet.InternetAddress;
import javax.mail.internet.MimeBodyPart;
import javax.mail.internet.MimeMessage;
import javax.mail.internet.MimeMultipart;

import freemarker.template.Configuration;
import freemarker.template.Template;
import freemarker.template.TemplateExceptionHandler;

/**
 *
 * @author Administrator
 */
public class MailService {

    //寄信設定檔: VeryGoodBook_lib/src/uuu/gfs/service/mail.properties(讀法同CustomersDAO讀mysql_jdbc.properties)
    //這個檔案放真正的寄件帳號與密碼，已列在.gitignore不進版控；第一次使用時把同資料夾的mail.properties.example複製成mail.properties再填值
    private static final String MAIL_CONFIG = "uuu.gfs.service.mail";

    /**
     * 讀取mail.properties，建立寄信用的Session(三個寄信方法共用)
     * @return 設定齊全時回傳Session；找不到設定檔或缺少欄位時回傳null，呼叫端看到null就略過寄信
     */
    private static Session createSession() {
        final String host, port, username, password; //SMTP伺服器、連接埠、寄件帳號、寄件帳號的密碼(Gmail要用應用程式密碼)
        try {
            ResourceBundle bundle = ResourceBundle.getBundle(MAIL_CONFIG); //從classpath讀取mail.properties
            host = bundle.getString("mail.smtp.host").trim();              //trim(): 去掉設定值前後不小心多打的空白
            port = bundle.getString("mail.smtp.port").trim();
            username = bundle.getString("mail.username").trim();
            password = bundle.getString("mail.password").trim();
        } catch (MissingResourceException ex) { //找不到mail.properties，或檔案裡少了上面任一個欄位
            String what = ex.getKey().isEmpty() ? "設定檔mail.properties" : "mail.properties裡的" + ex.getKey(); //getKey()是空字串代表整個檔案都找不到
            Logger.getLogger(MailService.class.getName()).log(Level.SEVERE,
                    "找不到" + what + "，這封信不會寄出。請把uuu/gfs/service/mail.properties.example複製成mail.properties並填入寄信帳號與密碼");
            return null; //不丟出例外: 寄不了信不能讓註冊、結帳、忘記密碼等功能跟著出錯
        }

        Properties props = new Properties();                 //JavaMail的連線設定
        props.put("mail.smtp.host", host);                   //SMTP伺服器
        props.put("mail.smtp.auth", "true");                 //寄信前要先用帳號密碼登入
        props.put("mail.smtp.starttls.enable", "true");      //伺服器支援時改用加密連線(Gmail的587連接埠需要)
        props.put("mail.smtp.port", port);                   //SMTP連接埠
        props.put("mail.smtp.connectiontimeout", "10000");   //連線到SMTP伺服器最多等10秒(單位毫秒)，連不上就算寄信失敗；JavaMail預設是無限等待，頁面會一直卡住
        props.put("mail.smtp.timeout", "10000");             //等待SMTP伺服器回應最多10秒
        props.put("mail.smtp.writetimeout", "10000");        //送出信件資料最多10秒

        //以下是原本程式就有的IMAP(讀信)設定，寄信時用不到，照原樣保留
        props.put("mail.imap.ssl.enable", "true"); // required for Gmail
        props.put("mail.imap.sasl.enable", "true");
        props.put("mail.imap.auth.login.disable", "true");
        props.put("mail.imap.auth.plain.disable", "true");

        return Session.getInstance(props,
                new javax.mail.Authenticator() {             //JavaMail登入SMTP伺服器時會呼叫這裡取得帳號密碼
            protected PasswordAuthentication getPasswordAuthentication() {
                return new PasswordAuthentication(username, password);
            }
        });
    }

    public static void sendHelloMailWithLogo(String to) {
        if (to == null) 
            throw new IllegalArgumentException("email不得為null");
        

        //SMTP伺服器與寄件帳號改從mail.properties讀取(不再寫死在程式碼裡)，三個寄信方法共用createSession()
        Session session = createSession();
        if (session == null) {
            return; //沒有寄信設定: 原因已記錄在log，略過寄信，網站其他功能照常運作
        }
        try {       
            // 以下建立message物件作為mail的內容
            Message message = new MimeMessage(session);

            // Set 收件email: header field of the header.
            message.setRecipients(Message.RecipientType.TO, InternetAddress.parse(to));

            // Set Subject: header field
            message.setSubject("歡迎光臨！鋼彈模型店"); //非常好書改成你的網站名稱

            // This mail has 2 part, the BODY and the embedded image
            MimeMultipart multipart = new MimeMultipart("related");

            // first part (the html)            
            BodyPart messageBodyPart = new MimeBodyPart();

            Map<String, Object> map = new HashMap<>();
            map.put("title", "鋼彈模型店-感謝您成功註冊為會員"); //非常好書改成你的網站名稱
            String ipAddress = java.net.InetAddress.getLocalHost().getHostAddress();
            map.put("host", ipAddress);
            map.put("contextPath", "gfs"); //改成你的contextPath
            map.put("port", "8080");
            map.put("webSiteName", "鋼彈模型店"); //非常好書改成你的網站名稱
            //map.put("bolabola", "廢話太多囉^∇^凸");
            String htmlText = MailService.processTemplateWithMap("welcome.ftl", map); //使用的ftl模板
            messageBodyPart.setContent(htmlText, "text/html;charset=utf-8");
            // add it
            multipart.addBodyPart(messageBodyPart);

            // second part (the image)
            String filename = "ftl/GFS_icon.png";
            messageBodyPart = new MimeBodyPart();

            //取得網站上的圖檔
            ClassLoader classLoader = Thread.currentThread().getContextClassLoader();
            URL url = classLoader.getResource("/" + filename);
            System.out.println("url = " + url);
            String imagePath = filename;
            if (url != null) {
                imagePath = url.getPath();
            }
            System.out.println("imagePath = " + imagePath);

            DataSource fds = new FileDataSource(imagePath);
            messageBodyPart.setDataHandler(new DataHandler(fds));
            messageBodyPart.setFileName(filename);
            messageBodyPart.setHeader("Content-ID", "<image>");

            // add image to the multipart
            multipart.addBodyPart(messageBodyPart);

            // put everything together
            message.setContent(multipart);
            // Send message
            Transport.send(message);

            System.out.println("Sent message successfully....");
        } catch (Exception ex) {
            System.out.println("ex = " + ex);
            if (ex.getCause() != null) {
                System.out.println("ex.getCause():" + ex.getCause());
            }
        }
    }

    public static String processTemplateWithMap(String fileName, Map map) {
        final String ftlDir = "ftl";
        try {

            ClassLoader classLoader = Thread.currentThread().getContextClassLoader();
            URL url = classLoader.getResource("/" + ftlDir);
            System.out.println("url = " + url);
            String ftlPath = ftlDir;
            if (url != null) {
                ftlPath = url.getPath();
            }
            System.out.println("ftlPath = " + ftlPath);
            File dir = new File(ftlPath);

            Configuration cfg = new Configuration(Configuration.VERSION_2_3_23);
            cfg.setDirectoryForTemplateLoading(dir);
            cfg.setDefaultEncoding("UTF-8");
            cfg.setTemplateExceptionHandler(TemplateExceptionHandler.RETHROW_HANDLER);
            Template template = cfg.getTemplate(fileName);
            try (StringWriter stringWriter = new StringWriter();) {
                template.process(map, stringWriter);
                System.out.println(stringWriter);
                return stringWriter.toString();
            }
        } catch (Exception ex) {
            Logger.getLogger(MailService.class.getName()).log(Level.SEVERE, "取得Email樣本檔案(" + fileName + ")失敗", ex);
            throw new RuntimeException("取得Email樣本檔案(" + fileName + ")失敗", ex);
        }
    }
    
    public static void sendCheckOutSuccess(String to, int orderId) {
        if (to == null) 
            throw new IllegalArgumentException("email不得為null");
        

        //SMTP伺服器與寄件帳號改從mail.properties讀取(不再寫死在程式碼裡)，三個寄信方法共用createSession()
        Session session = createSession();
        if (session == null) {
            return; //沒有寄信設定: 原因已記錄在log，略過寄信，網站其他功能照常運作
        }
        try {       
            // 以下建立message物件作為mail的內容
            Message message = new MimeMessage(session);

            // Set 收件email: header field of the header.
            message.setRecipients(Message.RecipientType.TO, InternetAddress.parse(to));

            // Set Subject: header field
            message.setSubject("歡迎光臨！鋼彈模型店"); //非常好書改成你的網站名稱

            // This mail has 2 part, the BODY and the embedded image
            MimeMultipart multipart = new MimeMultipart("related");

            // first part (the html)            
            BodyPart messageBodyPart = new MimeBodyPart();

            Map<String, Object> map = new HashMap<>();
            map.put("title", "鋼彈模型店-感謝您的購買-點擊下列圖片即可查看訂單"); //非常好書改成你的網站名稱
            String ipAddress = java.net.InetAddress.getLocalHost().getHostAddress();
            map.put("host", ipAddress);
            map.put("contextPath", "gfs"); //改成你的contextPath
            map.put("port", "8080");
            map.put("webSiteName", "鋼彈模型店"); //非常好書改成你的網站名稱
            map.put("orderId", orderId);
            //map.put("bolabola", "廢話太多囉^∇^凸");
            String htmlText = MailService.processTemplateWithMap("check_out_success.ftl", map);
            messageBodyPart.setContent(htmlText, "text/html;charset=utf-8");
            // add it
            multipart.addBodyPart(messageBodyPart);

            // second part (the image)
            String filename = "ftl/GFS_icon.png";
            messageBodyPart = new MimeBodyPart();

            //取得網站上的圖檔
            ClassLoader classLoader = Thread.currentThread().getContextClassLoader();
            URL url = classLoader.getResource("/" + filename);
            System.out.println("url = " + url);
            String imagePath = filename;
            if (url != null) {
                imagePath = url.getPath();
            }
            System.out.println("imagePath = " + imagePath);

            DataSource fds = new FileDataSource(imagePath);
            messageBodyPart.setDataHandler(new DataHandler(fds));
            messageBodyPart.setFileName(filename);
            messageBodyPart.setHeader("Content-ID", "<image>");

            // add image to the multipart
            multipart.addBodyPart(messageBodyPart);

            // put everything together
            message.setContent(multipart);
            // Send message
            Transport.send(message);

            System.out.println("Sent message successfully....");
        } catch (Exception ex) {
            System.out.println("ex = " + ex);
            if (ex.getCause() != null) {
                System.out.println("ex.getCause():" + ex.getCause());
            }
        }
    }

    //忘記密碼功能: 寄送重設密碼信，to=收件者email、token=重設密碼憑證(組進信中連結)，由ForgotPasswordServlet呼叫
    //回傳true代表信已寄出；false代表沒寄成(沒有寄信設定或SMTP伺服器出錯，原因記錄在log)，ForgotPasswordServlet據此提示使用者
    public static boolean sendResetPasswordMail(String to, String token) {
        if (to == null)
            throw new IllegalArgumentException("email不得為null");  //沒有收件者無法寄信
        if (token == null)
            throw new IllegalArgumentException("token不得為null"); //沒有token組不出重設連結


        //SMTP伺服器與寄件帳號改從mail.properties讀取(不再寫死在程式碼裡)，三個寄信方法共用createSession()
        Session session = createSession();
        if (session == null) {
            return false; //沒有寄信設定(原因已記錄在log): 回傳false讓頁面提示寄信失敗，而不是顯示已寄出
        }
        try {
            // 以下建立message物件作為mail的內容
            Message message = new MimeMessage(session);

            // Set 收件email: header field of the header.
            message.setRecipients(Message.RecipientType.TO, InternetAddress.parse(to));

            // Set Subject: header field
            message.setSubject("鋼彈模型店-重設密碼通知"); //非常好書改成你的網站名稱

            // This mail has 2 part, the BODY and the embedded image
            MimeMultipart multipart = new MimeMultipart("related");

            // first part (the html)
            BodyPart messageBodyPart = new MimeBodyPart();

            //以下map中的key會代入reset_password.ftl模板裡對應的${key}變數
            Map<String, Object> map = new HashMap<>();
            map.put("title", "鋼彈模型店-重設密碼通知"); //非常好書改成你的網站名稱
            String ipAddress = java.net.InetAddress.getLocalHost().getHostAddress(); //取得本機IP作為信中連結的主機位址
            map.put("host", ipAddress);
            map.put("contextPath", "gfs"); //改成你的contextPath
            map.put("port", "8080");
            map.put("webSiteName", "鋼彈模型店"); //非常好書改成你的網站名稱
            map.put("token", token); //重設密碼憑證，模板用它組成連結 http://host:port/gfs/reset_password.do?token=xxx
            map.put("expireMinutes", CustomerService.RESET_TOKEN_VALID_MINUTES); //連結有效分鐘數(30分鐘)，顯示在信件內文提醒使用者
            String htmlText = MailService.processTemplateWithMap("reset_password.ftl", map); //使用的ftl模板
            messageBodyPart.setContent(htmlText, "text/html;charset=utf-8");
            // add it
            multipart.addBodyPart(messageBodyPart);

            // second part (the image)
            String filename = "ftl/GFS_icon.png";
            messageBodyPart = new MimeBodyPart();

            //取得網站上的圖檔
            ClassLoader classLoader = Thread.currentThread().getContextClassLoader();
            URL url = classLoader.getResource("/" + filename);
            System.out.println("url = " + url);
            String imagePath = filename;
            if (url != null) {
                imagePath = url.getPath();
            }
            System.out.println("imagePath = " + imagePath);

            DataSource fds = new FileDataSource(imagePath);
            messageBodyPart.setDataHandler(new DataHandler(fds));
            messageBodyPart.setFileName(filename);
            messageBodyPart.setHeader("Content-ID", "<image>");

            // add image to the multipart
            multipart.addBodyPart(messageBodyPart);

            // put everything together
            message.setContent(multipart);
            // Send message
            Transport.send(message);

            System.out.println("Sent message successfully....");
            return true; //寄出成功
        } catch (Exception ex) {
            System.out.println("ex = " + ex);
            if (ex.getCause() != null) {
                System.out.println("ex.getCause():" + ex.getCause());
            }
            return false; //寄信失敗(例如帳密錯誤、連不上SMTP伺服器、等待逾時)，錯誤已印在log
        }
    }
}
