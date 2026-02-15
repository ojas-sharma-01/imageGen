package com.example.demo.service;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.*;
import org.springframework.stereotype.Component;

import javax.imageio.ImageIO;
import java.awt.*;

import java.awt.Graphics2D;
import java.awt.image.BufferedImage;

import java.io.*;
import java.util.ArrayList;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

@Slf4j
@Component
public class ImageService {
//    @Autowired
//    LayoutService layoutService;
    private final LayoutService layoutService;
    private final ImageFetchService imageFetchService;

    public ImageService(ImageFetchService imageFetchService, LayoutService layoutService) {
        this.imageFetchService = imageFetchService;
        this.layoutService = layoutService;
    }

    public void drawStack(
            Graphics2D g,
            java.util.List<BufferedImage> images,
            Point anchor,
            int dx,
            int dy
    ) {
        int maxVisible = Math.min(3, images.size());

        for (int i = 0; i < maxVisible; i++) {
            BufferedImage img = images.get(i);

            int x = anchor.x - img.getWidth() / 2 + i * dx;
            int y = anchor.y - img.getHeight() / 2 + i * dy;

            g.drawImage(img, x, y, null);
        }
    }

    public java.util.List<BufferedImage> getFormattedImages (int length, String[] urls, int maxw, int maxh)
            throws IOException {
        java.util.List<BufferedImage> images = new ArrayList<>();

        for (int i=0 ; i<length ; i++) {
            byte[] original = imageFetchService.downloadImage(urls[i]);
            if (original == null) continue;

            byte[] result = imageFetchService.removeBackgroundFromImageBytes(original);

            ByteArrayInputStream bais = new ByteArrayInputStream(result);

            BufferedImage img = ImageIO.read(bais);
            BufferedImage normalizedWithShadow = ImageUtils.loadAndNormalizefromBuffered(img, maxw, maxh);

            images.add(normalizedWithShadow);
        }

        return images;
    }

    public void drawRowAlignedLayoutWithHero5(
            Graphics2D g,
            java.util.List<BufferedImage> images,
            int canvasW,
            int canvasH
    ) {
        int n = images.size();
        if (n == 0) return;

        // Tuning knobs
        int MARGIN = Math.min(canvasW, canvasH) / 12; // outer padding
        int GAP = Math.min(canvasW, canvasH) / 100;   // space between items

        // ---- Special case: 5 images -> 1 hero in absolute center, 2 top, 2 bottom ----
        if (n == 5) {
            BufferedImage hero = images.get(0);
            BufferedImage t1 = images.get(1);
            BufferedImage t2 = images.get(2);
            BufferedImage b1 = images.get(3);
            BufferedImage b2 = images.get(4);

            // Heights per zone
            int topRowH = Math.max(t1.getHeight(), t2.getHeight());
            int heroH = hero.getHeight();
            int bottomRowH = Math.max(b1.getHeight(), b2.getHeight());

            // Total vertical used (with gaps)
            int totalH = topRowH + GAP + heroH + GAP + bottomRowH;

            // Start Y so the whole block is vertically centered
            int startY = (canvasH - totalH) / 2;

            // ---- Top row (aligned) ----
            int topRowCenterY = startY + topRowH / 2;
            int topRowW = t1.getWidth() + GAP + t2.getWidth();
            int topStartX = (canvasW - topRowW) / 2;

            g.drawImage(t1, topStartX, topRowCenterY - t1.getHeight() / 2, null);
            g.drawImage(t2, topStartX + t1.getWidth() + GAP, topRowCenterY - t2.getHeight() / 2, null);

            // ---- Hero (absolute center of the canvas block) ----
            int heroCenterY = startY + topRowH + GAP + heroH / 2;
            int hx = (canvasW - hero.getWidth()) / 2;
            int hy = heroCenterY - hero.getHeight() / 2;
            g.drawImage(hero, hx, hy, null);

            // ---- Bottom row (aligned) ----
            int bottomRowCenterY = startY + topRowH + GAP + heroH + GAP + bottomRowH / 2;
            int bottomRowW = b1.getWidth() + GAP + b2.getWidth();
            int bottomStartX = (canvasW - bottomRowW) / 2;

            g.drawImage(b1, bottomStartX, bottomRowCenterY - b1.getHeight() / 2, null);
            g.drawImage(b2, bottomStartX + b1.getWidth() + GAP, bottomRowCenterY - b2.getHeight() / 2, null);

            return;
        }

        // ---- General case: row-based, center-aligned layout for any N ----

        // Decide columns (simple heuristic)
        int cols;
        if (n == 1) cols = 1;
        else if (n == 2) cols = 2;
        else if (n == 3) cols = 2;   // rows: 2 + 1
        else if (n == 4) cols = 2;   // 2 + 2
        else cols = (int) Math.ceil(Math.sqrt(n));

        // Split images into rows
        java.util.List<java.util.List<BufferedImage>> rows = new java.util.ArrayList<>();
        for (int i = 0; i < n; ) {
            int take = Math.min(cols, n - i);
            java.util.List<BufferedImage> row = new java.util.ArrayList<>();
            for (int k = 0; k < take; k++) row.add(images.get(i + k));
            rows.add(row);
            i += take;
        }

        // Compute max height per row and total height
        int[] rowHeights = new int[rows.size()];
        int totalH = 0;
        for (int r = 0; r < rows.size(); r++) {
            int maxH = 0;
            for (BufferedImage img : rows.get(r)) {
                maxH = Math.max(maxH, img.getHeight());
            }
            rowHeights[r] = maxH;
            totalH += maxH;
        }
        totalH += GAP * (rows.size() - 1);

        // Start Y so the whole block is vertically centered
        int yCursor = (canvasH - totalH) / 2;

        // Draw each row
        for (int r = 0; r < rows.size(); r++) {
            java.util.List<BufferedImage> row = rows.get(r);
            int rowH = rowHeights[r];

            // Compute total width of this row
            int rowW = 0;
            for (BufferedImage img : row) rowW += img.getWidth();
            rowW += GAP * (row.size() - 1);

            // Start X so row is horizontally centered
            int xCursor = (canvasW - rowW) / 2;

            // Shared vertical center for this row
            int rowCenterY = yCursor + rowH / 2;

            // Draw images in the row (aligned)
            for (BufferedImage img : row) {
                int x = xCursor;
                int y = rowCenterY - img.getHeight() / 2;
                g.drawImage(img, x, y, null);
                xCursor += img.getWidth() + GAP;
            }

            yCursor += rowH + GAP;
        }
    }


