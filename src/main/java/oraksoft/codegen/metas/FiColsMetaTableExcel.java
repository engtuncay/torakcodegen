package oraksoft.codegen.metas;

import ozpasyazilim.utils.fiDbOrm.FiCol;
import ozpasyazilim.utils.fiDbOrm.OzColType;

public class FiColsMetaTableExcel {

    public static FiCol field_type() {
        FiCol fiCol = new FiCol("colType", "field_type");
        fiCol.buiColType(OzColType.String);
        return fiCol;
    }

    public static FiCol field_name() {
        FiCol fiCol = new FiCol("fieldName", "field_name");
        fiCol.buiColType(OzColType.String);
        return fiCol;
    }


}
