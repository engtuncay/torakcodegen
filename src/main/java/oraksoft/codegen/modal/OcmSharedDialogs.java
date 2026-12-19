package oraksoft.codegen.modal;

import ozpasyazilim.utils.fiEntities.entitysql.EntSqlTable;
import oraksoft.codegen.modules.OccEntityListCont;
import org.jdbi.v3.core.Jdbi;
import ozpasyazilim.mikro.metadata.metaMikro.FicEntegre;
import ozpasyazilim.utils.fiCores.FiBool;
import ozpasyazilim.utils.fiCores.FiString;
import ozpasyazilim.utils.javafx.fxwindow.FxSimpleTableWindowCont;
import ozpasyazilim.utils.javafx.fxwindow.FxSimpleDialog;
import ozpasyazilim.utils.javafx.fxwindow.FiDialogMetaType;
import ozpasyazilim.utils.javafx.gui.fxcomponents.FiFxWindow;

import java.util.List;

/**
 * Mcg : Modal of Code Generator
 */
public class OcmSharedDialogs {

	public static Integer actDialogIdSelection() {

		FxSimpleDialog fxSimpleDialog = new FxSimpleDialog(FiDialogMetaType.TextFieldInteger, "Id Değerini Giriniz");
		fxSimpleDialog.openAsDialogSync();

		if (fxSimpleDialog.isClosedWithOk()) {
			Integer idNo = (Integer) fxSimpleDialog.getObjectValue();
			return idNo;
		}

		return null;
	}

	public static OccEntityListCont showDialogSelectEntityClass() {
		OccEntityListCont occEntityListCont = new OccEntityListCont();
		occEntityListCont.initCont();
		FiFxWindow.creNodeWindow(null, occEntityListCont, null, null, null);
		return occEntityListCont;
	}

	public static String showDialogSelectTable(Jdbi jdbi, String txMessage) {

		FxSimpleTableWindowCont<EntSqlTable> fxSimpleTableWindowCont = new FxSimpleTableWindowCont();
		fxSimpleTableWindowCont.initCont();
		fxSimpleTableWindowCont.getFxTableView().setBoEnableLocalFilterEditor(true);
		fxSimpleTableWindowCont.activateSelectButton();
		if (!FiString.isEmpty(txMessage)) {
			fxSimpleTableWindowCont.addNoteLine(txMessage);
		}

		List<EntSqlTable> entSqlTableList = new OcmSql().getSqlTableList(jdbi);
		fxSimpleTableWindowCont.getFxTableView().addFiColsAuto(FicEntegre.sqlTableName());
		fxSimpleTableWindowCont.setTableContent(entSqlTableList);
		fxSimpleTableWindowCont.openAsModalMain(null);

		if (fxSimpleTableWindowCont.checkClosedWithDone()) {
			return fxSimpleTableWindowCont.getEntitySelected().getTABLE_NAME();
		}

		return null;
	}

	public static List<EntSqlTable> showDialogSelectTable(Jdbi jdbi, String txMessage, Boolean boShowCount, Boolean boMulti) {

		FxSimpleTableWindowCont<EntSqlTable> fxSimpleTableWindowCont = new FxSimpleTableWindowCont();
		fxSimpleTableWindowCont.initCont();
		fxSimpleTableWindowCont.getFxTableView().setBoEnableLocalFilterEditor(true);

		// çoklu seçim olacak mı
		if(FiBool.isTrue(boMulti)){
			fxSimpleTableWindowCont.activateSelectButtonForMulti();
		}else{
			fxSimpleTableWindowCont.activateSelectButton();
		}

		if (!FiString.isEmpty(txMessage)) {
			fxSimpleTableWindowCont.addNoteLine(txMessage);
		}

		fxSimpleTableWindowCont.getFxTableView().addFiColSelection();
		fxSimpleTableWindowCont.getFxTableView().addFiColsAuto(FicEntegre.sqlTableName());

		List<EntSqlTable> entSqlTableList;

		if (FiBool.isTrue(boShowCount)) {
			entSqlTableList = new OcmSql().getSqlTableListWithCount(jdbi);
			fxSimpleTableWindowCont.getFxTableView().addFiColsAuto(FicEntegre.sqlBoCount());
		} else {
			entSqlTableList = new OcmSql().getSqlTableList(jdbi);
		}

		fxSimpleTableWindowCont.setTableContent(entSqlTableList);
		fxSimpleTableWindowCont.openAsModalMain(null);

		if (fxSimpleTableWindowCont.checkClosedWithDone()) {
			return fxSimpleTableWindowCont.getFxTableView().getItemsCheckedInAllElementsFi();
		}

		return null;
	}
}
