import java.sql.Date;

public class Musteri extends Kisi {
    
    private String adres;        
    private String musteriTipi;   
    private Date uyelikTarihi;    

    public Musteri() {
        super();
    }

    public Musteri(int kisiID, String ad, String soyad, String telefon, String email, 
                   String adres, String musteriTipi, Date uyelikTarihi) {
        
        super(kisiID, ad, soyad, telefon, email);
        
        this.adres = adres;
        this.musteriTipi = musteriTipi;
        this.uyelikTarihi = uyelikTarihi;
    }

    public String getAdres() { return adres; }
    public void setAdres(String adres) { this.adres = adres; }

    public String getMusteriTipi() { return musteriTipi; }
    public void setMusteriTipi(String musteriTipi) { this.musteriTipi = musteriTipi; }

    public Date getUyelikTarihi() { return uyelikTarihi; }
    public void setUyelikTarihi(Date uyelikTarihi) { this.uyelikTarihi = uyelikTarihi; }

    @Override
    public String toString() {
        return super.getAd() + " " + super.getSoyad() + " (" + musteriTipi + ")";
    }
}