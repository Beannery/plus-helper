package cn.mine.editor;

import com.intellij.psi.PsiElement;

import java.util.ArrayList;
import java.util.List;

/**
 * 参数 data 数据
 *
 * @author liuzhihang
 * @date 2020/2/27 16:39
 */
public class DocViewParamData {

    /**
     * 参数的 psiElement
     */
    private PsiElement psiElement;

    /**
     * 前缀 1
     */
    private String prefixSymbol1 = "";

    /**
     * 前缀 2
     */
    private String prefixSymbol2 = "";

    /**
     * 参数名
     */
    private String name;

    /**
     * 类型
     */
    private String type;

    /**
     * 是否必须
     */
    private Boolean required;

    /**
     * 参数示例
     */
    private String example;

    /**
     * 参数描述
     */
    private String desc = "";

    /**
     * 子
     */
    private List<DocViewParamData> childList = new ArrayList<>();
    
    public PsiElement getPsiElement() {
        return psiElement;
    }
    
    public void setPsiElement(PsiElement psiElement) {
        this.psiElement = psiElement;
    }
    
    public String getPrefixSymbol1() {
        return prefixSymbol1;
    }
    
    public void setPrefixSymbol1(String prefixSymbol1) {
        this.prefixSymbol1 = prefixSymbol1;
    }
    
    public String getPrefixSymbol2() {
        return prefixSymbol2;
    }
    
    public void setPrefixSymbol2(String prefixSymbol2) {
        this.prefixSymbol2 = prefixSymbol2;
    }
    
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
    
    public Boolean getRequired() {
        return required;
    }
    
    public void setRequired(Boolean required) {
        this.required = required;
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
    
    public List<DocViewParamData> getChildList() {
        return childList;
    }
    
    public void setChildList(List<DocViewParamData> childList) {
        this.childList = childList;
    }
}
