package cn.mine.yapi;

import org.jetbrains.annotations.NotNull;

/**
 * @author liuzhihang
 * @date 2020/3/6 13:24
 */
public class SpringHeaderUtils {

    @NotNull
    public static Header buildJsonHeader() {

        Header header = new Header();
        header.setRequired(true);
        header.setName("Content-Type");
        header.setValue(HeaderConstant.APPLICATION_JSON);
        header.setDesc(HeaderConstant.APPLICATION_JSON);


        return header;
    }

    @NotNull
    public static Header buildFormHeader() {

        Header header = new Header();
        header.setRequired(true);
        header.setName("Content-Type");
        header.setValue(HeaderConstant.APPLICATION_FORM);
        header.setDesc(HeaderConstant.APPLICATION_FORM);
        return header;
    }

}
