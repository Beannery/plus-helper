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
    <#if tableColumn.fieldName=='updateTime'>
    /**
    <#if tableColumn.comment??>
     * ${tableColumn.comment}
    </#if>
    <#if tableColumn.defaultValue??>
     * 默认值: ${tableColumn.defaultValue}
    </#if>
    <#if tableColumn.columnLength??>
     * 最大长度: ${tableColumn.columnLength}
    </#if>
     */
    @TableField(updateStrategy = FieldStrategy.NEVER)
    <#else>
    /**
    <#if tableColumn.comment??>
     * ${tableColumn.comment}
    </#if>
    <#if tableColumn.defaultValue??>
     * 默认值: ${tableColumn.defaultValue}
    </#if>
    <#if tableColumn.columnLength??>
     * 最大长度: ${tableColumn.columnLength}
    </#if>
     */
    <#if tableColumn.fieldName=='createTime'>
    @OrderBy
    </#if>
    <#if tableColumn.primaryKey??&&tableColumn.javaType=='Integer'>
    @TableId(type = IdType.AUTO)
    </#if>
    <#if tableColumn.primaryKey??&&tableColumn.javaType!='Integer'>
    @TableId(type = IdType.INPUT)
    </#if>
    <#if tableColumn.fieldName=='isDelete'>
    @TableLogic(value = "0",delval = "1")
    </#if>
    <#if tableColumn.columnName?contains("name")||tableColumn.columnName?contains("mobile")||tableColumn.columnName?contains("title")>
    @TableField(condition = SqlCondition.LIKE, whereStrategy = FieldStrategy.NOT_EMPTY)
    </#if>
    </#if>
    ${tableColumn.fieldDeclaration};

    <#if tableColumn.fieldName!='updateTime'>
    <#if tableColumn.columnName?contains("time")>
    <#if tableColumn.comment??>
    /**
     * ${tableColumn.comment}-查询开始时间
     */
    </#if>
    @TableField(value = "${tableColumn.columnName}", condition = "%s&gt;=<#noparse>#{%s}"</#noparse>, whereStrategy = FieldStrategy.NOT_EMPTY)
    private String ${tableColumn.fieldName}Start;

    <#if tableColumn.comment??>
    /**
     * ${tableColumn.comment}-查询结束时间
     */
    </#if>
    @TableField(value = "${tableColumn.columnName}", condition = "%s&lt;=<#noparse>#{%s}</#noparse>", whereStrategy = FieldStrategy.NOT_EMPTY)
    private String ${tableColumn.fieldName}End;

    </#if>
    </#if>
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