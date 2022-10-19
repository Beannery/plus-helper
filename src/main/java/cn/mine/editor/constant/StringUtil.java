package cn.mine.editor.constant;

import java.util.Arrays;

/**
 * @author : XDD
 * @date : 2022-10-13 17:25
 */
public class StringUtil {
	
	public static Boolean contains(String targetString,String... strings){
		return Arrays.stream(strings).anyMatch(targetString::contains);
		
	}
	
	public static Boolean endWith(String targetString,String... strings ){
		return Arrays.stream(strings).anyMatch(targetString::endsWith);
	}
}
