package cn.mine.yapi;

import com.google.gson.annotations.SerializedName;

import java.io.Serializable;
import java.util.List;

/**
 * 新增或上传对象
 * <p>
 * https://hellosean1025.github.io/yapi/openapi.html
 *
 * @author liuzhihang
 * @date 2021/6/8 20:11
 */
public class YapiSave implements Serializable {

    /**
     * 项目信息
     */
    private String yapiUrl;

    /**
     * 项目 token
     */
    private String token;

    /**
     * 项目 id
     */
    private Long projectId;

    /**
     * 接口 id
     */
    private String id;

    /**
     * 品类id
     */
    @SerializedName("catid")
    private Long catId;

    /**
     * 请求路径
     */
    private String path;
    /**
     * 请求方式
     */
    private String method;

    /**
     * 请求数据类型
     * 枚举: raw,form,json
     */
    @SerializedName("req_body_type")
    private String reqBodyType;

    /**
     * 请求数据body
     */
    @SerializedName("req_body_other")
    private String reqBodyOther;
    /**
     * 请求参数body 是否为json_schema
     */
    @SerializedName("req_body_is_json_schema")
    private boolean reqBodyIsJsonSchema;


    /**
     * 请求参数 form 类型
     */
    @SerializedName("req_body_form")
    private List<YApiBodyForm> reqBodyForm;

    /**
     * 请求参数
     */
    @SerializedName("req_params")
    private List<YApiParam> reqParams;

    /**
     * 请求参数
     */
    @SerializedName("req_headers")
    private List<YApiHeader> reqHeaders;

    /**
     * 请求参数
     */
    @SerializedName("req_query")
    private List<YApiQuery> reqQuery;

    /**
     * 返回参数类型  json
     * 枚举: raw,json
     */
    @SerializedName("res_body_type")
    private String resBodyType = "json";

    /**
     * 返回参数
     */
    @SerializedName("res_body")
    private String resBody;


    /**
     * 文档描述
     */
    private String desc = "";

    /**
     * 标题
     */
    private String title;
    /**
     * 邮件开关
     */
    @SerializedName("switch_notice")
    private Boolean switchNotice = false;
    /**
     * 状态 undone,默认done
     */
    private String status = "done";


    /**
     * 返回参数是否为json_schema
     */
    @SerializedName("res_body_is_json_schema")
    private boolean resBodyIsJsonSchema = true;

    /**
     * 备注信息
     */
    private String markdown;


    public String getYapiUrl() {
        return yapiUrl;
    }

    public void setYapiUrl(String yapiUrl) {
        this.yapiUrl = yapiUrl;
    }

    public String getToken() {
        return token;
    }

    public void setToken(String token) {
        this.token = token;
    }

    public Long getProjectId() {
        return projectId;
    }

    public void setProjectId(Long projectId) {
        this.projectId = projectId;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public Long getCatId() {
        return catId;
    }

    public void setCatId(Long catId) {
        this.catId = catId;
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

    public String getReqBodyType() {
        return reqBodyType;
    }

    public void setReqBodyType(String reqBodyType) {
        this.reqBodyType = reqBodyType;
    }

    public String getReqBodyOther() {
        return reqBodyOther;
    }

    public void setReqBodyOther(String reqBodyOther) {
        this.reqBodyOther = reqBodyOther;
    }

    public boolean isReqBodyIsJsonSchema() {
        return reqBodyIsJsonSchema;
    }

    public void setReqBodyIsJsonSchema(boolean reqBodyIsJsonSchema) {
        this.reqBodyIsJsonSchema = reqBodyIsJsonSchema;
    }

    public List<YApiBodyForm> getReqBodyForm() {
        return reqBodyForm;
    }

    public void setReqBodyForm(List<YApiBodyForm> reqBodyForm) {
        this.reqBodyForm = reqBodyForm;
    }

    public List<YApiParam> getReqParams() {
        return reqParams;
    }

    public void setReqParams(List<YApiParam> reqParams) {
        this.reqParams = reqParams;
    }

    public List<YApiHeader> getReqHeaders() {
        return reqHeaders;
    }

    public void setReqHeaders(List<YApiHeader> reqHeaders) {
        this.reqHeaders = reqHeaders;
    }

    public List<YApiQuery> getReqQuery() {
        return reqQuery;
    }

    public void setReqQuery(List<YApiQuery> reqQuery) {
        this.reqQuery = reqQuery;
    }

    public String getResBodyType() {
        return resBodyType;
    }

    public void setResBodyType(String resBodyType) {
        this.resBodyType = resBodyType;
    }

    public String getResBody() {
        return resBody;
    }

    public void setResBody(String resBody) {
        this.resBody = resBody;
    }

    public String getDesc() {
        return desc;
    }

    public void setDesc(String desc) {
        this.desc = desc;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public Boolean getSwitchNotice() {
        return switchNotice;
    }

    public void setSwitchNotice(Boolean switchNotice) {
        this.switchNotice = switchNotice;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public boolean isResBodyIsJsonSchema() {
        return resBodyIsJsonSchema;
    }

    public void setResBodyIsJsonSchema(boolean resBodyIsJsonSchema) {
        this.resBodyIsJsonSchema = resBodyIsJsonSchema;
    }

    public String getMarkdown() {
        return markdown;
    }

    public void setMarkdown(String markdown) {
        this.markdown = markdown;
    }
}
