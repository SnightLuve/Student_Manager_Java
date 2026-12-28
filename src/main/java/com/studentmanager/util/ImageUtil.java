package com.studentmanager.util;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.geom.AffineTransform;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.Iterator;
import javax.imageio.ImageIO;
import javax.imageio.ImageReadParam;
import javax.imageio.ImageReader;
import javax.imageio.stream.ImageInputStream;

/** Đọc ảnh người dùng chọn và thu nhỏ trước khi lưu vào CSDL. */
public final class ImageUtil {

    private static final int MAX_WIDTH = 480;
    private static final int MAX_HEIGHT = 640;
    private static final long MAX_FILE_MB = 20;
    private static final int EXIF_ORIENTATION = 0x0112;

    private ImageUtil() {
    }

    /**
     * Đọc file ảnh JPG hoặc PNG, thu nhỏ vừa khung 480 x 640 và nén lại thành JPG.
     *
     * @throws IOException nếu file không dùng được, thông báo viết sẵn để hiện cho người dùng
     */
    public static byte[] readPhoto(File file) throws IOException {
        if (!file.isFile()) {
            throw new IOException("Không tìm thấy file này.");
        }
        if (file.length() > MAX_FILE_MB * 1024 * 1024) {
            throw new IOException("Ảnh quá lớn, hãy chọn file không quá " + MAX_FILE_MB + " MB.");
        }
        byte[] data = Files.readAllBytes(file.toPath());
        BufferedImage image;
        try {
            image = decode(data);
        } catch (IOException | RuntimeException e) {   // file hỏng có thể làm bộ đọc ảnh ném cả hai loại
            throw new IOException("Không đọc được ảnh, file có thể đã hỏng.", e);
        }
        if (image == null) {
            throw new IOException("File này không phải ảnh JPG hoặc PNG.");
        }
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        ImageIO.write(resize(image, orientation(data)), "jpg", out);
        return out.toByteArray();
    }

    /** @return null nếu không phải ảnh JPG, PNG */
    private static BufferedImage decode(byte[] data) throws IOException {
        try (ImageInputStream in = ImageIO.createImageInputStream(new ByteArrayInputStream(data))) {
            Iterator<ImageReader> readers = ImageIO.getImageReaders(in);
            if (!readers.hasNext()) {
                return null;
            }
            ImageReader reader = readers.next();
            try {
                String format = reader.getFormatName();
                if (!format.equalsIgnoreCase("jpeg") && !format.equalsIgnoreCase("png")) {
                    return null;
                }
                reader.setInput(in);
                // Ảnh chụp rất lớn thì chỉ đọc cách điểm, để không tốn bộ nhớ
                int step = Math.max(1, Math.min(reader.getWidth(0), reader.getHeight(0)) / (2 * MAX_HEIGHT));
                ImageReadParam param = reader.getDefaultReadParam();
                param.setSourceSubsampling(step, step, 0, 0);
                return reader.read(0, param);
            } finally {
                reader.dispose();
            }
        }
    }

    /** Xoay đúng chiều, thu nhỏ (không phóng to) và đặt lên nền trắng vì JPG không có phần trong suốt. */
    private static BufferedImage resize(BufferedImage image, int orientation) {
        int quarterTurns = switch (orientation) {
            case 6 -> 1;
            case 3 -> 2;
            case 8 -> 3;
            default -> 0;
        };
        boolean sideways = quarterTurns % 2 == 1;
        int width = sideways ? image.getHeight() : image.getWidth();
        int height = sideways ? image.getWidth() : image.getHeight();
        double scale = Math.min(1, Math.min((double) MAX_WIDTH / width, (double) MAX_HEIGHT / height));
        int newWidth = Math.max(1, (int) Math.round(width * scale));
        int newHeight = Math.max(1, (int) Math.round(height * scale));

        BufferedImage result = new BufferedImage(newWidth, newHeight, BufferedImage.TYPE_INT_RGB);
        Graphics2D g = result.createGraphics();
        g.setColor(Color.WHITE);
        g.fillRect(0, 0, newWidth, newHeight);
        g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BICUBIC);
        // Các phép biến đổi áp dụng từ dưới lên: đưa tâm ảnh về gốc, xoay, thu nhỏ, đưa vào giữa khung
        AffineTransform transform = new AffineTransform();
        transform.translate(newWidth / 2.0, newHeight / 2.0);
        transform.scale((double) newWidth / width, (double) newHeight / height);
        transform.quadrantRotate(quarterTurns);
        transform.translate(-image.getWidth() / 2.0, -image.getHeight() / 2.0);
        g.drawImage(image, transform, null);
        g.dispose();
        return result;
    }

    /**
     * Chiều của ảnh JPG ghi trong dữ liệu EXIF. Điện thoại thường lưu ảnh nằm ngang kèm số này
     * (6, 3, 8 là cần xoay phải 90, 180, 270 độ), còn ImageIO thì bỏ qua nó.
     *
     * @return 1 (không cần xoay) nếu ảnh không có thông tin này
     */
    static int orientation(byte[] jpeg) {
        try {
            ByteBuffer buffer = ByteBuffer.wrap(jpeg);
            if (buffer.getShort(0) != (short) 0xFFD8) {
                return 1;
            }
            int position = 2;
            // Mỗi đoạn gồm: 2 byte loại đoạn, 2 byte độ dài, dữ liệu. 0xFFDA là bắt đầu điểm ảnh.
            while (buffer.getShort(position) != (short) 0xFFDA) {
                int length = Short.toUnsignedInt(buffer.getShort(position + 2));
                if (buffer.getShort(position) == (short) 0xFFE1
                        && new String(jpeg, position + 4, 4, StandardCharsets.US_ASCII).equals("Exif")) {
                    return orientationInExif(ByteBuffer.wrap(jpeg, position + 10, length - 8).slice());
                }
                position += 2 + length;
            }
        } catch (IndexOutOfBoundsException e) {
            // Dữ liệu EXIF bị cắt hoặc sai: coi như không cần xoay
        }
        return 1;
    }

    private static int orientationInExif(ByteBuffer exif) {
        exif.order(exif.get(0) == 'I' ? ByteOrder.LITTLE_ENDIAN : ByteOrder.BIG_ENDIAN);
        int directory = exif.getInt(4);
        int count = Short.toUnsignedInt(exif.getShort(directory));
        for (int i = 0; i < count; i++) {
            int entry = directory + 2 + i * 12;
            if (exif.getShort(entry) == EXIF_ORIENTATION) {
                return exif.getShort(entry + 8);
            }
        }
        return 1;
    }
}
