package cn.mine.editor.constant;

import cn.mine.DateUtil;
import com.google.common.collect.Sets;
import org.jetbrains.annotations.NonNls;

import java.math.BigDecimal;
import java.util.*;

/**
 * @author liuzhihang
 * @date 2020/3/4 20:35
 */
public final class FieldTypeConstant {

    private FieldTypeConstant() {
    }

    @NonNls
    public static final Map<String, Object> FIELD_TYPE = new HashMap<>(64);

    public static final Set<String> BASE_TYPE_SET = Sets.newHashSet("byte", "short", "int", "long", "char", "float",
            "double", "boolean");

    /**
     * 包装类型 & String
     */
    public static final Set<String> PACKAGE_TYPE_SET = Sets.newHashSet("Byte", "Short", "Integer", "Long", "Float", "Double",
            "Boolean", "String");

    static {
        // 包装数据类型
        FIELD_TYPE.put("Byte", 0);
        FIELD_TYPE.put("Short", 0);
        FIELD_TYPE.put("Integer", new Random().nextInt());
        FIELD_TYPE.put("Long", new Random().nextLong());
        FIELD_TYPE.put("Float", new Random().nextFloat());
        FIELD_TYPE.put("Double", new Random().nextDouble());
        FIELD_TYPE.put("Boolean", false);
        // 其他
        FIELD_TYPE.put("String", UUID.randomUUID().toString().substring(4,28));
        FIELD_TYPE.put("BigDecimal", BigDecimal.valueOf(new Random().nextInt()* 1000L));
        FIELD_TYPE.put("Date", DateUtil.getTime());
        FIELD_TYPE.put("LocalDate", DateUtil.getDay());
        FIELD_TYPE.put("LocalTime", DateUtil.getTime());
        FIELD_TYPE.put("LocalDateTime", DateUtil.getTime());
    }
}
