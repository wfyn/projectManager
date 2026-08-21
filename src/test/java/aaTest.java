
import com.alibaba.fastjson.JSONObject;
import org.bouncycastle.util.encoders.Base64;
import org.junit.jupiter.api.Test;

import java.io.UnsupportedEncodingException;
import java.security.MessageDigest;
import java.util.Arrays;
import java.util.Calendar;
import java.util.Random;

public class aaTest {
    private static String APP_ID = "tzgg8c2f2b9b";
private static String PRIVATE_KEY = "fdd72189f8db4a159a5da700453f926e";
private static String DEFAULT_CHARSET = "UTF-8";
    private static final char[] HEX_DIGITS = new char[]{'0', '1', '2', '3', '4', '5', '6', '7', '8', '9', 'A', 'B', 'C', 'D', 'E', 'F'};

@Test
  public void encryptSecureToken() throws Exception {
        Calendar cal = Calendar.getInstance();
        long currentTime = cal.getTimeInMillis();
        String nonceStr = getRandomStr();//获取随机数
        String signature = sign(nonceStr, String.valueOf(currentTime));
        JSONObject json = new JSONObject();
        json.put("signType","MD5");
        json.put("appName",APP_ID);
        json.put("timeStamp", currentTime);
        json.put("nonce", nonceStr);
        json.put("signature", signature);
        byte[] token = Base64.encode(json.toJSONString().getBytes(DEFAULT_CHARSET));
        String secureTokenStr = new String(token, DEFAULT_CHARSET);
    System.out.println(secureTokenStr);
}

        private static String sign(String nonceStr, String timeStamp) throws UnsupportedEncodingException {
            Object[] signParams = new Object[]{nonceStr, timeStamp, APP_ID, PRIVATE_KEY};
            Arrays.sort(signParams);
            String tempStr = new StringBuilder().append(signParams[0]).append(signParams[1]).append(signParams[2]).append(signParams[3]).toString();
            String signature = encodeByMD5(tempStr);
            return signature;
            }

            private static String getRandomStr() {
                    String base = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789";
                    Random random = new Random();
                    StringBuilder sb = new StringBuilder();
                    for (int i = 0; i < 16; i++) {
                    int number = random.nextInt(base.length());
                    sb.append(base.charAt(number));
        }
        return sb.toString();
}

    public static String encodeByMD5(String str) throws UnsupportedEncodingException {
        return encode("MD5", str.getBytes(DEFAULT_CHARSET));
    }
    public static String encode(String algorithm, byte[] bytes) {
        if (bytes == null) {
            return null;
        } else {
            try {
                MessageDigest messageDigest = MessageDigest.getInstance(algorithm);
                messageDigest.update(bytes);
                return getFormattedText(messageDigest.digest());
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        }
    }

    public static String getFormattedText(byte[] bytes) {
        int len = bytes.length;
        StringBuilder buf = new StringBuilder(len * 2);

        for(int j = 0; j < len; ++j) {
            buf.append(HEX_DIGITS[bytes[j] >> 4 & 15]);
            buf.append(HEX_DIGITS[bytes[j] & 15]);
        }

        return buf.toString();
    }
    }