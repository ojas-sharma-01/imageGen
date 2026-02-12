package com.example.demo.service;

import java.awt.*;
import java.awt.image.BufferedImage;
import java.awt.image.ConvolveOp;
import java.awt.image.Kernel;
import java.io.IOException;

public class ImageUtils {
    public static BufferedImage scale(
            BufferedImage src,
            int maxW,
            int maxH
    ) {
        int w = src.getWidth();
        int h = src.getHeight();

        double scale = Math.min((double) maxW / w, (double) maxH / h);

        int newW = (int) (w * scale);
        int newH = (int) (h * scale);

        BufferedImage out = new BufferedImage(
                newW, newH, BufferedImage.TYPE_INT_ARGB
        );

        Graphics2D g = out.createGraphics();
        g.setRenderingHint(
                RenderingHints.KEY_INTERPOLATION,
                RenderingHints.VALUE_INTERPOLATION_BICUBIC
        );
        g.drawImage(src, 0, 0, newW, newH, null);
        g.dispose();

        return out;
    }

    static BufferedImage loadAndNormalizefromBuffered(
            BufferedImage file,
            int maxW,
            int maxH
    ) throws IOException {
        if (file == null) return null;

        BufferedImage normalized = scale(file, maxW, maxH);

        return addDropShadow(normalized);
    }

    public static BufferedImage gaussianBlur(BufferedImage src, int radius) {
        int size = radius * 2 + 1;
        float[] data = new float[size * size];
        float sigma = radius / 3f;
        float sum = 0f;

        for (int y = 0; y < size; y++) {
            for (int x = 0; x < size; x++) {
                int dx = x - radius;
                int dy = y - radius;
                float v = (float) Math.exp(-(dx * dx + dy * dy) / (2 * sigma * sigma));
                data[y * size + x] = v;
                sum += v;
            }
        }

        // normalize
        for (int i = 0; i < data.length; i++) {
            data[i] /= sum;
        }

        Kernel kernel = new Kernel(size, size, data);
        ConvolveOp op = new ConvolveOp(kernel, ConvolveOp.EDGE_NO_OP, null);
        return op.filter(src, null);
    }

    public static BufferedImage addDropShadow(BufferedImage cutout) {

        int shadowOffsetX = 5;  // move shadow right
        int shadowOffsetY = 7;  // move shadow down
        int blurRadius = 10;     // softness of shadow
        float shadowOpacity = 0.4f; // 0.0 - 1.0

        int w = cutout.getWidth();
        int h = cutout.getHeight();

        // Create shadow image (same size, ARGB)
        BufferedImage shadow = new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB);
        Graphics2D gShadow = shadow.createGraphics();

        // Draw the alpha mask as black
        gShadow.drawImage(cutout, 0, 0, null);
        gShadow.setComposite(AlphaComposite.SrcIn);
        gShadow.setColor(Color.BLACK);
        gShadow.fillRect(0, 0, w, h);
        gShadow.dispose();

        // Blur the shadow
        shadow = gaussianBlur(shadow, blurRadius);

        // Create final canvas (a bit bigger to fit shadow)
        BufferedImage result = new BufferedImage(
                w + shadowOffsetX,
                h + shadowOffsetY,
                BufferedImage.TYPE_INT_ARGB
        );

        Graphics2D g = result.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        // Draw shadow with opacity
        g.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, shadowOpacity));
        g.drawImage(shadow, shadowOffsetX, shadowOffsetY, null);

        // Draw original image on top
        g.setComposite(AlphaComposite.SrcOver);
        g.drawImage(cutout, 0, 0, null);

        g.dispose();

        return result;
    }
}
