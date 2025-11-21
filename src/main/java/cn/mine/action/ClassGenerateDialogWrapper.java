package cn.mine.action;

import cn.mine.*;
import cn.mine.PlusTemplatesSettings;
import cn.mine.JsonUtil;
import cn.mine.ui.TablePreviewUI;
import cn.mine.yapi.*;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonObject;
import com.google.gson.reflect.TypeToken;
import com.intellij.openapi.Disposable;
import com.intellij.openapi.project.Project;
import com.intellij.openapi.ui.DialogWrapper;
import com.intellij.openapi.ui.Messages;
import com.intellij.openapi.vfs.VirtualFileManager;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.jetbrains.annotations.Nullable;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.swing.*;
import java.lang.reflect.Type;
import java.util.*;
import java.util.List;
import java.util.stream.Collectors;

public class ClassGenerateDialogWrapper extends DialogWrapper {

    private static final Logger logger = LoggerFactory.getLogger(ClassGenerateDialogWrapper.class);

    private static final Gson gson = new GsonBuilder().serializeNulls().create();


    private TablePreviewUI tablePreviewUI = new TablePreviewUI();

    private JPanel rootPanel = new JPanel();

    private List<JPanel> containerPanelList;

    private ModelDTO modelDTO;

    private static final GenerateCodeUtil generateCodeUtil = new GenerateCodeUtil();

    protected PlusLoadingPanel plusLoadingPanel;

    private final Disposable myDisposable;



    //private Action previousAction;

    private int     page     = 0;
    private int     lastPage = 1;
    private Project project;

    protected ClassGenerateDialogWrapper(@Nullable Project project) {
        super(project);
        this.myDisposable = this::doOKAction;
        this.setTitle("GenerateCode");
        setOKButtonText("OK");
        setCancelButtonText("Cancel");
        List<JPanel> list = new ArrayList<>();
        list.add(tablePreviewUI.getRootPanel());
        containerPanelList = list;
        // 默认切换到第一页
        switchPage(0);
        super.init();
    }

    @Override
    protected void doOKAction() {
        PathInfo pathInfo = tablePreviewUI.buildDomainInfo();
        System.err.println("pathInfo:" + JsonUtil.obj2Json(pathInfo));
        if (StringUtils.isEmpty(pathInfo.getEntityPath())) {
            Messages.showMessageDialog("请填入Entity Path", "提示", Messages.getWarningIcon());
            return;
        }
        
        if(pathInfo.getCreateEntity()){
            System.err.println("生成文件之前：" + JsonUtil.obj2Json(modelDTO));
            // ent
            generateCodeUtil.writeFile(project, modelDTO.getGenerateConfig().getEntityPath(), modelDTO.getEntityName() + ".java", "domain/orm/entity.ftl", modelDTO);
            ToastNotification4Ent toastNotification4Ent = new ToastNotification4Ent(modelDTO.getPathName());
            toastNotification4Ent.notify(project);
            dispose();
            return;
        }
        
        if (StringUtils.isEmpty(pathInfo.getMapperPath())) {
            Messages.showMessageDialog("请填入Mapper Path", "提示", Messages.getWarningIcon());
            return;
        }
        if (StringUtils.isEmpty(pathInfo.getServicePath())) {
            Messages.showMessageDialog("请填入Service Path", "提示", Messages.getWarningIcon());
            return;
        }
        if (pathInfo.getCreateController() && StringUtils.isEmpty(pathInfo.getControllerPath())) {
            Messages.showMessageDialog("请填入Controller Path", "提示", Messages.getWarningIcon());
            return;
        }
        if (pathInfo.getCreateController() && (StringUtils.isBlank(pathInfo.getApiPrefix()) || "/".equals(pathInfo.getApiPrefix()))) {
            Messages.showMessageDialog("请填入API Prefix", "提示", Messages.getWarningIcon());
            return;
        }
        if (pathInfo.getYApiCheck() && (StringUtils.isBlank(pathInfo.getYApiProjectId()))) {
            Messages.showMessageDialog("请填入YApi ProjectId", "提示", Messages.getWarningIcon());
            return;
        }
        if (pathInfo.getYApiCheck() && (StringUtils.isBlank(pathInfo.getYApiToken()))) {
            Messages.showMessageDialog("请填入YApi Token", "提示", Messages.getWarningIcon());
            return;
        }

        PlusTemplatesSettings plusTemplatesSettings = PlusTemplatesSettings.getInstance(project);
        GenerateConfig generateConfig = determineGenerateConfig(pathInfo);
        plusTemplatesSettings.setGenerateConfigs(generateConfig);
        System.err.println("配置信息:" + JsonUtil.obj2Json(generateConfig));
        generateConfig.setiEntityPath(modelDTO.getGenerateConfig().getiEntityPath());
        generateConfig.setBaseServicePath(modelDTO.getGenerateConfig().getBaseServicePath());
        generateConfig.setBaseControllerPath(modelDTO.getGenerateConfig().getBaseControllerPath());
        modelDTO.setGenerateConfig(generateConfig);
        modelDTO.setApiPrefix(pathInfo.getApiPrefix());
        modelDTO.setCreateController(pathInfo.getCreateController());
        mybatisGenerate(modelDTO);
        VirtualFileManager.getInstance().refreshWithoutFileWatcher(true);
        dispose();
        if(pathInfo.getYApiCheck()&&pathInfo.getCreateController()){
            upload2YApi(modelDTO);
            ToastNotification toastNotification = new ToastNotification(modelDTO.getPathName());
            toastNotification.notify(project);
        }else{
            ToastModelNotification toastNotification = new ToastModelNotification(modelDTO.getPathName()+"模块的相关代码已生成！");
            toastNotification.notify(project);
        }
    }

