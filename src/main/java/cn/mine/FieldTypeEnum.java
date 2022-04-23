package cn.mine;


import java.util.Locale;

/**
 * @author doudou
 */

public enum FieldTypeEnum {

    INT("Integer"),
    BIT("Integer"),
    TINYINT("Integer"),
    DATETIME("Date"),
    TIMESTAMP("Date"),
    DOUBLE("Double"),
    FLOAT("Float"),
    DEFAULT("String"),

    ;

    /**
     * 字段类型
     */
    FieldTypeEnum(String javaType) {
        this.javaType = javaType;
    }

    public String getJavaType() {
        return javaType;
    }

    private final String javaType;

    public static String getFieldString(String typeName,String fieldName) {
        String pri="private ";
        String space=" ";
        return pri+getJavaType(typeName)+space+fieldName;
    }


    public static String getJavaType(String typeName) {
        for (FieldTypeEnum fieldTypeEnum : values()) {
            if(typeName.toUpperCase(Locale.ROOT).equals(fieldTypeEnum.name())){
                return fieldTypeEnum.getJavaType();
            }
        }
        return FieldTypeEnum.DEFAULT.getJavaType();
    }
}
