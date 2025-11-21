package cn.mine.action;

import cn.mine.editor.*;
import com.intellij.openapi.actionSystem.*;
import com.intellij.openapi.editor.Editor;
import com.intellij.openapi.project.DumbService;
import com.intellij.openapi.project.Project;
import com.intellij.openapi.ui.Messages;
import com.intellij.psi.PsiClass;
import com.intellij.psi.PsiFile;
import com.intellij.psi.PsiMethod;
import org.jetbrains.annotations.NotNull;

/**
 * 编辑方法
 *
 * @author liuzhihang
 * @date 2020/2/26 21:57
 */
public class EditorAction extends AnAction {


    /**
     * 【核心修复】
     * 指定 update 方法在后台线程 (BGT) 执行。
     * 2025 版本中，涉及 Editor 解析、PSI 遍历（CustomPsiUtils 里的逻辑）必须在此线程模型下运行，
     * 否则 e.getData(CommonDataKeys.PSI_FILE) 可能返回 null，或者 PSI 访问受限。
     */
    @Override
    public @NotNull ActionUpdateThread getActionUpdateThread() {
        return ActionUpdateThread.BGT;
    }

    @Override
    public void actionPerformed(AnActionEvent e) {

        // 获取当前project对象
        Project project = e.getData(PlatformDataKeys.PROJECT);
        // 获取当前编辑的文件, 可以进而获取 PsiClass, PsiField 对象
        PsiFile psiFile = e.getData(CommonDataKeys.PSI_FILE);
        Editor editor = e.getData(CommonDataKeys.EDITOR);

        if (editor == null || project == null || psiFile == null || DumbService.isDumb(project)) {
            System.err.println("editor||project||psiFile为空");
            return;
        }
        // 获取Java类或者接口
        PsiClass targetClass = CustomPsiUtils.getTargetClass(editor, psiFile);

        if (targetClass == null || targetClass.isAnnotationType() || targetClass.isEnum()) {
            Messages.showMessageDialog(DocViewBundle.message("notify.error.class"), "提示", Messages.getWarningIcon());
            return;
        }
        // 当前方法
        PsiMethod targetMethod = CustomPsiUtils.getTargetMethod(editor, psiFile);
        if (targetMethod == null) {
            System.err.println("targetMethod为空");
        }

    }


    /**
     * 设置右键菜单是否隐藏 Doc View
     *
     * @param e
     */
    @Override
    public void update(@NotNull AnActionEvent e) {
        Presentation presentation = e.getPresentation();
        Project project = e.getData(PlatformDataKeys.PROJECT);
        Editor editor = e.getData(CommonDataKeys.EDITOR);
        PsiFile psiFile = e.getData(CommonDataKeys.PSI_FILE);

        // 1. 基础数据校验
        if (project == null || editor == null || psiFile == null) {
            presentation.setEnabledAndVisible(false);
            return;
        }

        // 2. 索引检查 (DumbService)
        // 在 BGT 中调用 isDumb 是安全的，如果处于索引中，通常无法准确解析 PSI，所以直接隐藏
        if (DumbService.isDumb(project)) {
            presentation.setEnabledAndVisible(false);
            return;
        }

        // 3. 获取目标类 (耗时操作，现在在后台线程安全执行)
        PsiClass targetClass = CustomPsiUtils.getTargetClass(editor, psiFile);

        // 校验类类型：排除 null、注解、枚举
        if (targetClass == null || targetClass.isAnnotationType() || targetClass.isEnum()) {
            presentation.setEnabledAndVisible(false);
            return;
        }

        // 4. 获取目标方法
        PsiMethod targetMethod = CustomPsiUtils.getTargetMethod(editor, psiFile);

        // 5. 业务逻辑判断
        boolean isDocView = DocViewUtils.isDocViewClass(targetClass);

        // 场景 A: 光标在方法上，但该类不是 DocView 类 -> 隐藏
        if (targetMethod != null && !isDocView) {
            presentation.setEnabledAndVisible(false);
            return;
        }

        // 场景 B: 光标不在方法上 (在类上)，且是 DocView 类 (说明不是 Entity) -> 隐藏
        // *注：这里保留了你原始逻辑的意图，即 DocView 类必须选中方法才显示？
        // 如果你的意图是 "在 DocView 类中但没选中方法时隐藏"，则逻辑如下：
        if (targetMethod == null && isDocView) {
            presentation.setEnabledAndVisible(false);
            return;
        }

        // 通过所有检查
        presentation.setEnabledAndVisible(true);
    }
}
