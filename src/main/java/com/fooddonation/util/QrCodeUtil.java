package com.fooddonation.util;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.lang.reflect.Method;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.SecureRandom;
import java.util.Locale;

import javax.imageio.ImageIO;

public final class QrCodeUtil {
    private static final SecureRandom RANDOM = new SecureRandom();
    private static final char[] TOKEN_CHARS = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789".toCharArray();

    private QrCodeUtil() {
    }

    public static String generateToken() {
        StringBuilder sb = new StringBuilder("FWDR-");
        for (int group = 0; group < 4; group++) {
            if (group > 0) {
                sb.append('-');
            }
            for (int i = 0; i < 4; i++) {
                sb.append(TOKEN_CHARS[RANDOM.nextInt(TOKEN_CHARS.length)]);
            }
        }
        return sb.toString();
    }

    public static boolean matches(String entered, String expected) {
        return normalize(entered).equals(normalize(expected));
    }

    public static Path saveQrImage(String content, Path file) throws AppException {
        try {
            Files.createDirectories(file.toAbsolutePath().getParent());
            BufferedImage image = generateImage(content, 320);
            ImageIO.write(image, "png", file.toFile());
            return file;
        } catch (Exception ex) {
            throw new AppException("Could not generate QR image: " + ex.getMessage(), ex);
        }
    }

    public static String scanImage(Path file) throws AppException {
        try {
            BufferedImage image = ImageIO.read(file.toFile());
            if (image == null) {
                throw new AppException("Selected file is not a readable image.");
            }
            Class<?> sourceClass = Class.forName("com.google.zxing.client.j2se.BufferedImageLuminanceSource");
            Class<?> luminanceClass = Class.forName("com.google.zxing.LuminanceSource");
            Class<?> binarizerClass = Class.forName("com.google.zxing.Binarizer");
            Class<?> hybridClass = Class.forName("com.google.zxing.common.HybridBinarizer");
            Class<?> bitmapClass = Class.forName("com.google.zxing.BinaryBitmap");
            Object source = sourceClass.getConstructor(BufferedImage.class).newInstance(image);
            Object binarizer = hybridClass.getConstructor(luminanceClass).newInstance(source);
            Object bitmap = bitmapClass.getConstructor(binarizerClass).newInstance(binarizer);
            Object reader = Class.forName("com.google.zxing.MultiFormatReader")
                    .getDeclaredConstructor()
                    .newInstance();
            Object result = reader.getClass().getMethod("decode", bitmapClass).invoke(reader, bitmap);
            return String.valueOf(result.getClass().getMethod("getText").invoke(result));
        } catch (AppException ex) {
            throw ex;
        } catch (ReflectiveOperationException ex) {
            throw new AppException("QR scanning requires ZXing core and javase jars on the runtime classpath.");
        } catch (Exception ex) {
            throw new AppException("Could not scan QR image: " + ex.getMessage(), ex);
        }
    }

    public static BufferedImage generateImage(String content, int size) {
        BufferedImage zxing = tryZxing(content, size);
        if (zxing != null) {
            return zxing;
        }
        return fallbackMatrix(content, size);
    }

    private static BufferedImage tryZxing(String content, int size) {
        try {
            Class<?> formatClass = Class.forName("com.google.zxing.BarcodeFormat");
            Object qrFormat = Enum.valueOf(formatClass.asSubclass(Enum.class), "QR_CODE");
            Object writer = Class.forName("com.google.zxing.MultiFormatWriter")
                    .getDeclaredConstructor()
                    .newInstance();
            Method encode = writer.getClass().getMethod("encode", String.class, formatClass, int.class, int.class);
            Object matrix = encode.invoke(writer, content, qrFormat, size, size);
            Method getWidth = matrix.getClass().getMethod("getWidth");
            Method getHeight = matrix.getClass().getMethod("getHeight");
            Method get = matrix.getClass().getMethod("get", int.class, int.class);
            int width = (Integer) getWidth.invoke(matrix);
            int height = (Integer) getHeight.invoke(matrix);
            BufferedImage image = new BufferedImage(width, height, BufferedImage.TYPE_INT_RGB);
            for (int y = 0; y < height; y++) {
                for (int x = 0; x < width; x++) {
                    boolean black = (Boolean) get.invoke(matrix, x, y);
                    image.setRGB(x, y, black ? Color.BLACK.getRGB() : Color.WHITE.getRGB());
                }
            }
            return image;
        } catch (ReflectiveOperationException | RuntimeException ignored) {
            return null;
        }
    }

    private static BufferedImage fallbackMatrix(String content, int size) {
        int captionHeight = 56;
        BufferedImage image = new BufferedImage(size, size + captionHeight, BufferedImage.TYPE_INT_RGB);
        Graphics2D g = image.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setColor(Color.WHITE);
        g.fillRect(0, 0, image.getWidth(), image.getHeight());
        int cells = 33;
        int quiet = 4;
        int cell = (size - quiet * 2) / cells;
        int left = (size - cell * cells) / 2;
        int hash = content == null ? 0 : content.hashCode();
        for (int y = 0; y < cells; y++) {
            for (int x = 0; x < cells; x++) {
                boolean finder = drawFinder(g, left, quiet, cell, x, y, 0, 0)
                        || drawFinder(g, left, quiet, cell, x, y, cells - 7, 0)
                        || drawFinder(g, left, quiet, cell, x, y, 0, cells - 7);
                if (finder) {
                    continue;
                }
                int bit = Integer.rotateLeft(hash ^ (x * 31) ^ (y * 73), (x + y) % 31);
                if ((bit & 3) == 0 || ((x * y + hash) & 11) == 3) {
                    g.setColor(Color.BLACK);
                    g.fillRect(left + x * cell, quiet + y * cell, cell, cell);
                }
            }
        }
        g.setStroke(new BasicStroke(2f));
        g.setColor(Color.BLACK);
        g.drawRect(left, quiet, cell * cells, cell * cells);
        g.setFont(new Font(Font.MONOSPACED, Font.BOLD, 15));
        g.drawString(normalize(content), 18, size + 33);
        g.dispose();
        return image;
    }

    private static boolean drawFinder(Graphics2D g, int left, int top, int cell, int x, int y, int fx, int fy) {
        if (x < fx || x >= fx + 7 || y < fy || y >= fy + 7) {
            return false;
        }
        int localX = x - fx;
        int localY = y - fy;
        boolean border = localX == 0 || localX == 6 || localY == 0 || localY == 6;
        boolean center = localX >= 2 && localX <= 4 && localY >= 2 && localY <= 4;
        g.setColor(border || center ? Color.BLACK : Color.WHITE);
        g.fillRect(left + x * cell, top + y * cell, cell, cell);
        return true;
    }

    private static String normalize(String value) {
        return value == null ? "" : value.trim().toUpperCase(Locale.ROOT).replace(" ", "");
    }
}
