package cn.mine.editor;

import cn.mine.PopToastNotification;
import cn.mine.yapi.Body;
import com.intellij.find.editorHeaderActions.Utils;
import com.intellij.icons.AllIcons;
import com.intellij.openapi.actionSystem.*;
import com.intellij.openapi.actionSystem.impl.ActionToolbarImpl;
import com.intellij.openapi.editor.Editor;
import com.intellij.openapi.project.Project;
import com.intellij.openapi.ui.popup.JBPopup;
import com.intellij.openapi.ui.popup.JBPopupFactory;
import com.intellij.psi.PsiClass;
import com.intellij.psi.PsiFile;
import com.intellij.ui.WindowMoveListener;
import com.intellij.util.ui.JBUI;
import org.jetbrains.annotations.Contract;
import org.jetbrains.annotations.NonNls;
import org.jetbrains.annotations.NotNull;

import javax.swing.*;
import javax.swing.text.html.HTMLDocument;
import javax.swing.text.html.HTMLEditorKit;
import javax.swing.tree.DefaultMutableTreeNode;
import java.awt.*;
import java.awt.datatransfer.Clipboard;
import java.awt.datatransfer.StringSelection;
import java.awt.event.MouseEvent;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.concurrent.atomic.AtomicBoolean;

/**
 * @author liuzhihang
 * @date 2021/3/31 10:49
 */
public class ParamDocEditorForm {

    private final Project project;
    private final PsiFile psiFile;
    private final Editor editor;
    private final PsiClass psiClass;

    //private ParamTreeTableView tableView;

    private JPanel rootPanel;
    private JPanel headToolbarPanel;
    private JPanel tailToolbarPanel;

    private JScrollPane paramScrollPane;
    private JTextPane textPane1;
    
    private JBPopup popup;
    
    private HTMLDocument  text_html;
    private HTMLEditorKit htmledit;

    @NonNls
    public static final String DOC_VIEW_POPUP = "com.intellij.docview.param.editor.popup";
    private static final AtomicBoolean myIsPinned = new AtomicBoolean(false);

    public ParamDocEditorForm(@NotNull Project project, @NotNull PsiFile psiFile,
                              @NotNull Editor editor, @NotNull PsiClass psiClass) {

        this.project = project;
        this.psiFile = psiFile;
        this.editor = editor;
        this.psiClass = psiClass;

        // UI调整
        initUI();
        initHeadToolbar();
        //initTailLeftToolbar();
        initTailRightToolbar();
        initParamTable();
        addMouseListeners();
    }


    @NotNull
    @Contract("_, _, _, _ -> new")
    public static ParamDocEditorForm getInstance(@NotNull Project project, @NotNull PsiFile psiFile,
                                                 @NotNull Editor editor, @NotNull PsiClass psiClass) {
        return new ParamDocEditorForm(project, psiFile, editor, psiClass);
    }


    private void addMouseListeners() {
        WindowMoveListener windowMoveListener = new WindowMoveListener(rootPanel);
        rootPanel.addMouseListener(windowMoveListener);
        rootPanel.addMouseMotionListener(windowMoveListener);

    }

    public void popup() {

        // dialog 改成 popup, 第一个为根面板，第二个为焦点面板
        popup = JBPopupFactory.getInstance().createComponentPopupBuilder(rootPanel, paramScrollPane)
                .setProject(project)
                .setResizable(true)
                .setMovable(true)
                //
                //.setModalContext(false)
                .setRequestFocus(true)
                .setBelongsToGlobalPopupStack(true)
                //.setDimensionServiceKey(null, DOC_VIEW_POPUP, true)
                //.setLocateWithinScreenBounds(true)
                // 鼠标点击外部时是否取消弹窗 外部单击, 未处于 pin 状态则可关闭
                .setCancelOnMouseOutCallback(event -> event.getID() == MouseEvent.MOUSE_PRESSED && !myIsPinned.get())

                // 单击外部时取消弹窗
                .setCancelOnClickOutside(false)
                // 在其他窗口打开时取消
                .setCancelOnOtherWindowOpen(false)
                //.setMinSize(new Dimension(600, 380))
                .setCancelOnWindowDeactivation(false)
                .createPopup();
        popup.showCenteredInCurrentWindow(project);

    }


    private void initUI() {
        // 边框
        paramScrollPane.setBackground(null);
        paramScrollPane.setOpaque(false);
        paramScrollPane.setBorder(JBUI.Borders.empty());
    }

    private void initHeadToolbar() {
        DefaultActionGroup group = new DefaultActionGroup();


        group.add(new AnAction("Close", "Close", AllIcons.Actions.Close) {
            @Override
            public void actionPerformed(@NotNull AnActionEvent e) {
                popup.cancel();
            }
        });

        group.addSeparator();

        //group.add(new ToggleAction("Pin", "Pin window", AllIcons.General.Pin_tab) {
        //
        //    @Override
        //    public boolean isDumbAware() {
        //        return true;
        //    }
        //
        //    @Override
        //    public boolean isSelected(@NotNull AnActionEvent e) {
        //        return myIsPinned.get();
        //    }
        //
        //    @Override
        //    public void setSelected(@NotNull AnActionEvent e, boolean state) {
        //        myIsPinned.set(state);
        //    }
        //});

        ActionToolbarImpl toolbar = (ActionToolbarImpl) ActionManager.getInstance()
                .createActionToolbar("ParamDocParamEditorHeadToolbar", group, true);
        toolbar.setTargetComponent(headToolbarPanel);

        //toolbar.setForceMinimumSize(true);
        toolbar.setLayoutPolicy(ActionToolbar.NOWRAP_LAYOUT_POLICY);
        Utils.setSmallerFontForChildren(toolbar);

        headToolbarPanel.add(toolbar.getComponent(), BorderLayout.WEST);
    }

