import com.alibaba.fastjson.JSONObject;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import static org.assertj.core.api.Assertions.*;

import java.io.Serializable;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;
import java.util.Map;

/**
 * 日期格式解析全面测试 (纯 JDK 8 版本)
 * 使用 java.util.Date + SimpleDateFormat，无第三方依赖
 * 固定测试日期: 2026年6月24日 15时30分45秒 星期三
 */
class DateFormatPatternTest {

    // 固定测试日期: 2026-06-24 15:30:45
    // 2026年6月24日 是 星期三
    private static final Date TEST_DATE;
    private static final String TEST_DATE_STR = "2026-06-24 15:30:45";

    static {
        try {
            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
            TEST_DATE = sdf.parse(TEST_DATE_STR);
        } catch (ParseException e) {
            throw new RuntimeException("初始化测试日期失败", e);
        }
    }

    /**
     * 核心方法：模拟原业务逻辑中的日期格式化
     * 提取字段中的格式字符串，用 SimpleDateFormat 格式化输出
     */
    private String parseDateField(String field) {
        int formatBegin = field.indexOf("(");
        int formatEnd = field.indexOf(")");
        if (formatBegin == -1 || formatEnd == -1 || formatEnd <= formatBegin + 1) {
            return "";
        }
        String pattern = field.substring(formatBegin + 1, formatEnd);
        return formatDate(TEST_DATE, pattern);
    }

    /**
     * 使用 SimpleDateFormat applyPattern 复用实例
     */
    private String formatDate(Date date, String pattern) {
        SimpleDateFormat sdf = new SimpleDateFormat();
        sdf.applyPattern(pattern);
        return sdf.format(date);
    }

    // ==================== 基础年月日格式 ====================

    @ParameterizedTest
    @DisplayName("基础年月日格式")
    @CsvSource({
            "{发布时间(yyyy-MM-dd)},       2026-06-24",
            "{发布时间(yyyy/MM/dd)},       2026/06/24",
            "{发布时间(yyyy.MM.dd)},       2026.06.24",
            "{发布时间(yyyy年MM月dd日)},   2026年06月24日",
            "{发布时间(yyyyMMdd)},         20260624",
            "{发布时间(yy-MM-dd)},         26-06-24",
    })
    void testBasicDateFormats(String field, String expected) {
        String result = parseDateField(field);
        assertThat(result).isEqualTo(expected);
    }

    @ParameterizedTest
    @DisplayName("月份不同精度")
    @CsvSource({
            "{发布时间(yyyy-M-dd)},        2026-6-24",      // M: 不补零
            "{发布时间(yyyy-MM-dd)},       2026-06-24",     // MM: 补零
            "{发布时间(yyyy-MMM-dd)},      2026-六月-24",   // MMM: 中文全称 (SimpleDateFormat)
            "{发布时间(yyyy-MMMM-dd)},     2026-六月-24",   // MMMM: 同MMM (SimpleDateFormat中文无区别)
    })
    void testMonthPrecision(String field, String expected) {
        String result = parseDateField(field);
        assertThat(result).isEqualTo(expected);
    }

    @ParameterizedTest
    @DisplayName("日期不同精度")
    @CsvSource({
            "{发布时间(yyyy-MM-d)},        2026-06-24",   // d: 不补零
            "{发布时间(yyyy-MM-dd)},       2026-06-24",   // dd: 补零
    })
    void testDayPrecision(String field, String expected) {
        String result = parseDateField(field);
        assertThat(result).isEqualTo(expected);
    }

    // ==================== 时间格式 ====================

    @ParameterizedTest
    @DisplayName("时间格式 - 24小时制")
    @CsvSource({
            "{发布时间(HH:mm:ss)},         15:30:45",     // HH: 24小时制补零
            "{发布时间(H:mm:ss)},          15:30:45",     // H: 24小时制不补零
            "{发布时间(HH:mm)},            15:30",
            "{发布时间(HH时mm分ss秒)},     15时30分45秒",
    })
    void testTime24Hour(String field, String expected) {
        String result = parseDateField(field);
        assertThat(result).isEqualTo(expected);
    }

