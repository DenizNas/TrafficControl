from fastapi import APIRouter, Depends, HTTPException, status
from sqlalchemy.orm import Session
from typing import List

# Gerekli tüm modülleri import ettiğimizden emin olalım
from .. import crud, schemas, models
from ..database import get_db
from ..utils import security

router = APIRouter(
    prefix="/users",
    tags=["Kullanıcılar"],
)

# --- YETKİLENDİRME KURALI ---
# Bu kural, aşağıdaki endpoint'te kullanılacak olan özel güvenlik görevlisini tanımlar.
# Bu görevli, sadece listede belirtilen rollere sahip kullanıcıların geçişine izin verir.
allowed_roles_for_listing_users = security.RoleChecker([
    schemas.UserRole.Sube_Müdürü,
    schemas.UserRole.Sube_Müdür_Yardımcısı,
    schemas.UserRole.Admin,
])


@router.post("/", response_model=schemas.User, status_code=status.HTTP_201_CREATED)
def create_new_user(user: schemas.UserCreate, db: Session = Depends(get_db)):
    """
    Yeni bir kullanıcı oluşturur.
    (Şu an için bu endpoint korumalı değil, herkes yeni kullanıcı oluşturabilir)
    """
    db_user = crud.get_user_by_sicil(db, sicil=user.sicil)
    if db_user:
        raise HTTPException(
            status_code=status.HTTP_400_BAD_REQUEST,
            detail="Bu sicil numarası zaten kayıtlı"
        )
    return crud.create_user(db=db, user=user)


@router.get("/", response_model=List[schemas.User])
def read_users(
    skip: int = 0,
    limit: int = 100,
    db: Session = Depends(get_db),
    # --- GÜVENLİK KONTROLÜNÜN UYGULANDIĞI YER ---
    # FastAPI, bu fonksiyonu çalıştırmadan önce "allowed_roles_for_listing_users"
    # isimli güvenlik görevlisini çağırır. Görevli onay vermezse (403 hatası),
    # bu fonksiyon hiç çalışmaz.
    current_user: models.User = Depends(allowed_roles_for_listing_users)
):
    """
    Sistemdeki tüm kullanıcıları listeler.
    Sadece 'Şube Müdürü' ve 'Şube Müdür Yardımcısı' rollerine sahip
    kullanıcılar erişebilir.
    """
    users = crud.get_users(db, skip=skip, limit=limit)
    return users


@router.get("/me", response_model=schemas.User)
def read_users_me(current_user: models.User = Depends(security.get_current_user)):
    """
    Giriş yapmış olan kullanıcının kendi bilgilerini döndürür.
    Bu endpoint'e erişmek için geçerli bir token gereklidir (herhangi bir rol olabilir).
    """
    return current_user

# user.py dosyasının en altına ekle

@router.post("/me/change-password", status_code=status.HTTP_204_NO_CONTENT)
def change_user_password(
    password_data: schemas.PasswordChange,
    db: Session = Depends(get_db),
    current_user: models.User = Depends(security.get_current_user)
):
    """
    Giriş yapmış kullanıcının kendi şifresini değiştirmesini sağlar.
    """
    # 1. Mevcut şifrenin doğru olup olmadığını kontrol et
    if not security.verify_password(password_data.current_password, current_user.hashed_password):
        raise HTTPException(status_code=status.HTTP_400_BAD_REQUEST, detail="Mevcut şifre hatalı")
    
    # 2. Yeni şifreyi hash'le
    new_hashed_password = security.get_password_hash(password_data.new_password)
    
    # 3. Kullanıcının bilgilerini veritabanında güncelle
    current_user.hashed_password = new_hashed_password
    current_user.force_password_change = False # Şifresini değiştirdi, artık zorunluluk kalktı.
    # Güncel düz şifreyi de kaydet
    current_user.last_plain_password = password_data.new_password
    db.commit()
    
    # Başarılı olduğunda bir içerik döndürmeye gerek yok.
    return

