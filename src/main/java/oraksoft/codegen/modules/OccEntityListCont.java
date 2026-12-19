package oraksoft.codegen.modules;

import oraksoft.codegen.entity.EntityClazz;
import org.reflections.Reflections;
import ozpasyazilim.utils.fidbanno.FiTable;
import ozpasyazilim.utils.javafx.fxwindow.FxGenWindowContWindow;
import ozpasyazilim.utils.javafx.mvc.IFxTableSelectionCont;
import ozpasyazilim.utils.javafx.mvc.IFiModCont;
import ozpasyazilim.utils.fiDbOrm.FiCol;

import javax.persistence.Entity;
import javax.persistence.Table;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class OccEntityListCont extends FxGenWindowContWindow<String, EntityClazz> implements IFiModCont, IFxTableSelectionCont<EntityClazz> {

	public static List<EntityClazz> listClassDefault;
	EntityClazz entitySelected;

	@Override
	public void initCont() {
		super.initCont();

		if(getListClassDefault()==null){
			setupEntityClasses();
		}

		List<FiCol> listCols = getTableCols();

		getFxTableView().setBoEnableLocalFilterEditor(true);
		getFxTableView().addAllFiColsAuto(listCols);
		getFxTableView().setItemsAsFilteredList(listClassDefault);
		// entitySelected metodları implemente edilmeli
		getFxTableView().activateExtensionFxTableSelectAndClose(this);

	}

	public void setupEntityClasses() {

		Set<Class<?>> allClasses = new HashSet<>();

		List <String> listPackage= new ArrayList<>();
		listPackage.add("gapisoft.codegen.entity");
		//listPackage.add("ozpasyazilim.mikro.dbentity.dbmikroentegre");
		listPackage.add("ozpasyazilim.mikro.dbentity");
		listPackage.add("ozpasyazilim.mikro.formEntity");
		listPackage.add("ozpasyazilim.mikro.dao");
		listPackage.add("ozpasyazilim.utils.returntypes");
		listPackage.add("ozpasyazilim.utils.log");
		listPackage.add("ozpasyazilim.utils.table");

		//listPackage.add("ozpasyazilim.mikro.dbentity.dbmikro2");

		for (String prefix : listPackage) {
			allClasses.addAll(makeClassSet(prefix));
		}

		List<EntityClazz> listClazz = new ArrayList<>();

		allClasses.forEach(aClass -> {
			//getCodeGenMainView().getFxTextArea().appendTextNl(aClass.getName());
			listClazz.add(new EntityClazz(aClass.getSimpleName(),aClass.getName(),aClass));
		});

		listClassDefault = listClazz;
	}

	private List<FiCol> getTableCols() {

		List<FiCol> listCol = new ArrayList<>();

		listCol.add(FiCol.build("Sınıf İsmi", "simpleName"));
		listCol.add(FiCol.build("Tam İsmi", "fullName"));

		return listCol;
	}

	private Set<Class<?>> makeClassSet(String prefix) {
		Reflections reflections = new Reflections(prefix);
		//Reflections reflections = new Reflections(new String[]{prefix});
		Set<Class<?>> typesAnnotatedWith = reflections.getTypesAnnotatedWith(Entity.class, false);
		typesAnnotatedWith.addAll(reflections.getTypesAnnotatedWith(FiTable.class, false));
		typesAnnotatedWith.addAll(reflections.getTypesAnnotatedWith(Table.class, false));

		return typesAnnotatedWith;
	}

	public static List<EntityClazz> getListClassDefault() {
		return listClassDefault;
	}

	public static void setListClassDefault(List<EntityClazz> listClassDefault) {
		OccEntityListCont.listClassDefault = listClassDefault;
	}

	@Override
	public EntityClazz getCrudEntitySelected() {
		return entitySelected;
	}

	@Override
	public void setCrudEntitySelected(EntityClazz crudEntitySelected) {
		this.entitySelected = crudEntitySelected;
	}
}
