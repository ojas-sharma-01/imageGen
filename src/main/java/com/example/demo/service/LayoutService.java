package com.example.demo.service;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.stereotype.Service;

import java.awt.*;
import java.util.ArrayList;

@Slf4j
@Component
public class LayoutService {
    public java.util.List<Point> getCoordinates(int pizzas, int parcels, int breads, int beverages){
        java.util.List<Point> points = new ArrayList<>();
        Point CENTER, TOP_RIGHT, BOTTOM_RIGHT, BOTTOM_LEFT;

        if (pizzas == 1) {
            CENTER = new Point(130, 80);
            TOP_RIGHT = new Point(300, 100);
            if (parcels == 0) BOTTOM_RIGHT = new Point(160, 190);
            else BOTTOM_RIGHT = new Point(280, 190);
            if (breads == 0) BOTTOM_LEFT = new Point(200, 240);
            else BOTTOM_LEFT = new Point(100, 240);
        } else if (pizzas == 2) {
            CENTER = new Point(130, 80);
            TOP_RIGHT = new Point(330, 120);
            if (parcels == 0) BOTTOM_RIGHT = new Point(210, 270);
            else BOTTOM_RIGHT = new Point(330, 270);
            if (breads == 0) BOTTOM_LEFT = new Point(200, 280);
            else BOTTOM_LEFT = new Point(100, 280);
        } else {
            CENTER = new Point(130, 80);
            TOP_RIGHT = new Point(360, 140);
            if (parcels == 0) BOTTOM_RIGHT = new Point(260, 310);
            else BOTTOM_RIGHT = new Point(360, 310);
            if (breads == 0) BOTTOM_LEFT = new Point(200, 320);
            else BOTTOM_LEFT = new Point(100, 320);
        }

        points.add(CENTER);
        points.add(TOP_RIGHT);
        points.add(BOTTOM_RIGHT);
        points.add(BOTTOM_LEFT);

        return points;
    }

    public java.util.List<Integer> getWidthHeight (int totalPizzas, int beverages, int parcels, int breads) {
        java.util.List<Integer> dimensions = new ArrayList<>();
        int width, height;

        if (beverages == 0 && breads == 0) {
            if (totalPizzas == 1) width = 230;
            else if (totalPizzas == 2) width = 280;
            else width = 310;
        }

        else {
            if (totalPizzas == 1) width = 380;
            else if (totalPizzas == 2) width = 430;
            else width = 460;
        }

        if (parcels == 0 && breads == 0) {
            if (totalPizzas == 1) height = 130;
            else if (totalPizzas == 2) height = 180;
            else height = 210;
        }

        else {
            if (totalPizzas == 1) height = 330;
            else if (totalPizzas == 2) height = 380;
            else height = 410;
        }

        dimensions.add(width);
        dimensions.add(height);

        return dimensions;
    }
}
