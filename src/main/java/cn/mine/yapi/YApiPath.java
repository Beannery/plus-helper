package cn.mine.yapi;

/**
 * @author : XDD
 * @date : 2022-05-17 23:31
 */
public interface YApiPath {

    String ROOT ="http://yapi.lootom-ai.com";

    String CAT_MENU =ROOT+"/api/interface/getCatMenu?project_id=@projectId@&token=@token@";

    String ADD_CAT=ROOT+"/api/interface/add_cat";

    String SAVE=ROOT+"/api/interface/save";




}
