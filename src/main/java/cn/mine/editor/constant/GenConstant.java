package cn.mine.editor.constant;




import java.util.*;
/**
 * @author liuzhihang
 * @date 2020/3/4 20:35
 */
public final class GenConstant {

    private GenConstant() {
    }

    
    private static final Map<Integer, String> FAMILY_NAME = new HashMap<>(16);
    private static final Map<Integer, String> NAME = new HashMap<>(32);
    private static final Map<Integer, String> ADDRESS = new HashMap<>(16);
    
    public static String getMobile() {
        StringBuilder str = new StringBuilder();
        str.append("1");
        for(Integer i = 0; i < 10; i = i + 1) {
            Random random = new Random();
            int randomIndex = random.nextInt("0123456789".length());
            str.append("0123456789", randomIndex, randomIndex + 1);
        }
        return str.toString();
    }
    
    static {
        ADDRESS.put(0,"无锡市滨湖区南湖家园88号903室");
        ADDRESS.put(1,"泰州市医药高新区寺巷街道");
        ADDRESS.put(2,"成都市天府新区华阳华府大道");
        ADDRESS.put(3,"重庆市垫江县杠家镇");
        ADDRESS.put(4,"重庆市南岸区卫国路");
        ADDRESS.put(5,"重庆市南岸区");
        ADDRESS.put(6,"四川省绵阳市高新技术产业开发区菩提寺村1组");
        ADDRESS.put(7,"黑龙江省肇源县");
        ADDRESS.put(8,"北京市海定区小营西路");
        ADDRESS.put(9,"广东省深圳市南山区");
        ADDRESS.put(10,"江苏省溧阳市永定路688号盛世华城11幢三单元201室");
        ADDRESS.put(11,"广东省深圳市南山区");
        ADDRESS.put(12,"江苏省苏州市");
        ADDRESS.put(13,"福建省泉州");
        ADDRESS.put(14,"江苏省沭阳市");
        ADDRESS.put(15,"内蒙古通辽市科尔沁");
    }
    
    
    static {
        FAMILY_NAME.put(0,"沈");
        FAMILY_NAME.put(1,"席");
        FAMILY_NAME.put(2,"赵");
        FAMILY_NAME.put(3,"钱");
        FAMILY_NAME.put(4,"孙");
        FAMILY_NAME.put(5,"李");
        FAMILY_NAME.put(6,"周");
        FAMILY_NAME.put(7,"吴");
        FAMILY_NAME.put(8,"郑");
        FAMILY_NAME.put(9,"韩");
        FAMILY_NAME.put(10,"杨");
        FAMILY_NAME.put(11,"冯");
        FAMILY_NAME.put(12,"陈");
        FAMILY_NAME.put(13,"褚");
        FAMILY_NAME.put(14,"卫");
        FAMILY_NAME.put(15,"蒋");
    }
    
    static {
        NAME.put(0,"华晖");
        NAME.put(1,"恨桃");
        NAME.put(2,"依秋");
        NAME.put(3,"依波");
        NAME.put(4,"香巧");
        NAME.put(5,"巧");
        NAME.put(6,"紫萱");
        NAME.put(7,"涵易");
        NAME.put(8,"忆之");
        NAME.put(9,"倩");
        NAME.put(10,"安寒");
        NAME.put(11,"白亦");
        NAME.put(12,"惜玉");
        NAME.put(13,"怜雪");
        NAME.put(14,"念蕾");
        NAME.put(15,"千凡");
        NAME.put(16,"梦竹");
        NAME.put(17,"昌勋");
        NAME.put(18,"范明");
        NAME.put(19,"高旻");
        NAME.put(20,"昊天");
        NAME.put(21,"昊宇");
        NAME.put(22,"鸿晖");
        NAME.put(23,"华晖");
        NAME.put(24,"昆鹏");
        NAME.put(25,"曦晨");
        NAME.put(26,"旭炎");
        NAME.put(27,"昂熙");
        NAME.put(28,"学智");
        NAME.put(29,"晨朗");
        NAME.put(30,"昂熙");
        NAME.put(31,"智伟");
    }
    
    public static String getName(){
        return FAMILY_NAME.get(new Random().nextInt(16))+ NAME.get(new Random().nextInt(32));
    }
    
    public static String getAddress(){
        return ADDRESS.get(new Random().nextInt(16));
    }
    
    public static void main(String[] args) {
        System.err.println("FIELD_TYPE-"+FieldTypeConstant.FIELD_TYPE.containsKey("Byte"));
        //System.err.println("FIELD_TYPE1-"+FieldTypeConstant.FIELD_TYPE1.containsKey("Byte"));
    }
}