    private void uploadAdd(ModelDTO modelDTO, GenerateConfig generateConfig, Long catId) {
        YapiSave save = new YapiSave();
        save.setCatId(catId);
        save.setToken(generateConfig.getYApiToken());
        save.setProjectId(Long.valueOf(generateConfig.getYApiProjectId()));

        DocView docView = new DocView();
        docView.setName("增");
        docView.setPath(modelDTO.getApiPrefix()+modelDTO.getPathName() + "/add");
        docView.setMethod("POST");
        List<Header> headerList = getJsonHeaderList();
        docView.setHeaderList(headerList);

        save.setMethod(docView.getMethod());
        save.setPath(docView.getPath());
        // 枚举: raw,form,json
        save.setReqBodyType(docView.getReqExampleType());
        save.setReqBodyForm(new ArrayList<>());
        save.setReqParams(new ArrayList<>());
        save.setReqHeaders(buildReqHeaders(docView.getHeaderList()));
        save.setReqQuery(buildReqQuery(new ArrayList<>()));
        save.setResBodyType("json");

        List<Body> bodyList = new ArrayList<>();
        List<ColumnDTO> tableColumnList = modelDTO.getTable().getTableColumnList();
        tableColumnList.forEach(columnDTO -> {
            String fieldName = columnDTO.getFieldName();
            if ("status".equals(fieldName)
                    || "isDelete".equals(fieldName)
                    || "createBy".equals(fieldName)
                    || "updateBy".equals(fieldName)
                    || "createTime".equals(fieldName)
                    || "updateTime".equals(fieldName)
                    || "updateUserName".equals(fieldName)
                    || "createUserName".equals(fieldName)) {
                return;
            }
            Body body = new Body();
            body.setName(columnDTO.getFieldName());
            body.setDesc(columnDTO.getComment());
            body.setType(columnDTO.getJavaType().toLowerCase(Locale.ROOT));
            bodyList.add(body);
        });
        save.setTitle(docView.getName());
        save.setReqBodyIsJsonSchema(true);
        docView.getReqRootBody().setChildList(bodyList);
        save.setReqBodyOther(buildJsonSchema(docView.getReqRootBody().getChildList()));
        uploadApi(save);
    }

