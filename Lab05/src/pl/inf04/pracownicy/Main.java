package pl.inf04.pracownicy;

import pl.inf04.pracownicy.dao.PracownikDao;
import pl.inf04.pracownicy.model.Pracownik;
import pl.inf04.pracownicy.ui.PracownikTableModel;
import pl.inf04.pracownicy.validation.PracownikValidator;

import javax.swing.AbstractAction;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JRootPane;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.KeyStroke;
import javax.swing.ListSelectionModel;
import javax.swing.SwingUtilities;
import javax.swing.table.TableRowSorter;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import java.awt.event.KeyEvent;
import java.sql.SQLException;
import java.util.List;

public class Main extends JFrame {
    private final PracownikDao dao = new PracownikDao();
    private final PracownikValidator validator = new PracownikValidator();
    private final PracownikTableModel tableModel = new PracownikTableModel();
    private final JTable tabela = new JTable(tableModel);
    private final TableRowSorter<PracownikTableModel> sorter = new TableRowSorter<>(tableModel);

    private final JLabel trybLabel = new JLabel("Tryb: Dodawanie nowego pracownika");
    private final JTextField imieField = new JTextField(14);
    private final JTextField nazwiskoField = new JTextField(14);
    private final JTextField stanowiskoField = new JTextField(14);
    private final JTextField stazField = new JTextField(6);

    private final JButton zapiszButton = new JButton("Zapisz");
    private final JButton wyczyscButton = new JButton("Wyczyść / Nowy");
    private final JButton usunButton = new JButton("Usuń");

    private Integer edytowanyId = null;

    public Main() {
        setTitle("INF.04 - System Obsługi Pracowników (Lab05)");
        setSize(820, 520);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(8, 8));

        konfigurujTabele();
        konfigurujFormularz();
        konfigurujSkrotyKlawiszowe();

