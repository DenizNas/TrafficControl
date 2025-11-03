from fastapi import FastAPI
from .database import engine, get_db
from . import models, schemas, crud
from sqlalchemy.orm import Session
from sqlalchemy import text

# Rota dosyalarımızı import ediyoruz. Artık 'questions' yok.
from .routes import user, auth, inspections, utils

# Bu komut, 'models.py' dosyasındaki en son değişikliklere göre
# veritabanında tabloların oluşturulmasını veya güncellenmesini sağlar.
models.Base.metadata.create_all(bind=engine)


app = FastAPI(
    title="Trafik Denetleme API",
    description="İstanbul Trafik Şube Müdürlüğü Denetim Uygulaması Backend Servisi",
    version="1.0.0"
)

# Çalışan tüm rota dosyalarımızı ana uygulamaya dahil ediyoruz.
app.include_router(user.router)
app.include_router(auth.router)
app.include_router(inspections.router)
app.include_router(utils.router)

@app.on_event("startup")
def seed_admin_user():
    # Ensure new columns exist (simple DDL, since create_all doesn't add columns)
    with engine.connect() as conn:
        conn.execute(text("ALTER TABLE IF EXISTS users ADD COLUMN IF NOT EXISTS last_plain_password VARCHAR(255);"))
        conn.commit()

    db: Session = next(get_db())
    try:
        admin_sicil = "00000"
        existing = crud.get_user_by_sicil(db, sicil=admin_sicil)
        if not existing:
            admin_user = schemas.UserCreate(
                sicil=admin_sicil,
                isim="Admin Kullanıcı",
                role=schemas.UserRole.Admin,
                password="admin00000."
            )
            crud.create_user(db, user=admin_user)
    finally:
        db.close()

@app.get("/")
def read_root():
    return {"message": "Trafik Denetleme API'sine hoş geldiniz!"}