    private void uploadModify(ModelDTO modelDTO, GenerateConfig generateConfig, Long catId) {
        YapiSave save = new YapiSave();
        save.setCatId(catId);
        save.setToken(generateConfig.getYApiToken());
        save.setProjectId(Long.valueOf(generateConfig.getYApiProjectId()));
        DocView docView = new DocView();
        docView.setName("改");
        docView.setPath(modelDTO.getApiPrefix()+modelDTO.getPathName() + "/modify");
        docView.setMethod("POST");
        List<Header> headerList = getJsonHeaderList();
        docView.setHeaderList(headerList);
        save.setMethod(docView.getMethod());
        save.setPath(docView.getPath());
        save.setReqBodyType(docView.getReqExampleType());
        save.setReqBodyForm(new ArrayList<>());
        save.setReqParams(new ArrayList<>());
        save.setReqHeaders(buildReqHeaders(docView.getHeaderList()));
        save.setReqQuery(buildReqQuery(new ArrayList<>()));
        save.setResBodyType("json");
        List<Body> bodyList = new ArrayList<>();
        List<ColumnDTO> tableColumnList = modelDTO.getTable().getTableColumnList();
        tableColumnList.forEach(columnDTO -> {
            String fieldName = columnDTO.getFieldName();
            if ("isDelete".equals(fieldName)
                    || "createBy".equals(fieldName)
                    || "updateBy".equals(fieldName)
                    || "createTime".equals(fieldName)
                    || "updateTime".equals(fieldName)
                    || "updateUserName".equals(fieldName)
                    || "createUserName".equals(fieldName)) {
                return;
            }
            Body body = new Body();
            body.setName(columnDTO.getFieldName());
            body.setDesc(columnDTO.getComment());
            body.setType(columnDTO.getJavaType().toLowerCase(Locale.ROOT));
            bodyList.add(body);
        });
        save.setTitle(docView.getName());
        save.setReqBodyIsJsonSchema(true);
        docView.getReqRootBody().setChildList(bodyList);
        save.setReqBodyOther(buildJsonSchema(docView.getReqRootBody().getChildList()));
        uploadApi(save);
    }

    private void uploadGetList(ModelDTO modelDTO, GenerateConfig generateConfig, Long catId) {
        YapiSave save = new YapiSave();
        save.setCatId(catId);
        save.setToken(generateConfig.getYApiToken());
        save.setProjectId(Long.valueOf(generateConfig.getYApiProjectId()));
        DocView docView = new DocView();
        docView.setName("查-全部");
        docView.setPath(modelDTO.getApiPrefix()+modelDTO.getPathName() + "/getList");
        docView.setMethod("GET");
        List<ColumnDTO> tableColumnList = modelDTO.getTable().getTableColumnList();
        List<Param> reqParamList = new ArrayList<>();
        tableColumnList.forEach(columnDTO -> {
            String fieldName = columnDTO.getFieldName();
            if ("isDelete".equals(fieldName)
                    || "createBy".equals(fieldName)
                    || "updateBy".equals(fieldName)
                    || "createTime".equals(fieldName)
                    || "updateTime".equals(fieldName)
                    || "updateUserName".equals(fieldName)
                    || "createUserName".equals(fieldName)) {
                return;
            }
            Param param = new Param();
            param.setName(columnDTO.getFieldName());
            param.setDesc(columnDTO.getComment());
            reqParamList.add(param);
        });
        docView.setReqParamList(reqParamList);
        List<Header> headerList = getJsonHeaderList();
        docView.setHeaderList(headerList);

        save.setMethod(docView.getMethod());
        save.setPath(docView.getPath());
        save.setReqBodyType(docView.getReqExampleType());
        save.setReqBodyForm(new ArrayList<>());
        save.setReqParams(new ArrayList<>());
        save.setReqHeaders(buildReqHeaders(docView.getHeaderList()));
        save.setReqQuery(buildReqQuery(docView.getReqParamList()));
        save.setResBodyType("json");

        List<Body> bodyList = new ArrayList<>();
        tableColumnList.forEach(columnDTO -> {
            String fieldName = columnDTO.getFieldName();
            if ("isDelete".equals(fieldName)
                    || "createBy".equals(fieldName)
                    || "updateBy".equals(fieldName)
                    || "createTime".equals(fieldName)
                    || "updateTime".equals(fieldName)
                    || "updateUserName".equals(fieldName)
                    || "createUserName".equals(fieldName)) {
                return;
            }
            Body body = new Body();
            body.setName(columnDTO.getFieldName());
            body.setDesc(columnDTO.getComment());
            body.setType(columnDTO.getJavaType().toLowerCase());
            bodyList.add(body);
        });

        List<Body> parentBodyList=new ArrayList<>();
        Body codeBody = new Body();
        codeBody.setName("code");
        codeBody.setDesc("状态码");
        codeBody.setType("string");
        Body msgBody = new Body();
        msgBody.setName("msg");
        msgBody.setDesc("提示信息");
        msgBody.setType("string");
        Body dataBody = new Body();
        dataBody.setName("data");
        dataBody.setDesc("返回体");
        Body countBody = new Body();
        countBody.setName("count");
        countBody.setDesc("记录数");
        countBody.setType("integer");
        parentBodyList.add(countBody);
        dataBody.setChildList(bodyList);
        parentBodyList.add(codeBody);
        parentBodyList.add(msgBody);
        parentBodyList.add(dataBody);
        docView.getRespRootBody().setChildList(parentBodyList);
        save.setResBody(buildJsonSchema(docView.getRespRootBody().getChildList()));
        save.setTitle(docView.getName());
        uploadApi(save);

    }

