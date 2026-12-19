package oraksoft.codegen.modal;

import oraksoft.codegen.modules.OduHomeCont;
import org.jdbi.v3.core.Jdbi;
import org.jetbrains.annotations.NotNull;
//import ozpasyazilim.mikro.emCodeGen.FiCodeGeneratorTest;
import ozpasyazilim.utils.fiCores.FiBool;
import ozpasyazilim.utils.fiCores.FiCollection;
import ozpasyazilim.utils.fiCores.FiString;
import ozpasyazilim.utils.fiCores.FiSubsta;
import ozpasyazilim.utils.fiContainers.Fkb;
import ozpasyazilim.utils.fiDbOrm.FiQugenCls;
import ozpasyazilim.utils.javafx.gui.fxcomponents.FxDialogShow;
import ozpasyazilim.utils.javafx.fxwindow.FxSimpleDialog;
import ozpasyazilim.utils.javafx.fxwindow.FiDialogMetaType;
import ozpasyazilim.utils.fiDbOrm.FiCol;
import ozpasyazilim.utils.fiDbOrm.FicList;

public class OcmCsharp {

    OduHomeCont oduHomeCont;

    public OcmCsharp(OduHomeCont oduHomeCont) {
        this.oduHomeCont = oduHomeCont;
    }

    public OcmCsharp() {
    }

    public static OcmCsharp bui(OduHomeCont oduHomeCont) {
        OcmCsharp ocmCsharp = new OcmCsharp(oduHomeCont);
        return ocmCsharp;
    }

    public void actCsharpSinifOlusturma(OduHomeCont modHome) {

        Jdbi activeServerJdbi = modHome.getAndSetupActiveServerJdbi();

        if (activeServerJdbi != null) {
            FxDialogShow.showPopInfo("Veritabanı Bağlantı Başarılı...");
            //System.out.println("Connected");
        } else {
            FxDialogShow.showPopError("Veritabanına Bağlanılamadı !!!");
            return;
        }

        FxSimpleDialog fxSimpleDialog = new FxSimpleDialog(FiDialogMetaType.TextField, "Tablo Adını Giriniz:");
        fxSimpleDialog.openAsDialogSync();

        if (fxSimpleDialog.isClosedWithOk()) {

            //FiCodeGeneratorTest fiCodeGeneratorTest = new FiCodeGeneratorTest();
            FiQugenCls fiqugen = new FiQugenCls();

            System.out.println("TxValueDialog:" + fxSimpleDialog.getTxValue());
            String entityCode = FiQugenCls.codeEntityClassCsharp(fxSimpleDialog.getTxValue(), modHome.getAndSetupActiveServerJdbi());

            if (!FiString.isEmpty(entityCode)) {
                modHome.getTxaMainOutput().appendText(entityCode);
            } else {
                modHome.getTxaMainOutput().appendText("N/A");
            }

        }


    }

    public void actGenFiColListByExcel() {

        FicList fiCols = OcmFiColJava.getFiColListFromExcel();

        if (FiCollection.isEmpty(fiCols)) return;

        String templateFiColMethod = getTemplateFiColMethod();

        //fiCol.buiColType(OzColType.{{fieldType}});
        StringBuilder sbClassBody = new StringBuilder();
        StringBuilder sbFiColMethodsBody = new StringBuilder();
        int index = 0;

        StringBuilder sbFieldColsAddition = new StringBuilder();
        StringBuilder sbFieldColsAdditionTrans = new StringBuilder();

        for (FiCol fiCol : fiCols) {

            StringBuilder sbFiColMethodBody = genFiColMethodBodyDetailByFiCol(fiCol);

            Fkb fkbParamsFiColMethod = new Fkb();
            String fieldName = fiCol.getFcTxFieldName();
            //fkbParamsFiColMethod.add("fieldMethodName", FiString.capitalizeFirstLetter(fieldName));
            fkbParamsFiColMethod.add("fieldMethodName", fieldName);
            fkbParamsFiColMethod.add("fieldName", fieldName);
            fkbParamsFiColMethod.add("fieldHeader", fiCol.getFcTxHeader());
            fkbParamsFiColMethod.add("fiColMethodBody", sbFiColMethodBody.toString());
            String txFiColMethod = FiString.substitutor(templateFiColMethod, fkbParamsFiColMethod);
            sbFiColMethodsBody.append(txFiColMethod).append("\n\n");

            if (!FiBool.isTrue(fiCol.getFcBoTransient())) {
                sbFieldColsAddition.append("\tfiColList.Add(").append(fieldName).append("());\n");
//                sbFieldColsAddition.append("\tfiColList.Add(").append(FiString.capitalizeFirstLetter(fieldName)).append("());\n");
            } else {
                sbFieldColsAdditionTrans.append("\tfiColList.Add(").append(fieldName).append("());\n");
//                sbFieldColsAdditionTrans.append("\tfiColList.Add(").append(FiString.capitalizeFirstLetter(fieldName)).append("());\n");
            }

            index++;
        }

        String tempGenTableCols = "public static FiColList GenTableCols() {\n\n" +
                "\tFiColList fiColList = new FiColList();\n\n" +
                "{{fiColsAddition}}\n" +
                "\treturn fiColList;\n" +
                "}";

        String txGenTableColsMethod = FiSubsta.replaceParams(tempGenTableCols, Fkb.bui().putKeyTos("fiColsAddition", sbFieldColsAddition.toString()));
        sbClassBody.append("\n").append(txGenTableColsMethod).append("\n");

        String tempGenTableColsTrans = "public static FiColList GenTableColsTrans() {\n\n" +
                "\tFiColList fiColList = new FiColList();\n\n" +
                "{{fiColsAddition}}\n" +
                "\treturn fiColList;\n" +
                "}";

        String txGenTableColsMethodTrans = FiSubsta.replaceParams(tempGenTableColsTrans
                , Fkb.bui().putKeyTos("fiColsAddition", sbFieldColsAdditionTrans.toString()));
        sbClassBody.append("\n").append(txGenTableColsMethodTrans).append("\n");


        sbClassBody.append("\n").append(sbFiColMethodsBody.toString()).append("\n");

        String classPref = "FiCols";
        //FIXME entity name çekilecek
        String txEntityName = fiCols.get(0).getFcTxEntityName(); //fikeysExcelFiCols.get(0).getTosOrEmpty(FiColsMetaTable.fcTxEntityName());

        Fkb fkbParamsMain = new Fkb();
        fkbParamsMain.add("classPref", classPref);
        fkbParamsMain.add("entityName", txEntityName);
        fkbParamsMain.add("classBody", sbClassBody.toString());

        String templateMain = getTemplateFiColsClassWithInterface();
        String txResult = FiSubsta.replaceParams(templateMain, fkbParamsMain);

        getOccHomeCont().appendTextNewLine(txResult);

        //getGcgHome().appendTextNewLine(FiConsole.textFiCols(fiCols));
    }