        inicjalizujBazeIODswiez();
        przelaczNaTrybNowego(false);
    }

    private void konfigurujTabele() {
        tabela.setRowSorter(sorter);
        tabela.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tabela.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                synchronizujWybranyWierszZFormularzem();
            }
        });
        add(new JScrollPane(tabela), BorderLayout.CENTER);
    }

    private void konfigurujFormularz() {
        JPanel panelGorny = new JPanel(new BorderLayout(5, 5));
        panelGorny.setBorder(BorderFactory.createEmptyBorder(8, 8, 4, 8));
        panelGorny.add(trybLabel, BorderLayout.NORTH);

        JPanel polaPanel = new JPanel(new GridLayout(2, 4, 8, 6));
        polaPanel.add(new JLabel("Imię:"));
        polaPanel.add(new JLabel("Nazwisko:"));
        polaPanel.add(new JLabel("Stanowisko:"));
        polaPanel.add(new JLabel("Staż (lata):"));

        polaPanel.add(imieField);
        polaPanel.add(nazwiskoField);
        polaPanel.add(stanowiskoField);
        polaPanel.add(stazField);

        JPanel przyciskiPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        przyciskiPanel.add(zapiszButton);
        przyciskiPanel.add(wyczyscButton);
        przyciskiPanel.add(usunButton);

        panelGorny.add(polaPanel, BorderLayout.CENTER);
        panelGorny.add(przyciskiPanel, BorderLayout.SOUTH);
        add(panelGorny, BorderLayout.NORTH);

        getRootPane().setDefaultButton(zapiszButton);

        zapiszButton.addActionListener(e -> zapiszLubAktualizuj());
        wyczyscButton.addActionListener(e -> przelaczNaTrybNowego(true));
        usunButton.addActionListener(e -> usunWybranegoPracownika());
    }

    private void konfigurujSkrotyKlawiszowe() {
        JRootPane rootPane = getRootPane();
        rootPane.getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW)
                .put(KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0), "wyczyscFormularz");
        rootPane.getActionMap().put("wyczyscFormularz", new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                przelaczNaTrybNowego(true);
            }
        });
    }

    private void inicjalizujBazeIODswiez() {
        try {
            dao.utworzTabele();
            odswiezTabele(null);
        } catch (SQLException e) {
            pokazBladBazy("Błąd inicjalizacji bazy danych", e);
        }
    }

    private void odswiezTabele(Integer idDoZachowaniaZaznaczenia) {
        try {
            List<Pracownik> dane = dao.pobierzWszystkich();
            tableModel.setPracownicy(dane);

            if (idDoZachowaniaZaznaczenia != null) {
                for (int modelRow = 0; modelRow < tableModel.getRowCount(); modelRow++) {
                    Pracownik p = tableModel.getPracownikAt(modelRow);
                    if (p != null && idDoZachowaniaZaznaczenia.equals(p.getId())) {
                        int viewRow = tabela.convertRowIndexToView(modelRow);
                        if (viewRow >= 0) {
                            tabela.setRowSelectionInterval(viewRow, viewRow);
                        }
                        break;
                    }
                }
            }
            aktualizujStanPrzyciskuUsuwania();
        } catch (SQLException e) {
            pokazBladBazy("Błąd odczytu danych z bazy", e);
        }
    }

    private void synchronizujWybranyWierszZFormularzem() {
        int viewRow = tabela.getSelectedRow();
        aktualizujStanPrzyciskuUsuwania();

        if (viewRow < 0) {
            return;
        }

        int modelRow = tabela.convertRowIndexToModel(viewRow);
        Pracownik wybrany = tableModel.getPracownikAt(modelRow);
        if (wybrany == null) {
            return;
        }

        edytowanyId = wybrany.getId();
        imieField.setText(wybrany.getImie());
        nazwiskoField.setText(wybrany.getNazwisko());
        stanowiskoField.setText(wybrany.getStanowisko());
        stazField.setText(String.valueOf(wybrany.getStazLat()));
        trybLabel.setText("Tryb: Edycja pracownika (ID: " + edytowanyId + ")");
    }

    private void przelaczNaTrybNowego(boolean ustawFokus) {
        edytowanyId = null;
        tabela.clearSelection();
        imieField.setText("");
        nazwiskoField.setText("");
        stanowiskoField.setText("");
        stazField.setText("");
        trybLabel.setText("Tryb: Dodawanie nowego pracownika");
        aktualizujStanPrzyciskuUsuwania();

        if (ustawFokus) {
            imieField.requestFocusInWindow();
        }
    }

    private void zapiszLubAktualizuj() {
        PracownikValidator.WynikWalidacji wynik = validator.waliduj(
                edytowanyId,
                imieField.getText(),
                nazwiskoField.getText(),
                stanowiskoField.getText(),
                stazField.getText()
        );

        if (!wynik.poprawny()) {
            JOptionPane.showMessageDialog(
                    this,
                    "Popraw poniższe błędy przed zapisem:\n\n" + wynik.komunikatyJakoTekst(),
                    "Błędy walidacji formularza",
                    JOptionPane.WARNING_MESSAGE
            );
            imieField.requestFocusInWindow();
            return;
        }

        Pracownik encja = wynik.encja();
        try {
            if (edytowanyId == null) {
                dao.dodaj(encja);
                odswiezTabele(null);
                przelaczNaTrybNowego(true);
                JOptionPane.showMessageDialog(this, "Dodano nowego pracownika.", "Sukces",
                        JOptionPane.INFORMATION_MESSAGE);
            } else {
                dao.aktualizuj(encja);
                Integer idZachowane = edytowanyId;
                odswiezTabele(idZachowane);
                JOptionPane.showMessageDialog(this, "Zaktualizowano dane pracownika.", "Sukces",
                        JOptionPane.INFORMATION_MESSAGE);
            }
        } catch (SQLException e) {
            pokazBladBazy("Błąd zapisu do bazy danych", e);
        }
    }

    private void usunWybranegoPracownika() {
        int viewRow = tabela.getSelectedRow();
        if (viewRow < 0) {
            JOptionPane.showMessageDialog(this, "Wybierz pracownika z tabeli.", "Brak zaznaczenia",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        int modelRow = tabela.convertRowIndexToModel(viewRow);
        Pracownik wybrany = tableModel.getPracownikAt(modelRow);
        if (wybrany == null || wybrany.getId() == null) {
            return;
        }

        int wybor = JOptionPane.showConfirmDialog(
                this,
                "Czy na pewno chcesz usunąć pracownika: " + wybrany.getImie() + " " + wybrany.getNazwisko()
                        + " (ID: " + wybrany.getId() + ")?",
                "Potwierdzenie usunięcia",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.QUESTION_MESSAGE
        );

        if (wybor == JOptionPane.YES_OPTION) {
            try {
                dao.usun(wybrany.getId());
                odswiezTabele(null);
                przelaczNaTrybNowego(true);
                JOptionPane.showMessageDialog(this, "Usunięto pracownika.", "Sukces",
                        JOptionPane.INFORMATION_MESSAGE);
            } catch (SQLException e) {
                pokazBladBazy("Błąd usuwania rekordu z bazy", e);
            }
        }
    }

    private void aktualizujStanPrzyciskuUsuwania() {
        usunButton.setEnabled(tabela.getSelectedRow() >= 0);
    }

    private void pokazBladBazy(String naglowek, SQLException e) {
        e.printStackTrace();
        JOptionPane.showMessageDialog(
                this,
                naglowek + ":\n" + e.getMessage(),
                "Błąd bazy danych",
                JOptionPane.ERROR_MESSAGE
        );
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new Main().setVisible(true));
    }
}