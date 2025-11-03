# Python'un resmi imajını temel al
FROM python:3.9

# Çalışma dizinini ayarla
WORKDIR /code

# Bağımlılık dosyalarını kopyala
COPY ./requirements.txt /code/requirements.txt

# Bağımlılıkları kur
RUN pip install --no-cache-dir --upgrade -r /code/requirements.txt

# Proje dosyalarını kopyala
COPY ./app /code/app

# Uygulamanın çalışacağı port
EXPOSE 8000

# Uygulamayı başlat
CMD ["uvicorn", "app.main:app", "--host", "0.0.0.0", "--port", "8000"]