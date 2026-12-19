package oraksoft.codegen.modal;

import oraksoft.codegen.modules.OduHomeCont;
import org.jdbi.v3.core.Jdbi;
import ozpasyazilim.utils.javafx.gui.fxcomponents.FxDialogShow;

public class OcmShared {
    public static boolean checkAndSetupActiveServerJdbi(OduHomeCont modHome) {
        Jdbi activeServerJdbi = modHome.getAndSetupActiveServerJdbi();

        if (activeServerJdbi != null) {
            FxDialogShow.showPopInfo("Veritabanı Bağlantı Başarılı...");
            //System.out.println("Connected");
            return true;
        } else {
            FxDialogShow.showPopError("Veritabanına Bağlanılamadı !!!");
            return false;
        }

    }

    public static boolean checkActiveServerJdbi2(OduHomeCont modHome) {
        Jdbi activeServerJdbi = modHome.getMcgSqlInit().getJdbi1();

        if (activeServerJdbi == null) {
            FxDialogShow.showPopWarn("Server 1 Bağlantısını Kurunuz !!!");
            return false;
        }
        return true;
    }
}
