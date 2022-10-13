package cn.mine.editor.constant;

import java.util.Arrays;

/**
 * @author : XDD
 * @date : 2022-10-13 17:25
 */
public class StringUtil {
	
	public static Boolean contains(String targetString,String... strings){
		return Arrays.asList(strings).contains(targetString);
	}
	
	public static Boolean endWith(String targetString,String... strings ){
		return Arrays.stream(strings).anyMatch(p->p.endsWith(targetString));
	}
}
