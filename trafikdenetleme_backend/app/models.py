from sqlalchemy import Column, Integer, String, Boolean, DateTime, ForeignKey, Date
from sqlalchemy.orm import relationship

from .database import Base

# --- Personel Tablosu ---
class User(Base):
    __tablename__ = "users"

    id = Column(Integer, primary_key=True, index=True)
    sicil = Column(String, unique=True, index=True, nullable=False)
    hashed_password = Column(String, nullable=True) # Excel'den gelenlerin şifresi olmayabilir
    last_plain_password = Column(String, nullable=True)
    role = Column(String, nullable=False)
    isim = Column(String, nullable=False)
    telefon = Column(String, nullable=True)
    
    # Personel Bilgi Excel'inden Gelen Yeni Alanlar
    kimlik_seri_no = Column(String, nullable=True)
    tabanca_marka = Column(String, nullable=True)
    tabanca_seri_no = Column(String, nullable=True)

    force_password_change = Column(Boolean, default=True)
    is_active = Column(Boolean, default=True)

    # Bir kullanıcının birden fazla denetim yapabileceğini belirtir
    denetimler = relationship("Inspection", back_populates="denetimi_yapan_user")


# --- Denetim Formu Tablosu ---
class Inspection(Base):
    __tablename__ = "inspections"

    id = Column(Integer, primary_key=True, index=True)
    
    # BÖLÜM 1: GÖREV EMRİ BİLGİLERİ
    gorevlendiren_amir_adi = Column(String, nullable=True)
    gorevlendiren_amir_unvani = Column(String, nullable=True)
    defter_sayfa_no = Column(String, nullable=True)
    defter_sira_no = Column(String, nullable=True)
    gorev_tarihi = Column(Date, nullable=True)
    telsiz_kodu = Column(String, nullable=True)
    gorev_turu = Column(String, nullable=True)
    gorev_yeri = Column(String, nullable=True)
    arac_surucusu_adi = Column(String, nullable=True)
    arac_plakasi = Column(String, nullable=True)
    ait_oldugu_kurulus = Column(String, nullable=True)
    
    # ARAÇ SEVK BİLGİLERİ
    araci_sevk_eden_adi = Column(String, nullable=True)
    araci_sevk_eden_unvani = Column(String, nullable=True)
    arac_cikis_km = Column(Integer, nullable=True)
    
    # --- Denetim sırasında doldurulacak alanlar ---
    
    # ARAÇ KM
    denetlenirken_km = Column(Integer, nullable=True)

    # DENETLENECEK HUSUSLAR (CEVAPLAR)
    el_telsizi_marka = Column(String, nullable=True)
    el_telsizi_seri_no = Column(String, nullable=True)
    yaka_kamerasi_marka = Column(String, nullable=True)
    yaka_kamerasi_seri_no = Column(String, nullable=True)
    tablet_seri_no = Column(String, nullable=True)
    alkolmetre_seri_no = Column(String, nullable=True)
    uyusturucu_metre_seri_no = Column(String, nullable=True)
    uzun_namlulu_silah_seri_no = Column(String, nullable=True)
    sarjor_sayisi = Column(Integer, nullable=True)
    fisek_sayisi = Column(Integer, nullable=True)
    celik_yelek_sayisi = Column(Integer, nullable=True)
    arac_telsizi_durumu = Column(Boolean, nullable=True)
    siren_tepe_lambasi_durumu = Column(Boolean, nullable=True)
    kaporta_durumu = Column(String, nullable=True)
    ic_durum = Column(String, nullable=True)
    temizlik_durumu = Column(String, nullable=True)
    el_feneri_durumu = Column(Boolean, nullable=True)
    duduk_durumu = Column(Boolean, nullable=True)
    duba_sayisi = Column(Integer, nullable=True)
    huni_sayisi = Column(Integer, nullable=True)
    devir_teslim_defteri_dolduruluyor_mu = Column(Boolean, nullable=True)
    kilik_kiyafet_durumu = Column(String, nullable=True)
    denetleyenin_ek_notlari = Column(String, nullable=True)

    # BÖLÜM IV: KONTROL SONUCU
    denetlenen_arac_sayisi = Column(Integer, nullable=True)
    yazilan_ceza_sayisi = Column(Integer, nullable=True)
    men_edilen_arac_sayisi = Column(Integer, nullable=True)
    geri_alinan_ehliyet_sayisi = Column(Integer, nullable=True)

    # İlişki: Bu denetimi hangi kullanıcı yapıyor?
    denetimi_yapan_user_id = Column(Integer, ForeignKey("users.id"))
    denetimi_yapan_user = relationship("User", back_populates="denetimler")

    # İlişki: Bu denetime ait fotoğraflar
    photos = relationship("InspectionPhoto", back_populates="inspection")


# --- Fotoğraf Tablosu ---
class InspectionPhoto(Base):
    __tablename__ = "inspection_photos"

    id = Column(Integer, primary_key=True, index=True)
    file_path = Column(String, nullable=False)
    description = Column(String, nullable=False)
    
    inspection_id = Column(Integer, ForeignKey("inspections.id"))
    inspection = relationship("Inspection", back_populates="photos")