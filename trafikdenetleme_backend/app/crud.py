# app/crud.py

from sqlalchemy.orm import Session
from sqlalchemy import or_
from typing import Optional

from . import models, schemas
from .utils.security import get_password_hash

# --- KULLANICI CRUD ---
def get_user_by_sicil(db: Session, sicil: str):
    return db.query(models.User).filter(models.User.sicil == sicil).first()

def get_users(db: Session, skip: int = 0, limit: int = 100):
    return db.query(models.User).offset(skip).limit(limit).all()

def create_user(db: Session, user: schemas.UserCreate):
    hashed_password = get_password_hash(user.password) if user.password else None
    db_user = models.User(
        sicil=user.sicil,
        hashed_password=hashed_password,
        last_plain_password=user.password if user.password else None,
        isim=user.isim,
        role=user.role.value,
        telefon=user.telefon,
        kimlik_seri_no=user.kimlik_seri_no,
        tabanca_marka=user.tabanca_marka,
        tabanca_seri_no=user.tabanca_seri_no,
        force_password_change=False if not user.password else True
    )
    db.add(db_user)
    db.commit()
    db.refresh(db_user)
    return db_user

def upsert_user_with_password(db: Session, sicil: str, isim: str, role: schemas.UserRole, password: Optional[str]):
    db_user = get_user_by_sicil(db, sicil=sicil)
    if db_user:
        db_user.isim = isim
        db_user.role = role.value
        if password:
            db_user.hashed_password = get_password_hash(password)
            db_user.last_plain_password = password
            db_user.force_password_change = True
        db.commit()
        db.refresh(db_user)
        return db_user
    user_create = schemas.UserCreate(sicil=sicil, isim=isim, role=role, password=password)
    return create_user(db, user=user_create)

# --- INSPECTION CRUD ---
def create_inspection(db: Session, inspection: schemas.InspectionCreate):
    db_inspection = models.Inspection(**inspection.dict())
    db.add(db_inspection)
    db.commit()
    db.refresh(db_inspection)
    return db_inspection

def get_inspection(db: Session, inspection_id: int):
    return db.query(models.Inspection).filter(models.Inspection.id == inspection_id).first()

def update_inspection(db: Session, inspection_id: int, update_data: schemas.InspectionUpdate):
    db_inspection = get_inspection(db, inspection_id=inspection_id)
    if not db_inspection:
        return None
    for key, value in update_data.dict(exclude_unset=True).items():
        setattr(db_inspection, key, value)
    db.commit()
    db.refresh(db_inspection)
    return db_inspection

def get_all_inspections(db: Session):
    return db.query(models.Inspection).all()

def get_inspections_by_ranges(db: Session, ranges: list[tuple[int, int]]):
    conditions = [models.Inspection.telsiz_kodu.between(str(start), str(end)) for start, end in ranges]
    if not conditions:
        return []
    return db.query(models.Inspection).filter(or_(*conditions)).all()

# --- YENİ EKLENEN FOTOĞRAF CRUD FONKSİYONU ---
def add_photo_to_inspection(db: Session, inspection_id: int, file_path: str, description: str):
    db_photo = models.InspectionPhoto(
        inspection_id=inspection_id,
        file_path=file_path,
        description=description
    )
    db.add(db_photo)
    db.commit()
    db.refresh(db_photo)
    return db_photo