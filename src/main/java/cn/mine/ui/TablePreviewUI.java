package cn.mine.ui;

import cn.mine.ColumnDTO;
import cn.mine.PathInfo;
import cn.mine.GenerateConfig;
import cn.mine.FileChooserComponent;
import cn.mine.PlusTemplatesSettings;
import com.intellij.openapi.project.Project;
import com.intellij.openapi.vfs.VirtualFile;
import com.intellij.ui.ToolbarDecorator;
import com.intellij.ui.table.TableView;
import com.intellij.uiDesigner.core.GridConstraints;
import com.intellij.util.ui.ColumnInfo;
import com.intellij.util.ui.ListTableModel;
import org.apache.commons.lang3.StringUtils;
import org.jetbrains.annotations.Nullable;

import javax.swing.*;
import javax.swing.event.CellEditorListener;
import javax.swing.event.ChangeEvent;
import javax.swing.table.TableCellEditor;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.*;
import java.util.List;

/**
 * @author doudou
 */
public class TablePreviewUI {
    private JPanel     rootPanel;
    private JPanel     listPanel;
    private JPanel     pathPanel;
    private JTextField entityPath;
    private JTextField mapperPath;
    private JTextField servicePath;
    private JTextField controllerPath;
    private JLabel     baseControllerPath;
    private JLabel     baseServicePath;
    private JLabel     IEntityPath;
    private JTextField apiPrefix;
    private JCheckBox  createController;
    private JTextField yApiToken;
    private JCheckBox  yApiCheck;
    private JTextField yApiProjectId;
    private JCheckBox createEntity;
    
    ListTableModel<ColumnDTO> model = new ListTableModel<>(
            new MybaitsxTableColumnInfo("javaPropertyName", false),
            new MybaitsxTableColumnInfo("javaType", false),
            new MybaitsxTableColumnInfo("column", false),
            new MybaitsxTableColumnInfo("columnType", false),
            new MybaitsxTableColumnInfo("comment", false)
    );

    public TablePreviewUI() {
        TableView<ColumnDTO> tableView = new TableView<>(model);
        GridConstraints gridConstraints = new GridConstraints();
        gridConstraints.setFill(GridConstraints.FILL_HORIZONTAL);

        listPanel.add(ToolbarDecorator.createDecorator(tableView)
                        .setPreferredSize(new Dimension(600, 400))
                        .disableAddAction()
                        .disableRemoveAction()
                        .disableUpDownActions()
                        .createPanel(),
                gridConstraints);
    }

    public PathInfo buildDomainInfo() {
        PathInfo pathInfo = new PathInfo();
        pathInfo.setEntityPath(entityPath.getText());
        pathInfo.setMapperPath(mapperPath.getText());
        pathInfo.setServicePath(servicePath.getText());
        pathInfo.setControllerPath(controllerPath.getText());
        pathInfo.setCreateController(createController.isSelected());
        pathInfo.setCreateEntity(createEntity.isSelected());
        pathInfo.setYApiProjectId(yApiProjectId.getText());
        pathInfo.setYApiCheck(yApiCheck.isSelected());
        pathInfo.setYApiToken(yApiToken.getText());
        String apiPrefixValue = apiPrefix.getText();
        System.err.println("apiPrefixValue:"+apiPrefixValue);
        if (!apiPrefixValue.endsWith("/")) {
            System.err.println("不以斜杠结尾");
            apiPrefixValue=apiPrefixValue + "/";
        }
        if (!apiPrefixValue.startsWith("/")) {
            System.err.println("不以斜杠开头");
            apiPrefixValue="/"+apiPrefixValue;
        }
        pathInfo.setApiPrefix(apiPrefixValue);
        return pathInfo;

    }

    public JPanel getRootPanel() {
        return rootPanel;
    }