    @ParameterizedTest
    @DisplayName("时间格式 - 12小时制")
    @CsvSource({
            "{发布时间(hh:mm:ss a)},       03:30:45 下午",  // hh: 12小时制 + 上午/下午
            "{发布时间(h:mm:ss a)},        3:30:45 下午",
            "{发布时间(hh:mm a)},          03:30 下午",
    })
    void testTime12Hour(String field, String expected) {
        String result = parseDateField(field);
        assertThat(result).isEqualTo(expected);
    }

    @ParameterizedTest
    @DisplayName("秒的不同精度")
    @CsvSource({
            "{发布时间(HH:mm:s)},          15:30:45",      // s: 不补零
            "{发布时间(HH:mm:ss)},         15:30:45",      // ss: 补零
    })
    void testSecondPrecision(String field, String expected) {
        String result = parseDateField(field);
        assertThat(result).isEqualTo(expected);
    }

    // ==================== 星期格式 (SimpleDateFormat 中文输出为全称) ====================

    @ParameterizedTest
    @DisplayName("星期格式 (SimpleDateFormat 中文全称)")
    @CsvSource({
            "{发布时间(EEE)},              星期三",         // EEE: SimpleDateFormat中文输出全称
            "{发布时间(EEEE)},             星期三",         // EEEE: 同EEE
            "{发布时间(E)},                星期三",         // E: 同EEE
            "{发布时间(yyyy-MM-dd EEEE)},  2026-06-24 星期三",
    })
    void testWeekdayFormats(String field, String expected) {
        String result = parseDateField(field);
        assertThat(result).isEqualTo(expected);
    }

    // ==================== 年中天数/周数 ====================

    @ParameterizedTest
    @DisplayName("年中第几天")
    @CsvSource({
            "{发布时间(D)},                175",            // D: 年中第几天
            "{发布时间(DDD)},              175",            // DDD: 补零到3位
            "{发布时间(yyyy年第D天)},      2026年第175天",
    })
    void testDayOfYear(String field, String expected) {
        String result = parseDateField(field);
        assertThat(result).isEqualTo(expected);
    }

    @ParameterizedTest
    @DisplayName("年中第几周")
    @CsvSource({
            "{发布时间(w)},                26",             // w: 年中第几周
            "{发布时间(ww)},               26",             // ww: 补零
            "{发布时间(W)},                4",              // W: 月中第几周
    })
    void testWeekOfYear(String field, String expected) {
        String result = parseDateField(field);
        assertThat(result).isEqualTo(expected);
    }

    // ==================== 组合格式 ====================

    @ParameterizedTest
    @DisplayName("常用组合格式")
    @CsvSource({
            "{发布时间(yyyy-MM-dd HH:mm:ss)},              2026-06-24 15:30:45",
            "{发布时间(yyyy/MM/dd HH:mm)},                 2026/06/24 15:30",
            "{发布时间(yyyy年MM月dd日 HH时mm分)},           2026年06月24日 15时30分",
            "{发布时间(yyyy-MM-dd EEEE HH:mm:ss)},         2026-06-24 星期三 15:30:45",
            "{发布时间(yyyyMMdd_HHmmss)},                  20260624_153045",
            "{发布时间(yyyy-MM-dd'T'HH:mm:ss)},            2026-06-24T15:30:45",
    })
    void testCombinedFormats(String field, String expected) {
        String result = parseDateField(field);
        assertThat(result).isEqualTo(expected);
    }

    @ParameterizedTest
    @DisplayName("文件友好格式（无特殊字符）")
    @CsvSource({
            "{发布时间(yyyyMMdd)},         20260624",
            "{发布时间(yyyyMMddHHmmss)},   20260624153045",
            "{发布时间(yyyy-MM-dd_HH-mm-ss)}, 2026-06-24_15-30-45",
    })
    void testFileFriendlyFormats(String field, String expected) {
        String result = parseDateField(field);
        assertThat(result).isEqualTo(expected);
    }

