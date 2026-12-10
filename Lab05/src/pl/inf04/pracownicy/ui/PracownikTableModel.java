package pl.inf04.pracownicy.ui;

import pl.inf04.pracownicy.model.Pracownik;

import javax.swing.table.AbstractTableModel;
import java.util.ArrayList;
import java.util.List;

public class PracownikTableModel extends AbstractTableModel {
    private final String[] kolumny = {"ID", "Imię", "Nazwisko", "Stanowisko", "Staż (lata)"};
    private List<Pracownik> pracownicy = new ArrayList<>();

    public void setPracownicy(List<Pracownik> pracownicy) {
        this.pracownicy = pracownicy != null ? new ArrayList<>(pracownicy) : new ArrayList<>();
        fireTableDataChanged();
    }

    public Pracownik getPracownikAt(int modelRow) {
        if (modelRow < 0 || modelRow >= pracownicy.size()) {
            return null;
        }
        return pracownicy.get(modelRow);
    }

    @Override
    public int getRowCount() {
        return pracownicy.size();
    }

    @Override
    public int getColumnCount() {
        return kolumny.length;
    }

    @Override
    public String getColumnName(int column) {
        return kolumny[column];
    }

    @Override
    public Class<?> getColumnClass(int columnIndex) {
        return switch (columnIndex) {
            case 0, 4 -> Integer.class;
            default -> String.class;
        };
    }

    @Override
    public Object getValueAt(int rowIndex, int columnIndex) {
        Pracownik p = pracownicy.get(rowIndex);
        return switch (columnIndex) {
            case 0 -> p.getId();
            case 1 -> p.getImie();
            case 2 -> p.getNazwisko();
            case 3 -> p.getStanowisko();
            case 4 -> p.getStazLat();
            default -> null;
        };
    }
}