import io
import re
from datetime import date, datetime, time, timedelta

import pandas as pd
from fastapi import APIRouter, Depends, File, Form, HTTPException, UploadFile, status
from fastapi.responses import StreamingResponse
from sqlalchemy.orm import Session

from .. import crud, models, schemas
from ..database import get_db
from ..utils import security

router = APIRouter(
    prefix="/utils",
    tags=["Yardımcı İşlemler (Excel Yükleme)"],
)

allowed_roles_for_upload = security.RoleChecker([
    schemas.UserRole.Polis_Memuru,
    schemas.UserRole.Ekip_Amiri,
    schemas.UserRole.Sube_Müdürü,
    schemas.UserRole.Sube_Müdür_Yardımcısı,
    schemas.UserRole.Admin,
])

admin_only = security.RoleChecker([
    schemas.UserRole.Admin
])

@router.post("/upload-personnel/", status_code=status.HTTP_201_CREATED)
@router.post("/upload-weapon-info/", status_code=status.HTTP_201_CREATED)
def upload_personnel_excel(
    file: UploadFile = File(...),
    db: Session = Depends(get_db),
    current_user: models.User = Depends(allowed_roles_for_upload)
):
    if not file.filename.endswith('.xlsx'):
        raise HTTPException(status_code=400, detail="Lütfen .xlsx dosyası yükleyin.")

    try:
        contents = file.file.read()
        excel_file_in_memory = io.BytesIO(contents)
        df = pd.read_excel(excel_file_in_memory, skiprows=2, header=None)
        if df.shape[1] < 5:
            raise ValueError("Excel'de en az 5 sütun (A-E) bulunmalıdır.")
        rename_map = { 0: 'sicil', 1: 'ad_soyad', 2: 'kimlik_seri_no', 3: 'tabanca_marka', 4: 'tabanca_seri_no' }
        df = df.rename(columns=rename_map)

        update_count = 0
        create_count = 0

        for _, row in df.iterrows():
            if pd.isna(row['sicil']):
                continue
            try:
                sicil_str = str(int(row['sicil']))
            except ValueError:
                continue

            user = crud.get_user_by_sicil(db, sicil=sicil_str)
            if user:
                user.isim = str(row['ad_soyad'])
                user.kimlik_seri_no = str(row['kimlik_seri_no']) if not pd.isna(row['kimlik_seri_no']) else user.kimlik_seri_no
                user.tabanca_marka = str(row['tabanca_marka']) if not pd.isna(row['tabanca_marka']) else user.tabanca_marka
                user.tabanca_seri_no = str(row['tabanca_seri_no']) if not pd.isna(row['tabanca_seri_no']) else user.tabanca_seri_no
                update_count += 1
            else:
                user_data = schemas.UserCreate(
                    sicil=sicil_str,
                    isim=str(row['ad_soyad']),
                    role=schemas.UserRole.Polis_Memuru,
                    password=None,
                    kimlik_seri_no=str(row['kimlik_seri_no']) if not pd.isna(row['kimlik_seri_no']) else None,
                    tabanca_marka=str(row['tabanca_marka']) if not pd.isna(row['tabanca_marka']) else None,
                    tabanca_seri_no=str(row['tabanca_seri_no']) if not pd.isna(row['tabanca_seri_no']) else None
                )
                crud.create_user(db, user=user_data)
                create_count += 1
        db.commit()
        return { "message": "Personel/Silah bilgileri işlendi.", "yeni_kayit": create_count, "guncelleme": update_count }

    except Exception as e:
        db.rollback()
        raise HTTPException(status_code=500, detail=f"Dosya işlenirken bir hata oluştu: {str(e)}")


@router.post("/upload-user-accounts/", status_code=status.HTTP_201_CREATED)
def upload_user_accounts_excel(
    file: UploadFile = File(...),
    db: Session = Depends(get_db),
    current_user: models.User = Depends(admin_only)
):
    """
    Kullanıcı listesi Excel'i:
    - A sütunu (3. satır ve sonrası): sicil
    - B sütunu (3. satır ve sonrası): isim
    - C sütunu (3. satır ve sonrası): rütbe (schemas.UserRole değerleriyle uyumlu metin)
    - D sütunu (3. satır ve sonrası): şifre (ilk girişte değiştirilmesi istenir)
    """
    if not file.filename.endswith('.xlsx'):
        raise HTTPException(status_code=400, detail="Lütfen .xlsx dosyası yükleyin.")
    try:
        contents = file.file.read()
        excel_file_in_memory = io.BytesIO(contents)
        df = pd.read_excel(excel_file_in_memory, header=None)
        if df.shape[1] < 4:
            raise ValueError("Excel'de en az 4 sütun (A-D) bulunmalıdır.")
        # 3. satırdan itibaren
        df = df.iloc[2:, [0,1,2,3]]
        df.columns = ['sicil', 'isim', 'rutbe', 'sifre']

        created = 0
        updated = 0
        for _, row in df.iterrows():
            if pd.isna(row['sicil']) or pd.isna(row['isim']) or pd.isna(row['rutbe']) or pd.isna(row['sifre']):
                continue
            sicil_str = str(int(row['sicil'])) if isinstance(row['sicil'], (int,float)) else str(row['sicil']).strip()
            isim = str(row['isim']).strip()
            rutbe_text = str(row['rutbe']).strip()
            sifre = str(row['sifre']).strip()
            try:
                role = schemas.UserRole(rutbe_text) if rutbe_text in [r.value for r in schemas.UserRole] else schemas.UserRole.Polis_Memuru
            except Exception:
                role = schemas.UserRole.Polis_Memuru
            existing = crud.get_user_by_sicil(db, sicil=sicil_str)
            user = crud.upsert_user_with_password(db, sicil=sicil_str, isim=isim, role=role, password=sifre)
            if existing:
                updated += 1
            else:
                created += 1
        return {"message": "Kullanıcı listesi işlendi.", "yeni_kayit": created, "guncelleme": updated }
    except Exception as e:
        db.rollback()
        raise HTTPException(status_code=500, detail=f"Dosya işlenirken bir hata oluştu: {str(e)}")


