package cn.mine;

import lombok.Data;
import org.apache.commons.lang3.StringUtils;

import java.util.Locale;

/**
 * 模块信息
 *
 * @author : XDD
 * @date : 2022-04-19 14:10
 */
@Data
public class ModelDTO {

    /**
     * 模块名称
     */
    private String modelName;

    /**
     * 实体名称
     */
    private String entityName;

    /**
     * 实体包
     */
    private String entityPackage;

    /**
     * mapper名称
     */
    private String mapperName;

    /**
     * mapper包
     */
    private String mapperPackage;

    /**
     * service名称
     */
    private String serviceName;

    /**
     * service包
     */
    private String servicePackage;

    /**
     * controller 名称
     */
    private String controllerName;

    /**
     * controller包
     */
    private String controllerPackage;

    /**
     * baseService 所在目录
     */
    private String baseServicePackage;

    /**
     * baseController 所在目录
     */
    private String baseControllerPackage;

    /**
     * 实体继承
     */
    private String IEntityPackage;

    /**
     * 表信息
     */
    TableDTO table;

    /**
     * 路径配置信息
     */
    private GenerateConfig generateConfig;

    /**
     * 作者
     */
    private String author;

    /**
     * apiPrefix后拼接的
     */
    private String pathName;

    /**
     * 基地址
     */
    private String apiPrefix;

    /**
     * 是否创建Controller文件
     */
    private Boolean createController;


    public GenerateConfig getGenerateConfig() {
        return generateConfig;
    }

    public void setGenerateConfig(GenerateConfig generateConfig) {
        this.generateConfig = generateConfig;
    }

    public String getModelName() {
        return modelName;
    }

    public void setModelName(String modelName) {
        this.modelName = modelName;
    }

    public TableDTO getTable() {
        return table;
    }

    public void setTable(TableDTO table) {
        this.table = table;
    }

    public String getEntityName() {
        return modelName + "Ent";
    }

    public void setEntityName(String entityName) {
        this.entityName = entityName;
    }

    public String getMapperName() {
        return modelName + "Mapper";
    }

    public void setMapperName(String mapperName) {
        this.mapperName = mapperName;
    }

    public String getServiceName() {
        return modelName + "Service";
    }

    public void setServiceName(String serviceName) {
        this.serviceName = serviceName;
    }

    public String getControllerName() {
        return modelName + "Controller";
    }

    public void setControllerName(String controllerName) {
        this.controllerName = controllerName;
    }

    public String getEntityPackage() {
        System.err.println("getEntityPackage:>>"+JsonUtil.obj2Json(generateConfig));
        return createPackage(generateConfig.getEntityPath());

    }

    public void setEntityPackage(String entityPackage) {
        this.entityPackage = entityPackage;
    }

    public String getMapperPackage() {
        return createPackage(generateConfig.getMapperPath());
    }

    public void setMapperPackage(String mapperPackage) {
        this.mapperPackage = mapperPackage;
    }

    public String getServicePackage() {
        return createPackage(generateConfig.getServicePath());

    }

    public void setServicePackage(String servicePackage) {
        this.servicePackage = servicePackage;
    }

    public String getControllerPackage() {
        return createPackage(generateConfig.getControllerPath());
    }

    public void setControllerPackage(String controllerPackage) {
        this.controllerPackage = controllerPackage;
    }

    public String getAuthor() {
        return System.getProperty("user.name");
    }

    public void setAuthor(String author) {
        this.author = author;
    }

    public String getBaseServicePackage() {
        return createPackage(generateConfig.getBaseServicePath()).replace(".java","");
    }

    public void setBaseServicePackage(String baseServicePackage) {
        this.baseServicePackage = baseServicePackage;
    }

    public String getBaseControllerPackage() {
        return createPackage(generateConfig.getBaseControllerPath()).replace(".java","");
    }

    public void setBaseControllerPackage(String baseControllerPackage) {
        this.baseControllerPackage = baseControllerPackage;
    }

    public String getIEntityPackage() {
       return createPackage(generateConfig.getiEntityPath()).replace(".java","");
    }

    public void setIEntityPackage(String IEntityPackage) {
        this.IEntityPackage = IEntityPackage;
    }

    public String getPathName() {
        String substring = modelName.substring(0, 1);
        return this.modelName.replaceFirst(substring,substring.toLowerCase(Locale.ROOT));
    }

    public void setPathName(String pathName) {
        this.pathName = pathName;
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

    public String createPackage(String path) {
        String javaRoo = "java";
        if (path.contains(javaRoo)) {
            path = StringUtils.substringAfterLast(path, "java/");
        }
        return path.replaceAll("/", ".");
    }

}
