package cn.mine.editor.constant;

import cn.mine.DateUtil;
import org.jetbrains.annotations.NonNls;

import java.util.*;
import java.util.function.Supplier;

/**
 * @author liuzhihang
 * @date 2020/3/4 20:35
 */
public final class FieldTypeConstant {

    private FieldTypeConstant() {
    }

    @NonNls
    //public static final Map<String, Object> FIELD_TYPE = new HashMap<>(64);
    public static final Map<String, Supplier<Object>> FIELD_TYPE = new HashMap<>(64);
    
    public static final List<String> BASE_TYPE_SET = Arrays.asList("byte", "short", "int", "long", "char", "float",
            "double", "boolean");

    /**
     * 包装类型 & String
     */
    public static final List<String> PACKAGE_TYPE_SET = Arrays.asList("Byte", "Short", "Integer", "Long", "Float", "Double",
            "Boolean", "String");
    
    
    //static {
    //    // 包装数据类型
    //    FIELD_TYPE.put("Byte", 0);
    //    FIELD_TYPE.put("Short", 0);
    //    FIELD_TYPE.put("Integer", 0);
    //    FIELD_TYPE.put("Long", 0L);
    //    FIELD_TYPE.put("Float", 0.0F);
    //    FIELD_TYPE.put("Double", 0.0D);
    //    FIELD_TYPE.put("Boolean", false);
    //    // 其他
    //    FIELD_TYPE.put("String", "");
    //    FIELD_TYPE.put("BigDecimal", null);
    //    FIELD_TYPE.put("Date", null);
    //    FIELD_TYPE.put("LocalDate", null);
    //    FIELD_TYPE.put("LocalTime", null);
    //    FIELD_TYPE.put("LocalDateTime", null);
    //}
    
    
    
    static {
        // 包装数据类型
        FIELD_TYPE.put("Byte", FieldTypeConstant::getByte);
        FIELD_TYPE.put("Short", FieldTypeConstant::getShort);
        FIELD_TYPE.put("Integer",  FieldTypeConstant::getInt);
        FIELD_TYPE.put("Long", FieldTypeConstant::getLong);
        FIELD_TYPE.put("Float", FieldTypeConstant::getFloat);
        FIELD_TYPE.put("Double", FieldTypeConstant::getDouble);
        FIELD_TYPE.put("Boolean", FieldTypeConstant::getBoolean);
        // 其他
        FIELD_TYPE.put("String", FieldTypeConstant::getString);
        FIELD_TYPE.put("BigDecimal", FieldTypeConstant::getInt);
        FIELD_TYPE.put("Date", FieldTypeConstant::getTime);
        FIELD_TYPE.put("LocalDate", FieldTypeConstant::getDay);
        FIELD_TYPE.put("LocalTime", FieldTypeConstant::getTime);
        FIELD_TYPE.put("LocalDateTime", FieldTypeConstant::getTime);
    }
    
    public static Integer getByte(){
        return new Random().nextInt(10);
    }
    
    public static Integer getShort(){
        return new Random().nextInt(1000);
    }
    
    public static Integer getInt(){
        return new Random().nextInt();
    }
    public static Long getLong(){
        return new Random().nextLong();
    }
    public static Float getFloat(){
        return new Random().nextFloat();
    }
    public static Double getDouble(){
        return new Random().nextDouble();
    }
    
    public static Boolean getBoolean(){
        return new Random().nextBoolean();
    }
    
    public static String getTime(){
        return DateUtil.getTime();
    }
    
    public static String getDay(){
        return DateUtil.getDay();
    }
    
    public static String getString(){
       return UUID.randomUUID().toString().substring(4,28);
    }
    
   
}
