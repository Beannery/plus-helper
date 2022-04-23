package cn.mine;

import java.io.Serializable;

/**
 * @author doudou
 */

public class PathInfo implements Serializable {

    private String entityPath;

    private String mapperPath;

    private String servicePath;

    private String controllerPath;

    private String baseControllerPath;

    private String baseServicePath;

    private String apiPrefix;

    private Boolean createController;

    public String getApiPrefix() {
        return apiPrefix;
    }

    public void setApiPrefix(String apiPrefix) {
        this.apiPrefix = apiPrefix;
    }

    public Boolean getCreateController() {
        return createController;
    }

    public void setCreateController(Boolean createController) {
        this.createController = createController;
    }

    public String getEntityPath() {
        return entityPath;
    }

    public void setEntityPath(String entityPath) {
        this.entityPath = entityPath;
    }

    public String getMapperPath() {
        return mapperPath;
    }

    public void setMapperPath(String mapperPath) {
        this.mapperPath = mapperPath;
    }

    public String getServicePath() {
        return servicePath;
    }

    public void setServicePath(String servicePath) {
        this.servicePath = servicePath;
    }

    public String getControllerPath() {
        return controllerPath;
    }

    public void setControllerPath(String controllerPath) {
        this.controllerPath = controllerPath;
    }

    public String getBaseControllerPath() {
        return baseControllerPath;
    }

    public void setBaseControllerPath(String baseControllerPath) {
        this.baseControllerPath = baseControllerPath;
    }

    public String getBaseServicePath() {
        return baseServicePath;
    }

    public void setBaseServicePath(String baseServicePath) {
        this.baseServicePath = baseServicePath;
    }
}