    private void uploadGetById(ModelDTO modelDTO, GenerateConfig generateConfig, Long catId) {
        YapiSave save = new YapiSave();
        save.setCatId(catId);
        save.setToken(generateConfig.getYApiToken());
        save.setProjectId(Long.valueOf(generateConfig.getYApiProjectId()));
        DocView docView = new DocView();
        docView.setName("查-详情");
        docView.setPath(modelDTO.getApiPrefix() +modelDTO.getPathName()+ "/getById");
        docView.setMethod("GET");
        List<ColumnDTO> tableColumnList = modelDTO.getTable().getTableColumnList();
        List<Param> reqParamList = new ArrayList<>();
        tableColumnList.forEach(columnDTO -> {
            String fieldName = columnDTO.getFieldName();
            if("id".equals(fieldName)){
                Param param = new Param();
                param.setName(columnDTO.getFieldName());
                param.setDesc(columnDTO.getComment());
                reqParamList.add(param);
            }
        });
        docView.setReqParamList(reqParamList);
        List<Header> headerList = getJsonHeaderList();
        docView.setHeaderList(headerList);
        save.setMethod(docView.getMethod());
        save.setPath(docView.getPath());
        save.setReqBodyType(docView.getReqExampleType());
        save.setReqBodyForm(new ArrayList<>());
        save.setReqParams(new ArrayList<>());
        save.setReqHeaders(buildReqHeaders(docView.getHeaderList()));
        save.setReqQuery(buildReqQuery(docView.getReqParamList()));
        save.setResBodyType("json");

        List<Body> bodyList = new ArrayList<>();
        tableColumnList.forEach(columnDTO -> {
            String fieldName = columnDTO.getFieldName();
            if ("isDelete".equals(fieldName)
                    || "createBy".equals(fieldName)
                    || "updateBy".equals(fieldName)
                    || "createTime".equals(fieldName)
                    || "updateTime".equals(fieldName)
                    || "updateUserName".equals(fieldName)
                    || "createUserName".equals(fieldName)) {
                return;
            }
            Body body = new Body();
            body.setName(columnDTO.getFieldName());
            body.setDesc(columnDTO.getComment());
            body.setType(columnDTO.getJavaType().toLowerCase());
            bodyList.add(body);
        });
    
        List<Body> parentBodyList=new ArrayList<>();
        Body codeBody = new Body();
        codeBody.setName("code");
        codeBody.setDesc("状态码");
        codeBody.setType("string");
        Body msgBody = new Body();
        msgBody.setName("msg");
        msgBody.setDesc("提示信息");
        msgBody.setType("string");
        Body dataBody = new Body();
        dataBody.setName("data");
        dataBody.setDesc("返回体");
        Body countBody = new Body();
        countBody.setName("count");
        countBody.setDesc("记录数");
        countBody.setType("integer");
        parentBodyList.add(countBody);
        dataBody.setChildList(bodyList);
        parentBodyList.add(codeBody);
        parentBodyList.add(msgBody);
        parentBodyList.add(dataBody);
        docView.getRespRootBody().setChildList(parentBodyList);
        save.setResBody(buildJsonSchema(docView.getRespRootBody().getChildList()));
        save.setTitle(docView.getName());
        uploadApi(save);
    }

