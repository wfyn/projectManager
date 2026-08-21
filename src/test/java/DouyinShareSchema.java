import com.google.zxing.BarcodeFormat;
import com.google.zxing.EncodeHintType;
import com.google.zxing.client.j2se.MatrixToImageWriter;
import com.google.zxing.common.BitMatrix;
import com.google.zxing.qrcode.QRCodeWriter;
import com.google.zxing.qrcode.decoder.ErrorCorrectionLevel;

import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.*;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.nio.file.Paths;
import java.security.MessageDigest;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.TreeMap;

/**
 * 抖音分享 Schema 生成工具（含 Token & Ticket 获取）
 */
public class DouyinShareSchema {

    // ========== 应用配置（替换为你的真实值）==========
    private static final String CLIENT_KEY    = "awqhhmym1dstub1z";
    private static final String CLIENT_SECRET = "2ebaa66eaf628666dd0fa9600b8e29fc"; // 控制台获取

    // 抖音开放平台接口地址
    private static final String TOKEN_URL  = "https://open.douyin.com/oauth/client_token/";
    private static final String TICKET_URL = "https://open.douyin.com/open/getticket/";

    public static void main(String[] args) throws Exception {
        // ========== 方式1：自动获取 token + ticket（推荐）==========
        String accessToken = getAccessToken();
        String ticket = getTicket(accessToken);
        System.out.println("access_token: " + accessToken);
        System.out.println("ticket      : " + ticket);

        // ========== 方式2：如果已有 ticket，直接传入 ==========
        // String ticket = "#VUui2mKjK2NEUrMzr5z7ycFc7Lk2ZQXfbi+LD8d8wrI0i4/R6aimcOI2l7J78V/+VyZOYMDnf2WJapVdFFv5vg==";

        // ========== 生成 Schema ==========
        String nonceStr  = randomNonceStr();
        String timestamp = String.valueOf(System.currentTimeMillis() / 1000);

        String signature = sign(nonceStr, ticket, timestamp);
        System.out.println("string1   : " + buildString1(nonceStr, ticket, timestamp));
        System.out.println("signature : " + signature);

        String videoPath = "https://www.usst.edu.cn/_upload/article/videos/99/cf/26e122ac43f0945edb816cdbb76d/7cdf13a9-9fec-4fa2-b0b4-4d70f5da221a.mp4";
        String title     = "标题";

        String schema = buildSchema(CLIENT_KEY, nonceStr, timestamp, signature, videoPath, title, "", "");
        System.out.println("schema    : " + schema);

        // ========== 生成二维码 ==========
        String outputPath = "douyin_share_qrcode.png";
        generateQRCode(schema, 400, outputPath);
        System.out.println("二维码已生成: " + Paths.get(outputPath).toAbsolutePath());
    }

    // ==================== 1. 获取 Access Token ====================

    /**
     * 获取 access_token（client_credential 模式）
     * 文档：https://developer.open-douyin.com/docs/resource/zh-CN/dop/develop/openapi/get-access-token
     */
    public static String getAccessToken() throws Exception {
        Map<String, String> params = new HashMap<>();
        params.put("client_key",    CLIENT_KEY);
        params.put("client_secret", CLIENT_SECRET);
        params.put("grant_type",    "client_credential");

        String response = httpPost(TOKEN_URL, params);
        System.out.println("token response: " + response);

        // 简单解析 JSON（生产环境建议用 Jackson/Gson）
        String token = extractJsonValue(response, "access_token");
        if (token == null || token.isEmpty()) {
            throw new RuntimeException("获取 access_token 失败: " + response);
        }
        return token;
    }


    // ==================== 2. 获取 Ticket ====================

    /**
     * 获取 ticket（用于签名）
     * 文档：https://developer.open-douyin.com/docs/resource/zh-CN/dop/develop/openapi/get-ticket
     */
    /**
     * 获取 ticket（用于签名）
     * access_token 放在 Header 中
     */
    public static String getTicket(String accessToken) throws Exception {
        URL url = new URL(TICKET_URL);
        HttpURLConnection conn = (HttpURLConnection) url.openConnection();
        conn.setRequestMethod("POST");
        conn.setDoOutput(true);
        conn.setRequestProperty("Content-Type", "application/json");
        conn.setRequestProperty("access-token", accessToken);  // ← 放 Header

        // 部分接口需要空 body，或传空 JSON
        try (OutputStream os = conn.getOutputStream()) {
            os.write("{}".getBytes(StandardCharsets.UTF_8));
        }

        int responseCode = conn.getResponseCode();
        InputStream is = (responseCode >= 200 && responseCode < 300)
                ? conn.getInputStream() : conn.getErrorStream();

        try (BufferedReader reader = new BufferedReader(new InputStreamReader(is, StandardCharsets.UTF_8))) {
            StringBuilder response = new StringBuilder();
            String line;
            while ((line = reader.readLine()) != null) {
                response.append(line);
            }
            String result = response.toString();
            System.out.println("ticket response: " + result);

            String ticket = extractJsonValue(result, "ticket");
            if (ticket == null || ticket.isEmpty()) {
                throw new RuntimeException("获取 ticket 失败: " + result);
            }
            return ticket;
        }
    }

    // ==================== 3. 签名 & Schema 构建 ====================

    public static String sign(String nonceStr, String ticket, String timestamp) throws Exception {
        return md5(buildString1(nonceStr, ticket, timestamp));
    }