    private static @NotNull String getTemplateFiColMethod() {
        return "public static FiCol {{fieldMethodName}}() {\n" +
                "\tFiCol fiCol = new FiCol(\"{{fieldName}}\", \"{{fieldHeader}}\");\n" +
                "{{fiColMethodBody}}\n" +
                "\treturn fiCol;\n" +
                "}";
    }

    private static StringBuilder genFiColMethodBodyDetailByFiCol(FiCol fiCol) {

        StringBuilder sbFiColMethodBody = new StringBuilder();

        //String fieldType = FiCodeGen.convertExcelTypeToOzColType(fiCol.getTosOrEmpty(FiColsMetaTable.fcTxFieldType()));

        if (fiCol.getColType() != null)
            sbFiColMethodBody.append(String.format("\tfiCol.fiColType = FiColType.%s;\n", fiCol.getColType().toString()));

        String fcTxIdType = fiCol.getFcTxIdType();
        //FiCodeGen.convertExcelIdentityTypeToFiColAttribute(fiCol.getTosOrEmpty(FiColsMetaTable.fcTxIdType()));

        if (!FiString.isEmpty(fcTxIdType)) {
            sbFiColMethodBody.append("\tfiCol.boKeyIdField = true;\n");
            sbFiColMethodBody.append(String.format("\tfiCol.fcTxIdType = FiIdGenerationType.%s.toString();\n", fcTxIdType));
        }

        if (FiBool.isTrue(fiCol.getFcBoTransient())) {
            sbFiColMethodBody.append("\tfiCol.oftBoTransient = true;\n");
        }

        if (fiCol.getFcLnLength() != null) {
            sbFiColMethodBody.append(String.format("\tfiCol.fcLnLength = %s;\n", fiCol.getFcLnLength().toString()));
        }

        if (FiBool.isTrue(fiCol.getBoNullable())) {
            sbFiColMethodBody.append("\tfiCol.fcBoNullable = true;\n");
        }

        if (fiCol.getFcLnPrecision() != null) {
            sbFiColMethodBody.append(String.format("\tfiCol.fcLnPrecision = %s;\n", fiCol.getFcLnPrecision().toString()));
        }

        if (fiCol.getFcLnScale() != null) {
            sbFiColMethodBody.append(String.format("\tfiCol.fcLnScale = %s;\n", fiCol.getFcLnScale().toString()));
        }

        if (FiBool.isTrue(fiCol.getFcBoUnique())) {
            sbFiColMethodBody.append("\tfiCol.fcBoUnique = true;\n");
        }

        if (FiBool.isTrue(fiCol.getFcBoUniqGro1())) {
            sbFiColMethodBody.append("\tfiCol.fcBoUniqGro1 = true;\n");
        }

        if (FiBool.isTrue(fiCol.getFcBoUtfSupport())) {
            sbFiColMethodBody.append("\tfiCol.fcBoUtfSupport = true;\n");
        }

        if (!FiString.isEmpty(fiCol.getFcTxDefValue())) {
            sbFiColMethodBody.append(String.format("\tfiCol.fcTxDefValue = \"%s\";\n", fiCol.getFcTxDefValue()));
        }

        if (FiBool.isTrue(fiCol.getBoFilterLike())) {
            sbFiColMethodBody.append("\tfiCol.fcBoFilterLike = true;\n");
        }

        // ofcTxCollation	ofcTxTypeName

        return sbFiColMethodBody;
    }

    public OduHomeCont getOccHomeCont() {
        return oduHomeCont;
    }

    public void setOccHomeCont(OduHomeCont oduHomeCont) {
        this.oduHomeCont = oduHomeCont;
    }

    public static @NotNull String getTemplateFiColsClassWithInterface() {

        String templateMain =
                "public class {{classPref}}{{entityName}} : IFiTableMeta {\n" +
                        "\n" +
                        "\tpublic string GetITxTableName() {\n" +
                        "\t\treturn GetTxTableName();\n" +
                        "\t}\n\n" +
                        "\tpublic static string GetTxTableName() {\n" +
                        "\t\treturn \"{{entityName}}\";\n" +
                        "\t}\n" +
                        "\n" +
                        "public FiColList GenITableCols() {\n" +
                        "\treturn GenTableCols();\n" +
                        "}\n" +
                        "\n" +
                        "public FiColList GenITableColsTrans() {\n" +
                        "\treturn GenTableColsTrans();\n" +
                        "\t}\n" +
                        "\n" +
                        "{{classBody}}\n" +
                        "}";

        return templateMain;
    }
}
