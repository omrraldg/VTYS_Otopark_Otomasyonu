DROP SCHEMA IF EXISTS public CASCADE;
CREATE SCHEMA public;

CREATE TABLE "SistemLoglari" (
    "logID" SERIAL PRIMARY KEY,
    "tarih" TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    "islemTipi" VARCHAR(50),
    "aciklama" TEXT
);

CREATE TABLE "Kisiler" (
    "kisiID" SERIAL PRIMARY KEY,
    "ad" VARCHAR(50) NOT NULL,
    "soyad" VARCHAR(50) NOT NULL,
    "telefon" VARCHAR(15),
    "email" VARCHAR(100)
);

CREATE TABLE "Personeller" (
    "personelID" INTEGER PRIMARY KEY,
    "maas" DECIMAL(10, 2),
    "gorev" VARCHAR(50),
    "iseBaslamaTarihi" DATE DEFAULT CURRENT_DATE,
    CONSTRAINT "fk_personel_kisi" FOREIGN KEY ("personelID") REFERENCES "Kisiler"("kisiID") ON DELETE CASCADE
);

CREATE TABLE "Musteriler" (
    "musteriID" INTEGER PRIMARY KEY,
    "adres" TEXT,
    "uyelikTarihi" DATE DEFAULT CURRENT_DATE,
    "musteriTipi" VARCHAR(20),
    CONSTRAINT "fk_musteri_kisi" FOREIGN KEY ("musteriID") REFERENCES "Kisiler"("kisiID") ON DELETE CASCADE
);

CREATE TABLE "AracTipleri" (
    "tipID" SERIAL PRIMARY KEY,
    "tipAdi" VARCHAR(50) NOT NULL,
    "aciklama" TEXT
);

CREATE TABLE "Markalar" (
    "markaID" SERIAL PRIMARY KEY,
    "markaAdi" VARCHAR(50) NOT NULL
);

CREATE TABLE "Modeller" (
    "modelID" SERIAL PRIMARY KEY,
    "markaID" INTEGER NOT NULL,
    "modelAdi" VARCHAR(50) NOT NULL,
    CONSTRAINT "fk_model_marka" FOREIGN KEY ("markaID") REFERENCES "Markalar"("markaID") ON DELETE CASCADE
);

CREATE TABLE "Araclar" (
    "aracID" SERIAL PRIMARY KEY,
    "plaka" VARCHAR(20) NOT NULL UNIQUE,
    "renk" VARCHAR(20),
    "yil" INTEGER,
    "musteriID" INTEGER,
    "modelID" INTEGER NOT NULL,
    "tipID" INTEGER NOT NULL,
    CONSTRAINT "fk_arac_musteri" FOREIGN KEY ("musteriID") REFERENCES "Musteriler"("musteriID") ON DELETE SET NULL,
    CONSTRAINT "fk_arac_model" FOREIGN KEY ("modelID") REFERENCES "Modeller"("modelID"),
    CONSTRAINT "fk_arac_tip" FOREIGN KEY ("tipID") REFERENCES "AracTipleri"("tipID")
);

CREATE TABLE "Katlar" (
    "katID" SERIAL PRIMARY KEY,
    "katNumarasi" INTEGER NOT NULL, 
    "katKodu" VARCHAR(10) 
);

CREATE TABLE "Bolumler" (
    "bolumID" SERIAL PRIMARY KEY,
    "bolumAdi" VARCHAR(50) NOT NULL,
    "katID" INTEGER NOT NULL,
    CONSTRAINT "fk_bolum_kat" FOREIGN KEY ("katID") REFERENCES "Katlar"("katID") ON DELETE CASCADE
);

CREATE TABLE "ParkYerleri" (
    "parkYeriID" SERIAL PRIMARY KEY,
    "bolumID" INTEGER NOT NULL,
    "yerKodu" VARCHAR(20) NOT NULL, 
    "durum" VARCHAR(20) DEFAULT 'Bos',
    CONSTRAINT "fk_parkyeri_bolum" FOREIGN KEY ("bolumID") REFERENCES "Bolumler"("bolumID") ON DELETE CASCADE 
);

