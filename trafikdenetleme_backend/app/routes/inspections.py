from fastapi import APIRouter, Depends, HTTPException, status, UploadFile, File, Form
from sqlalchemy.orm import Session
from typing import List

from .. import crud, schemas, models
from ..database import get_db
from ..utils import security, authorization, file_handler

router = APIRouter(
    prefix="/inspections",
    tags=["Denetimler (Inspections)"],
)

@router.get("/", response_model=List[schemas.Inspection])
def read_inspections(
    db: Session = Depends(get_db),
    current_user: models.User = Depends(security.get_current_user)
):
    """
    Giriş yapmış kullanıcının yetkisine göre denetimleri listeler.
    - Şube Müdürü/Yardımcısı ise: Sistemdeki TÜM denetimleri görür.
    - Ekip Amiri ise: Sadece sorumlu olduğu EKİP KODLARINA ait denetimleri görür.
    """
    user_role = schemas.UserRole(current_user.role)
    
    if user_role in [schemas.UserRole.Sube_Müdürü, schemas.UserRole.Sube_Müdür_Yardımcısı]:
        return crud.get_all_inspections(db=db)
    
    if user_role == schemas.UserRole.Ekip_Amiri:
        allowed_ranges = authorization.get_allowed_ekip_kodu_ranges(current_user.sicil)
        return crud.get_inspections_by_ranges(db=db, ranges=allowed_ranges)
    
    # Yetkisi olmayan diğer tüm roller (örn: Polis Memuru) boş liste görür
    return []

@router.get("/{inspection_id}", response_model=schemas.Inspection)
def read_inspection_details(
    inspection_id: int,
    db: Session = Depends(get_db),
    current_user: models.User = Depends(security.get_current_user)
):
    """
    Tek bir denetimin tüm detaylarını (görev emri, cevaplar, fotoğraflar vb.) getirir.
    Kullanıcı sadece kendi yetki alanındaki denetimleri görebilir.
    """
    db_inspection = crud.get_inspection(db, inspection_id=inspection_id)

    if db_inspection is None:
        raise HTTPException(status_code=404, detail="Denetim bulunamadı")

    user_role = schemas.UserRole(current_user.role)
    is_admin = user_role in [schemas.UserRole.Sube_Müdürü, schemas.UserRole.Sube_Müdür_Yardımcısı]
    
    # Güvenlik Kontrolü: Kullanıcının bu denetimi görmeye yetkisi var mı?
    if not is_admin:
        if user_role == schemas.UserRole.Ekip_Amiri:
            # Ekip Amiri ise, denetimin telsiz kodu kendi aralığında mı diye kontrol et
            allowed_ranges = authorization.get_allowed_ekip_kodu_ranges(current_user.sicil)
            # Telsiz kodunu sayıya çevirerek kontrol et
            telsiz_kodu_numeric = int(db_inspection.telsiz_kodu.replace(" ", ""))
            is_allowed = any(start <= telsiz_kodu_numeric <= end for start, end in allowed_ranges)
            if not is_allowed:
                raise HTTPException(status_code=403, detail="Bu denetimi görmeye yetkiniz yok")
        else:
            # Diğer roller (örn: Polis Memuru) sadece kendilerine atanan denetimi görebilir
            if db_inspection.denetimi_yapan_user_id != current_user.id:
                 raise HTTPException(status_code=403, detail="Bu denetimi görmeye yetkiniz yok")

    # Tüm güvenlik kontrolleri geçilirse, denetim nesnesini döndür.
    # FastAPI ve SQLAlchemy, ilişkili 'user' ve 'photos' verilerini otomatik olarak ekleyecektir.
    return db_inspection

@router.patch("/{inspection_id}", response_model=schemas.Inspection)
def update_inspection_details(
    inspection_id: int,
    update_data: schemas.InspectionUpdate,
    db: Session = Depends(get_db),
    current_user: models.User = Depends(security.get_current_user)
):
    """Bir denetimin cevaplarını ve sonuçlarını günceller."""
    db_inspection = crud.get_inspection(db, inspection_id=inspection_id)
    if db_inspection is None:
        raise HTTPException(status_code=404, detail="Denetim bulunamadı")
    
    # TODO: Güncelleme işlemi için de detaylı yetki kontrolü eklenmeli.
    
    updated_inspection = crud.update_inspection(db, inspection_id=inspection_id, update_data=update_data)
    return updated_inspection

@router.post("/{inspection_id}/photos", response_model=schemas.InspectionPhoto)
def upload_photo_for_inspection(
    inspection_id: int,
    description: str = Form(...),
    file: UploadFile = File(...),
    db: Session = Depends(get_db),
    current_user: models.User = Depends(security.get_current_user)
):
    """Belirli bir denetime, açıklamasıyla birlikte bir fotoğraf yükler."""
    db_inspection = crud.get_inspection(db, inspection_id=inspection_id)
    if db_inspection is None:
        raise HTTPException(status_code=404, detail="Fotoğraf eklenecek denetim bulunamadı")
    
    # TODO: Fotoğraf yükleme için de detaylı yetki kontrolü eklenmeli.

    file_path = file_handler.save_upload_file(upload_file=file, inspection_id=inspection_id)
    photo_record = crud.add_photo_to_inspection(
        db=db,
        inspection_id=inspection_id,
        file_path=file_path,
        description=description
    )
    return photo_record

# NOT: Manuel olarak denetim oluşturmak için kullanılan POST / endpoint'ini kaldırdık.
# Çünkü artık tüm görevler Excel'den gelecek. Eğer manuel ekleme de istenirse,
# o fonksiyonu geri getirebiliriz.