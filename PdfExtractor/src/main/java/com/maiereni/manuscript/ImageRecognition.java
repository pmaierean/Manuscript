/*
 * =========================================================================================
 * Copyright (c) 2024 - 2025 to Maiereni Software and Consulting Inc
 * =========================================================================================
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *       http://www.apache.org/licenses/LICENSE-2.0
 *
 *  Unless required by applicable law or agreed to in writing, software
 *  distributed under the License is distributed on an "AS IS" BASIS,
 *  WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 *  See the License for the specific language governing permissions and limitations
 *  under the License.
 *
 */
package com.maiereni.manuscript;

import lombok.extern.log4j.Log4j;
import net.sourceforge.tess4j.Tesseract;

import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.awt.image.RescaleOp;
import java.io.File;

/**
 * @author Petre Maierean on 7/23/2025 6:33 AM
 **/
@Log4j
public class ImageRecognition {

    public void  processImg(BufferedImage ipimage, float scaleFactor, float offset)
        throws Exception {
        // Making an empty image buffer
        // to store image later
        // ipimage is an image buffer
        // of input image
        BufferedImage opimage
                = new BufferedImage(1050, 1024, ipimage.getType());

        // creating a 2D platform
        // on the buffer image
        // for drawing the new image
        Graphics2D graphic = opimage.createGraphics();

        // drawing new image starting from 0 0
        // of size 1050 x 1024 (zoomed images)
        // null is the ImageObserver class object
        graphic.drawImage(ipimage, 0, 0, 1050, 1024, null);
        graphic.dispose();

        // rescale OP object
        // for gray scaling images
        RescaleOp rescale = new RescaleOp(scaleFactor, offset, null);

        // performing scaling
        // and writing on a .png file
        BufferedImage fopimage = rescale.filter(opimage, null);
        ImageIO.write(fopimage, "jpg", new File("D:\\Tess4J\\Testing and learning\\output.png"));

        // Instantiating the Tesseract class
        // which is used to perform OCR
        Tesseract it = getTesseract();

        // doing OCR on the image
        // and storing result in string str
        String str = it.doOCR(fopimage);
        log.debug(str);
    }

    private Tesseract getTesseract() {
        Tesseract tesseract = new Tesseract();
        tesseract.setDatapath("D:\\Users\\pmaie\\ProgramFiles\\Tess4J\\tessdata");
        return tesseract;
    }


    public static void main(String[] args) throws Exception {
        try {
            ImageRecognition p = new ImageRecognition();
            File f = new File("D:\\Users\\pmaie\\Documents\\cronice\\page11.png");
            BufferedImage ipimage = ImageIO.read(f);

            // getting RGB content of the whole image file
            double d = ipimage.getRGB(ipimage.getTileWidth() / 2,
                            ipimage.getTileHeight() / 2);

            // comparing the values
            // and setting new scaling values
            // that are later on used by RescaleOP
            if (d >= -1.4211511E7 && d < -7254228) {
                p.processImg(ipimage, 3f, -10f);
            }
            else if (d >= -7254228 && d < -2171170) {
                p.processImg(ipimage, 1.455f, -47f);
            }
            else if (d >= -2171170 && d < -1907998) {
                p.processImg(ipimage, 1.35f, -10f);
            }
            else if (d >= -1907998 && d < -257) {
                p.processImg(ipimage, 1.19f, 0.5f);
            }
            else if (d >= -257 && d < -1) {
                p.processImg(ipimage, 1f, 0.5f);
            }
            else if (d >= -1 && d < 2) {
                p.processImg(ipimage, 1f, 0.35f);
            }
        }
        catch (Exception e) {
            log.error("Failed to extract", e);
        }
    }

}
