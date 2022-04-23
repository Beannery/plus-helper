package ${servicePackage};

import ${mapperPackage}.${mapperName};
import ${entityPackage}.${entityName};
import ${baseServicePackage};
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;

/**
* @author ${author!}
* @description <#if  table.comment?? > ${table.comment} </#if>
* @createDate ${.now?string('yyyy-MM-dd HH:mm:ss')}
*/
@Service
@AllArgsConstructor
public class ${serviceName} extends BaseServiceImpl<${mapperName}, ${entityName}> {
}