    /**
     * 底部 右侧 主要是提交
     */
    private void initTailRightToolbar() {

        DefaultActionGroup rightGroup = new DefaultActionGroup();

        rightGroup.add(new AnAction("Copy", "Copy json", AllIcons.Actions.Copy) {
            @Override
            public void actionPerformed(@NotNull AnActionEvent e) {
                Map<String, Object> fieldMap = ParamPsiUtils.getFieldsAndDefaultValue(psiClass, null);
                String format = GsonFormatUtil.gsonFormat(fieldMap);
                StringSelection selection = new StringSelection(format);
                Clipboard clipboard = Toolkit.getDefaultToolkit().getSystemClipboard();
                clipboard.setContents(selection, selection);
                PopToastNotification toastNotification = new PopToastNotification("已复制到剪切板");
                toastNotification.notify(project);
                popup.cancel();
            }
        });

        //rightGroup.add(new AnAction("Confirm", "Confirm modification", AllIcons.Actions.Commit) {
        //    @Override
        //    public void actionPerformed(@NotNull AnActionEvent e) {
        //
        //        if (tableView.isEditing()) {
        //            tableView.getCellEditor().stopCellEditing();
        //        }
        //
        //        DocViewUtils.writeComment(project, tableView.getModifiedMap());
        //        popup.cancel();
        //    }
        //});


        // init toolbar
        ActionToolbarImpl toolbar = (ActionToolbarImpl) ActionManager.getInstance()
                .createActionToolbar("ParamDocParamEditorTailRightToolbar", rightGroup, true);
        toolbar.setTargetComponent(tailToolbarPanel);

        //toolbar.setForceMinimumSize(true);
        toolbar.setLayoutPolicy(ActionToolbar.NOWRAP_LAYOUT_POLICY);
        Utils.setSmallerFontForChildren(toolbar);

        tailToolbarPanel.add(toolbar.getComponent(), BorderLayout.EAST);

    }

    private void initTailLeftToolbar() {

    }


    private void initParamTable() {

        Body rootBody = new Body();
        rootBody.setQualifiedNameForClassType(psiClass.getQualifiedName());
        //ParamPsiUtils.buildBodyList(psiClass, null, rootBody);

        //List<DocViewParamData> dataList = EDocViewData.buildBodyDataList(rootBody.getChildList());

        //DefaultMutableTreeNode root = new DefaultMutableTreeNode();

        //convertToTreeNode(root, dataList);

        //ListTreeTableModelOnColumns model = new ListTreeTableModelOnColumns(root, ParamTreeTableView.COLUMN_INFOS);

        //tableView = new ParamTreeTableView(model);
    
        Map<String, Object> fieldMap = ParamPsiUtils.getFieldsAndDefaultValue(psiClass, null);
        String format = GsonFormatUtil.gsonFormat(fieldMap);
        StringSelection selection = new StringSelection(format);
        Clipboard clipboard = Toolkit.getDefaultToolkit().getSystemClipboard();
        clipboard.setContents(selection, selection);
        //format="<h2 style='color:red'>"+format+"</h2>";
        //htmledit=new HTMLEditorKit();
        ////实例化一个HTMLEditorkit工具包，用来编辑和解析用来显示在jtextpane中的内容。
        //text_html=(HTMLDocument) htmledit.createDefaultDocument();
        ////使用HTMLEditorKit类的方法来创建一个文档类，HTMLEditorKit创建的类型默认为htmldocument。
        //textPane1.setEditorKit(htmledit);
        ////设置jtextpane组件的编辑器工具包，是其支持html格式。
        //textPane1.setContentType("text/html");
        ////设置编辑器要处理的文档内容类型，有text/html,text/rtf.text/plain三种类型。
        //textPane1.setDocument(text_html);
        textPane1.setText(format);
    
        System.err.println("getWidth:"+textPane1.getWidth()+";getHeight:"+textPane1.getHeight());
    
        paramScrollPane.setMaximumSize(new Dimension(300, 300));
        rootPanel.setMaximumSize(new Dimension(300, 300));
        headToolbarPanel.setMaximumSize(new Dimension(300, 300));
        tailToolbarPanel.setMaximumSize(new Dimension(300, 300));
        textPane1.setMinimumSize(new Dimension(300, 300));
        textPane1.setMaximumSize(new Dimension(300, 300));
    
        paramScrollPane.setViewportView(textPane1);

    }

    private void convertToTreeNode(DefaultMutableTreeNode root, List<DocViewParamData> paramDataList) {

        for (DocViewParamData data : paramDataList) {
            DefaultMutableTreeNode node = new DefaultMutableTreeNode(data);
            root.add(node);

            if (data.getChildList() != null && data.getChildList().size() > 0) {
                convertToTreeNode(node, data.getChildList());
            }

        }
    }
    
 
   
}
