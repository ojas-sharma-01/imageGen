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

        java.util.List<Point> points =
                layoutService.getCoordinates(totalPizzas, numberOfParcels, numberOfBreads, numberOfBeverages);
        CENTER = points.get(0);
        TOP_RIGHT = points.get(1);
        BOTTOM_RIGHT = points.get(2);
        BOTTOM_LEFT = points.get(3);

        java.util.List<Integer> dimensions =
                layoutService.getWidthHeight(totalPizzas, numberOfBeverages, numberOfParcels,
                numberOfBreads);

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
                        return getFormattedImages(numberOfMediumPizzas, mediumPizzaUrls, 270, 270);
                    } catch (IOException e) {
                        throw new RuntimeException(e);
                    }
                }, executor);

        CompletableFuture<java.util.List<BufferedImage>> t3 = CompletableFuture.supplyAsync(
                () -> {
                    try {
                        return getFormattedImages(numberOfRegularPizzas, regularPizzaUrls, 220, 220);
                    } catch (IOException e) {
                        throw new RuntimeException(e);
                    }
                }, executor);

        CompletableFuture<java.util.List<BufferedImage>> t4 = CompletableFuture.supplyAsync(
                () -> {
                    try {
                        return getFormattedImages(numberOfParcels, parcelUrls, 130, 130);
                    } catch (IOException e) {
                        throw new RuntimeException(e);
                    }
                }, executor);

        CompletableFuture<java.util.List<BufferedImage>> t5 = CompletableFuture.supplyAsync(
                () -> {
                    try {
                        return getFormattedImages(numberOfBreads, breadUrls, 160, 160);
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

        log.info("All images read successfully");

        drawStack(g, large_pizzas, CENTER, 60, 60);
        drawStack(g, medium_pizzas,
                new Point(CENTER.x + 60 * numberOfLargePizzas,
                        CENTER.y + 60 * numberOfLargePizzas), 60, 60);
        drawStack(g, regular_pizzas,
                new Point(CENTER.x + 60 * (numberOfLargePizzas + numberOfMediumPizzas),
                        CENTER.y + 60 * (numberOfLargePizzas + numberOfMediumPizzas)), 60, 60);
        drawStack(g, drinks, TOP_RIGHT, 30, 30);
        drawStack(g, breads, BOTTOM_RIGHT, 30, 30);
        drawStack(g, parcels, BOTTOM_LEFT, 30, 30);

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
