
package ${controllerPackage};

import ${entityPackage}.${entityName};
import ${servicePackage}.${serviceName};
import ${baseControllerPackage};
import lombok.AllArgsConstructor;
import lombok.Getter;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
* @author ${author!}
* @description <#if  table.comment?? > ${table.comment} </#if>
* @createDate ${.now?string('yyyy-MM-dd HH:mm:ss')}
*/

@RestController
@AllArgsConstructor
@RequestMapping("${apiPrefix}${pathName}")
public class ${controllerName} extends BaseController<${entityName}> {

    @Getter
    private ${serviceName} service;

}