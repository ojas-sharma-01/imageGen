package com.example.demo.service;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.stereotype.Service;

import java.awt.*;
import java.util.ArrayList;

@Slf4j
@Component
public class LayoutService {
    public java.util.List<Integer> getWidthHeight (int totalPizzas, int beverages, int parcels, int breads, int no) {
        java.util.List<Integer> dimensions = new ArrayList<>();
        int width, height;

//        if (beverages == 0 && breads == 0) {
//            if (totalPizzas == 1) width = 230;
//            else if (totalPizzas == 2) width = 280;
//            else width = 310;
//        }
//
//        else {
//            if (totalPizzas == 1) width = 380;
//            else if (totalPizzas == 2) width = 430;
//            else width = 460;
//        }
//
//        if (parcels == 0 && breads == 0) {
//            if (totalPizzas == 1) height = 130;
//            else if (totalPizzas == 2) height = 180;
//            else height = 210;
//        }
//
//        else {
//            if (totalPizzas == 1) height = 330;
//            else if (totalPizzas == 2) height = 380;
//            else height = 410;
//        }

        if (no < 2) {
            width = 300;
            height = 300;
        }
        else if (no < 4) {
            width = 600;
            height = 300;
        }
        else if (no < 6) {
            width = 600;
            height = 450;
        }
        else {
            width = 700;
            height = 500;
        }

        dimensions.add(width);
        dimensions.add(height);

        return dimensions;
    }
}
