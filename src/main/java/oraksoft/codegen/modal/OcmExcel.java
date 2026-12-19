package oraksoft.codegen.modal;

import oraksoft.codegen.modules.OduHomeCont;
import ozpasyazilim.utils.fiCores.*;
import ozpasyazilim.utils.fiContainers.FksList;
import ozpasyazilim.utils.fiCodegen.FiCodeGen;
import ozpasyazilim.utils.fiDbOrm.FiQugenCls;
import ozpasyazilim.utils.fiDbOrm.FiReflectClass;
import ozpasyazilim.utils.javafx.gui.fxcomponents.FiFileGui;
import ozpasyazilim.utils.javafx.fxwindow.FxSimpleDialog;
import ozpasyazilim.utils.javafx.gui.fxcomponents.FxDialogShow;
import ozpasyazilim.utils.fiDbOrm.FiCol;
import ozpasyazilim.utils.fiDbOrm.FicList;
import ozpasyazilim.utils.fiMicrosoft.FiWinUtils;

import java.io.File;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;

public class OcmExcel {

    public static String actExcelToEntity() {

        File fileExcel = FiFileGui.actFileChooserForExcelXlsxFromDesktop();

        if (fileExcel != null) {

            List<String> listHeader = new FiExcel().readExcelRowIndex(fileExcel, 0);
            List<String> listFields = new FiExcel().readExcelRowIndex(fileExcel, 1);

            //FiConsole.debugListObjectsToString(listHeader,getClass());

            String className = "EntityName";
            FxSimpleDialog fxSimpleDialog = FxSimpleDialog.buiTextFieldDialog("Lütfen sınıf ismini yazınız");

            if (fxSimpleDialog.isClosedWithOk()) {
                className = fxSimpleDialog.getTxValue();
            }

            String fieldPrefix = "";

            FxSimpleDialog fxSimpleDialog2 = FxSimpleDialog.buiTextFieldDialog("Lütfen ön ek yazınız.(Eklenecekse)");

            if (fxSimpleDialog2.isClosedWithOk()) {
                fieldPrefix = fxSimpleDialog2.getTxValue();
            }

            return FiCodeGen.codeEntityClass(listHeader, listFields, className, fieldPrefix);
        }

        return "";
    }

    public static String actBtnCodeGenFiTableColFromExcel() {
        File fileExcel = FiFileGui.actFileChooserForExcelXlsxFromDesktop();
        if (fileExcel != null) {
            List<String> listHeader = new FiExcel().readExcelRowIndex(fileExcel, 0);
            //FiConsole.debugListObjectsToString(listHeader,getClass());
            return FiQugenCls.codeFiTableColsFromHeader(listHeader, "Excel");
        }
        return "";
    }

    public static FksList actExceldenTarihAlanlariniOkuForSqlTransfer() {

        File fileExcel = FiFileGui.actFileChooserForExcelXlsxFromDesktop();

        if (fileExcel != null) {

            //Loghelper.get(McgExcel.class).debug("Excel Dosyası Seçildi");

            FicList fiCols = FicList.bui()
                    .buiAdd("txDateField", "Tarih Alanı")
                    .buiAdd("txTable", "Tablo İsmi");

            FksList fksList = new FiExcel().readExcelFileAsMap(fileExcel, fiCols);
            return fksList;
        }
        return null;
    }

    public static void actEntityToExcel(Class classSelected1, OduHomeCont oduHomeCont) {

        if (classSelected1 == null) {
            FxDialogShow.showPopWarn("Lütfen sınıfı seçiniz.");
            return ;
        }

        //FiReflection.getFieldsAsMap()
        List<FiCol> listFields = FiReflectClass.getListFieldsMainAsFiCol(classSelected1, null, null);

        String excelfilename = "entegre"+ FiDate.getTimeStampt3ForNow() + ".xlsx";
        Path path = Paths.get(FiWinUtils.getTempDir() + excelfilename);

        FiExcel2.writeListDataToExcel(listFields, OcmFiColJava.getFiColsFields(), path);
        FiExcel2.openExcelFileWithApp(new File(path.toUri()));
    }
}

//	private void actExcelToFiTableColWithFieldName() {
//
//		File fileExcel = new FiFileHelper().actFileChooserForExcelXlsxFromDesktop();
//
//		if (fileExcel != null) {
//
//			List<String> listHeader = new FiExcel().readExcelRowIndex(fileExcel, 0);
//			List<String> listFields = new FiExcel().readExcelRowIndex(fileExcel, 1);
//
//
//			//FiConsole.debugListObjectsToString(listHeader,getClass());
//
//			appendTextNewLine(FiCodeHelper.codeFiTableColsFromHeaderAndFieldName(listHeader, "Excel", listFields));
//
//		}
//
//	}