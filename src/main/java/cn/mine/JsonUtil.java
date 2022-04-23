package cn.mine;

import com.alibaba.fastjson.JSON;

import java.util.List;

/**
 * json工具
 *
 * @author : XDD
 * @date : 2021-04-12 10:32
 */
public class JsonUtil {

    public static <T> List<T> json2BeanList(String json, Class<T> cls) {
        return JSON.parseArray(json, cls);
    }

    public static <T> List<T> json2BeanList(Object json, Class<T> cls) {
        return JSON.parseArray(obj2Json(json), cls);
    }

    public static <T> T json2Bean(String json, Class<T> cls) {
        return JSON.parseObject(json, cls);
    }

    public static String obj2Json(Object obj) {
        return JSON.toJSONString(obj);
    }
}
