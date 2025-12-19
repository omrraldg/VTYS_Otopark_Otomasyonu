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