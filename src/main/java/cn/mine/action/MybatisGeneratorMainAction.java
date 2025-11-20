package cn.mine.action;


import cn.mine.*;
import cn.mine.GenerateConfig;
import cn.mine.PlusTemplatesSettings;
import cn.mine.JsonUtil;
import cn.mine.PluginExistsUtils;
import com.intellij.database.model.*;
import com.intellij.database.psi.DbTable;
import com.intellij.database.util.DasUtil;
import com.intellij.openapi.actionSystem.AnAction;
import com.intellij.openapi.actionSystem.AnActionEvent;
import com.intellij.openapi.actionSystem.LangDataKeys;
import com.intellij.openapi.project.Project;
import com.intellij.openapi.ui.Messages;
import com.intellij.psi.PsiElement;
import com.intellij.psi.PsiFile;
import com.intellij.psi.search.FilenameIndex;
import com.intellij.psi.search.GlobalSearchScope;
import com.intellij.util.containers.JBIterable;
import org.jetbrains.annotations.NotNull;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.Stream;


/**
 * The type Mybatis generator main action.
 * @author doudou
 */
public class MybatisGeneratorMainAction extends AnAction {

    /**
     * 点击后打开插件主页面
     *
     * @param e
     */
    @Override
    public void actionPerformed(@NotNull AnActionEvent e) {
        /**
         * 代码生成
         */
        Project project = e.getProject();
        PsiElement[] tableElements = e.getData(LangDataKeys.PSI_ELEMENT_ARRAY);
        if (tableElements == null) {
            log.error("未选择表, 无法生成代码");
            return;
        }

        GenerateConfig generateConfig = PlusTemplatesSettings.getInstance(project).getGenerateConfigs();
        System.err.println(JsonUtil.obj2Json("generateConfig>>>"+JsonUtil.obj2Json(generateConfig)));
        PsiFile[] baseServiceImplFilesByName = FilenameIndex.getFilesByName(project, "BaseServiceImpl.java", GlobalSearchScope.allScope(project));
        if(baseServiceImplFilesByName.length>0){
            generateConfig.setBaseServicePath(baseServiceImplFilesByName[0].getVirtualFile().getPath());
        }else {
            Messages.showInfoMessage(project, "使用该插件需要以下文件 \r\r\n1.BaseServiceImpl.java\r\r\n2.BaseController.java\r\r\n3.IEntity.java", "未找到BaseServiceImpl.java");
            return;
        }
        PsiFile[] baseControllerImplFilesByName = FilenameIndex.getFilesByName(project, "BaseController.java", GlobalSearchScope.allScope(project));
        if(baseControllerImplFilesByName.length>0){
            generateConfig.setBaseControllerPath(baseControllerImplFilesByName[0].getVirtualFile().getPath());
        }else {
            Messages.showInfoMessage(project, "使用该插件需要以下文件 \r\r\n1.BaseServiceImpl.java\r\r\n2.BaseController.java\r\r\n3.IEntity.java", "未找到BaseController.java");
            return;
        }
        PsiFile[] iEntityFilesByName = FilenameIndex.getFilesByName(project, "IEntity.java", GlobalSearchScope.allScope(project));
        if(iEntityFilesByName.length>0){
            generateConfig.setiEntityPath(iEntityFilesByName[0].getVirtualFile().getPath());
        }else {
            Messages.showInfoMessage(project, "使用该插件需要以下文件 \r\r\n1.BaseServiceImpl.java\r\r\n2.BaseController.java\r\r\n3.IEntity.java", "未找到IEntity.java");
            return;
        }
        log.info("<代码生成>--------------->>>");
        ClassGenerateDialogWrapper classGenerateDialogWrapper = new ClassGenerateDialogWrapper(project);
        List<DbTable> dbTables = Stream.of(tableElements).filter(t -> t instanceof DbTable).map(t -> (DbTable) t).collect(Collectors.toList());
        //--------------
        DbTable dbTable = dbTables.get(0);
        List<ColumnDTO> columnList = new ArrayList<>();


        JBIterable<? extends DasColumn> columns = DasUtil.getColumns(dbTable);
        for (DasColumn column : columns) {
            ColumnDTO columnDTO = new ColumnDTO();
            columnDTO.setColumnName(column.getName());
            columnDTO.setComment(column.getComment());
            columnDTO.setDefaultValue(column.getDefault());
            columnDTO.setColumnLength(column.getDasType().toDataType().size);
            columnDTO.setTypeName(column.getDasType().toDataType().typeName);
            columnList.add(columnDTO);
        }
        DasTableKey primaryKey = DasUtil.getPrimaryKey(dbTable);
        if (primaryKey != null) {
            MultiRef<? extends DasTypedObject> columnsRef = primaryKey.getColumnsRef();
            MultiRef.It<? extends DasTypedObject> iterate = columnsRef.iterate();
            while (iterate.hasNext()) {
                String columnName = iterate.next();
                for (ColumnDTO columnDTO : columnList) {
                    if (columnName.equals(columnDTO.getColumnName())) {
                        columnDTO.setPrimaryKey(true);
                    }
                    String camelHump = StringUtils.underlineToCamelHumps(columnDTO.getColumnName());
                    columnDTO.setFieldName(camelHump);
                    String fieldString = FieldTypeEnum.getFieldString(columnDTO.getTypeName(), columnDTO.getFieldName());
                    columnDTO.setFieldDeclaration(fieldString);
                    columnDTO.setJavaType(FieldTypeEnum.getJavaType(columnDTO.getTypeName()));
                }
            }
        }else {
            Messages.showInfoMessage(project, "该表无主键，请设置主键后重试", "提示");
            return;
        }
        String modelName = StringUtils.replaceFirstToUpperCaseCamelHumps(dbTable.getName());
        ModelDTO modelDTO = new ModelDTO();
        modelDTO.setModelName(modelName);
        TableDTO tableDTO = new TableDTO();
        tableDTO.setTableName(dbTable.getName());
        tableDTO.setComment(dbTable.getComment());
        tableDTO.setTableColumnList(columnList);
        modelDTO.setTable(tableDTO);
        System.err.println("表信息：" + JsonUtil.obj2Json(columnList));
        //-------------
        // 填充默认的选项
        modelDTO.setGenerateConfig(generateConfig);
        System.err.println("模块信息：" + JsonUtil.obj2Json(modelDTO));
        System.err.println("配置信息：" + JsonUtil.obj2Json(generateConfig));
        classGenerateDialogWrapper.fillData(project, modelDTO);
        classGenerateDialogWrapper.show();
    }

    @Override
    public void update(@NotNull AnActionEvent e) {
        Boolean visible = null;
        PsiElement[] psiElements = e.getData(LangDataKeys.PSI_ELEMENT_ARRAY);
        if (psiElements == null || psiElements.length == 0) {
            visible = false;
        }
        boolean existsDbTools = PluginExistsUtils.existsDbTools();
        if (!existsDbTools) {
            visible = false;
        }
        if (visible == null) {
            if (!Stream.of(psiElements).allMatch(item -> CheckMatch.checkAssignableFrom(item.getClass()))) {
                visible = false;
            }
        }
        // 未安装Database Tools插件时，不展示菜单
        if (visible != null) {
            e.getPresentation().setEnabledAndVisible(visible);
        }

    }

    private static class CheckMatch {
        public static boolean checkAssignableFrom(Class<? extends PsiElement> aClass) {
            try {
                return DbTable.class.isAssignableFrom(aClass);
            } catch (Exception e) {
                return false;
            }
        }
    }

    private static final Logger log = LoggerFactory.getLogger(MybatisGeneratorMainAction.class);

}
