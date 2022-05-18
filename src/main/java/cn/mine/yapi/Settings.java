package cn.mine.yapi;

import com.intellij.openapi.components.PersistentStateComponent;
import com.intellij.openapi.components.State;
import com.intellij.openapi.components.Storage;
import com.intellij.openapi.project.Project;
import com.intellij.util.xmlb.XmlSerializerUtil;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.HashSet;
import java.util.Set;

/**
 * 配置持久保存
 * <p>
 * <p>
 * See <a href="http://www.jetbrains.org/intellij/sdk/docs/basics/persisting_state_of_components.html">IntelliJ Platform SDK DevGuide</a>
 *
 * @author liuzhihang
 * @date 2020/2/27 19:02
 */
@State(name = "DocViewSettingsComponent", storages = {@Storage("DocViewSettings.xml")})
public class Settings implements PersistentStateComponent<Settings> {

    /**
     * DocView 的 注释 tag 统一使用 DocView 当做前缀, 防止和用户自身的注释 tag 冲突
     */
    private String titleTag = "DocView.Title";
    private Boolean titleUseCommentTag = true;
    private Boolean titleClassComment = true;
    private Boolean titleUseSimpleClassName = true;
    private Boolean titleUseFullClassName = true;

    /**
     * 接口名字
     */
    private String nameTag = "DocView.Name";
    private Boolean nameUseSwagger3 = true;
    private Boolean nameUseSwagger = true;
    private Boolean nameUseCommentTag = true;
    private Boolean nameMethodComment = true;

    /**
     * 文档描述
     */
    private Boolean descUseSwagger3 = true;
    private Boolean descUseSwagger = true;

    /**
     * 字段是否必填
     */
    private String required = "DocView.Required";
    private Boolean requiredUseCommentTag = true;

    /**
     * 是否合并导出
     */
    private Boolean mergeExport = true;

    /**
     * 隐藏左侧目录
     */
    private Boolean hideLeft = false;

    /**
     * 是否显示边栏标记
     */
    private Boolean lineMarker = true;
    private Boolean includeNormalInterface = false;

    /**
     * 子属性缩进符
     */
    private String prefixSymbol1 = "";
    private String prefixSymbol2 = "-->";


    public static Settings getInstance(@NotNull Project project) {
        return project.getService(Settings.class);
    }


    @Nullable
    @Override
    public Settings getState() {
        return this;
    }

    @Override
    public void loadState(@NotNull Settings state) {
        XmlSerializerUtil.copyBean(state, this);
    }

    public String getTitleTag() {
        return titleTag;
    }

    public void setTitleTag(String titleTag) {
        this.titleTag = titleTag;
    }

    public Boolean getTitleUseCommentTag() {
        return titleUseCommentTag;
    }

    public void setTitleUseCommentTag(Boolean titleUseCommentTag) {
        this.titleUseCommentTag = titleUseCommentTag;
    }

    public Boolean getTitleClassComment() {
        return titleClassComment;
    }

    public void setTitleClassComment(Boolean titleClassComment) {
        this.titleClassComment = titleClassComment;
    }

    public Boolean getTitleUseSimpleClassName() {
        return titleUseSimpleClassName;
    }

    public void setTitleUseSimpleClassName(Boolean titleUseSimpleClassName) {
        this.titleUseSimpleClassName = titleUseSimpleClassName;
    }

    public Boolean getTitleUseFullClassName() {
        return titleUseFullClassName;
    }

    public void setTitleUseFullClassName(Boolean titleUseFullClassName) {
        this.titleUseFullClassName = titleUseFullClassName;
    }

    public String getNameTag() {
        return nameTag;
    }

    public void setNameTag(String nameTag) {
        this.nameTag = nameTag;
    }

    public Boolean getNameUseSwagger3() {
        return nameUseSwagger3;
    }

    public void setNameUseSwagger3(Boolean nameUseSwagger3) {
        this.nameUseSwagger3 = nameUseSwagger3;
    }

    public Boolean getNameUseSwagger() {
        return nameUseSwagger;
    }

    public void setNameUseSwagger(Boolean nameUseSwagger) {
        this.nameUseSwagger = nameUseSwagger;
    }

    public Boolean getNameUseCommentTag() {
        return nameUseCommentTag;
    }

    public void setNameUseCommentTag(Boolean nameUseCommentTag) {
        this.nameUseCommentTag = nameUseCommentTag;
    }

    public Boolean getNameMethodComment() {
        return nameMethodComment;
    }

    public void setNameMethodComment(Boolean nameMethodComment) {
        this.nameMethodComment = nameMethodComment;
    }

    public Boolean getDescUseSwagger3() {
        return descUseSwagger3;
    }

    public void setDescUseSwagger3(Boolean descUseSwagger3) {
        this.descUseSwagger3 = descUseSwagger3;
    }

    public Boolean getDescUseSwagger() {
        return descUseSwagger;
    }

    public void setDescUseSwagger(Boolean descUseSwagger) {
        this.descUseSwagger = descUseSwagger;
    }

    public String getRequired() {
        return required;
    }

    public void setRequired(String required) {
        this.required = required;
    }

    public Boolean getRequiredUseCommentTag() {
        return requiredUseCommentTag;
    }

    public void setRequiredUseCommentTag(Boolean requiredUseCommentTag) {
        this.requiredUseCommentTag = requiredUseCommentTag;
    }

    public Boolean getMergeExport() {
        return mergeExport;
    }

    public void setMergeExport(Boolean mergeExport) {
        this.mergeExport = mergeExport;
    }

    public Boolean getHideLeft() {
        return hideLeft;
    }

    public void setHideLeft(Boolean hideLeft) {
        this.hideLeft = hideLeft;
    }

    public Boolean getLineMarker() {
        return lineMarker;
    }

    public void setLineMarker(Boolean lineMarker) {
        this.lineMarker = lineMarker;
    }

    public Boolean getIncludeNormalInterface() {
        return includeNormalInterface;
    }

    public void setIncludeNormalInterface(Boolean includeNormalInterface) {
        this.includeNormalInterface = includeNormalInterface;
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
}
