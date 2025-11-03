import os
from datetime import datetime, timedelta, timezone

from fastapi import Depends, HTTPException, status
from fastapi.security import OAuth2PasswordBearer
from jose import JWTError, jwt
from passlib.context import CryptContext
from sqlalchemy.orm import Session

# Diğer dosyalara erişim için doğru importlar
from .. import schemas, crud, models
from ..database import get_db

# --- AYARLAR ---

# Şifre hashleme algoritması
pwd_context = CryptContext(schemes=["bcrypt"], deprecated="auto")

# .env dosyasından okunacak ayarlar
SECRET_KEY = os.getenv("SECRET_KEY")
ALGORITHM = os.getenv("ALGORITHM")
ACCESS_TOKEN_EXPIRE_MINUTES = int(os.getenv("ACCESS_TOKEN_EXPIRE_MINUTES"))

# FastAPI'ye token'ın "Bearer" tipinde olduğunu ve login endpoint'inin
# adresinin "/token" olduğunu söyleyen şema
oauth2_scheme = OAuth2PasswordBearer(tokenUrl="token")


# --- YARDIMCI FONKSİYONLAR ---

def verify_password(plain_password: str, hashed_password: str) -> bool:
    return pwd_context.verify(plain_password, hashed_password)

def get_password_hash(password: str) -> str:
    return pwd_context.hash(password)

def create_access_token(data: dict) -> str:
    to_encode = data.copy()
    expire = datetime.now(timezone.utc) + timedelta(minutes=ACCESS_TOKEN_EXPIRE_MINUTES)
    to_encode.update({"exp": expire})
    encoded_jwt = jwt.encode(to_encode, SECRET_KEY, algorithm=ALGORITHM)
    return encoded_jwt


# --- GÜVENLİK GÖREVLİLERİ (DEPENDENCIES) ---

def get_current_user(token: str = Depends(oauth2_scheme), db: Session = Depends(get_db)) -> models.User:
    """
    Gelen istekteki Bearer token'ı doğrular, çözer ve veritabanındaki
    karşılık gelen kullanıcıyı döndürür. Başarısız olursa 401 hatası fırlatır.
    """
    credentials_exception = HTTPException(
        status_code=status.HTTP_401_UNAUTHORIZED,
        detail="Could not validate credentials",
        headers={"WWW-Authenticate": "Bearer"},
    )
    try:
        payload = jwt.decode(token, SECRET_KEY, algorithms=[ALGORITHM])
        sicil: str = payload.get("sub")
        if sicil is None:
            raise credentials_exception
        token_data = schemas.TokenData(sicil=sicil)
    except JWTError:
        raise credentials_exception

    user = crud.get_user_by_sicil(db, sicil=token_data.sicil)
    if user is None:
        raise credentials_exception
    return user


class RoleChecker:
    """
    Belirli rollere sahip kullanıcıların bir endpoint'e erişmesine izin veren
    bir dependency sınıfı.
    """
    def __init__(self, allowed_roles: list[schemas.UserRole]):
        # DÜZELTME: Enum listesini değil, enum'ların DEĞERLERİNİ (string'lerini) saklıyoruz.
        self.allowed_roles_values = [role.value for role in allowed_roles]

    def __call__(self, user: models.User = Depends(get_current_user)):
        # DÜZELTME: Artık kullanıcının rol string'ini, izin verilen rollerin
        # string listesiyle karşılaştırıyoruz.
        if user.role not in self.allowed_roles_values:
            raise HTTPException(
                status_code=status.HTTP_403_FORBIDDEN,
                detail="Bu işlemi yapmak için yetkiniz yok!"
            )
        return user