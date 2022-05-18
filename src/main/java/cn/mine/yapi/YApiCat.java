package cn.mine.yapi;

import com.google.gson.annotations.SerializedName;

/**
 * 分组,菜单列表
 *
 * @author liuzhihang
 * @date 2021/6/8 23:19
 */
public class YApiCat {

    private String yapiUrl;

    private String token;

    @SerializedName("project_id")
    private Long projectId;

    @SerializedName("_id")
    private Long id;

    private String name;

    private String desc;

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

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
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
}