    private void refreshTableNamesNew(List<ColumnDTO> dbTables) {
        for (int currentRowIndex = model.getRowCount() - 1; currentRowIndex >= 0; currentRowIndex--) {
            model.removeRow(currentRowIndex);
        }
        model.addRows(dbTables);
    }

/**
 * Refreshes the generation configuration settings based on user input in the UI.
 * This method updates the GenerateConfig object with values from various UI components
 * and saves the updated configuration back to the project settings.
 *
 * @param project The current project instance to which the settings belong
 */
    public void refreshGenerateConfig(Project project) {
        // Get the instance of PlusTemplatesSettings for the current project
        PlusTemplatesSettings plusTemplatesSettings = PlusTemplatesSettings.getInstance(project);
        // Retrieve the current GenerateConfig object from the settings
        GenerateConfig generateConfig = plusTemplatesSettings.getGenerateConfigs();


        // Update the configuration with values from UI components
        generateConfig.setApiPrefix(apiPrefix.getText());               // Set API prefix from text field
        generateConfig.setEntityPath(entityPath.getText());            // Set entity path from text field
        generateConfig.setMapperPath(mapperPath.getText());             // Set mapper path from text field
        generateConfig.setServicePath(servicePath.getText());           // Set service path from text field
        generateConfig.setControllerPath(controllerPath.getText());     // Set controller path from text field
        generateConfig.setCreateController(createController.isSelected());  // Set whether to create controller (checkbox)
        generateConfig.setCreateEntity(createEntity.isSelected());        // Set whether to create entity (checkbox)
        generateConfig.setYApiProjectId(yApiProjectId.getText());        // Set YApi project ID from text field
        generateConfig.setYApiToken(yApiToken.getText());               // Set YApi token from text field
        generateConfig.setYApiCheck(yApiCheck.isSelected());             // Set whether to check with YApi (checkbox)
        // Save the updated configuration back to the project settings
        plusTemplatesSettings.setGenerateConfigs(generateConfig);
    }


    private static class MybaitsxTableColumnInfo extends ColumnInfo<ColumnDTO, String> {

        private boolean editable;

        public MybaitsxTableColumnInfo(String name, boolean editable) {
            super(name);
            this.editable = editable;
        }

        @Override
        public boolean isCellEditable(ColumnDTO tableUIInfo) {
            return editable;
        }

        @Nullable
        @Override
        public TableCellEditor getEditor(ColumnDTO tableUIInfo) {
            DefaultCellEditor defaultCellEditor = new DefaultCellEditor(new JTextField(getName()));
            defaultCellEditor.addCellEditorListener(new CellEditorListener() {
                @Override
                public void editingStopped(ChangeEvent e) {
                    Object cellEditorValue = defaultCellEditor.getCellEditorValue();
                    tableUIInfo.setFieldName(cellEditorValue.toString());
                }

                @Override
                public void editingCanceled(ChangeEvent e) {

                }
            });
            return defaultCellEditor;
        }

        @Nullable
        @Override
        public String valueOf(ColumnDTO item) {
            String value = null;
            if (getName().equals("javaPropertyName")) {
                value = item.getFieldName();
            } else if (getName().equals("javaType")) {
                value = item.getJavaType();
            } else if (getName().equals("column")) {
                value = item.getColumnName();
            } else if (getName().equals("columnType")) {
                value = item.getTypeName();
            } else if (getName().equals("comment")) {
                value = item.getComment();
            }
            return value;
        }
    }


