PROJE-2: Akıllı Şehir Trafik İzleme ve Analiz Sistemi
Bu proje, BLM3522 - Bulut Bilişim ve Uygulamaları  dersi kapsamında geliştirilen, uçtan uca bir IoT Telemetry Pipeline uygulamasıdır. Ankara ilindeki trafik sensör verilerinin gerçek zamanlı olarak simüle edilmesi, bulut platformuna güvenli aktarımı ve NoSQL tabanlı depolanmasını kapsar.

👨‍💻 Geliştirici Bilgileri

Ad Soyad: Kerim Mert Demir 


Öğrenci No: 23290921 


Bölüm: Bilgisayar Mühendisliği 


Üniversite: Ankara Üniversitesi 

📝 Proje Özeti
Sistem, bir Java simülatörü aracılığıyla üretilen akıllı şehir trafik verilerini (araç sayısı, konum, zaman damgası) MQTT protokolü üzerinden AWS IoT Core servislerine iletir. Gelen veriler, bir kural motoru (Rules Engine) aracılığıyla işlenerek Amazon DynamoDB üzerinde kalıcı hale getirilir.

🛠️ Kullanılan Teknolojiler
Programlama Dili: Java (Simulator & MQTT Client)

Mesajlaşma Protokolü: MQTT (TLS v1.2 Güvenlikli)

Bulut Platformu: AWS (Amazon Web Services)

Servisler: * AWS IoT Core (Broker & Rules Engine)

Amazon DynamoDB (NoSQL Database)

AWS IAM (Identity and Access Management)

🏗️ Sistem Mimarisi
Proje mimarisi şu ana aşamalardan oluşmaktadır:

Veri Üretimi: Java tabanlı simülatör ile JSON formatında telemetri verisi üretilir.

Güvenli İletişim: X.509 sertifikaları kullanılarak veriler şifreli bir şekilde AWS'ye gönderilir.

Kural Motoru: IoT Core üzerinde SQL tabanlı kural ile veriler filtrelenir.

Depolama: DynamoDBv2 aksiyonu ile veriler veritabanı sütunlarına ayrıştırılarak kaydedilir.

🚀 Nasıl Çalıştırılır?
src/main/resources klasörü altına AWS'den alınan sertifika dosyalarını ekleyin.

Java projesini Eclipse veya tercih ettiğiniz bir IDE üzerinde çalıştırın.

AWS Console üzerinden DynamoDB tablosuna gelen verileri kontrol edin.
