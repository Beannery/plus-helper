package cn.mine;

import lombok.Data;

import java.util.List;

/**
 * 表信息
 *
 * @author : XDD
 * @date : 2022-04-19 14:12
 */
@Data
public class TableDTO {

    /**
     * 表名
     */
    private String tableName;

    /**
     * 表注释
     */
    private String comment;

    /**
     * 表字段
     */
    private List<ColumnDTO> tableColumnList;

    public String getComment() {
        return comment;
    }

    public void setComment(String comment) {
        this.comment = comment;
    }

    public String getTableName() {
        return tableName;
    }

    public void setTableName(String tableName) {
        this.tableName = tableName;
    }


    public List<ColumnDTO> getTableColumnList() {
        return tableColumnList;
    }

    public void setTableColumnList(List<ColumnDTO> tableColumnList) {
        this.tableColumnList = tableColumnList;
    }
}