CREATE TABLE "Tarifeler" (
    "tarifeID" SERIAL PRIMARY KEY,
    "tipID" INTEGER NOT NULL,
    "sureBaslangic" INTEGER NOT NULL, 
    "sureBitis" INTEGER NOT NULL, 
    "ucret" DECIMAL(10, 2) NOT NULL,
    CONSTRAINT "fk_tarife_tip" FOREIGN KEY ("tipID") REFERENCES "AracTipleri"("tipID") 
);

CREATE TABLE "AbonelikTipleri" (
    "abonelikTipID" SERIAL PRIMARY KEY,
    "tipAdi" VARCHAR(50), 
    "fiyat" DECIMAL(10, 2),
    "gunSayisi" INTEGER
);

CREATE TABLE "Abonelikler" (
    "abonelikID" SERIAL PRIMARY KEY,
    "musteriID" INTEGER NOT NULL,
    "abonelikTipID" INTEGER NOT NULL,
    "baslangicTarihi" DATE DEFAULT CURRENT_DATE,
    "bitisTarihi" DATE NOT NULL,
    "aktifMi" BOOLEAN DEFAULT TRUE,
    CONSTRAINT "fk_abone_musteri" FOREIGN KEY ("musteriID") REFERENCES "Musteriler"("musteriID"),
    CONSTRAINT "fk_abone_tip" FOREIGN KEY ("abonelikTipID") REFERENCES "AbonelikTipleri"("abonelikTipID")
);

CREATE TABLE "GirisCikisIslemleri" (
    "islemID" SERIAL PRIMARY KEY,
    "aracID" INTEGER NOT NULL,
    "parkYeriID" INTEGER,
    "girisSaati" TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    "cikisSaati" TIMESTAMP,
    "toplamUcret" DECIMAL(10, 2) DEFAULT 0,
    CONSTRAINT "fk_islem_arac" FOREIGN KEY ("aracID") REFERENCES "Araclar"("aracID") ON DELETE CASCADE,
    CONSTRAINT "fk_islem_parkyeri" FOREIGN KEY ("parkYeriID") REFERENCES "ParkYerleri"("parkYeriID")
);

CREATE TABLE "Odemeler" (
    "odemeID" SERIAL PRIMARY KEY,
    "islemID" INTEGER, 
    "abonelikID" INTEGER,
    "tutar" DECIMAL(10, 2) NOT NULL,
    "odemeTarihi" TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    "odemeYontemi" VARCHAR(50),
    CONSTRAINT "fk_odeme_islem" FOREIGN KEY ("islemID") REFERENCES "GirisCikisIslemleri"("islemID"),
    CONSTRAINT "fk_odeme_abonelik" FOREIGN KEY ("abonelikID") REFERENCES "Abonelikler"("abonelikID")
);

INSERT INTO "AracTipleri" ("tipAdi") VALUES ('Binek'), ('Ticari'), ('SUV');
INSERT INTO "Markalar" ("markaAdi") VALUES ('Genel'), ('Fiat'), ('Toyota'), ('Renault'), ('Honda');
INSERT INTO "Modeller" ("markaID", "modelAdi") VALUES (2, 'Egea'), (3, 'Corolla'), (4, 'Megane'), (5, 'Civic');
INSERT INTO "Katlar" ("katNumarasi", "katKodu") VALUES (0, 'Zemin'), (1, '1.Kat');
INSERT INTO "Bolumler" ("katID", "bolumAdi") VALUES (1, 'A-Blok'), (2, 'B-Blok');
INSERT INTO "Tarifeler" ("tipID", "sureBaslangic", "sureBitis", "ucret") VALUES (1, 0, 1, 50.00), (2, 0, 1, 75.00), (3, 0, 1, 60.00);

DO $$
BEGIN
   FOR r IN 1..20 LOOP
      INSERT INTO "ParkYerleri" ("bolumID", "yerKodu", "durum") 
      VALUES (1, 'A-' || TO_CHAR(r, 'FM00'), 'Bos');
   END LOOP;