    private void uploadRemoveById(ModelDTO modelDTO, GenerateConfig generateConfig, Long catId) {
        YapiSave save = new YapiSave();
        save.setCatId(catId);
        save.setToken(generateConfig.getYApiToken());
        save.setProjectId(Long.valueOf(generateConfig.getYApiProjectId()));
        DocView docView = new DocView();
        docView.setName("删");
        docView.setPath(modelDTO.getApiPrefix()+modelDTO.getPathName() + "/removeById");
        docView.setMethod("POST");
        List<Header> headerList = getJsonHeaderList();
        docView.setHeaderList(headerList);
        save.setMethod(docView.getMethod());
        save.setPath(docView.getPath());
        save.setReqBodyType(docView.getReqExampleType());
        save.setReqBodyForm(new ArrayList<>());
        save.setReqParams(new ArrayList<>());
        save.setReqHeaders(buildReqHeaders(docView.getHeaderList()));
        save.setReqQuery(buildReqQuery(new ArrayList<>()));
        save.setResBodyType("json");
        List<Body> bodyList = new ArrayList<>();
        List<ColumnDTO> tableColumnList = modelDTO.getTable().getTableColumnList();
        tableColumnList.forEach(columnDTO -> {
            String fieldName = columnDTO.getFieldName();
            if("id".equals(fieldName)){
                Body body = new Body();
                body.setName(columnDTO.getFieldName());
                body.setDesc(columnDTO.getComment());
                body.setType(columnDTO.getJavaType().toLowerCase());
                bodyList.add(body);
            }
        });
        save.setTitle(docView.getName());
        save.setReqBodyIsJsonSchema(true);
        docView.getReqRootBody().setChildList(bodyList);
        save.setReqBodyOther(buildJsonSchema(docView.getReqRootBody().getChildList()));
        uploadApi(save);

    }

