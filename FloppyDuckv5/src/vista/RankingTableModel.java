package vista;

import javax.swing.table.AbstractTableModel;

import modelo.GameModel;
import modelo.ScoreEntry;
import patrones.observer.GameObserver;

/** RankingTableModel — el modelo de datos de la JTable del ranking */
public class RankingTableModel extends AbstractTableModel implements GameObserver {
    private static final String[] COLUMNS = { "#", "Jugador", "Puntaje" };

    private final GameModel model;

    public RankingTableModel(GameModel model) {
        this.model = model;
        model.addObserver(this);
    }

    @Override
    public void onModelChanged(GameModel m) {
        fireTableDataChanged();    // "los datos cambiaron, vuelve a pintarte"
    }

    @Override
    public int getRowCount() {
        return model.getRanking().size();
    }

    @Override
    public int getColumnCount() {
        return COLUMNS.length;
    }

    @Override
    public String getColumnName(int column) {
        return COLUMNS[column];
    }

    @Override
    public Object getValueAt(int row, int col) {
        ScoreEntry e = model.getRanking().get(row);
        switch (col) {
            case 0:  return row + 1;
            case 1:  return e.getName();
            default: return e.getScore();
        }
    }

    @Override
    public Class<?> getColumnClass(int col) {
        return col == 1 ? String.class : Integer.class;
    }

    /** Devuelve la entrada de una fila (la usa el controlador para borrarla) */
    public ScoreEntry getEntryAt(int row) {
        return model.getRanking().get(row);
    }
}
