package cn.mine;


/**
 * 字段信息
 *
 * @author : XDD
 * @date : 2022-04-19 14:14
 */
public class ColumnDTO {

    /**
     * 字段名称
     */
    private String columnName;

    /**
     * 实体数据类型
     */
    private String javaType;

    /**
     * 驼峰字段名称
     */
    private String fieldName;

    /**
     * 字段声明
     */
    private String fieldDeclaration;

    /**
     * 字段注释
     */
    private String comment;

    /**
     * 是否为主键
     */
    private Boolean primaryKey;

    /**
     * 类型名称
     */
    private String typeName;

    /**
     * 最大长度
     */
    private Integer columnLength;

    /**
     * 默认值
     */
    private String defaultValue;

    public Integer getColumnLength() {
        return columnLength;
    }

    public void setColumnLength(Integer columnLength) {
        this.columnLength = columnLength;
    }

    public String getDefaultValue() {
        return defaultValue;
    }

    public void setDefaultValue(String defaultValue) {
        this.defaultValue = defaultValue;
    }

    public String getTypeName() {
        return typeName;
    }

    public void setTypeName(String typeName) {
        this.typeName = typeName;
    }

    public String getColumnName() {
        return columnName;
    }

    public void setColumnName(String columnName) {
        this.columnName = columnName;
    }

    public String getComment() {
        return comment;
    }

    public void setComment(String comment) {
        this.comment = comment;
    }

    public Boolean getPrimaryKey() {
        return primaryKey;
    }

    public void setPrimaryKey(Boolean primaryKey) {
        this.primaryKey = primaryKey;
    }

    public String getFieldName() {
        return fieldName;
    }

    public void setFieldName(String fieldName) {
        this.fieldName = fieldName;
    }

    public String getFieldDeclaration() {
        return fieldDeclaration;
    }

    public void setFieldDeclaration(String fieldDeclaration) {
        this.fieldDeclaration = fieldDeclaration;
    }

    public String getJavaType() {
        return javaType;
    }

    public void setJavaType(String javaType) {
        this.javaType = javaType;
    }
}