    public ResponseEntity<byte[]> getImage(
            String[] largePizzaUrls,
            String[] mediumPizzaUrls,
            String[] regularPizzaUrls,
            String[] beverageUrls,
            String[] parcelUrls,
            String[] breadUrls
    ) throws Exception  {
        log.info("Image Processing Service started");

        Point CENTER, TOP_RIGHT, BOTTOM_RIGHT, BOTTOM_LEFT;
        int numberOfLargePizzas, numberOfMediumPizzas, numberOfRegularPizzas,
                numberOfParcels, numberOfBreads, numberOfBeverages;

        if (largePizzaUrls == null) numberOfLargePizzas = 0;
        else numberOfLargePizzas = largePizzaUrls.length;
        if (mediumPizzaUrls == null) numberOfMediumPizzas = 0;
        else numberOfMediumPizzas = mediumPizzaUrls.length;
        if (regularPizzaUrls == null) numberOfRegularPizzas = 0;
        else numberOfRegularPizzas = regularPizzaUrls.length;
        if (parcelUrls == null) numberOfParcels = 0;
        else numberOfParcels = parcelUrls.length;
        if (breadUrls == null) numberOfBreads = 0;
        else numberOfBreads = breadUrls.length;
        if (beverageUrls == null) numberOfBeverages = 0;
        else numberOfBeverages = beverageUrls.length;

        int totalPizzas = numberOfLargePizzas + numberOfMediumPizzas + numberOfRegularPizzas;
        int total = totalPizzas + numberOfBeverages + numberOfBreads + numberOfParcels;

//        java.util.List<Point> points =
//                layoutService.getCoordinates(totalPizzas, numberOfParcels, numberOfBreads, numberOfBeverages);
//        CENTER = points.get(0);
//        TOP_RIGHT = points.get(1);
//        BOTTOM_RIGHT = points.get(2);
//        BOTTOM_LEFT = points.get(3);

        java.util.List<Integer> dimensions =
                layoutService.getWidthHeight(totalPizzas, numberOfBeverages, numberOfParcels,
                numberOfBreads, total);

        int width = dimensions.get(0);
        int height = dimensions.get(1);

        BufferedImage merged = new BufferedImage(width, height, BufferedImage.TYPE_INT_ARGB);

        Graphics2D g = merged.createGraphics();

        Color edge = new Color(255, 209, 220);
        Color center = new Color(255, 245, 247);

        g.setRenderingHint(RenderingHints.KEY_INTERPOLATION,
                RenderingHints.VALUE_INTERPOLATION_BICUBIC);
        g.setRenderingHint(RenderingHints.KEY_RENDERING,
                RenderingHints.VALUE_RENDER_QUALITY);
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_ALPHA_INTERPOLATION,
                RenderingHints.VALUE_ALPHA_INTERPOLATION_QUALITY);

