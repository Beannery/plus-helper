package cn.mine.editor;

import cn.mine.yapi.Body;
import com.intellij.psi.PsiClass;
import com.intellij.psi.PsiMethod;

import java.util.List;

/**
 * 文档参数
 *
 * @author liuzhihang
 * @date 2020/2/28 10:32
 */
public class DocView {

    /**
     * 当前接口所在的类
     */
    private PsiClass psiClass;

    /**
     * 当前接口的方法
     */
    private PsiMethod psiMethod;

    /**
     * 文档标题, 方法所属的类
     */
    private String docTitle;

    /**
     * 接口方法所属类的标签
     * <p>
     * swagger @Api(tags = {"用户接口相关", "用户11"})
     * swagger3 @Tags
     */
    private String[] classTags;

    /**
     * 接口方法的标签
     * <p>
     * swagger @ApiOperation(value = "查询用户", tags = "用户接口 xxx")
     * swagger3 @Operation(summary = "用户接口 1", tags = "测试")
     */
    private String[] tags;

    /**
     * 文档名称
     */
    private String name;

    /**
     * 文档描述
     */
    private String desc;

    /**
     * 环境地址
     */
    private List<String> domain;

    /**
     * 接口地址
     */
    private String path;

    /**
     * 请求方式 GET POST PUT DELETE HEAD OPTIONS PATCH
     */
    private String method;

    /**
     * 变动说明
     */
    private String changeLog;


    /**
     * headers
     */
    private List<Header> headerList;


    /**
     * 请求参数
     */
    private Body reqRootBody = new Body();

    /**
     * 返回参数
     */
    private Body respRootBody = new Body();


    /**
     * 请求参数
     */
    private List<Param> reqParamList;

    /**
     * 参数时Json时举例
     */
    private String reqExample;

    /**
     * reqExampleType 类型
     */
    private String reqExampleType;

    /**
     * 返回参数
     */
    private String respExample;

    /**
     * 备注
     */
    private String remark;

    private String type;

    public DocView(String name) {
        this.name = name;
    }

    public DocView() {
    }
    
    public PsiClass getPsiClass() {
        return psiClass;
    }
    
    public void setPsiClass(PsiClass psiClass) {
        this.psiClass = psiClass;
    }
    
    public PsiMethod getPsiMethod() {
        return psiMethod;
    }
    
    public void setPsiMethod(PsiMethod psiMethod) {
        this.psiMethod = psiMethod;
    }
    
    public String getDocTitle() {
        return docTitle;
    }
    
    public void setDocTitle(String docTitle) {
        this.docTitle = docTitle;
    }
    
    public String[] getClassTags() {
        return classTags;
    }
    
    public void setClassTags(String[] classTags) {
        this.classTags = classTags;
    }
    
    public String[] getTags() {
        return tags;
    }
    
    public void setTags(String[] tags) {
        this.tags = tags;
    }
    
    public String getName() {
        return name;
    }
    
    public void setName(String name) {
        this.name = name;
    }
    
    public String getDesc() {
        return desc;
    }
    
    public void setDesc(String desc) {
        this.desc = desc;
    }
    
    public List<String> getDomain() {
        return domain;
    }
    
    public void setDomain(List<String> domain) {
        this.domain = domain;
    }
    
    public String getPath() {
        return path;
    }
    
    public void setPath(String path) {
        this.path = path;
    }
    
    public String getMethod() {
        return method;
    }
    
    public void setMethod(String method) {
        this.method = method;
    }
    
    public String getChangeLog() {
        return changeLog;
    }
    
    public void setChangeLog(String changeLog) {
        this.changeLog = changeLog;
    }
    
    public List<Header> getHeaderList() {
        return headerList;
    }
    
    public void setHeaderList(List<Header> headerList) {
        this.headerList = headerList;
    }
    
    public Body getReqRootBody() {
        return reqRootBody;
    }
    
    public void setReqRootBody(Body reqRootBody) {
        this.reqRootBody = reqRootBody;
    }
    
    public Body getRespRootBody() {
        return respRootBody;
    }
    
    public void setRespRootBody(Body respRootBody) {
        this.respRootBody = respRootBody;
    }
    
    public List<Param> getReqParamList() {
        return reqParamList;
    }
    
    public void setReqParamList(List<Param> reqParamList) {
        this.reqParamList = reqParamList;
    }
    
    public String getReqExample() {
        return reqExample;
    }
    
    public void setReqExample(String reqExample) {
        this.reqExample = reqExample;
    }
    
    public String getReqExampleType() {
        return reqExampleType;
    }
    
    public void setReqExampleType(String reqExampleType) {
        this.reqExampleType = reqExampleType;
    }
    
    public String getRespExample() {
        return respExample;
    }
    
    public void setRespExample(String respExample) {
        this.respExample = respExample;
    }
    
    public String getRemark() {
        return remark;
    }
    
    public void setRemark(String remark) {
        this.remark = remark;
    }
    
    public String getType() {
        return type;
    }
    
    public void setType(String type) {
        this.type = type;
    }
}
