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

    public void refreshGenerateConfig(Project project) {
        PlusTemplatesSettings plusTemplatesSettings = PlusTemplatesSettings.getInstance(project);
        GenerateConfig generateConfig = plusTemplatesSettings.getGenerateConfigs();
        generateConfig.setApiPrefix(apiPrefix.getText());
        generateConfig.setEntityPath(entityPath.getText());
        generateConfig.setMapperPath(mapperPath.getText());
        generateConfig.setServicePath(servicePath.getText());
        generateConfig.setControllerPath(controllerPath.getText());
        generateConfig.setCreateController(createController.isSelected());
        generateConfig.setYApiProjectId(yApiProjectId.getText());
        generateConfig.setYApiToken(yApiToken.getText());
        generateConfig.setYApiCheck(yApiCheck.isSelected());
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

        MouseAdapter mouseAdapter = new MouseAdapter() {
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
                    controllerPath.setEnabled(true);
                    controllerPath.addMouseListener(mouseAdapter);
                } else {
                    apiPrefix.setEditable(false);
                    controllerPath.setEnabled(false);
                }
            }else {
                boolean selected = createController.isSelected();
                if(selected){
                    apiPrefix.setEditable(true);
                    controllerPath.setEnabled(true);
                    controllerPath.addMouseListener(mouseAdapter);
                }
            }
        }
        refreshTableNamesNew(dbTables);

        entityPath.addMouseListener(new MouseAdapter() {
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
        });


        mapperPath.addMouseListener(new MouseAdapter() {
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
        });


        servicePath.addMouseListener(new MouseAdapter() {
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
        });

        createController.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                JCheckBox source = (JCheckBox) e.getSource();
                System.err.println("mouseClicked>>>>>>>>>>>:" + source.isSelected());
                if (source.isSelected()) {
                    apiPrefix.setEditable(true);
                    apiPrefix.setEnabled(true);
                    controllerPath.setEnabled(true);
                    controllerPath.addMouseListener(mouseAdapter);

                } else {
                    apiPrefix.setEditable(false);
                    apiPrefix.setEnabled(false);
                    controllerPath.setEnabled(false);
                    controllerPath.removeMouseListener(mouseAdapter);
                }
                refreshGenerateConfig(project);
            }
        });

        yApiCheck.addMouseListener(new MouseAdapter() {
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
        });
    }



    public String getPackage(String path) {
        String str = StringUtils.substringAfterLast(path, "java/");
        return str.replaceAll("/", ".");
    }

}
