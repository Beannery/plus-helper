package ${mapperPackage};

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import  ${entityPackage}.${entityName};

/**
* @author ${author!}
* @description <#if  table.comment?? > ${table.comment} </#if>
* @createDate ${.now?string('yyyy-MM-dd HH:mm:ss')}
*/
public interface ${mapperName} extends BaseMapper<${entityName}> {

}