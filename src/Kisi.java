public class Kisi {
    private int kisiID;
    private String ad;
    private String soyad;
    private String telefon;
    private String email;

    public Kisi() {}

    public Kisi(int kisiID, String ad, String soyad, String telefon, String email) {
        this.kisiID = kisiID;
        this.ad = ad;
        this.soyad = soyad;
        this.telefon = telefon;
        this.email = email;
    }

    public int getKisiID() { return kisiID; }
    public void setKisiID(int kisiID) { this.kisiID = kisiID; }

    public String getAd() { return ad; }
    public void setAd(String ad) { this.ad = ad; }

    public String getSoyad() { return soyad; }
    public void setSoyad(String soyad) { this.soyad = soyad; }

    public String getTelefon() { return telefon; }
    public void setTelefon(String telefon) { this.telefon = telefon; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    
    @Override
    public String toString() {
        return ad + " " + soyad;
    }
}