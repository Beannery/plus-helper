package cn.mine.yapi;


/**
 * @author liuzhihang
 * @date 2021/6/8 22:58
 */
public class YApiBodyForm {

    private String name;

    private String type;

    private String example;

    private String desc;

    /**
     * 枚举: 1,0
     */
    private String required;

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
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

    public String getRequired() {
        return required;
    }

    public void setRequired(String required) {
        this.required = required;
    }
}
