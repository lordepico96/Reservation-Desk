
package com.reservationdesk.backend.service;

import com.google.zxing.BarcodeFormat;
import com.google.zxing.WriterException;
import com.google.zxing.client.j2se.MatrixToImageWriter;
import com.google.zxing.common.BitMatrix;
import com.google.zxing.qrcode.QRCodeWriter;

import org.springframework.stereotype.Service;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.Base64;

@Service
public class QrService {

    // ==========================================
    // 1. GENERAR IMAGEN QR EN FORMATO PNG
    // ==========================================

    public byte[] generarQr(String codigoQr) {

        if (codigoQr == null || codigoQr.isBlank()) {

            throw new IllegalArgumentException(
                    "El código QR no puede estar vacío");
        }

        try {

            QRCodeWriter escritor = new QRCodeWriter();

            // Generar código QR de 300 x 300 píxeles
            BitMatrix matriz = escritor.encode(
                    codigoQr,
                    BarcodeFormat.QR_CODE,
                    300,
                    300
            );

            // Almacenar temporalmente la imagen
            ByteArrayOutputStream imagen =
                    new ByteArrayOutputStream();

            // Convertir la matriz en una imagen PNG
            MatrixToImageWriter.writeToStream(
                    matriz,
                    "PNG",
                    imagen
            );

            return imagen.toByteArray();

        } catch (WriterException | IOException e) {

            throw new IllegalStateException(
                    "No se pudo generar la imagen QR", e);
        }
    }

    // ==========================================
    // 2. CONVERTIR IMAGEN QR A BASE64
    // ==========================================

    public String generarQrBase64(String codigoQr) {

        byte[] imagen = generarQr(codigoQr);

        return "data:image/png;base64,"
                + Base64.getEncoder()
                        .encodeToString(imagen);
    }
}
