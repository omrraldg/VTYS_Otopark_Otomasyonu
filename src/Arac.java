public class Arac { 
    private int aracID;      
    private String plaka;
    private String renk;
    private int yil;
    private int musteriID;   
    private int modelID;    
    private int tipID;       

    private String modelAdi;
    private String tipAdi;
    private String musteriAdiSoyadi; 

    public Arac() {
    }

    public Arac(String plaka, String renk, int yil, int musteriID, int modelID, int tipID) {
        this.plaka = plaka;
        this.renk = renk;
        this.yil = yil;
        this.musteriID = musteriID;
        this.modelID = modelID;
        this.tipID = tipID;
    }

    public Arac(int aracID, String plaka, String renk, int yil, int musteriID, 
                int modelID, String modelAdi, int tipID, String tipAdi) {
        this.aracID = aracID;
        this.plaka = plaka;
        this.renk = renk;
        this.yil = yil;
        this.musteriID = musteriID;
        this.modelID = modelID;
        this.modelAdi = modelAdi;
        this.tipID = tipID;
        this.tipAdi = tipAdi;
    }

    public int getAracID() { return aracID; }
    public void setAracID(int aracID) { this.aracID = aracID; }

    public String getPlaka() { return plaka; }
    public void setPlaka(String plaka) { this.plaka = plaka; }

    public String getRenk() { return renk; }
    public void setRenk(String renk) { this.renk = renk; }

    public int getYil() { return yil; }
    public void setYil(int yil) { this.yil = yil; }

    public int getMusteriID() { return musteriID; }
    public void setMusteriID(int musteriID) { this.musteriID = musteriID; }

    public int getModelID() { return modelID; }
    public void setModelID(int modelID) { this.modelID = modelID; }

    public String getModelAdi() { return modelAdi; }
    public void setModelAdi(String modelAdi) { this.modelAdi = modelAdi; }

    public int getTipID() { return tipID; }
    public void setTipID(int tipID) { this.tipID = tipID; }

    public String getTipAdi() { return tipAdi; }
    public void setTipAdi(String tipAdi) { this.tipAdi = tipAdi; }
    
    @Override
    public String toString() {
        return plaka;
    }
}