END;
$$;

CREATE OR REPLACE FUNCTION "func_ParkYeriDoluYap"() RETURNS TRIGGER AS $$
BEGIN
    UPDATE "ParkYerleri" SET "durum" = 'Dolu' WHERE "parkYeriID" = NEW."parkYeriID";
    RETURN NEW;
END;
$$ LANGUAGE plpgsql;

CREATE TRIGGER "trg_OtoParkYeriDolu"
AFTER INSERT ON "GirisCikisIslemleri"
FOR EACH ROW EXECUTE PROCEDURE "func_ParkYeriDoluYap"();

CREATE OR REPLACE FUNCTION "func_SilininceParkYeriBosalt"() RETURNS TRIGGER AS $$
BEGIN
    UPDATE "ParkYerleri" SET "durum" = 'Bos' WHERE "parkYeriID" = OLD."parkYeriID";
    RETURN OLD;
END;
$$ LANGUAGE plpgsql;

CREATE TRIGGER "trg_KayitSilininceBosalt"
AFTER DELETE ON "GirisCikisIslemleri"
FOR EACH ROW EXECUTE PROCEDURE "func_SilininceParkYeriBosalt"();

CREATE OR REPLACE FUNCTION "func_KisiIsimFormatla"() RETURNS TRIGGER AS $$
BEGIN
    NEW."ad" = UPPER(NEW."ad");
    NEW."soyad" = UPPER(NEW."soyad");
    RETURN NEW;
END;
$$ LANGUAGE plpgsql;

CREATE TRIGGER "trg_KisiIsimFormat"
BEFORE INSERT OR UPDATE ON "Kisiler"
FOR EACH ROW EXECUTE PROCEDURE "func_KisiIsimFormatla"();

CREATE OR REPLACE FUNCTION "func_PlakaFormatla"() RETURNS TRIGGER AS $$
BEGIN
    NEW."plaka" = REPLACE(UPPER(NEW."plaka"), ' ', '');
    RETURN NEW;
END;
$$ LANGUAGE plpgsql;

CREATE TRIGGER "trg_AracPlakaFormat"
BEFORE INSERT OR UPDATE ON "Araclar"
FOR EACH ROW EXECUTE PROCEDURE "func_PlakaFormatla"();

CREATE OR REPLACE FUNCTION "func_LogEkle"() RETURNS TRIGGER AS $$
BEGIN
    INSERT INTO "SistemLoglari" ("islemTipi", "aciklama")
    VALUES ('GIRIS', 'Yeni giriş işlemi eklendi. Araç ID: ' || NEW."aracID");
    RETURN NEW;
END;
$$ LANGUAGE plpgsql;

CREATE TRIGGER "trg_LogKayit"
AFTER INSERT ON "GirisCikisIslemleri"
FOR EACH ROW EXECUTE PROCEDURE "func_LogEkle"();

CREATE OR REPLACE FUNCTION "func_UcretHesapla"(p_giris TIMESTAMP, p_cikis TIMESTAMP, p_tarifeUcret DECIMAL) 
RETURNS DECIMAL(10,2) AS $$
DECLARE
    v_sureSaat DECIMAL;
    v_tutar DECIMAL;
BEGIN
    v_sureSaat := EXTRACT(EPOCH FROM (p_cikis - p_giris)) / 3600;
    IF v_sureSaat < 1 THEN v_sureSaat := 1; END IF; 
    v_tutar := ROUND(CAST(v_sureSaat * COALESCE(p_tarifeUcret, 50) AS NUMERIC), 2);
    RETURN v_tutar;
END;
$$ LANGUAGE plpgsql;