    public void fillDataNew(Project project, List<ColumnDTO> dbTables, GenerateConfig generateConfig) {

        MouseAdapter controllerPathMouseAdapter = new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                FileChooserComponent component = FileChooserComponent.getInstance(project);
                VirtualFile workspaceFile = project.getWorkspaceFile().getParent().getParent();
                VirtualFile virtualFile = component.showFolderSelectionDialog("选择生成目录", workspaceFile);
                if (null != virtualFile) {
                    controllerPath.setText(virtualFile.getPath());
                    refreshGenerateConfig(project);
                }
            }
        };
    
        
    
        MouseAdapter entityPathMouseAdapter = new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                FileChooserComponent component = FileChooserComponent.getInstance(project);
                VirtualFile baseDir = project.getWorkspaceFile().getParent().getParent();
                VirtualFile virtualFile = component.showFolderSelectionDialog("选择生成目录", baseDir);
                if (null != virtualFile) {
                    entityPath.setText(virtualFile.getPath());
                    refreshGenerateConfig(project);
                }
            }
        };
    
        MouseAdapter mapperPathMouseAdapter = new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                FileChooserComponent component = FileChooserComponent.getInstance(project);
                VirtualFile baseDir = project.getWorkspaceFile().getParent().getParent();
                VirtualFile virtualFile = component.showFolderSelectionDialog("选择生成目录", baseDir);
                if (null != virtualFile) {
                    mapperPath.setText(virtualFile.getPath());
                    refreshGenerateConfig(project);
                }
            }
        };
    
        MouseAdapter servicePathMouseAdapter = new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                FileChooserComponent component = FileChooserComponent.getInstance(project);
                VirtualFile baseDir = project.getWorkspaceFile().getParent().getParent();
                VirtualFile virtualFile = component.showFolderSelectionDialog("选择生成目录", baseDir);
                if (null != virtualFile) {
                    servicePath.setText(virtualFile.getPath());
                    refreshGenerateConfig(project);
                }
            }
        };
    
        MouseAdapter createControllerMouseAdapter = new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                JCheckBox source = (JCheckBox) e.getSource();
                System.err.println("mouseClicked>>>>>>>>>>>:" + source.isSelected());
                if (source.isSelected()) {
                    apiPrefix.setEditable(true);
                    apiPrefix.setEnabled(true);
                    controllerPath.setEnabled(true);
                    controllerPath.addMouseListener(controllerPathMouseAdapter);
                
                } else {
                    apiPrefix.setEditable(false);
                    apiPrefix.setEnabled(false);
                    controllerPath.setEnabled(false);
                    controllerPath.removeMouseListener(controllerPathMouseAdapter);
                }
                refreshGenerateConfig(project);
            }
        };
    
        MouseAdapter yApiCheckMouseAdapter = new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                JCheckBox source = (JCheckBox) e.getSource();
                System.err.println("mouseClicked>>>>>>>>>>>:" + source.isSelected());
                if (source.isSelected()) {
                    yApiToken.setEnabled(true);
                    yApiProjectId.setEnabled(true);
                } else {
                    yApiToken.setEnabled(false);
                    yApiProjectId.setEnabled(false);
                }
                refreshGenerateConfig(project);
            }
        };
    
        MouseAdapter createEntityMouseAdapter = new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                JCheckBox source = (JCheckBox) e.getSource();
                System.err.println("mouseClicked>>>>>>>>>>>:" + source.isSelected());
                if (!source.isSelected()) {
                    apiPrefix.setEditable(true);
                    apiPrefix.setEnabled(true);
                    controllerPath.setEnabled(true);
                    mapperPath.setEnabled(true);
                    servicePath.setEnabled(true);
                    yApiToken.setEnabled(true);
                    yApiProjectId.setEnabled(true);
                    createController.setEnabled(true);
                    yApiCheck.setEnabled(true);
                    mapperPath.addMouseListener(mapperPathMouseAdapter);
                    servicePath.addMouseListener(servicePathMouseAdapter);
                    createController.addMouseListener(createControllerMouseAdapter);
                    controllerPath.addMouseListener(controllerPathMouseAdapter);
                    yApiCheck.addMouseListener(yApiCheckMouseAdapter);
                } else {
                    apiPrefix.setEditable(false);
                    apiPrefix.setEnabled(false);
                    controllerPath.setEnabled(false);
                    mapperPath.setEnabled(false);
                    servicePath.setEnabled(false);
                    yApiToken.setEnabled(false);
                    yApiProjectId.setEnabled(false);
                    createController.setEnabled(false);
                    yApiCheck.setEnabled(false);
                    mapperPath.removeMouseListener(mapperPathMouseAdapter);
                    servicePath.removeMouseListener(servicePathMouseAdapter);
                    createController.removeMouseListener(createControllerMouseAdapter);
                    controllerPath.removeMouseListener(controllerPathMouseAdapter);
                    yApiCheck.removeMouseListener(yApiCheckMouseAdapter);
                }
                refreshGenerateConfig(project);
            }
        };
    
    
        if (Objects.nonNull(generateConfig)) {
            apiPrefix.setText(generateConfig.getApiPrefix());
            entityPath.setText(generateConfig.getEntityPath());
            mapperPath.setText(generateConfig.getMapperPath());
            servicePath.setText(generateConfig.getServicePath());
            controllerPath.setText(generateConfig.getControllerPath());
            IEntityPath.setText(getPackage(generateConfig.getiEntityPath()));
            baseServicePath.setText(getPackage(generateConfig.getBaseServicePath()));
            baseControllerPath.setText(getPackage(generateConfig.getBaseControllerPath()));
            yApiToken.setText(generateConfig.getYApiToken());
            yApiProjectId.setText(generateConfig.getYApiProjectId());
            if(Objects.nonNull(generateConfig.getYApiCheck())){
                yApiCheck.setSelected(generateConfig.getYApiCheck());
                if(generateConfig.getYApiCheck()){
                    yApiToken.setEnabled(true);
                    yApiProjectId.setEnabled(true);
                }else {
                    yApiToken.setEnabled(false);
                    yApiProjectId.setEnabled(false);
                }
            }

            if (Objects.nonNull(generateConfig.getCreateController())) {
                createController.setSelected(generateConfig.getCreateController());
                if (generateConfig.getCreateController()) {
                    apiPrefix.setEditable(true);
                    apiPrefix.setEnabled(true);
                    controllerPath.setEnabled(true);
                    controllerPath.addMouseListener(controllerPathMouseAdapter);
                } else {
                    apiPrefix.setEditable(false);
                    apiPrefix.setEnabled(false);
                    controllerPath.setEnabled(false);
                }
            }else {
                boolean selected = createController.isSelected();
                if(selected){
                    apiPrefix.setEditable(true);
                    apiPrefix.setEnabled(true);
                    controllerPath.setEnabled(true);
                    controllerPath.addMouseListener(controllerPathMouseAdapter);
                }else {
                    apiPrefix.setEditable(false);
                    apiPrefix.setEnabled(false);
                    controllerPath.setEnabled(false);
                }
               
            }
    
            if (Objects.nonNull(generateConfig.getCreateEntity())) {
                createEntity.setSelected(generateConfig.getCreateEntity());
                if (!generateConfig.getCreateEntity()) {
                    apiPrefix.setEditable(true);
                    apiPrefix.setEnabled(true);
                    controllerPath.setEnabled(true);
                    mapperPath.setEnabled(true);
                    servicePath.setEnabled(true);
                    yApiToken.setEnabled(true);
                    yApiProjectId.setEnabled(true);
                    createController.setEnabled(true);
                    yApiCheck.setEnabled(true);
                    mapperPath.addMouseListener(mapperPathMouseAdapter);
                    servicePath.addMouseListener(servicePathMouseAdapter);
                    createController.addMouseListener(createControllerMouseAdapter);
                    controllerPath.addMouseListener(controllerPathMouseAdapter);
                    yApiCheck.addMouseListener(yApiCheckMouseAdapter);
                } else {
                    apiPrefix.setEditable(false);
                    yApiCheck.setEnabled(false);
                    createController.setEnabled(false);
                    apiPrefix.setEnabled(false);
                    controllerPath.setEnabled(false);
                    mapperPath.setEnabled(false);
                    servicePath.setEnabled(false);
                    yApiToken.setEnabled(false);
                    yApiProjectId.setEnabled(false);
                }
            }else {
                boolean selected = createEntity.isSelected();
                if(!selected){
                    apiPrefix.setEditable(true);
                    apiPrefix.setEnabled(true);
                    controllerPath.setEnabled(true);
                    mapperPath.setEnabled(true);
                    servicePath.setEnabled(true);
                    yApiToken.setEnabled(true);
                    yApiProjectId.setEnabled(true);
                    createController.setEnabled(true);
                    yApiCheck.setEnabled(true);
                    mapperPath.addMouseListener(mapperPathMouseAdapter);
                    servicePath.addMouseListener(servicePathMouseAdapter);
                    createController.addMouseListener(createControllerMouseAdapter);
                    controllerPath.addMouseListener(controllerPathMouseAdapter);
                    yApiCheck.addMouseListener(yApiCheckMouseAdapter);
                }else {
                    apiPrefix.setEditable(false);
                    apiPrefix.setEnabled(false);
                    controllerPath.setEnabled(false);
                    mapperPath.setEnabled(false);
                    servicePath.setEnabled(false);
                    yApiToken.setEnabled(false);
                    yApiProjectId.setEnabled(false);
                    createController.setEnabled(false);
                    yApiCheck.setEnabled(false);
                }
            }
        }
        refreshTableNamesNew(dbTables);
        entityPath.addMouseListener(entityPathMouseAdapter);
        createEntity.addMouseListener(createEntityMouseAdapter);
    }



    public String getPackage(String path) {
        String str = StringUtils.substringAfterLast(path, "java/");
        return str.replaceAll("/", ".");
    }

}
