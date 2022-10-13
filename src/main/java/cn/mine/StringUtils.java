package cn.mine;

import java.util.Locale;

/**
 * des:字符串工具类
 * @author :XDD
 * @ date : 2020/9/9 15:07
 */
public class StringUtils {

    /**
     * 是否为空
     *
     * @param str
     * @return
     */
    public static boolean isBlank(String str) {
        String blankStr=" ";
        if ( str == null || str.isEmpty() || str.replaceAll(blankStr, "").isEmpty()) {
            return true;
        }
        return false;
    }

    public static boolean isBlank(String... strs) {
        for (int i = 0; i < strs.length; i++) {
            if (isBlank(strs[i])) {
                return true;
            }
        }
        return false;
    }

    public static boolean isNotBlank(String str) {
        return !isBlank(str);
    }

    public static String getStr(String str) {
        return str == null ? "" : str;
    }

    public static boolean contains(String str, String key) {
        if (str != null && str.contains(key)) {
            return true;
        }
        return false;
    }

    public static boolean contains(String... strs) {
        for (int i = 0; i < strs.length - 1; i++) {
            if (contains(strs[i], strs[strs.length - 1])) {
                return true;
            }
        }
        return false;
    }

    public static boolean contains(String[] strs, String key) {
        for (int i = 0; i < strs.length; i++) {
            if (contains(strs[i], key)) {
                return true;
            }
        }
        return false;
    }

    /**
     * 首字母大写
     *
     * @param in
     * @return
     */
    public static String upperHeadChar(String in) {
        String head = in.substring(0, 1);
        String out = head.toUpperCase() + in.substring(1, in.length());
        return out;
    }

    /**
     * 创建随机小写字母字符串
     * @date   2020/11/23 14:01
     * @author 风清扬
     */
	public static String createLowercaseLettersRandom(Integer length) {
		StringBuilder sb = new StringBuilder();
		for (int i = 0; i < length; i++) {
			int c = 'a' + (int) (Math.random() * 26);
			sb.append((char) c);
		}
		return sb.toString();
	}

    public static String underlineToCamelHumps(String param) {
        for (int i = 0; i < param.length(); i++) {
            if (param.charAt(i) == '_') {
                if (i == param.length() - 1) {
                    param = param.replace("_", "");
                } else {
                    String upStr = (param.charAt(i + 1) + "").toUpperCase();
                    param = param.replaceAll("_" + param.charAt(i + 1), upStr);
                }
            }
        }
        return param;
    }

    public static String replaceFirstToUpperCaseCamelHumps(String oldStr){
        String camelHumpsStr = underlineToCamelHumps(oldStr);
        String substring = camelHumpsStr.substring(0, 1);
        return camelHumpsStr.replaceFirst(substring, substring.toUpperCase(Locale.ROOT));
    }

    public static void main(String[] args) {
        String s="ws_def_Cfr";
        String s1 = replaceFirstToUpperCaseCamelHumps(s);
        System.err.println(s1);
    }

}