@router.get("/download-user-passwords/")
def download_user_passwords(
    db: Session = Depends(get_db),
    current_user: models.User = Depends(admin_only)
):
    users = crud.get_users(db)
    data = {
        'Sicil': [u.sicil for u in users],
        'İsim': [u.isim for u in users],
        'Rol': [u.role for u in users],
        'Şifre': [u.last_plain_password or '' for u in users],
    }
    df = pd.DataFrame(data)
    output = io.BytesIO()
    with pd.ExcelWriter(output, engine='openpyxl') as writer:
        df.to_excel(writer, index=False, sheet_name='Kullanıcı Şifreleri')
    output.seek(0)
    headers = {
        'Content-Disposition': 'attachment; filename="kullanici_sifreleri.xlsx"'
    }
    return StreamingResponse(output, media_type='application/vnd.openxmlformats-officedocument.spreadsheetml.sheet', headers=headers)


@router.post("/upload-duty-roster/", status_code=status.HTTP_201_CREATED)
def upload_duty_roster_excel(
    gorev_gunu: date = Form(...),
    file: UploadFile = File(...),
    db: Session = Depends(get_db),
    current_user: models.User = Depends(allowed_roles_for_upload)
):
    """
    Görevlendirme listesi Excel'ini okur ve her bir personel için 'inspections' tablosuna
    yeni bir görev kaydı oluşturur. Personel bilgilerinin 'users' tablosunda olması gerekir.
    """
    if not file.filename.endswith('.xlsx'):
        raise HTTPException(status_code=400, detail="Lütfen .xlsx dosyası yükleyin.")

    try:
        contents = file.file.read()
        excel_file_in_memory = io.BytesIO(contents)
        df = pd.read_excel(excel_file_in_memory, header=None, skiprows=3)

        df = df.iloc[:, [0, 3, 7, 8, 11, 12, 15, 18, 19]]
        df.columns = [
            'sicil', 'rutbe', 'ekip_gorevi', 'ekip_tipi', 'gorev_baslangic',
            'gorev_bitis', 'arac_bilgisi', 'ekip_kodu', 'gorev_aciklamasi'
        ]
        
        fill_cols = ['gorev_aciklamasi', 'ekip_kodu', 'arac_bilgisi', 'gorev_baslangic', 'gorev_bitis', 'ekip_tipi', 'ekip_gorevi']
        df[fill_cols] = df[fill_cols].ffill()

        created_count = 0
        for _, row in df.iterrows():
            if pd.isna(row['sicil']) or pd.isna(row['gorev_aciklamasi']) or "izinli" in str(row['gorev_aciklamasi']).lower():
                continue

            try:
                sicil_str = str(int(row['sicil']))
                
                personel = crud.get_user_by_sicil(db, sicil=sicil_str)
                if not personel:
                    continue

                def convert_excel_time(excel_time):
                    if pd.isna(excel_time): return None
                    if isinstance(excel_time, (int, float)):
                        total_seconds = int(excel_time * 24 * 3600)
                        h, rem = divmod(total_seconds, 3600)
                        m, _ = divmod(rem, 60)
                        return time(h, m)
                    return excel_time if isinstance(excel_time, time) else None
                
                start_time = convert_excel_time(row['gorev_baslangic'])
                end_time = convert_excel_time(row['gorev_bitis'])
                if not start_time or not end_time: continue

                gorev_baslangic_dt = datetime.combine(gorev_gunu, start_time)
                gorev_bitis_dt = datetime.combine(gorev_gunu, end_time)
                if end_time < start_time: gorev_bitis_dt += timedelta(days=1)

                inspection_data = schemas.InspectionCreate(
                    gorev_tarihi=gorev_gunu,
                    telsiz_kodu=str(row['ekip_kodu']).replace(" ", ""),
                    gorev_yeri=row['gorev_aciklamasi'],
                    arac_surucusu_adi=personel.isim,
                    arac_plakasi=str(row['arac_bilgisi']),
                    arac_cikis_km=0,
                    denetimi_yapan_user_id=personel.id
                )
                crud.create_inspection(db, inspection=inspection_data)
                created_count += 1

            except Exception:
                continue
        
        db.commit()
        return {"message": f"{created_count} görev başarıyla oluşturuldu."}

    except Exception as e:
        db.rollback()
        raise HTTPException(status_code=500, detail=f"Dosya işlenirken bir hata oluştu: {str(e)}")