package ${entityPackage};

import java.util.Date;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import ${IEntityPackage};


/**
* @author ${author!}
* @description <#if  table.comment?? >${table.comment} </#if>
* @createDate ${.now?string('yyyy-MM-dd HH:mm:ss')}
*/

@Data
@TableName("${table.tableName}")
public class ${entityName} implements IEntity {

<#list table.tableColumnList as tableColumn>
    <#if tableColumn.comment??>

    /**
    * ${tableColumn.comment}
    */
    </#if>
    <#if tableColumn.fieldName=='createTime'>
    @OrderBy
    </#if>
    <#if tableColumn.primaryKey??>
    @TableId
    </#if>
    <#if tableColumn.fieldName=='isDelete'>
    @TableLogic(value = "0",delval = "1")
    </#if>
    ${tableColumn.fieldDeclaration};
</#list>

<#list table.tableColumnList as tableColumn>
    <#if tableColumn.primaryKey?? && tableColumn.fieldName!='id'>
    @Override
    public ${tableColumn.javaType} getId() {
    return this.${tableColumn.fieldName};
    }
    </#if>
</#list>

}