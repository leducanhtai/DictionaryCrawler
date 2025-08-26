package org.example;

import java.io.*;
import java.net.URL;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.Base64;

public class FileDownloader {

    public static String downloadFile(String urlOrBase64, String folder, String fileName) {
        try {
            // Tạo thư mục nếu chưa có
            Files.createDirectories(Paths.get(folder));

            String extension = "bin"; // mặc định
            String outputPath;

            if (urlOrBase64.startsWith("http")) {
                // Lấy extension từ URL
                int lastDot = urlOrBase64.lastIndexOf(".");
                if (lastDot != -1 && lastDot < urlOrBase64.length() - 1) {
                    extension = urlOrBase64.substring(lastDot + 1).split("\\?")[0];
                }
            } else if (urlOrBase64.startsWith("data:")) {
                // Lấy extension từ MIME type
                String mimeType = urlOrBase64.substring(5, urlOrBase64.indexOf(";"));
                if (mimeType.contains("/")) {
                    extension = mimeType.split("/")[1];
                }
            } else {
                throw new IllegalArgumentException("Unsupported file source: " + urlOrBase64);
            }

            String fileNameWithExt = fileName + "." + extension;
            outputPath = folder + File.separator + fileNameWithExt;

            if (urlOrBase64.startsWith("http")) {
                try (InputStream in = new URL(urlOrBase64).openStream();
                     OutputStream out = new FileOutputStream(outputPath)) {
                    in.transferTo(out);
                }
            } else if (urlOrBase64.startsWith("data:")) {
                String base64Data = urlOrBase64.split(",")[1];
                byte[] decoded = Base64.getDecoder().decode(base64Data);
                try (OutputStream out = new FileOutputStream(outputPath)) {
                    out.write(decoded);
                }
            }

            return fileNameWithExt; // ✅ chỉ trả về tên file, không kèm đường dẫn
        } catch (Exception e) {
            System.out.println("Download failed: " + urlOrBase64 + " → " + e.getMessage());
            return null;
        }
    }

}
