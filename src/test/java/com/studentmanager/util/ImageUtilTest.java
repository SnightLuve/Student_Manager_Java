package com.studentmanager.util;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import javax.imageio.ImageIO;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class ImageUtilTest {

    @TempDir
    Path folder;

    /** Ảnh có nửa trái màu đỏ, nửa phải màu xanh. */
    private static byte[] image(int width, int height, String format) throws IOException {
        BufferedImage image = new BufferedImage(width, height, BufferedImage.TYPE_INT_RGB);
        Graphics2D g = image.createGraphics();
        g.setColor(Color.RED);
        g.fillRect(0, 0, width / 2, height);
        g.setColor(Color.BLUE);
        g.fillRect(width / 2, 0, width - width / 2, height);
        g.dispose();
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        ImageIO.write(image, format, out);
        return out.toByteArray();
    }

    /** Chèn đoạn EXIF chỉ có thông tin chiều ảnh vào sau 2 byte đầu của file JPG. */
    private static byte[] withOrientation(byte[] jpeg, int orientation) {
        ByteBuffer exif = ByteBuffer.allocate(36);
        exif.putShort((short) 0xFFE1).putShort((short) 34).put("Exif\0\0".getBytes());
        exif.put("MM".getBytes()).putShort((short) 42).putInt(8);
        exif.putShort((short) 1).putShort((short) 0x0112).putShort((short) 3).putInt(1).putShort((short) orientation);
        return ByteBuffer.allocate(jpeg.length + 36).put(jpeg, 0, 2).put(exif.array())
                .put(jpeg, 2, jpeg.length - 2).array();
    }

    private BufferedImage read(byte[] data) throws IOException {
        Path file = Files.write(folder.resolve("anh"), data);
        return ImageIO.read(new ByteArrayInputStream(ImageUtil.readPhoto(file.toFile())));
    }

    private static boolean isRed(BufferedImage image, int x, int y) {
        Color color = new Color(image.getRGB(x, y));
        return color.getRed() > 200 && color.getBlue() < 60;
    }

    @Test
    void shrinksLargeImagesAndKeepsSmallOnes() throws IOException {
        BufferedImage large = read(image(3000, 4000, "jpg"));
        assertEquals(480, large.getWidth());
        assertEquals(640, large.getHeight());
        BufferedImage small = read(image(100, 50, "png"));
        assertEquals(100, small.getWidth());
        assertEquals(50, small.getHeight());
    }

    @Test
    void rotatesPhonePhotos() throws IOException {
        byte[] jpeg = image(200, 100, "jpg");
        BufferedImage right = read(withOrientation(jpeg, 6));
        assertEquals(100, right.getWidth());
        assertEquals(200, right.getHeight());
        assertTrue(isRed(right, 50, 20) && !isRed(right, 50, 180));
        assertTrue(isRed(read(withOrientation(jpeg, 8)), 50, 180));
        assertTrue(isRed(read(withOrientation(jpeg, 3)), 180, 50));
        assertTrue(isRed(read(jpeg), 20, 50));
    }

    @Test
    void rejectsFilesThatAreNotImages() {
        assertThrows(IOException.class, () -> read("không phải ảnh".getBytes()));
        assertThrows(IOException.class, () -> read(new byte[0]));
        assertThrows(IOException.class, () -> read(Arrays.copyOf(image(200, 100, "png"), 60)));
        assertThrows(IOException.class, () -> ImageUtil.readPhoto(folder.resolve("khong-co.jpg").toFile()));
    }
}
