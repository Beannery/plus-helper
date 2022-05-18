package cn.mine.yapi;


import java.io.Serializable;

/**
 * @author liuzhihang
 * @date 2021/6/8 20:03
 */
public class YApiResponse<T> implements Serializable {

    private String errmsg;
    private Long errcode;
    private T data;

    public String getErrmsg() {
        return errmsg;
    }

    public void setErrmsg(String errmsg) {
        this.errmsg = errmsg;
    }

    public Long getErrcode() {
        return errcode;
    }

    public void setErrcode(Long errcode) {
        this.errcode = errcode;
    }

    public T getData() {
        return data;
    }

    public void setData(T data) {
        this.data = data;
    }
}
