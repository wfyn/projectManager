import org.junit.jupiter.api.Test;

import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class LinkTest {
    public static final Pattern Pattern_Link = Pattern.compile(
            "((?:http://|https://|www\\.)?[-A-Za-z0-9+&@\\#/%?=~_|!:.]*\\.(com|cn|net|org|gov|edu)(?:/[-A-Za-z0-9+&@\\#/%?=~_|!:.]*)?(?:(?![-A-Za-z0-9+&@\\#/%?=~_|!:])|/|$))",
            Pattern.MULTILINE | Pattern.DOTALL
    );
    @Test
    public void test1() {


        Matcher m = Pattern_Link.matcher("https://github.com我");
        while (m.find()) {
            String link = m.group(1).trim();

            System.out.println(link); //https://github.com
        }
    }
    @Test
    public void test2() {

            Locale locale = Locale.getDefault();
            System.out.println("系统默认 Locale: " + locale);
            System.out.println("语言: " + locale.getLanguage());
            System.out.println("国家: " + locale.getCountry());
            System.out.println("显示名: " + locale.getDisplayName());

    }


}
