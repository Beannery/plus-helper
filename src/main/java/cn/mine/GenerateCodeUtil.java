package cn.mine;

import com.intellij.openapi.application.Application;
import com.intellij.openapi.application.ApplicationManager;
import com.intellij.openapi.project.Project;
import com.intellij.openapi.util.io.FileUtil;
import com.intellij.openapi.util.text.StringUtil;
import com.intellij.openapi.vfs.LocalFileSystem;
import com.intellij.openapi.vfs.VirtualFile;
import freemarker.template.Template;
import freemarker.template.TemplateException;

import java.io.File;
import java.io.IOException;
import java.io.StringWriter;
import java.nio.charset.StandardCharsets;

/**
 * @author : XDD
 * @date : 2022-04-20 20:59
 */
public class GenerateCodeUtil extends GeneratorConfig {

    public void writeFile(Project project, String packageName, String fileName, String ftl, Object dataModel) {
        Application applicationManager = ApplicationManager.getApplication();
        applicationManager.runWriteAction(() -> {
                    VirtualFile virtualFile;
                    try {
                        virtualFile = createPackageDir(packageName).findOrCreateChildData(project, fileName);
                        StringWriter stringWriter = new StringWriter();
                        Template template = super.getTemplate(ftl);
                        template.process(dataModel, stringWriter);
                        virtualFile.setBinaryContent(stringWriter.toString().getBytes(StandardCharsets.UTF_8));
                    } catch (IOException | TemplateException e) {
                        e.printStackTrace();
                    }
                }
        );
    }

    private static VirtualFile createPackageDir(String packageName) {
        String path = FileUtil.toSystemIndependentName(StringUtil.replace(packageName, ".", "/"));
        System.err.println("path:"+path);
        new File(path).mkdirs();
        return LocalFileSystem.getInstance().refreshAndFindFileByPath(path);
    }

}
