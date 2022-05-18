package cn.mine.yapi;

/**
 * @author liuzhihang
 * @date 2021/6/8 22:58
 */
public class YApiHeader {

    private String name;


    private String example;

    private String desc;
    private String value;

    /**
     * 枚举: 1,0
     */
    private String required = "1";

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getExample() {
        return example;
    }

    public void setExample(String example) {
        this.example = example;
    }

    public String getDesc() {
        return desc;
    }

    public void setDesc(String desc) {
        this.desc = desc;
    }

    public String getValue() {
        return value;
    }

    public void setValue(String value) {
        this.value = value;
    }

    public String getRequired() {
        return required;
    }

    public void setRequired(String required) {
        this.required = required;
    }
}
