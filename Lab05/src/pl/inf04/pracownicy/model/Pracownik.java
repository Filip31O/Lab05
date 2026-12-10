package pl.inf04.pracownicy.model;

public class Pracownik {
    private Integer id;
    private String imie;
    private String nazwisko;
    private String stanowisko;
    private int stazLat;

    public Pracownik() {
    }

    public Pracownik(Integer id, String imie, String nazwisko, String stanowisko, int stazLat) {
        this.id = id;
        this.imie = imie;
        this.nazwisko = nazwisko;
        this.stanowisko = stanowisko;
        this.stazLat = stazLat;
    }

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public String getImie() {
        return imie;
    }

    public void setImie(String imie) {
        this.imie = imie;
    }

    public String getNazwisko() {
        return nazwisko;
    }

    public void setNazwisko(String nazwisko) {
        this.nazwisko = nazwisko;
    }

    public String getStanowisko() {
        return stanowisko;
    }

    public void setStanowisko(String stanowisko) {
        this.stanowisko = stanowisko;
    }

    public int getStazLat() {
        return stazLat;
    }

    public void setStazLat(int stazLat) {
        this.stazLat = stazLat;
    }
}