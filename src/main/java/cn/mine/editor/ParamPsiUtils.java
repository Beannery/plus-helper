package cn.mine.editor;

import cn.mine.DateUtil;
import cn.mine.StringUtils;
import cn.mine.editor.constant.FieldTypeConstant;
import cn.mine.editor.constant.GenConstant;
import cn.mine.editor.constant.StringUtil;
import cn.mine.yapi.Body;
import com.intellij.psi.*;
import com.intellij.psi.impl.source.PsiClassReferenceType;
import com.intellij.psi.util.InheritanceUtil;
import com.intellij.psi.util.PsiUtil;
import org.jetbrains.annotations.NotNull;

import java.util.*;

/**
 * 参数处理工具
 *
 * @author liuzhihang
 * @date 2020/11/17 15:15
 */
public class ParamPsiUtils {
	
	/**
	 * 判断当前字段是否含有泛型, 从泛型映射表中替换字段类型
	 * <p>
	 * 替换字段比如 T -> UserDTO   List<T> -> List<UserDTO>
	 *
	 * @param genericsMap 含有泛型的 Map
	 * @param type        当前字段的类型
	 * @return
	 */
	private static PsiType replaceFieldType(Map<String, PsiType> genericsMap, PsiType type) {
		
		if (genericsMap == null || genericsMap.isEmpty()) {
			return type;
		}
		
		if (!(type instanceof PsiClassType)) {
			return type;
		}
		
		if (!(type instanceof PsiClassReferenceType)) {
			return type;
		}
		
		// 当前字段的类型就是泛型 private T data;
		if (genericsMap.containsKey(type.getPresentableText())) {
			return genericsMap.get(type.getPresentableText());
		}
		
		// 当前字段含有泛型 List<T> -> List<UserDTO>
		PsiClass fieldClass = PsiUtil.resolveClassInClassTypeOnly(type);
		
		if (fieldClass == null || !fieldClass.hasTypeParameters()) {
			return type;
		}
		
		PsiType[] parameters = ((PsiClassType) type).getParameters();
		
		List<PsiType> psiTypeList = new ArrayList<>();
		// 替换泛型为实际类型
		for (PsiType psiType : parameters) {
			
			if (genericsMap.get(psiType.getPresentableText()) == null) {
				psiTypeList.add(psiType);
			} else {
				psiTypeList.add(genericsMap.get(psiType.getPresentableText()));
			}
		}
		
		if (!psiTypeList.isEmpty()) {
			
			PsiType[] psiTypes = new PsiType[psiTypeList.size()];
			
			for (int i = 0; i < psiTypeList.size(); i++) {
				psiTypes[i] = psiTypeList.get(i);
			}
			
			return PsiElementFactory.getInstance(fieldClass.getProject()).createType(fieldClass, psiTypes);
		}
		
		return type;
	}
	
	@NotNull
	private static Body buildFieldGenericsBody(String name, PsiClass GenericsClass, Body parent) {
		Body listBody = new Body();
		listBody.setRequired(true);
		listBody.setName(name);
		listBody.setPsiElement(GenericsClass);
		listBody.setType(GenericsClass.getName());
		listBody.setDesc("");
		listBody.setParent(parent);
		
		parent.getChildList().add(listBody);
		return listBody;
	}
	
	private static boolean ignoreField(PsiType fieldType) {
		
		return fieldType instanceof PsiPrimitiveType
				|| fieldType == null
				|| FieldTypeConstant.FIELD_TYPE.containsKey(fieldType.getPresentableText());
	}
	
	/**
	 * 检查从当前节点到根节点的链表上是否存在当前类型的节点, 存在则说明递归了
	 *
	 * @param body
	 * @param qualifiedName
	 * @return
	 */
	public static boolean checkLinkedListHasTypeClass(@NotNull Body body, @NotNull String qualifiedName) {
		
		Body temp = body.getParent();
		
		while (temp != null) {
			if (qualifiedName.equals(temp.getQualifiedNameForClassType())) {
				return true;
			}
			temp = temp.getParent();
		}
		
		return false;
		
	}
	
	public static Object getDefaultValue(PsiType type) {
		if (!(type instanceof PsiPrimitiveType)) {
			return null;
		}
		switch (type.getCanonicalText()) {
			case "boolean":
				return false;
			case "byte":
				return (byte) new Random().nextInt(127);
			case "char":
				return '\0';
			case "short":
				return (short) new Random().nextInt(1000);
			case "int":
				return new Random().nextInt(10000);
			case "long":
				return new Random().nextInt(100000);
			case "float":
				return new Random().nextFloat();
			case "double":
				return new Random().nextDouble();
			default:
				return null;
		}
	}
	
