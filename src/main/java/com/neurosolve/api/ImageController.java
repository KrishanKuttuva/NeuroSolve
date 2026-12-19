
package com.neurosolve.api;

import com.neurosolve.ai.VisionService;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.LinkedHashMap;
import java.util.Map;

@RestController
@RequestMapping("/api")
public class ImageController {

    private final VisionService visionService;

    public ImageController(VisionService visionService) {
        this.visionService = visionService;
    }

    @PostMapping(
            value = "/analyze-image",
            consumes = MediaType.MULTIPART_FORM_DATA_VALUE
    )
    public ResponseEntity<Map<String, Object>> analyzeImage(
            @RequestParam("image") MultipartFile image) {

        Map<String, Object> result = new LinkedHashMap<>();

        try {
            if (image == null || image.isEmpty()) {
                return ResponseEntity.badRequest().body(
                        Map.of("error", "Please upload an image.")
                );
            }

            if (image.getSize() > 10 * 1024 * 1024) {
                return ResponseEntity.badRequest().body(
                        Map.of("error", "Image must be smaller than 10 MB.")
                );
            }

            String contentType = image.getContentType();

            if (contentType == null ||
                    !contentType.toLowerCase().startsWith("image/")) {
                return ResponseEntity.badRequest().body(
                        Map.of("error", "Please upload a valid image.")
                );
            }

            String extractedText =
                    visionService.analyzeImage(image.getBytes());

            result.put("success", true);
            result.put("extractedText", extractedText);

            return ResponseEntity.ok(result);

        } catch (Exception exception) {

            result.put("success", false);
            result.put("error", exception.getMessage());

            return ResponseEntity.internalServerError().body(result);
        }
    }
}