CREATE OR REPLACE PROCEDURE "sp_AracGiris"(
    p_plaka VARCHAR, p_modelID INTEGER, p_tipID INTEGER, p_parkYeriID INTEGER, p_musteriID INTEGER, p_renk VARCHAR, p_yil INTEGER
)
LANGUAGE plpgsql AS $$
DECLARE v_aracID INTEGER;
BEGIN
    SELECT "aracID" INTO v_aracID FROM "Araclar" WHERE "plaka" = REPLACE(UPPER(p_plaka), ' ', '');
    
    IF v_aracID IS NULL THEN
        INSERT INTO "Araclar" ("plaka", "modelID", "tipID", "musteriID", "renk", "yil")
        VALUES (p_plaka, p_modelID, p_tipID, p_musteriID, p_renk, p_yil) RETURNING "aracID" INTO v_aracID;
    ELSE
        UPDATE "Araclar" SET "musteriID" = p_musteriID, "modelID" = p_modelID, "tipID" = p_tipID, "renk" = p_renk, "yil" = p_yil WHERE "aracID" = v_aracID;
    END IF;
    
    INSERT INTO "GirisCikisIslemleri" ("aracID", "parkYeriID", "girisSaati") VALUES (v_aracID, p_parkYeriID, CURRENT_TIMESTAMP);
END;
$$;

CREATE OR REPLACE PROCEDURE "sp_AracCikis"(p_plaka VARCHAR)
LANGUAGE plpgsql AS $$
DECLARE 
    v_aracID INTEGER; 
    v_islemID INTEGER;
    v_parkYeriID INTEGER;
    v_girisSaati TIMESTAMP;
    v_tarifeUcret DECIMAL;
    v_hesaplananUcret DECIMAL;
BEGIN
    SELECT "aracID" INTO v_aracID FROM "Araclar" WHERE "plaka" = REPLACE(UPPER(p_plaka), ' ', '');
    
    SELECT "islemID", "parkYeriID", "girisSaati" 
    INTO v_islemID, v_parkYeriID, v_girisSaati 
    FROM "GirisCikisIslemleri" 
    WHERE "aracID" = v_aracID AND "cikisSaati" IS NULL 
    ORDER BY "girisSaati" DESC LIMIT 1;
    
    IF v_islemID IS NOT NULL THEN
        SELECT "ucret" INTO v_tarifeUcret FROM "Tarifeler" LIMIT 1;
        v_hesaplananUcret := "func_UcretHesapla"(v_girisSaati, CURRENT_TIMESTAMP, v_tarifeUcret);

        UPDATE "GirisCikisIslemleri" 
        SET "cikisSaati" = CURRENT_TIMESTAMP, 
            "toplamUcret" = v_hesaplananUcret 
        WHERE "islemID" = v_islemID;
        
        UPDATE "ParkYerleri" SET "durum" = 'Bos' WHERE "parkYeriID" = v_parkYeriID;
        
        INSERT INTO "SistemLoglari"("islemTipi", "aciklama") 
        VALUES ('CIKIS', p_plaka || ' çıktı. Tutar: ' || v_hesaplananUcret);
    ELSE
        RAISE NOTICE 'Araç içeride bulunamadı!';
    END IF;
END;
$$;

CREATE OR REPLACE PROCEDURE "sp_MusteriEkle"(
    p_ad VARCHAR, p_soyad VARCHAR, p_tel VARCHAR, p_email VARCHAR, p_tip VARCHAR
)
LANGUAGE plpgsql AS $$
DECLARE v_kisiID INTEGER;
BEGIN
    INSERT INTO "Kisiler" ("ad", "soyad", "telefon", "email") 
    VALUES (p_ad, p_soyad, p_tel, p_email) 
    RETURNING "kisiID" INTO v_kisiID;
    
    INSERT INTO "Musteriler" ("musteriID", "musteriTipi") 
    VALUES (v_kisiID, p_tip);
END;
$$;

CREATE OR REPLACE PROCEDURE "sp_TarifeGuncelle"(p_tarifeID INTEGER, p_yeniUcret DECIMAL)
LANGUAGE plpgsql AS $$
BEGIN
    UPDATE "Tarifeler" SET "ucret" = p_yeniUcret WHERE "tarifeID" = p_tarifeID;
END;
$$;