        RadialGradientPaint radial = new RadialGradientPaint(
                new Point(width / 4, height / 4),
                Math.max(width, height),
                new float[]{0f, 1f},
                new Color[]{center, edge}
        );

        g.setPaint(radial);
        g.fillRect(0, 0, width, height);

        ExecutorService executor = Executors.newFixedThreadPool(5);

        CompletableFuture<java.util.List<BufferedImage>> t1 = CompletableFuture.supplyAsync(
                () -> {
                    try {
                        return getFormattedImages(numberOfLargePizzas, largePizzaUrls, 320, 320);
                    } catch (IOException e) {
                        throw new RuntimeException(e);
                    }
                }, executor);

        CompletableFuture<java.util.List<BufferedImage>> t2 = CompletableFuture.supplyAsync(
                () -> {
                    try {
                        return getFormattedImages(numberOfMediumPizzas, mediumPizzaUrls, 300, 300);
                    } catch (IOException e) {
                        throw new RuntimeException(e);
                    }
                }, executor);

        CompletableFuture<java.util.List<BufferedImage>> t3 = CompletableFuture.supplyAsync(
                () -> {
                    try {
                        return getFormattedImages(numberOfRegularPizzas, regularPizzaUrls, 270, 270);
                    } catch (IOException e) {
                        throw new RuntimeException(e);
                    }
                }, executor);

        CompletableFuture<java.util.List<BufferedImage>> t4 = CompletableFuture.supplyAsync(
                () -> {
                    try {
                        return getFormattedImages(numberOfParcels, parcelUrls, 160, 160);
                    } catch (IOException e) {
                        throw new RuntimeException(e);
                    }
                }, executor);

        CompletableFuture<java.util.List<BufferedImage>> t5 = CompletableFuture.supplyAsync(
                () -> {
                    try {
                        return getFormattedImages(numberOfBreads, breadUrls, 200, 200);
                    } catch (IOException e) {
                        throw new RuntimeException(e);
                    }
                }, executor);

        CompletableFuture<java.util.List<BufferedImage>> t6 = CompletableFuture.supplyAsync(
                () -> {
                    try {
                        return getFormattedImages(numberOfBeverages, beverageUrls, 200, 200);
                    } catch (IOException e) {
                        throw new RuntimeException(e);
                    }
                }, executor);

        log.info("Reading images");

        CompletableFuture.allOf(t1, t2, t3, t4, t5, t6).join();

        java.util.List<BufferedImage> large_pizzas = t1.join();
        java.util.List<BufferedImage> medium_pizzas = t2.join();
        java.util.List<BufferedImage> regular_pizzas = t3.join();
        java.util.List<BufferedImage> parcels = t4.join();
        java.util.List<BufferedImage> breads = t5.join();
        java.util.List<BufferedImage> drinks = t6.join();

        java.util.List<BufferedImage> allImages = new ArrayList<>();
        allImages.addAll(large_pizzas);
        allImages.addAll(medium_pizzas);
        allImages.addAll(regular_pizzas);
        allImages.addAll(drinks);
        allImages.addAll(breads);
        allImages.addAll(parcels);


        log.info("All images read successfully");

//        drawStack(g, large_pizzas, CENTER, 60, 60);
//        drawStack(g, medium_pizzas,
//                new Point(CENTER.x + 60 * numberOfLargePizzas,
//                        CENTER.y + 60 * numberOfLargePizzas), 60, 60);
//        drawStack(g, regular_pizzas,
//                new Point(CENTER.x + 60 * (numberOfLargePizzas + numberOfMediumPizzas),
//                        CENTER.y + 60 * (numberOfLargePizzas + numberOfMediumPizzas)), 60, 60);
//        drawStack(g, drinks, TOP_RIGHT, 30, 30);
//        drawStack(g, breads, BOTTOM_RIGHT, 30, 30);
//        drawStack(g, parcels, BOTTOM_LEFT, 30, 30);

        drawRowAlignedLayoutWithHero5(g, allImages, width, height);

        log.info("Image processed successfully");

        g.dispose();

        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        ImageIO.write(merged, "png", baos);

        byte[] res = baos.toByteArray();

        log.info("Sending Image");

        return ResponseEntity.ok()
                .contentType(MediaType.IMAGE_PNG)
                .body(res);
    }
}
