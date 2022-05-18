package cn.mine.yapi;


import com.intellij.psi.PsiElement;

import java.util.LinkedList;
import java.util.List;

/**
 * @author liuzhihang
 * @date 2020/2/27 16:39
 */
public class Body {

    /**
     * 参数的 psiElement
     */
    private PsiElement psiElement;

    /**
     * 是否必须
     */
    private Boolean required=true;
    /**
     * 参数名
     */
    private String name;
    /**
     * 参数示例
     */
    private String example;

    /**
     * 参数描述
     */
    private String desc;

    /**
     * 类型
     */
    private String type;

    /**
     * 初始化时创建集合
     */
    private List<Body> childList = new LinkedList<>();

    private Body parent;

    /**
     * 当类型是类时, 全路径
     * 如果是 HashMap 则是内部泛型的类型
     */
    private String qualifiedNameForClassType;

    public PsiElement getPsiElement() {
        return psiElement;
    }

    public void setPsiElement(PsiElement psiElement) {
        this.psiElement = psiElement;
    }

    public Boolean getRequired() {
        return required;
    }

    public void setRequired(Boolean required) {
        this.required = required;
    }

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

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public List<Body> getChildList() {
        return childList;
    }

    public void setChildList(List<Body> childList) {
        this.childList = childList;
    }

    public Body getParent() {
        return parent;
    }

    public void setParent(Body parent) {
        this.parent = parent;
    }

    public String getQualifiedNameForClassType() {
        return qualifiedNameForClassType;
    }

    public void setQualifiedNameForClassType(String qualifiedNameForClassType) {
        this.qualifiedNameForClassType = qualifiedNameForClassType;
    }
}
