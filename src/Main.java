import com.aliyun.tea.TeaException;
import com.douyin.openapi.client.Client;
import com.douyin.openapi.client.models.*;
import com.douyin.openapi.credential.models.Config;
public class Main {
    public static void main(String[] args) {
        try {//edfbae34
            Config config = new Config().setClientKey("tt******").setClientSecret("cbs***"); // 改成自己的app_id跟secret
            Client client = new Client(config);
            /* 构建请求参数，该代码示例中只给出部分参数，请用户根据需要自行构建参数值
                token:
                   1.若用户自行维护token,将用户维护的token赋值给该参数即可
                   2.SDK包中有获取token的函数，请根据接口path在《OpenAPI SDK 总览》文档中查找获取token函数的名字
                     在使用过程中，请注意token互刷问题
                header:
                   sdk中默认填充content-type请求头，若不需要填充除content-type之外的请求头，删除该参数即可
            */
            V2SearchVideoRequest sdkRequest = new V2SearchVideoRequest();
            sdkRequest.setAccessToken("k23cd*****");
            sdkRequest.setCount(1);
            sdkRequest.setCursor(1);
            sdkRequest.setDeviceId(1);
            sdkRequest.setKeyword("EPVIXSGE1s");
            sdkRequest.setOpenId("Z7k9dyLVPY");
            sdkRequest.setPublishTime(1);
            sdkRequest.setSearchId("0q1Xon8D5O");
            sdkRequest.setSortType(1);
            V2SearchVideoResponse sdkResponse = client.V2SearchVideo(sdkRequest);
        } catch (TeaException e) {
            System.out.println(e.getMessage());
        } catch (Exception e) {
            System.out.println(e.getMessage());
        }
    }
}