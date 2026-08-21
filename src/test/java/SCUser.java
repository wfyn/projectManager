import org.springframework.util.StringUtils;

import java.io.Serializable;
import java.util.Map;

/**
 * 统一认证登录用户
 *
 * @author lguo
 */
public class SCUser implements Serializable {

    private String name;
    private String loginName;
    private Map<String, String> properties;

    public SCUser() {
    }

    public SCUser(String loginName) {
        this(loginName, null);
    }

    public SCUser(String loginName, String name) {
        this.name = name;
        this.loginName = loginName;
    }

    /**
     * 姓名
     *
     * @return the name
     */
    public String getName() {
        return StringUtils.isEmpty(name) ? loginName : name;
    }

    /**
     * @param name the name to set
     */
    public void setName(String name) {
        this.name = name;
    }

    /**
     * 登录名
     *
     * @return the loginName
     */
    public String getLoginName() {
        return loginName;
    }

    /**
     * @param loginName the loginName to set
     */
    public void setLoginName(String loginName) {
        this.loginName = loginName;
    }

    /**
     * 人员其他属性
     *
     * @return the properties
     */
    public Map<String, String> getProperties() {
        return properties;
    }

    /**
     * @param properties the properties to set
     */
    public void setProperties(Map<String, String> properties) {
        this.properties = properties;
    }
}