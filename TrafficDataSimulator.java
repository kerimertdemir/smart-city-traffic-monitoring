package com.iot.traffic.simulator;

import org.eclipse.paho.client.mqttv3.*;
import com.google.gson.JsonObject;
import org.bouncycastle.openssl.PEMParser;
import org.bouncycastle.openssl.PEMKeyPair;
import org.bouncycastle.openssl.jcajce.JcaPEMKeyConverter;
import org.bouncycastle.asn1.pkcs.PrivateKeyInfo;
import java.security.*;
import java.security.cert.*;
import java.security.cert.Certificate;
import java.io.*;
import java.util.Random;
import javax.net.ssl.*;

public class TrafficDataSimulator {

    private static final String AWS_IOT_ENDPOINT = "ssl://a2hva0xatfqa10-ats.iot.eu-north-1.amazonaws.com:8883";
    private static final String CLIENT_ID = "SmartCity_TrafficSensor_ANK_01";
    private static final String MQTT_TOPIC = "city/ankara/traffic/sensors/01";

    public static void main(String[] args) {
        try {
            SSLSocketFactory socketFactory = getSocketFactory(
                "src/main/resources/certs/certificate.pem.crt", 
                "src/main/resources/certs/private.pem.key", 
                "src/main/resources/certs/AmazonRootCA1.pem"
            );

            MqttClient client = new MqttClient(AWS_IOT_ENDPOINT, CLIENT_ID);
            MqttConnectOptions options = new MqttConnectOptions();
            options.setSocketFactory(socketFactory);

            client.connect(options);
            System.out.println("[SUCCESS] Bağlantı sağlandı, veri gönderiliyor...");

            Random random = new Random();
            while (true) {
                JsonObject data = new JsonObject();
                data.addProperty("sensorId", CLIENT_ID);
                data.addProperty("vehicleCount", random.nextInt(50));
                data.addProperty("location", "Kizilay");
                data.addProperty("timestamp", System.currentTimeMillis());

                MqttMessage message = new MqttMessage(data.toString().getBytes());
                client.publish(MQTT_TOPIC, message);

                System.out.println("[SENT] " + data.toString());
                Thread.sleep(5000);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private static SSLSocketFactory getSocketFactory(String certFile, String keyFile, String caFile) throws Exception {
        Security.addProvider(new org.bouncycastle.jce.provider.BouncyCastleProvider());
        CertificateFactory cf = CertificateFactory.getInstance("X.509");
        
        Certificate ca = cf.generateCertificate(new FileInputStream(caFile));
        Certificate cert = cf.generateCertificate(new FileInputStream(certFile));
        
        try (PEMParser pemParser = new PEMParser(new InputStreamReader(new FileInputStream(keyFile)))) {
            Object object = pemParser.readObject();
            JcaPEMKeyConverter converter = new JcaPEMKeyConverter().setProvider("BC");
            
            PrivateKey privateKey;
            if (object instanceof PEMKeyPair) {
                privateKey = converter.getPrivateKey(((PEMKeyPair) object).getPrivateKeyInfo());
            } else if (object instanceof PrivateKeyInfo) {
                privateKey = converter.getPrivateKey((PrivateKeyInfo) object);
            } else {
                throw new RuntimeException("Anahtar formatı desteklenmiyor: " + object.getClass().getName());
            }

            // KeyStore kurulumu
            KeyStore ks = KeyStore.getInstance(KeyStore.getDefaultType());
            ks.load(null, null);
            ks.setCertificateEntry("ca", ca);
            ks.setCertificateEntry("cert", cert);
            
            // Hata Düzeltildi: Parola (password) eklendi
            char[] password = "password".toCharArray();
            ks.setKeyEntry("key", privateKey, password, new Certificate[]{cert});

            TrustManagerFactory tmf = TrustManagerFactory.getInstance(TrustManagerFactory.getDefaultAlgorithm());
            tmf.init(ks);

            KeyManagerFactory kmf = KeyManagerFactory.getInstance(KeyManagerFactory.getDefaultAlgorithm());
            kmf.init(ks, password); // KeyManagerFactory de parolayı bilmeli

            SSLContext sslContext = SSLContext.getInstance("TLSv1.2");
            sslContext.init(kmf.getKeyManagers(), tmf.getTrustManagers(), null);
            return sslContext.getSocketFactory();
        }
    }
}