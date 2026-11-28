
package soa.controller;

import java.io.IOException;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.google.zxing.WriterException;

import soa.service.QrCodeService;

@RestController
@RequestMapping("/certificates")
@CrossOrigin
public class QrCodeController {

    @Autowired
    private QrCodeService qrCodeService;

    @GetMapping(
        value = "/{certificateNumber}/qrcode",
        produces = MediaType.IMAGE_PNG_VALUE
    )
    public ResponseEntity<byte[]> generateQrCode(
            @PathVariable String certificateNumber) {

        try {
            byte[] qrCode = qrCodeService.generateQrCode(certificateNumber);

            return ResponseEntity.ok()
                    .contentType(MediaType.IMAGE_PNG)
                    .body(qrCode);

        } catch (WriterException | IOException e) {
            return ResponseEntity.internalServerError().build();
        }
    }
}
