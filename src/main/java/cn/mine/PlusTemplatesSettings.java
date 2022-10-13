package cn.mine;

import com.intellij.openapi.components.PersistentStateComponent;
import com.intellij.openapi.components.ServiceManager;
import com.intellij.openapi.components.State;
import com.intellij.openapi.components.Storage;
import com.intellij.openapi.project.Project;
import com.intellij.util.xmlb.XmlSerializerUtil;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.Objects;


/**
 * @author doudou
 */
@State(name = "PlusTemplatesSettings", storages = {@Storage("plus-helper/templates.xml")})
public class PlusTemplatesSettings implements PersistentStateComponent<PlusTemplatesSettings> {

    private GenerateConfig generateConfigs;

    @NotNull
    public static PlusTemplatesSettings getInstance(Project project) {

        PlusTemplatesSettings service = ServiceManager.getService(project, PlusTemplatesSettings.class);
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
    public @Nullable
    PlusTemplatesSettings getState() {
        return this;
    }

    @Override
    public void loadState(@NotNull PlusTemplatesSettings state) {
        XmlSerializerUtil.copyBean(state, this);
    }

    public GenerateConfig getGenerateConfigs() {
        String emptyString="";
        if(Objects.isNull(generateConfigs)){
            generateConfigs=new GenerateConfig();
        }
        if(StringUtils.isBlank(generateConfigs.getControllerPath())){
            generateConfigs.setControllerPath(emptyString);
        }
        if(StringUtils.isBlank(generateConfigs.getEntityPath())){
            generateConfigs.setEntityPath(emptyString);
        }
        if(StringUtils.isBlank(generateConfigs.getMapperPath())){
            generateConfigs.setMapperPath(emptyString);
        }
        if(StringUtils.isBlank(generateConfigs.getServicePath())){
            generateConfigs.setServicePath(emptyString);
        }
        return generateConfigs;
    }

    public void setGenerateConfigs(GenerateConfig generateConfigs) {
        this.generateConfigs = generateConfigs;
    }

}
