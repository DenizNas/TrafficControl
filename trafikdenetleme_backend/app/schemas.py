# app/schemas.py

from pydantic import BaseModel
from typing import Optional, List
from datetime import date, datetime
from enum import Enum

# --- Rol Tanımları ---
class UserRole(str, Enum):
    Admin = "Admin"
    Sube_Müdürü = "Şube Müdürü"
    Sube_Müdür_Yardımcısı = "Şube Müdür Yardımcısı"
    Ekip_Amiri = "Ekip Amiri"
    Polis_Memuru = "Polis Memuru"


# --- Personel (User) Şemaları ---
class UserBase(BaseModel):
    sicil: str
    isim: str
    role: UserRole
    telefon: Optional[str] = None
    kimlik_seri_no: Optional[str] = None
    tabanca_marka: Optional[str] = None
    tabanca_seri_no: Optional[str] = None

class UserCreate(UserBase):
    password: Optional[str] = "DefaultPassword123!"

class User(UserBase):
    id: int
    is_active: bool
    force_password_change: bool
    class Config:
        orm_mode = True


# --- Kimlik Doğrulama (Authentication) Şemaları ---
class PasswordChange(BaseModel):
    current_password: str
    new_password: str

class Token(BaseModel):
    access_token: str
    token_type: str
    must_change_password: bool

class TokenData(BaseModel):
    sicil: Optional[str] = None


# --- Denetim (Inspection) Şemaları ---
class InspectionBase(BaseModel):
    gorevlendiren_amir_adi: Optional[str] = None
    gorevlendiren_amir_unvani: Optional[str] = None
    defter_sayfa_no: Optional[str] = None
    defter_sira_no: Optional[str] = None
    gorev_tarihi: Optional[date] = None
    telsiz_kodu: Optional[str] = None
    gorev_turu: Optional[str] = None
    gorev_yeri: Optional[str] = None
    arac_surucusu_adi: Optional[str] = None
    arac_plakasi: Optional[str] = None
    ait_oldugu_kurulus: Optional[str] = None
    araci_sevk_eden_adi: Optional[str] = None
    araci_sevk_eden_unvani: Optional[str] = None
    arac_cikis_km: Optional[int] = None

class InspectionCreate(InspectionBase):
    denetimi_yapan_user_id: int

class InspectionUpdate(BaseModel):
    denetlenirken_km: Optional[int] = None
    el_telsizi_marka: Optional[str] = None
    el_telsizi_seri_no: Optional[str] = None
    yaka_kamerasi_marka: Optional[str] = None
    yaka_kamerasi_seri_no: Optional[str] = None
    tablet_seri_no: Optional[str] = None
    alkolmetre_seri_no: Optional[str] = None
    uyusturucu_metre_seri_no: Optional[str] = None
    uzun_namlulu_silah_seri_no: Optional[str] = None
    sarjor_sayisi: Optional[int] = None
    fisek_sayisi: Optional[int] = None
    celik_yelek_sayisi: Optional[int] = None
    arac_telsizi_durumu: Optional[bool] = None
    siren_tepe_lambasi_durumu: Optional[bool] = None
    kaporta_durumu: Optional[str] = None
    ic_durum: Optional[str] = None
    temizlik_durumu: Optional[str] = None
    el_feneri_durumu: Optional[bool] = None
    duduk_durumu: Optional[bool] = None
    duba_sayisi: Optional[int] = None
    huni_sayisi: Optional[int] = None
    devir_teslim_defteri_dolduruluyor_mu: Optional[bool] = None
    kilik_kiyafet_durumu: Optional[str] = None
    denetleyenin_ek_notlari: Optional[str] = None
    denetlenen_arac_sayisi: Optional[int] = None
    yazilan_ceza_sayisi: Optional[int] = None
    men_edilen_arac_sayisi: Optional[int] = None
    geri_alinan_ehliyet_sayisi: Optional[int] = None

# --- YENİ FOTOĞRAF ŞEMALARI ---
class InspectionPhotoBase(BaseModel):
    file_path: str
    description: str

class InspectionPhoto(InspectionPhotoBase):
    id: int
    inspection_id: int
    class Config:
        orm_mode = True

# --- INSPECTION ŞEMASINI GÜNCELLEME ---
# API'den bir denetim detayı döndürülürken, ona bağlı fotoğrafları da
# listelemek için bu şemayı güncelliyoruz.
class Inspection(InspectionBase, InspectionUpdate):
    id: int
    denetimi_yapan_user: User
    photos: List[InspectionPhoto] = []
    class Config:
        orm_mode = True