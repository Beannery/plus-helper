package cn.mine.action;


import cn.mine.*;
import cn.mine.GenerateConfig;
import cn.mine.PlusTemplatesSettings;
import cn.mine.JsonUtil;
import cn.mine.PluginExistsUtils;
import com.intellij.database.model.*;
import com.intellij.database.psi.DbTable;
import com.intellij.database.util.DasUtil;
import com.intellij.ide.DataManager;
import com.intellij.openapi.actionSystem.ActionUpdateThread;
import com.intellij.openapi.actionSystem.AnAction;
import com.intellij.openapi.actionSystem.AnActionEvent;
import com.intellij.openapi.actionSystem.CommonDataKeys;
import com.intellij.openapi.actionSystem.LangDataKeys;
import com.intellij.openapi.actionSystem.PlatformDataKeys;
import com.intellij.openapi.project.Project;
import com.intellij.openapi.ui.Messages;
import com.intellij.psi.PsiElement;
import com.intellij.psi.PsiFile;
import com.intellij.psi.search.FilenameIndex;
import com.intellij.psi.search.GlobalSearchScope;
import com.intellij.util.containers.JBIterable;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.awt.*;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.Stream;


/**
 * The type Mybatis generator main action.
 * @author doudou
 */
public class MybatisGeneratorMainAction extends AnAction {

    /**
     * IDEA 2025+ 关键修正：
     * 涉及 PSI 操作（访问数据库对象也属于 PSI）必须在后台线程执行，
     * 否则 e.getData() 可能因为线程安全策略直接返回 null。
     */
    @Override
    public @NotNull ActionUpdateThread getActionUpdateThread() {
        return ActionUpdateThread.BGT;
    }


    @Override
    public void update(@NotNull AnActionEvent e) {
        boolean visible = true;

        // 1. 检查 Database Tools 插件是否存在
        if (!PluginExistsUtils.existsDbTools()) {
            e.getPresentation().setEnabledAndVisible(false);
            return;
        }

        // 2. 获取选中的元素 (增强版获取方法)
        PsiElement[] psiElements = getPsiElements(e);

        // 3. 判空
        if (psiElements == null || psiElements.length == 0) {
            visible = false;
        } else {
            // 4. 检查类型匹配
            if (!Stream.of(psiElements).allMatch(item -> CheckMatch.checkAssignableFrom(item.getClass()))) {
                visible = false;
            }
        }

        e.getPresentation().setEnabledAndVisible(visible);
    }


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
        PsiElement[] tableElements = getPsiElements(e);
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

    /**
     * 兼容性增强的数据获取方法
     * 尝试多种方式获取 PSI 元素，解决 Database 视图中有时 PSI_ELEMENT_ARRAY 失效的问题
     */
    @Nullable
    private PsiElement[] getPsiElements(@NotNull AnActionEvent e) {
        // 尝试 1: 标准 PSI 数组 (原有逻辑)
        PsiElement[] elements = e.getData(LangDataKeys.PSI_ELEMENT_ARRAY);
        if (elements != null && elements.length > 0) {
            return elements;
        }

        // 尝试 2: 单个 PSI 元素 (当只选中一个表时，有时只通过这个 Key 暴露)
        PsiElement singleElement = e.getData(CommonDataKeys.PSI_ELEMENT);
        if (singleElement != null) {
            return new PsiElement[]{singleElement};
        }

        // 尝试 3: 从 SELECTED_ITEMS 中提取 (最通用的兜底方案)
        // Database 视图中的对象通常是 DbElement，它实现了 PsiElement
        Object[] selectedItems = e.getData(PlatformDataKeys.SELECTED_ITEMS);
        if (selectedItems != null && selectedItems.length > 0) {
            List<PsiElement> psiList = new ArrayList<>();
            for (Object item : selectedItems) {
                if (item instanceof PsiElement) {
                    psiList.add((PsiElement) item);
                }
            }
            if (!psiList.isEmpty()) {
                return psiList.toArray(new PsiElement[0]);
            }
        }

        return null;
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
