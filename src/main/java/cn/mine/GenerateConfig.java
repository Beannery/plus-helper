package cn.mine;


/**
 * @author doudou
 */
public class GenerateConfig {

    private String entityPath;

    private String mapperPath;

    private String servicePath;

    private String controllerPath;

    private String baseControllerPath;

    private String iEntityPath;

    private String baseServicePath;

    private String apiPrefix;

    private Boolean createController;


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

    public String getiEntityPath() {
        return iEntityPath;
    }

    public void setiEntityPath(String iEntityPath) {
        this.iEntityPath = iEntityPath;
    }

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
}
