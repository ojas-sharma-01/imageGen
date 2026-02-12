package com.example.demo.service;

import com.example.demo.service.ImageService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.mock.web.MockMultipartFile;

import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.util.List;

import javax.imageio.ImageIO;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@SpringBootTest
class ImageServiceTest {

    @Mock
    private ImageFetchService imageFetchService;

    @Mock
    private LayoutService layoutService;

    @InjectMocks
    private ImageService service;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    private byte[] createDummyImageBytes(int w, int h) throws Exception {
        BufferedImage img = new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = img.createGraphics();
        g.setColor(Color.RED);
        g.fillRect(0, 0, w, h);
        g.dispose();

        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        ImageIO.write(img, "png", baos);
        return baos.toByteArray();
    }

    @Test
    void testGetFormattedImages_success() throws Exception {
        byte[] dummy = createDummyImageBytes(200, 200);

        doReturn(dummy).when(imageFetchService).downloadImage(anyString());
        doReturn(dummy).when(imageFetchService).removeBackgroundFromImageBytes(any());

        String[] urls = {
                "http://x/a.png",
                "http://x/b.png",
                "http://x/c.png"
        };

        List<BufferedImage> result = service.getFormattedImages(3, urls, 100, 100);

        assertEquals(3, result.size());

        for (BufferedImage img : result) {
            assertNotNull(img);
            assertTrue(img.getWidth() <= 100 + 10); // + shadow offset
            assertTrue(img.getHeight() <= 100 + 10);
        }

        verify(imageFetchService, times(3)).downloadImage(anyString());
        verify(imageFetchService, times(3)).removeBackgroundFromImageBytes(any());
    }

    @Test
    void testGetFormattedImages_whenDownloadFails_shouldThrow() throws Exception {
        doThrow(new RuntimeException("Download failed"))
                .when(imageFetchService).downloadImage(anyString());

        String[] urls = {"http://x/a.png"};

        assertThrows(RuntimeException.class, () -> {
            service.getFormattedImages(1, urls, 100, 100);
        });
    }

//    @Test
//    void testNullArray() throws Exception {
//        service.getImage(null, null, null, null, null, null);
//
//        assertTrue(true);
//    }

    @Test
    void testEmptyUrls () throws Exception {
        String[] temp = {};

        service.getImage(temp, temp, temp, temp, temp, temp);

        assertTrue(true);
    }
}
