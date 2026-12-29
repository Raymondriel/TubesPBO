package view;

import javax.swing.table.DefaultTableCellRenderer;
import java.io.File;

/** Menampilkan nama file bukti saja; path lengkap tetap ada di data dan tooltip. */
class NamaFileRenderer extends DefaultTableCellRenderer {
    @Override
    protected void setValue(Object nilai) {
        String path = nilai == null ? "" : nilai.toString().trim();
        if (path.isEmpty()) {
            setText("Belum ada");
            setToolTipText(null);
            return;
        }
        String nama = new File(path.replace('\\', '/')).getName();
        setText(nama.replaceFirst("^bukti_\\d+_", ""));
        setToolTipText(path);
    }
}