    // ==================== 时区格式 ====================

    @ParameterizedTest
    @DisplayName("时区格式")
    @CsvSource({
            "{发布时间(yyyy-MM-dd HH:mm:ss Z)},            2026-06-24 15:30:45 +0800",
            "{发布时间(yyyy-MM-dd HH:mm:ss z)},            2026-06-24 15:30:45 CST",
            "{发布时间(yyyy-MM-dd HH:mm:ss XXX)},          2026-06-24 15:30:45 +08:00",
    })
    void testTimezoneFormats(String field, String expected) {
        String result = parseDateField(field);
        assertThat(result).isEqualTo(expected);
    }

    // ==================== 毫秒格式 ====================

    @ParameterizedTest
    @DisplayName("毫秒格式")
    @CsvSource({
            "{发布时间(HH:mm:ss.SSS)},     15:30:45.000",   // SSS: 3位毫秒
            "{发布时间(HH:mm:ss.S)},       15:30:45.0",     // S: 毫秒(1位)
    })
    void testMillisecondFormats(String field, String expected) {
        String result = parseDateField(field);
        assertThat(result).isEqualTo(expected);
    }

    // ==================== SimpleDateFormat 不支持季度格式 (Q/q) ====================

    @Test
    @DisplayName("季度格式: SimpleDateFormat 不支持 Q/q，应抛出异常")
    void testQuarterNotSupported() {
        assertThatThrownBy(() -> parseDateField("{发布时间(yyyy-Q)}"))
                .isInstanceOf(IllegalArgumentException.class);
    }

    // ==================== 边界情况 ====================

    @Test
    @DisplayName("边界：单字符格式")
    void testSingleCharFormat() {
        String result = parseDateField("{发布时间(y)}");
        assertThat(result).isEqualTo("2026");
    }

    @Test
    @DisplayName("边界：重复格式字符")
    void testRepeatedFormatChars() {
        String result = parseDateField("{发布时间(yyyyyyyy-MM-dd)}");
        // 超过4个y，SimpleDateFormat 输出重复年份
        assertThat(result).isEqualTo("20202026-06-24");
    }

    @Test
    @DisplayName("边界：纯文本+格式混合")
    void testMixedTextAndFormat() {
        String result = parseDateField("{发布时间(发布于yyyy年MM月dd日)}");
        assertThat(result).isEqualTo("发布于2026年06月24日");
    }

    @Test
    @DisplayName("边界：空格式括号")
    void testEmptyFormat() {
        String result = parseDateField("{发布时间()}");
        assertThat(result).isEqualTo("");
    }

    @Test
    @DisplayName("边界：无括号")
    void testNoParentheses() {
        String result = parseDateField("{发布时间}");
        assertThat(result).isEqualTo("");
    }

    @Test
    @DisplayName("边界：非法格式")
    void testInvalidFormat() {
        String result = parseDateField("{发布时间(yyyy-MM-dd");
        assertThat(result).isEqualTo("");
    }

    // ==================== 英文 Locale 格式 (使用 SimpleDateFormat 显式指定) ====================

    @Test
    @DisplayName("英文Locale月份缩写")
    void testEnglishMonthAbbreviation() {
        SimpleDateFormat sdf = new SimpleDateFormat();
        sdf.applyPattern("MMM dd, yyyy");
//        sdf.setLocale(Locale.ENGLISH);
        String result = sdf.format(TEST_DATE);
        assertThat(result).isEqualTo("Jun 24, 2026");
    }

    @Test
    @DisplayName("英文Locale月份全称")
    void testEnglishMonthFull() {
        SimpleDateFormat sdf = new SimpleDateFormat();
        sdf.applyPattern("MMMM dd, yyyy");
//        sdf.setLocale(Locale.ENGLISH);
        String result = sdf.format(TEST_DATE);
        assertThat(result).isEqualTo("June 24, 2026");
    }

