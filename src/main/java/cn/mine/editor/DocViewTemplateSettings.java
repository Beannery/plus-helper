package cn.mine.editor;

import com.intellij.codeInsight.template.impl.TemplateSettings;
import com.intellij.openapi.components.PersistentStateComponent;
import com.intellij.openapi.components.State;
import com.intellij.openapi.components.Storage;
import com.intellij.openapi.project.Project;
import com.intellij.util.xmlb.XmlSerializerUtil;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

/**
 * DocView 模版设置
 *
 * @author liuzhihang
 * @date 2020/11/22 13:51
 */
@State(name = "TemplateSettingsComponent", storages = {@Storage("DocViewTemplateSettings.xml")})
public class DocViewTemplateSettings implements PersistentStateComponent<DocViewTemplateSettings> {

    /**
     * spring 的模版
     */
    private String springTemplate = DocViewBundle.message("template.spring.init");
    private String dubboTemplate = DocViewBundle.message("template.dubbo.init");

    public static DocViewTemplateSettings getInstance(@NotNull Project project) {
        return project.getService(DocViewTemplateSettings.class);
    }


    @Override
    public @Nullable DocViewTemplateSettings getState() {
        return this;
    }

    @Override
    public void loadState(@NotNull DocViewTemplateSettings state) {
        XmlSerializerUtil.copyBean(state, this);
    }


    public String getSpringTemplate() {
        return springTemplate;
    }

    public void setSpringTemplate(String springTemplate) {
        this.springTemplate = springTemplate;
    }

    public String getDubboTemplate() {
        return dubboTemplate;
    }

    public void setDubboTemplate(String dubboTemplate) {
        this.dubboTemplate = dubboTemplate;
    }
}
