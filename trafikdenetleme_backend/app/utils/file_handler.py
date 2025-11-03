import os
import shutil
import uuid # Dosyalara benzersiz isimler vermek için
from fastapi import UploadFile

# Fotoğrafların yükleneceği ana klasör
UPLOAD_DIRECTORY = "uploads"

def save_upload_file(
    upload_file: UploadFile,
    inspection_id: int
) -> str:
    """
    Yüklenen bir dosyayı sunucuda belirli bir yola kaydeder ve
    kaydedilen dosyanın yolunu döndürür.

    Args:
        upload_file: FastAPI'den gelen dosya nesnesi.
        inspection_id: Dosyanın hangi denetime ait olduğunu belirtir.
                       Bu, dosyaları düzenli klasörlerde tutmak için kullanılır.

    Returns:
        Kaydedilen dosyanın veritabanına yazılacak olan göreceli yolu (örn: "uploads/1/abc.jpg").
    """
    try:
        # Her denetim için kendi ID'siyle bir alt klasör oluştur (örn: "uploads/1", "uploads/2")
        inspection_upload_path = os.path.join(UPLOAD_DIRECTORY, str(inspection_id))
        os.makedirs(inspection_upload_path, exist_ok=True)

        # Dosya adının çakışmasını önlemek için rastgele ve benzersiz bir isim oluştur.
        # Örneğin, "my_photo.jpg" -> "b7a8a6f8-a28a-4d7a-8f0a-7e0e7a1b1b1b.jpg"
        file_extension = os.path.splitext(upload_file.filename)[1] # Dosya uzantısını al (örn: ".jpg")
        unique_filename = f"{uuid.uuid4()}{file_extension}"

        # Dosyanın tam kaydedileceği yolu oluştur
        # örn: "uploads/1/b7a8a6f8-a28a-4d7a-8f0a-7e0e7a1b1b1b.jpg"
        file_path = os.path.join(inspection_upload_path, unique_filename)

        # Dosyayı disk'e yaz
        with open(file_path, "wb") as buffer:
            shutil.copyfileobj(upload_file.file, buffer)
            
        return file_path
    
    finally:
        # Geçici dosya nesnesini kapat
        upload_file.file.close()