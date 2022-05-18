package cn.mine.yapi;


import java.util.List;

/**
 * 文档参数
 *
 * @author liuzhihang
 * @date 2020/2/28 10:32
 */
public class DocView {


    /**
     * 文档标题, 方法所属的类
     */
    private String docTitle;

    /**
     * 文档名称
     */
    private String name;

    /**
     * 文档描述
     */
    private String desc;

    /**
     * 接口地址
     */
    private String path;

    /**
     * 请求方式 GET POST PUT DELETE HEAD OPTIONS PATCH
     */
    private String method;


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
    private String reqExampleType="json";

    /**
     * 返回参数
     */
    private String respExample;

    /**
     * 备注
     */
    private String remark;

    /**
     * headers
     */
    private List<Header> headerList;

    public List<Header> getHeaderList() {
        return headerList;
    }

    public void setHeaderList(List<Header> headerList) {
        this.headerList = headerList;
    }

    public DocView(String name) {
        this.name = name;
    }

    public DocView() {
    }


    public String getDocTitle() {
        return docTitle;
    }

    public void setDocTitle(String docTitle) {
        this.docTitle = docTitle;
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
}
