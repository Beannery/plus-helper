package cn.mine.action;

import cn.mine.*;
import cn.mine.PlusTemplatesSettings;
import cn.mine.JsonUtil;
import cn.mine.ui.TablePreviewUI;
import com.intellij.openapi.project.Project;
import com.intellij.openapi.ui.DialogWrapper;
import com.intellij.openapi.ui.Messages;
import com.intellij.openapi.vfs.VirtualFileManager;
import org.apache.commons.lang3.StringUtils;
import org.jetbrains.annotations.Nullable;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.swing.*;
import java.util.ArrayList;
import java.util.List;

public class ClassGenerateDialogWrapper extends DialogWrapper {

    private static final Logger logger = LoggerFactory.getLogger(ClassGenerateDialogWrapper.class);


    private TablePreviewUI tablePreviewUI = new TablePreviewUI();

    private JPanel rootPanel = new JPanel();

    private List<JPanel> containerPanelList;

    private ModelDTO modelDTO;

   private static final GenerateCodeUtil generateCodeUtil = new GenerateCodeUtil();

    //private Action previousAction;

    private int page = 0;
    private int lastPage = 1;
    private Project project;
    protected ClassGenerateDialogWrapper(@Nullable Project project) {
        super(project);
        this.setTitle("GenerateCode");
        setOKButtonText("OK");
        setCancelButtonText("Cancel");
        List<JPanel> list = new ArrayList<>();
        list.add(tablePreviewUI.getRootPanel());
        containerPanelList = list;
        // 默认切换到第一页
        switchPage(0);
        super.init();
    }

    @Override
    protected void doOKAction() {
        PathInfo pathInfo = tablePreviewUI.buildDomainInfo();
        System.err.println("pathInfo:"+JsonUtil.obj2Json(pathInfo));
        if (StringUtils.isEmpty(pathInfo.getEntityPath())) {
            Messages.showMessageDialog("请填入Entity Path", "提示", Messages.getWarningIcon());
            return;
        }
        if (StringUtils.isEmpty(pathInfo.getMapperPath())) {
            Messages.showMessageDialog("请填入Mapper Path", "提示", Messages.getWarningIcon());
            return;
        }
        if (StringUtils.isEmpty(pathInfo.getServicePath())) {
            Messages.showMessageDialog("请填入Service Path", "提示", Messages.getWarningIcon());
            return;
        }
        if (pathInfo.getCreateController()&&StringUtils.isEmpty(pathInfo.getControllerPath())) {
            Messages.showMessageDialog("请填入Controller Path", "提示", Messages.getWarningIcon());
            return;
        }
        if(pathInfo.getCreateController()&&(StringUtils.isBlank(pathInfo.getApiPrefix())|| "/".equals(pathInfo.getApiPrefix()))){
            Messages.showMessageDialog("请填入API Prefix", "提示", Messages.getWarningIcon());
            return;
        }

        PlusTemplatesSettings plusTemplatesSettings = PlusTemplatesSettings.getInstance(project);
        GenerateConfig generateConfig = determineGenerateConfig(pathInfo);
        plusTemplatesSettings.setGenerateConfigs(generateConfig);
        System.err.println("配置信息:"+ JsonUtil.obj2Json(generateConfig));
        generateConfig.setiEntityPath(modelDTO.getGenerateConfig().getiEntityPath());
        generateConfig.setBaseServicePath(modelDTO.getGenerateConfig().getBaseServicePath());
        generateConfig.setBaseControllerPath(modelDTO.getGenerateConfig().getBaseControllerPath());
        modelDTO.setGenerateConfig(generateConfig);
        modelDTO.setApiPrefix(pathInfo.getApiPrefix());
        modelDTO.setCreateController(pathInfo.getCreateController());
        mybatisGenerate(modelDTO);
        VirtualFileManager.getInstance().refreshWithoutFileWatcher(true);
        dispose();
    }


    private void mybatisGenerate(ModelDTO modelDTO){

        System.err.println("生成文件之前："+JsonUtil.obj2Json(modelDTO));
        // ent
        generateCodeUtil.writeFile(project, modelDTO.getGenerateConfig().getEntityPath(), modelDTO.getEntityName() + ".java", "domain/orm/entity.ftl", modelDTO);

        // mapper
        generateCodeUtil.writeFile(project, modelDTO.getGenerateConfig().getMapperPath(), modelDTO.getMapperName() + ".java", "domain/orm/mapperx.ftl", modelDTO);

        // service
        generateCodeUtil.writeFile(project, modelDTO.getGenerateConfig().getServicePath(), modelDTO.getServiceName() + ".java", "domain/orm/service.ftl", modelDTO);

        //controller
        if(modelDTO.getCreateController()){
            generateCodeUtil.writeFile(project, modelDTO.getGenerateConfig().getControllerPath(), modelDTO.getControllerName() + ".java", "domain/orm/controller.ftl", modelDTO);
        }
    }


    private void switchPage(int newPage) {
        rootPanel.removeAll();
        JPanel comp = containerPanelList.get(newPage);
        rootPanel.add(comp);
        rootPanel.repaint();//刷新页面，重绘面板
        rootPanel.validate();//使重绘的面板确认生效
    }

    @Nullable
    @Override
    protected JComponent createCenterPanel() {
        return rootPanel;
    }

    @Override
    protected Action[] createActions() {
        return new Action[]{getOKAction(), getCancelAction()};
    }

    public void fillData(Project project, ModelDTO modelDTO) {
        this.project = project;
        this.setTitle("Generate Code For ["+modelDTO.getTable().getTableName()+"]");
        List<ColumnDTO> tableColumnList = modelDTO.getTable().getTableColumnList();
        tablePreviewUI.fillDataNew(project, tableColumnList, modelDTO.getGenerateConfig());
        this.modelDTO=modelDTO;
    }

    public GenerateConfig determineGenerateConfig(PathInfo pathInfo) {
        GenerateConfig generateConfig = new GenerateConfig();
        generateConfig.setApiPrefix(pathInfo.getApiPrefix());
        generateConfig.setEntityPath(pathInfo.getEntityPath());
        generateConfig.setMapperPath(pathInfo.getMapperPath());
        generateConfig.setServicePath(pathInfo.getServicePath());
        generateConfig.setControllerPath(pathInfo.getControllerPath());
        generateConfig.setCreateController(pathInfo.getCreateController());
        return generateConfig;
    }


}
