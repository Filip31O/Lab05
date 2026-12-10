package pl.inf04.pracownicy.validation;

import pl.inf04.pracownicy.model.Pracownik;

import java.util.ArrayList;
import java.util.List;

public class PracownikValidator {

    public record WynikWalidacji(boolean poprawny, List<String> bledy, Pracownik encja) {
        public String komunikatyJakoTekst() {
            return String.join("\n• ", prependBullet(bledy));
        }

        private static List<String> prependBullet(List<String> items) {
            List<String> out = new ArrayList<>();
            for (String item : items) {
                out.add("• " + item);
            }
            return out;
        }
    }

    public WynikWalidacji waliduj(Integer idEdytowanego, String imieRaw, String nazwiskoRaw,
                                  String stanowiskoRaw, String stazRaw) {
        List<String> bledy = new ArrayList<>();
        String imie = imieRaw != null ? imieRaw.trim() : "";
        String nazwisko = nazwiskoRaw != null ? nazwiskoRaw.trim() : "";
        String stanowisko = stanowiskoRaw != null ? stanowiskoRaw.trim() : "";
        String stazTekst = stazRaw != null ? stazRaw.trim() : "";

        if (imie.isEmpty()) {
            bledy.add("Pole „Imię” nie może być puste.");
        } else if (imie.length() < 2) {
            bledy.add("Pole „Imię” musi mieć co najmniej 2 znaki.");
        }

        if (nazwisko.isEmpty()) {
            bledy.add("Pole „Nazwisko” nie może być puste.");
        } else if (nazwisko.length() < 2) {
            bledy.add("Pole „Nazwisko” musi mieć co najmniej 2 znaki.");
        }

        if (stanowisko.isEmpty()) {
            bledy.add("Pole „Stanowisko” nie może być puste.");
        }

        int staz = 0;
        if (stazTekst.isEmpty()) {
            bledy.add("Pole „Staż (lata)” nie może być puste.");
        } else {
            try {
                staz = Integer.parseInt(stazTekst);
                if (staz < 0 || staz > 60) {
                    bledy.add("Staż pracy musi mieścić się w zakresie od 0 do 60 lat.");
                }
            } catch (NumberFormatException e) {
                bledy.add("Staż pracy musi być poprawną liczbą całkowitą.");
            }
        }

        if (!bledy.isEmpty()) {
            return new WynikWalidacji(false, bledy, null);
        }

        Pracownik encja = new Pracownik(idEdytowanego, imie, nazwisko, stanowisko, staz);
        return new WynikWalidacji(true, List.of(), encja);
    }
}