    private static String buildString1(String nonceStr, String ticket, String timestamp) {
        TreeMap<String, String> params = new TreeMap<>();
        params.put("nonce_str", nonceStr);
        params.put("ticket",    ticket);
        params.put("timestamp", timestamp);

        StringBuilder sb = new StringBuilder();
        for (Map.Entry<String, String> e : params.entrySet()) {
            if (sb.length() > 0) sb.append("&");
            sb.append(e.getKey()).append("=").append(e.getValue());
        }
        return sb.toString();
    }

    public static String buildSchema(String clientKey, String nonceStr,
                                     String timestamp, String signature,
                                     String videoPath, String title,
                                     String hashtags, String state) throws Exception {
        StringBuilder sb = new StringBuilder("snssdk1128://openplatform/share?");
        sb.append("share_type=").append(encode("h5"));
        sb.append("&client_key=").append(encode(clientKey));
        sb.append("&nonce_str=").append(encode(nonceStr));
        sb.append("&timestamp=").append(encode(timestamp));
        sb.append("&signature=").append(encode(signature));

        if (!isEmpty(videoPath)) sb.append("&video_path=").append(encode(videoPath));
        if (!isEmpty(title))     sb.append("&title=").append(encode(title));
        if (!isEmpty(hashtags))  sb.append("&hashtag_list=").append(encode(hashtags));
        if (!isEmpty(state))     sb.append("&state=").append(encode(state));

        return sb.toString();
    }

    // ==================== 4. 二维码生成 ====================

    public static void generateQRCode(String content, int size, String outputPath) throws Exception {
        Map<EncodeHintType, Object> hints = new HashMap<>();
        hints.put(EncodeHintType.CHARACTER_SET,   "UTF-8");
        hints.put(EncodeHintType.ERROR_CORRECTION, ErrorCorrectionLevel.M);
        hints.put(EncodeHintType.MARGIN,           1);

        QRCodeWriter writer = new QRCodeWriter();
        BitMatrix bitMatrix = writer.encode(content, BarcodeFormat.QR_CODE, size, size, hints);
        BufferedImage image = MatrixToImageWriter.toBufferedImage(bitMatrix);

        // 底部加文字标注
        BufferedImage withLabel = new BufferedImage(size, size + 40, BufferedImage.TYPE_INT_RGB);
        Graphics2D g = withLabel.createGraphics();
        g.setColor(Color.WHITE);
        g.fillRect(0, 0, size, size + 40);
        g.drawImage(image, 0, 0, null);
        g.setColor(Color.DARK_GRAY);
        g.setFont(new Font("Arial", Font.PLAIN, 11));

        String label = content.length() > 80 ? content.substring(0, 80) + "..." : content;
        g.drawString(label, 8, size + 22);
        g.dispose();

        ImageIO.write(withLabel, "png", new File(outputPath));
    }

    // ==================== 5. HTTP 工具方法 ====================

    /**
     * 发送 POST 请求（表单格式）
     */
    private static String httpPost(String urlStr, Map<String, String> params) throws Exception {
        StringBuilder postData = new StringBuilder();
        for (Map.Entry<String, String> entry : params.entrySet()) {
            if (postData.length() > 0) postData.append("&");
            postData.append(encode(entry.getKey())).append("=").append(encode(entry.getValue()));
        }

        URL url = new URL(urlStr);
        HttpURLConnection conn = (HttpURLConnection) url.openConnection();
        conn.setRequestMethod("POST");
        conn.setDoOutput(true);
        conn.setRequestProperty("Content-Type", "application/x-www-form-urlencoded");

        try (OutputStream os = conn.getOutputStream()) {
            os.write(postData.toString().getBytes(StandardCharsets.UTF_8));
        }

        int responseCode = conn.getResponseCode();
        InputStream is = (responseCode >= 200 && responseCode < 300)
                ? conn.getInputStream() : conn.getErrorStream();

        try (BufferedReader reader = new BufferedReader(new InputStreamReader(is, StandardCharsets.UTF_8))) {
            StringBuilder response = new StringBuilder();
            String line;
            while ((line = reader.readLine()) != null) {
                response.append(line);
            }
            return response.toString();
        }
    }

    /**
     * 简单 JSON 值提取（无依赖版）
     */
    private static String extractJsonValue(String json, String key) {
        String pattern = "\"" + key + "\"\\s*:\\s*\"([^\"]*)\"";
        java.util.regex.Matcher m = java.util.regex.Pattern.compile(pattern).matcher(json);
        return m.find() ? m.group(1) : null;
    }

    // ==================== 6. 工具方法 ====================

    private static String md5(String input) throws Exception {
        MessageDigest md = MessageDigest.getInstance("MD5");
        byte[] bytes = md.digest(input.getBytes(StandardCharsets.UTF_8));
        StringBuilder hex = new StringBuilder();
        for (byte b : bytes) {
            hex.append(String.format("%02x", b));
        }
        return hex.toString();
    }

    private static String encode(String value) throws Exception {
        return URLEncoder.encode(value, StandardCharsets.UTF_8.name());
    }

    private static boolean isEmpty(String s) {
        return s == null || s.trim().isEmpty();
    }

    private static String randomNonceStr() {
        String chars = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789";
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < 16; i++) {
            sb.append(chars.charAt((int) (Math.random() * chars.length())));
        }
        return sb.toString();
    }
}
