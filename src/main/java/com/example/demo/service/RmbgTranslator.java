package com.example.demo.service;

import ai.djl.modality.cv.Image;
import ai.djl.ndarray.NDArray;
import ai.djl.ndarray.NDList;
import ai.djl.ndarray.NDManager;
import ai.djl.translate.Translator;
import ai.djl.translate.TranslatorContext;

import java.awt.image.BufferedImage;

public class RmbgTranslator {

//    @Override
//    public NDList processInput(TranslatorContext ctx, Image input) {
//        // Get BufferedImage safely
//        BufferedImage bi = (BufferedImage) input.getWrappedImage();
//
//        int w = bi.getWidth();
//        int h = bi.getHeight();
//
//        // Model usually expects CHW float32 in [0,1]
//        float[] data = new float[3 * h * w];
//
//        int idxR = 0;
//        int idxG = h * w;
//        int idxB = 2 * h * w;
//
//        for (int y = 0; y < h; y++) {
//            for (int x = 0; x < w; x++) {
//                int rgb = bi.getRGB(x, y);
//
//                int r = (rgb >> 16) & 0xFF;
//                int g = (rgb >> 8) & 0xFF;
//                int b = rgb & 0xFF;
//
//                // normalize to [0,1]
//                data[idxR++] = r / 255.0f;
//                data[idxG++] = g / 255.0f;
//                data[idxB++] = b / 255.0f;
//            }
//        }
//
//        NDManager manager = ctx.getNDManager();
//
//        // Shape: [1, 3, H, W]
//        NDArray array = manager.create(data, new long[]{1, 3, h, w});
//
//        return new NDList(array);
//    }
//
//    @Override
//    public float[][] processOutput(TranslatorContext ctx, NDList list) {
//        NDArray out = list.singletonOrThrow();
//
//        float[] flat = out.toFloatArray();
//        long[] shape = out.getShape().getShape(); // e.g. [1, H, W] or [H, W]
//
//        int h, w;
//        if (shape.length == 3) {
//            h = (int) shape[1];
//            w = (int) shape[2];
//        } else {
//            h = (int) shape[0];
//            w = (int) shape[1];
//        }
//
//        float[][] mask = new float[h][w];
//
//        int idx = 0;
//        for (int y = 0; y < h; y++) {
//            for (int x = 0; x < w; x++) {
//                mask[y][x] = flat[idx++];
//            }
//        }
//
//        return mask;
//    }
}
