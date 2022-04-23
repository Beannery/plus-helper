package cn.mine;

import com.intellij.openapi.components.PersistentStateComponent;
import com.intellij.openapi.components.ServiceManager;
import com.intellij.openapi.components.State;
import com.intellij.openapi.components.Storage;
import com.intellij.openapi.project.Project;
import com.intellij.util.xmlb.XmlSerializerUtil;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;


@State(name = "TemplatesSettings", storages = {@Storage("mybatisx/templates.xml")})
public class TemplatesSettings implements PersistentStateComponent<TemplatesSettings> {

    private GenerateConfig generateConfigs;

    @NotNull
    public static TemplatesSettings getInstance(Project project) {

        TemplatesSettings service = ServiceManager.getService(project, TemplatesSettings.class);
        // 配置的默认值
        if (service.generateConfigs == null) {
            // 默认配置
            System.err.println("默认配置");
            String emptyString="";
            GenerateConfig generateConfig = new GenerateConfig();
            generateConfig.setEntityPath(emptyString);
            generateConfig.setServicePath(emptyString);
            generateConfig.setMapperPath(emptyString);
            generateConfig.setControllerPath(emptyString);
            generateConfig.setApiPrefix(emptyString);
            service.generateConfigs = generateConfig;
        }
        return service;
    }

    @Override
    public @Nullable TemplatesSettings getState() {
        return this;
    }

    @Override
    public void loadState(@NotNull TemplatesSettings state) {
        XmlSerializerUtil.copyBean(state, this);
    }

    public GenerateConfig getGenerateConfigs() {
        String emptyString="";
        if(StringUtil.isBlank(generateConfigs.getControllerPath())){
            generateConfigs.setControllerPath(emptyString);
        }
        if(StringUtil.isBlank(generateConfigs.getEntityPath())){
            generateConfigs.setEntityPath(emptyString);
        }
        if(StringUtil.isBlank(generateConfigs.getMapperPath())){
            generateConfigs.setMapperPath(emptyString);
        }
        if(StringUtil.isBlank(generateConfigs.getServicePath())){
            generateConfigs.setServicePath(emptyString);
        }
        return generateConfigs;
    }

    public void setGenerateConfigs(GenerateConfig generateConfigs) {
        this.generateConfigs = generateConfigs;
    }

}