	/**
	 * @param psiClass
	 * @param genericMap
	 * @param qualifiedNameList 根节点到当前节点的链表
	 * @return
	 */
	public static Map<String, Object> getFieldsAndDefaultValue(PsiClass psiClass, Map<String, PsiType> genericMap, LinkedList<String> qualifiedNameList) {
		
		System.err.println("根节点到当前节点的链表__getFieldsAndDefaultValue");
		Map<String, Object> fieldMap = new LinkedHashMap<>();
		
		if (psiClass == null || psiClass.isEnum() || psiClass.isInterface() || psiClass.isAnnotationType()) {
			return fieldMap;
		}
		
		// 设置当前类的类型
		qualifiedNameList.add(psiClass.getQualifiedName());
		
		
		for (PsiField field : psiClass.getAllFields()) {
			
			if (DocViewUtils.isExcludeField(field)) {
				continue;
			}
			
			PsiType type = field.getType();
			String name = field.getName();
			
			if (type instanceof PsiPrimitiveType) {
				// 基本类型
				fieldMap.put(name, getDefaultValue(type));
				continue;
			}
			
			// 如果是泛型, 且泛型字段是当前字段, 将当前字段类型替换为泛型类型
			type = replaceFieldType(genericMap, type);
			
			// 引用类型
			String fieldTypeName = type.getPresentableText();
			System.err.println("fieldTypeName--" + fieldTypeName);
			System.err.println("field--" + name);
			// 指定的类型
			if (FieldTypeConstant.FIELD_TYPE.containsKey(fieldTypeName)) {
				System.err.println("fieldTypeName--------------------" + FieldTypeConstant.FIELD_TYPE.get(fieldTypeName).get());
				fieldMap.put(name, FieldTypeConstant.FIELD_TYPE.get(fieldTypeName).get());
			} else if (type instanceof PsiArrayType) {
				// 数组类型
				List<Object> list = new ArrayList<>();
				PsiType deepType = type.getDeepComponentType();
				if (deepType instanceof PsiPrimitiveType) {
					list.add(getDefaultValue(deepType));
				} else if (FieldTypeConstant.FIELD_TYPE.containsKey(deepType.getPresentableText())) {
					System.err.println("getPresentableText--------------------" + FieldTypeConstant.FIELD_TYPE.get(deepType.getPresentableText()).get());
					list.add(FieldTypeConstant.FIELD_TYPE.get(deepType.getPresentableText()).get());
				} else {
					// 参数类型为对象 校验是否递归
					PsiClass classInType = PsiUtil.resolveClassInType(deepType);
					
					LinkedList<String> temp = new LinkedList<>(qualifiedNameList);
					if (classInType != null && hasContainQualifiedName(temp, classInType.getQualifiedName())) {
						list.add("Object for " + classInType.getName());
					} else {
						list.add(getFieldsAndDefaultValue(classInType, null, temp));
					}
				}
				fieldMap.put(name, list);
			} else if (InheritanceUtil.isInheritor(type, CommonClassNames.JAVA_UTIL_COLLECTION)) {
				// List Set or HashSet
				List<Object> list = new ArrayList<>();
				PsiType iterableType = PsiUtil.extractIterableTypeParameter(type, false);
				PsiClass iterableClass = PsiUtil.resolveClassInClassTypeOnly(iterableType);
				if (iterableClass != null) {
					String classTypeName = iterableClass.getName();
					if (FieldTypeConstant.FIELD_TYPE.containsKey(classTypeName)) {
						System.err.println("classTypeName--------------------" + FieldTypeConstant.FIELD_TYPE.get(classTypeName).get());
						list.add(FieldTypeConstant.FIELD_TYPE.get(classTypeName).get());
					} else {
						
						// 参数类型为对象 校验是否递归
						LinkedList<String> temp = new LinkedList<>(qualifiedNameList);
						if (hasContainQualifiedName(temp, iterableClass.getQualifiedName())) {
							list.add("Object for " + iterableClass.getName());
						} else {
							list.add(getFieldsAndDefaultValue(iterableClass, null, temp));
						}
						
					}
				}
				fieldMap.put(name, list);
			} else if (InheritanceUtil.isInheritor(type, CommonClassNames.JAVA_UTIL_MAP)) {
				// HashMap or Map
				
				HashMap<String, Object> hashMap = new HashMap<>(4);
				
				PsiType matKeyType = PsiUtil.substituteTypeParameter(type, CommonClassNames.JAVA_UTIL_MAP, 0, false);
				
				// key 只能是 包装类型或者 String
				if (matKeyType != null && FieldTypeConstant.PACKAGE_TYPE_SET.contains(matKeyType.getPresentableText())) {
					// Value
					PsiType matValueType = PsiUtil.substituteTypeParameter(type, CommonClassNames.JAVA_UTIL_MAP, 1, false);
					if (!ignoreField(matValueType)) {
						PsiClass valueClass = PsiUtil.resolveClassInClassTypeOnly(matValueType);
						if (valueClass != null) {
							LinkedList<String> temp = new LinkedList<>(qualifiedNameList);
							System.err.println("key 只能是 包装类型或者 String");
							hashMap.put(matKeyType.getPresentableText(), getFieldsAndDefaultValue(valueClass, CustomPsiUtils.getGenericsMap((PsiClassType) matValueType), temp));
						}
					}
					
				}
				
				fieldMap.put(name, hashMap);
				
			} else if (psiClass.isEnum() || psiClass.isInterface() || psiClass.isAnnotationType()) {
				// enum or interface
				fieldMap.put(name, UUID.randomUUID().toString());
			} else {
				// 参数类型为对象 校验是否递归
				System.err.println("参数类型为对象 校验是否递归");
				
				PsiClass classInType = PsiUtil.resolveClassInType(type);
				
				LinkedList<String> temp = new LinkedList<>(qualifiedNameList);
				if (classInType != null && hasContainQualifiedName(temp, classInType.getQualifiedName())) {
					System.err.println("classInType != null");
					fieldMap.put(name, "Object for " + classInType.getName());
				} else {
					System.err.println("fieldMap.put(name, getFieldsAndDefaultValue(Ps");
					fieldMap.put(name, getFieldsAndDefaultValue(PsiUtil.resolveClassInType(type), CustomPsiUtils.getGenericsMap((PsiClassType) type), temp));
				}
				
			}
			if (StringUtil.contains(fieldTypeName, "String", "Integer")) {
				String lowerCaseFieldName = name.toLowerCase(Locale.ROOT);
				if (StringUtil.contains(lowerCaseFieldName, "time", "date")) {
					fieldMap.put(name, DateUtil.getTime());
				} else if (lowerCaseFieldName.contains("username")) {
					fieldMap.put(name, GenConstant.getName());
				} else if (lowerCaseFieldName.contains("openid")) {
					fieldMap.put(name, UUID.randomUUID().toString().substring(4, 28));
				} else if (lowerCaseFieldName.contains("address")) {
					fieldMap.put(name, GenConstant.getAddress());
				} else if (StringUtil.contains(lowerCaseFieldName, "phone", "mobile")) {
					fieldMap.put(name, GenConstant.getMobile());
				} else if (StringUtil.contains(lowerCaseFieldName,"type","num","size")) {
					fieldMap.put(name, new Random().nextInt(10));
				} else if (StringUtil.endWith(lowerCaseFieldName,"no","code")) {
					fieldMap.put(name, UUID.randomUUID().toString().substring(4, 28));
				} else if (StringUtil.endWith(lowerCaseFieldName, "sex", "status")) {
					fieldMap.put(name, new Random().nextInt(2));
				} else if (lowerCaseFieldName.endsWith("id")) {
					fieldMap.put(name, new Random().nextInt(100000));
				} else if (lowerCaseFieldName.endsWith("city")) {
					fieldMap.put(name, "无锡");
				} else if (lowerCaseFieldName.endsWith("province")) {
					fieldMap.put(name, "江苏");
				} else if (lowerCaseFieldName.endsWith("area")) {
					fieldMap.put(name, "无锡市新吴区");
				} else if (StringUtil.endWith(lowerCaseFieldName, "url", "img", "image", "pic")) {
					fieldMap.put(name, "https://ltzn-xdd.oss-cn-hangzhou.aliyuncs.com/plus-helper.png");
				} else if (lowerCaseFieldName.endsWith("number")) {
					fieldMap.put(name, new Random().nextInt(1000000));
				} else if (lowerCaseFieldName.endsWith("remark")) {
					fieldMap.put(name, "这是备注信息");
				} else if (lowerCaseFieldName.endsWith("content")) {
					fieldMap.put(name, "这是content信息");
				} else if (StringUtil.endWith(lowerCaseFieldName, "num", "size", "sort")) {
					fieldMap.put(name, new Random().nextInt(10));
				} else if (lowerCaseFieldName.endsWith("title")) {
					fieldMap.put(name, "这是title内容");
				} else if (lowerCaseFieldName.endsWith("isdelete")) {
					fieldMap.put(name, new Random().nextInt(2));
				} else if (lowerCaseFieldName.endsWith("fee")) {
					fieldMap.put(name, new Random().nextInt(10000));
				} else if("String".equals(fieldTypeName)) {
					fieldMap.put(name, "这是" + name + "信息");
				}
			}
		}
		return fieldMap;
	}
	
	private static boolean hasContainQualifiedName(LinkedList<String> qualifiedNameList, String qualifiedName) {
		
		if (qualifiedNameList.isEmpty()) {
			return false;
		}
		
		for (String s : qualifiedNameList) {
			if (s.equals(qualifiedName)) {
				return true;
			}
		}
		
		return false;
		
	}
	
	
	/**
	 * 获取字段和字段的默认值
	 *
	 * @param psiClass
	 * @param genericMap
	 * @return
	 */
	@NotNull
	public static Map<String, Object> getFieldsAndDefaultValue(PsiClass psiClass, Map<String, PsiType> genericMap) {
		
		return getFieldsAndDefaultValue(psiClass, genericMap, new LinkedList<>());
	}
	
	
}
