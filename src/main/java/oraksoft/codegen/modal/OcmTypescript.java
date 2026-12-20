package oraksoft.codegen.modal;

import oraksoft.codegen.entity.EntityClazz;
import oraksoft.codegen.modules.OccEntityListCont;
import oraksoft.codegen.modules.OduHomeCont;
import ozpasyazilim.utils.fiCores.FiString;
import ozpasyazilim.utils.fiContainers.Fkb;
import ozpasyazilim.utils.fiContainers.Fks;
import ozpasyazilim.utils.fiCodegen.FiTypescriptHelper;
import ozpasyazilim.utils.fiMetas.ficUtils.FicRfcCoding;
import ozpasyazilim.utils.fiDbOrm.FiField;
import ozpasyazilim.utils.fiDbOrm.FiReflectClass;
import ozpasyazilim.utils.javafx.gui.fxcomponents.FxDialogShow;

import java.util.List;

public class OcmTypescript {

//    public static void main(String[] args) {
//        classToTsClass(null);
//    }

    public static void classToTsClass(OduHomeCont oduHomeCont) {

        Class classSelected1 = oduHomeCont.getClassSelected1();

        if (classSelected1 == null) {
            FxDialogShow.showPopWarn("Lütfen bir class seçiniz");
            return;
        }

        String txTempClass = String.format("export class {{%s}} {\n" +
                "  \n" +
                "{{%s}}" +
                "\n\n}", FicRfcCoding.rfcTxClassName(), FicRfcCoding.rfcTxClassBody());

        Fks fksTsTypes = getFksTsTypes();
        StringBuilder sbFieldDef = new StringBuilder();

        List<FiField> fiFieldList = FiReflectClass.getListFieldsWoutStatic(classSelected1, true);

        for (FiField fiField : fiFieldList) {
            //System.out.println(FiConsole.textObjectFieldsNtn(fiField));

            String txType = null;

            if (fksTsTypes.containsKey(fiField.getClassNameSimple())) {
                txType = fksTsTypes.get(fiField.getClassNameSimple());
            } else {
                txType = fiField.getClassNameSimple();
            }

            sbFieldDef.append("\t").append(fiField.getFcTxFieldName())
                    .append("?:").append(txType).append(";\n");

        }

        Fkb fkbClass = new Fkb();

        fkbClass.putKeyTos(FicRfcCoding.rfcTxClassName(), classSelected1.getSimpleName());
        fkbClass.putKeyTos(FicRfcCoding.rfcTxClassBody(), sbFieldDef.toString());

        String txTsClass = FiString.substitutor(txTempClass, fkbClass);

        oduHomeCont.appendTextNewLine(txTsClass);

        //class Person {
        //  name: string;
        //  age: number;

        //ofcTxFieldName	lnFailureOpCount
        //ofcTxDbFieldName	lnFailureOpCount
        //classNameSimple	Integer

        //System.out.println(txTempClass);

    }

    private static Fks getFksTsTypes() {

        Fks fksTs = new Fks();

        fksTs.put(Integer.class.getSimpleName(), "number");
        fksTs.put(Double.class.getSimpleName(), "number");
        fksTs.put(String.class.getSimpleName(), "string");
        fksTs.put(Boolean.class.getSimpleName(), "boolean");
        fksTs.put(Object.class.getSimpleName(), "object");
        fksTs.put(List.class.getSimpleName(), "Array<object>");

        return fksTs;
    }

    public static String actBtnTypescriptEntity() {
        OccEntityListCont occEntityListCont = OcmSharedDialogs.showDialogSelectEntityClass();
        EntityClazz selectedEntity = occEntityListCont.getSelectedEntity();
        if (selectedEntity != null) {
            return FiTypescriptHelper.tsEntity(selectedEntity.getClazz());
        }

        return "no result";
    }
}