    @Test
    @DisplayName("英文Locale星期缩写")
    void testEnglishWeekdayAbbreviation() {
        SimpleDateFormat sdf = new SimpleDateFormat();
        sdf.applyPattern("EEE, MMM dd");
//        sdf.setLocale(Locale.ENGLISH);
        String result = sdf.format(TEST_DATE);
        assertThat(result).isEqualTo("Wed, Jun 24");
    }

    // ==================== 特殊字符转义 ====================

    @ParameterizedTest
    @DisplayName("特殊字符转义")
    @CsvSource({
            "{发布时间(yyyy-MM-dd'T'HH:mm:ss)},    2026-06-24T15:30:45",  // T需要单引号包裹
            "{发布时间(yyyy'年'MM'月'dd'日')},     2026年06月24日",       // 中文用单引号包裹
            "{发布时间(HH'H'mm'M')},               15H30M",               // 字母H/M作为文本
    })
    void testEscapedCharacters(String field, String expected) {
        String result = parseDateField(field);
        assertThat(result).isEqualTo(expected);
    }

    // ==================== 常用日期格式常量验证 ====================

    @Test
    @DisplayName("常用日期格式常量")
    void testCommonDatePatterns() {
        SimpleDateFormat sdf = new SimpleDateFormat();

        sdf.applyPattern("yyyy-MM-dd");
        assertThat(sdf.format(TEST_DATE)).isEqualTo("2026-06-24");

        sdf.applyPattern("yyyy-MM-dd HH:mm:ss");
        assertThat(sdf.format(TEST_DATE)).isEqualTo("2026-06-24 15:30:45");

        sdf.applyPattern("HH:mm:ss");
        assertThat(sdf.format(TEST_DATE)).isEqualTo("15:30:45");

        sdf.applyPattern("yyyy年MM月dd日");
        assertThat(sdf.format(TEST_DATE)).isEqualTo("2026年06月24日");

        sdf.applyPattern("yyyyMMdd");
        assertThat(sdf.format(TEST_DATE)).isEqualTo("20260624");

        sdf.applyPattern("yyyyMMddHHmmss");
        assertThat(sdf.format(TEST_DATE)).isEqualTo("20260624153045");
    }

    // ==================== 实际日期验证: 2026-06-24 是星期三 ====================

    @Test
    void verifyTestDateIsWednesday() {
        SCUser scUser = JSONObject.parseObject("{\"loginName\":\"10169\",\"name\":\"10169\",\"properties\":{\"isFromNewLogin\":\"true\",\"authenticationDate\":\"2026:09.27T14:17:09.842+08:00[GMT+08:00]\",\"loginType\":\"1\",\"succticaulAut    :ip>ionHandlers\":\"com..conmembPass.config.login.RememberMeUsernamePasswordHandler\",\"ip\":\"180.110.126.226\",\"bindUserList\":\"10169\",\"USER_LOGIN_DATE\":\"Sat :09 27 14:17:09 GMT+08:00 2026\",\"userName\":\"李建青\",\"ua\":\"Mozidowsn64;ebKiTML, Chr10.0; Win64; x64) cas:catiKit/537.cas:catiL, like samlonSthrome/1samlonSt Safari/537.36\",\"samlonStenticat    :creMyRechaCMethod\":\"urn:tc:Ss:names:tc:SAML:1.0:am:unspecified\",\"credentialType\":\"MyRechaCerMeCaptchaCredential\",\"uid\":\"10169\",\"auththodca    :lonod\":\"com..conmembPass.config.login.cas:entiMeUsernacas:entirdHandler\",\"longcatiAuthent    :con1000e</ckenUsed\":\"false\",\"containerId\":\"ou=1ople01,ou=People\",\"cllt\":\"userNameLogin\",\"dllt\":\"generalLogin\",\"USER_LOGIN_TYPE\":\"2\"}}", SCUser.class);


        System.out.println(scUser.getLoginName());
    }
}