    private void uploadGetListOfPage(ModelDTO modelDTO, GenerateConfig generateConfig, Long catId) {

        YapiSave save = new YapiSave();
        save.setCatId(catId);
        save.setToken(generateConfig.getYApiToken());
        save.setProjectId(Long.valueOf(generateConfig.getYApiProjectId()));

        DocView docView = new DocView();
        docView.setName("查-分页");
        docView.setPath(modelDTO.getApiPrefix()+modelDTO.getPathName() + "/getListOfPage");
        docView.setMethod("GET");
        List<ColumnDTO> tableColumnList = modelDTO.getTable().getTableColumnList();
        List<Param> reqParamList = new ArrayList<>();
        Param param1 = new Param();
        param1.setName("pageSize");
        param1.setDesc("分页大小，默认为10");
        Param param2 = new Param();
        param2.setName("pageNum");
        param2.setDesc("页数");
        reqParamList.add(param1);
        reqParamList.add(param2);
        tableColumnList.forEach(columnDTO -> {
            String fieldName = columnDTO.getFieldName();
            if ("isDelete".equals(fieldName)
                    || "createBy".equals(fieldName)
                    || "updateBy".equals(fieldName)
                    || "createTime".equals(fieldName)
                    || "updateTime".equals(fieldName)
                    || "updateUserName".equals(fieldName)
                    || "createUserName".equals(fieldName)) {
                return;
            }
            Param param = new Param();
            param.setName(columnDTO.getFieldName());
            param.setDesc(columnDTO.getComment());
            reqParamList.add(param);
        });
        
        docView.setReqParamList(reqParamList);
        List<Header> headerList = getJsonHeaderList();
        docView.setHeaderList(headerList);
        save.setMethod(docView.getMethod());
        save.setPath(docView.getPath());
        save.setReqBodyType(docView.getReqExampleType());
        save.setReqBodyForm(new ArrayList<>());
        save.setReqParams(new ArrayList<>());
        save.setReqHeaders(buildReqHeaders(docView.getHeaderList()));
        save.setReqQuery(buildReqQuery(docView.getReqParamList()));
        save.setResBodyType("json");
        
        //Explain: 这是data
        List<Body> bodyList = new ArrayList<>();
        tableColumnList.forEach(columnDTO -> {
            String fieldName = columnDTO.getFieldName();
            if ("isDelete".equals(fieldName)
                    || "createBy".equals(fieldName)
                    || "updateBy".equals(fieldName)
                    || "createTime".equals(fieldName)
                    || "updateTime".equals(fieldName)
                    || "updateUserName".equals(fieldName)
                    || "createUserName".equals(fieldName)) {
                return;
            }
            Body body = new Body();
            body.setName(columnDTO.getFieldName());
            body.setDesc(columnDTO.getComment());
            body.setType(columnDTO.getJavaType().toLowerCase(Locale.ROOT));
            bodyList.add(body);
        });
        List<Body> parentBodyList=new ArrayList<>();
        Body codeBody = new Body();
        codeBody.setName("code");
        codeBody.setDesc("状态码");
        codeBody.setType("string");
        Body msgBody = new Body();
        msgBody.setName("msg");
        msgBody.setDesc("提示信息");
        msgBody.setType("string");
        Body dataBody = new Body();
        dataBody.setName("data");
        dataBody.setDesc("返回体");
        Body countBody = new Body();
        countBody.setName("count");
        countBody.setDesc("记录数");
        codeBody.setType("integer");
        Body pageBody = new Body();
        pageBody.setName("pages");
        pageBody.setDesc("总页数");
        pageBody.setType("integer");
        Body currentBody = new Body();
        currentBody.setName("current");
        currentBody.setDesc("当前页数");
        currentBody.setType("integer");
        parentBodyList.add(countBody);
        parentBodyList.add(pageBody);
        parentBodyList.add(currentBody);
        parentBodyList.add(codeBody);
        parentBodyList.add(msgBody);
        dataBody.setChildList(bodyList);
        parentBodyList.add(dataBody);
        docView.getRespRootBody().setChildList(parentBodyList);
        save.setResBody(buildJsonSchema(docView.getRespRootBody().getChildList()));
        save.setTitle(docView.getName());
        uploadApi(save);
    }

