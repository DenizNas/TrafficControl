from fastapi import APIRouter, Depends, HTTPException, status
from fastapi.security import OAuth2PasswordRequestForm
from sqlalchemy.orm import Session

from .. import crud, schemas
from ..database import get_db
from ..utils import security

router = APIRouter(
    tags=["Authentication"]
)

@router.post("/token", response_model=schemas.Token)
def login_for_access_token(db: Session = Depends(get_db), form_data: OAuth2PasswordRequestForm = Depends()):
    # 1. Kullanıcıyı sicil numarasına göre veritabanında ara
    # Not: OAuth2 formu 'username' alanı gönderir, biz bunu 'sicil' olarak kullanıyoruz.
    user = crud.get_user_by_sicil(db, sicil=form_data.username)

    # 2. Kullanıcı yoksa veya şifre yanlışsa hata döndür
    if not user or not security.verify_password(form_data.password, user.hashed_password):
        raise HTTPException(
            status_code=status.HTTP_401_UNAUTHORIZED,
            detail="Sicil veya şifre hatalı",
            headers={"WWW-Authenticate": "Bearer"},
        )
    #3.
    access_token = security.create_access_token(
        data={"sub": user.sicil}
    )

    # 4. DEĞİŞTİ: Token ile birlikte zorunluluk bilgisini de döndür
    return {
        "access_token": access_token,
        "token_type": "bearer",
        "must_change_password": user.force_password_change
    }