package cn.mine.editor;

import com.intellij.codeInsight.AnnotationUtil;
import com.intellij.openapi.application.ApplicationManager;
import com.intellij.openapi.util.Computable;
import com.intellij.psi.*;
import org.jetbrains.annotations.NotNull;

import java.util.*;

/**
 * @author liuzhihang
 * @date 2020/3/4 19:45
 */
public class SpringPsiUtils extends ParamPsiUtils {

    /**
     * 检查类或者接口是否是 Spring 接口
     *
     * @param psiClass
     * @return
     */
    public static boolean isSpringClass(@NotNull PsiClass psiClass) {

        return ApplicationManager.getApplication().runReadAction((Computable<Boolean>) () -> {

            Settings settings = Settings.getInstance(psiClass.getProject());
            
            if(Objects.isNull(settings)){
                return false;
            }

            return AnnotationUtil.isAnnotated(psiClass, settings.getContainClassAnnotationName(), 0);
        });

    }

    /**
     * 检查方法是否满足 Spring 相关条件
     * <p>
     * 不是构造方法, 且 公共 非静态, 有相关注解
     *
     * @param psiMethod
     * @return true 是spring 方法
     */
    public static boolean isSpringMethod(@NotNull PsiMethod psiMethod) {

        return ApplicationManager.getApplication().runReadAction((Computable<Boolean>) () -> {
            Settings settings = Settings.getInstance(psiMethod.getProject());

            return !psiMethod.isConstructor()
                    && CustomPsiUtils.hasModifierProperty(psiMethod, PsiModifier.PUBLIC)
                    && !CustomPsiUtils.hasModifierProperty(psiMethod, PsiModifier.STATIC)
                    && AnnotationUtil.isAnnotated(psiMethod, settings.getContainMethodAnnotationName(), 0);
        });
    }
}
