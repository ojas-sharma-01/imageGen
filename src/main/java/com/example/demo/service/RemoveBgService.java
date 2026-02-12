package com.example.demo.service;

import ai.djl.inference.Predictor;
import ai.djl.modality.cv.Image;
import ai.djl.modality.cv.ImageFactory;
import ai.djl.repository.zoo.Criteria;
import ai.djl.repository.zoo.ZooModel;
import jakarta.annotation.PostConstruct;
import org.springframework.stereotype.Service;

import java.awt.image.BufferedImage;

@Service
public class RemoveBgService {

//    private Predictor<Image, float[][]> predictor;
//
//    @PostConstruct
//    public void init() throws Exception {
//        Criteria<Image, float[][]> criteria = Criteria.builder()
//                .setTypes(Image.class, float[][].class)
//                .optModelUrls("src/main/resources//models/rmbg.onnx")
//                .optTranslator(new RmbgTranslator())
//                .optEngine("OnnxRuntime")
//                .build();
//
//        ZooModel<Image, float[][]> model = criteria.loadModel();
//        predictor = model.newPredictor();
//    }
//
//    public BufferedImage removeBackground(BufferedImage input) throws Exception {
//        // Convert BufferedImage -> DJL Image
//        Image djlImage = ImageFactory.getInstance().fromImage(input);
//
//        // Run model
//        float[][] mask = predictor.predict(djlImage);
//
//        int w = input.getWidth();
//        int h = input.getHeight();
//
//        BufferedImage out = new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB);
//
//        int mh = mask.length;
//        int mw = mask[0].length;
//
//        for (int y = 0; y < h; y++) {
//            for (int x = 0; x < w; x++) {
//                int rgb = input.getRGB(x, y);
//
//                // Map original pixel to mask space
//                float v = mask[y * mh / h][x * mw / w];
//                int alpha = Math.min(255, Math.max(0, (int) (v * 255)));
//
//                int rgba = (alpha << 24) | (rgb & 0x00FFFFFF);
//                out.setRGB(x, y, rgba);
//            }
//        }
//        return out;
//    }
}