    private void uploadApi(YapiSave save){
        try {
            String resp = HttpUtils.post(YApiPath.SAVE, gson.toJson(save));
            if (StringUtils.isBlank(resp)) {
                throw new Exception("YApi 接口返回为空");
            }
            JsonObject jsonObject = gson.fromJson(resp, JsonObject.class);
            if (jsonObject.get("errcode").getAsInt() != 0) {
                throw new Exception("YApi 接口返回失败:" + resp);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void upload2YApi(ModelDTO modelDTO) {
        GenerateConfig generateConfig = PlusTemplatesSettings.getInstance(project).getGenerateConfigs();
        String apiModelName;
        if(StringUtils.isNotBlank(modelDTO.getTable().getComment())){
            apiModelName=modelDTO.getTable().getComment().replace("表","");
        }else {
            apiModelName=modelDTO.getPathName();
        }
        YApiCat cat = getOrAddCat(apiModelName, generateConfig);
        uploadAdd(modelDTO, generateConfig, cat.getId());
        uploadRemoveById(modelDTO, generateConfig, cat.getId());
        uploadModify(modelDTO, generateConfig, cat.getId());
        uploadGetById(modelDTO, generateConfig, cat.getId());
        uploadGetList(modelDTO, generateConfig, cat.getId());
        uploadGetListOfPage(modelDTO, generateConfig, cat.getId());


    }

    private List<Header> getJsonHeaderList() {
        List<Header> headerList = new ArrayList<>();
        Header header = SpringHeaderUtils.buildJsonHeader();
        headerList.add(header);
        return headerList;
    }

    private List<Header> getFormHeaderList() {
        List<Header> headerList = new ArrayList<>();
        Header header = SpringHeaderUtils.buildFormHeader();
        headerList.add(header);
        return headerList;
    }

    private List<YApiHeader> buildReqHeaders(List<Header> headerList) {

        if (CollectionUtils.isEmpty(headerList)) {
            return new ArrayList<>();
        }

        return headerList.stream().map(header -> {
            YApiHeader apiHeader = new YApiHeader();
            apiHeader.setName(header.getName());
            apiHeader.setDesc(header.getDesc());
            apiHeader.setValue(header.getValue());
            apiHeader.setRequired(header.getRequired() ? "1" : "0");
            return apiHeader;
        }).collect(Collectors.toList());


    }


    /**
     * JsonSchema 信息如下
     * <p>
     * type: 数据类型 object array
     * required: 必填字段列表
     * title:标题
     * description:描述
     * properties: 字段列表
     * <p>
     * items: 数组类型时内部元素
     *
     * @param bodyList
     * @return
     */
    private String buildJsonSchema(List<Body> bodyList) {

        List<String> requiredList = new LinkedList<>();

        Map<String, Object> properties = new LinkedHashMap<>();

        buildProperties(requiredList, properties, bodyList);

        Map<String, Object> schema = new LinkedHashMap<>();
        schema.put("type", "object");
        schema.put("required", requiredList);
        schema.put("title", "xxx");
        schema.put("description", "yyy");
        schema.put("properties", properties);

        return new Gson().toJson(schema);
    }

    private void buildProperties(List<String> requiredList, Map<String, Object> properties, List<Body> bodyList) {
        for (Body body : bodyList) {
            Map<String, Object> innerProperties = new LinkedHashMap<>();
            if(CollectionUtils.isNotEmpty(body.getChildList())){
                // 参数是 List<User>
                List<String> itermRequiredList = new LinkedList<>();
                Map<String, Object> iterm = new LinkedHashMap<>();
                Map<String, Object> itermProperties = new LinkedHashMap<>();
                buildProperties(itermRequiredList, itermProperties, body.getChildList());
                iterm.put("type", "object");
                iterm.put("required", itermRequiredList);
                iterm.put("description", body.getType());
                iterm.put("properties", itermProperties);
                innerProperties.put("type", "array");
                innerProperties.put("description", body.getType());
                innerProperties.put("items", iterm);
            }
            else {
                // 基础类型
                innerProperties.put("type", body.getType());
                innerProperties.put("description", body.getDesc());
            }
            // 是否必填
            if (body.getRequired()) {
                requiredList.add(body.getName());
            }
            properties.put(body.getName(), innerProperties);

        }

    }

    private List<YApiQuery> buildReqQuery(List<Param> paramList) {

        if (CollectionUtils.isEmpty(paramList)) {
            return new ArrayList<>();
        }

        return paramList.stream().map(param -> {
            YApiQuery apiQuery = new YApiQuery();
            apiQuery.setName(param.getName());
            apiQuery.setDesc(param.getDesc());
            apiQuery.setRequired("1");
            return apiQuery;
        }).collect(Collectors.toList());

    }

    /**
     * 获取或添加分类
     */
    private YApiCat getOrAddCat(String name, GenerateConfig generateConfig) {
        List<YApiCat> catList = getCatList(generateConfig);
        Optional<YApiCat> catOptional = catList.stream()
                .filter(yApiCat -> yApiCat.getName().equals(name))
                .findAny();

        if (catOptional.isPresent()) {
            return catOptional.get();
        }
        YApiCat cat = new YApiCat();
        cat.setProjectId(Long.valueOf(generateConfig.getYApiProjectId()));
        cat.setName(name);
        cat.setToken(generateConfig.getYApiToken());
        return addCat(cat);
    }

    /**
     * 添加分类
     */
    private YApiCat addCat(YApiCat cat) {
        try {
            String resp = HttpUtils.post(YApiPath.ADD_CAT, gson.toJson(cat));
            if (StringUtils.isBlank(resp)) {
                throw new Exception("YApi 接口返回为空");
            }
            Type jsonType = new TypeToken<YApiResponse<YApiCat>>() {
            }.getType();

            YApiResponse<YApiCat> response = gson.fromJson(resp, jsonType);
            if (response == null || response.getErrcode() != 0) {
                throw new Exception("YApi 接口返回失败:" + resp);
            }
            return response.getData();
        } catch (Exception e) {
            e.printStackTrace();
        }
        return new YApiCat();
    }


    private List<YApiCat> getCatList(GenerateConfig generateConfig) {
        try {
            String url = YApiPath.CAT_MENU
                    .replace("@projectId@", generateConfig.getYApiProjectId())
                    .replace("@token@", generateConfig.getYApiToken());
            String resp = HttpUtils.get(url);
            Type jsonType = new TypeToken<YApiResponse<List<YApiCat>>>() {
            }.getType();
            YApiResponse<List<YApiCat>> response = gson.fromJson(resp, jsonType);
            if (response.getErrcode() != 0) {
                throw new Exception("YApi 接口返回失败:" + resp);
            }
            return response.getData();
        } catch (Exception e) {
            e.printStackTrace();
        }
        return new ArrayList<>();
    }


    private void mybatisGenerate(ModelDTO modelDTO) {

        System.err.println("生成文件之前：" + JsonUtil.obj2Json(modelDTO));
        // ent
        generateCodeUtil.writeFile(project, modelDTO.getGenerateConfig().getEntityPath(), modelDTO.getEntityName() + ".java", "domain/orm/entity.ftl", modelDTO);

        // mapper
        generateCodeUtil.writeFile(project, modelDTO.getGenerateConfig().getMapperPath(), modelDTO.getMapperName() + ".java", "domain/orm/mapperx.ftl", modelDTO);

        // service
        generateCodeUtil.writeFile(project, modelDTO.getGenerateConfig().getServicePath(), modelDTO.getServiceName() + ".java", "domain/orm/service.ftl", modelDTO);

        //controller
        if (modelDTO.getCreateController()) {
            generateCodeUtil.writeFile(project, modelDTO.getGenerateConfig().getControllerPath(), modelDTO.getControllerName() + ".java", "domain/orm/controller.ftl", modelDTO);
        }
    }

    private void switchPage(int newPage) {
        rootPanel.removeAll();
        JPanel comp = containerPanelList.get(newPage);
        rootPanel.add(comp);
        rootPanel.repaint();//刷新页面，重绘面板
        rootPanel.validate();//使重绘的面板确认生效
    }

    @Nullable
    @Override
    protected JComponent createCenterPanel() {
        return rootPanel;
    }

    @Override
    protected Action[] createActions() {
        return new Action[]{getOKAction(), getCancelAction()};
    }

    public void fillData(Project project, ModelDTO modelDTO) {
        this.project = project;
        this.setTitle("Generate Code For [" + modelDTO.getTable().getTableName() + "]");
        List<ColumnDTO> tableColumnList = modelDTO.getTable().getTableColumnList();
        tablePreviewUI.fillDataNew(project, tableColumnList, modelDTO.getGenerateConfig());
        this.modelDTO = modelDTO;
    }

    public GenerateConfig determineGenerateConfig(PathInfo pathInfo) {
        GenerateConfig generateConfig = new GenerateConfig();
        generateConfig.setApiPrefix(pathInfo.getApiPrefix());
        generateConfig.setEntityPath(pathInfo.getEntityPath());
        generateConfig.setMapperPath(pathInfo.getMapperPath());
        generateConfig.setServicePath(pathInfo.getServicePath());
        generateConfig.setControllerPath(pathInfo.getControllerPath());
        generateConfig.setCreateController(pathInfo.getCreateController());
        generateConfig.setYApiCheck(pathInfo.getYApiCheck());
        generateConfig.setYApiToken(pathInfo.getYApiToken());
        generateConfig.setYApiProjectId(pathInfo.getYApiProjectId());
        return generateConfig;
    }


}
