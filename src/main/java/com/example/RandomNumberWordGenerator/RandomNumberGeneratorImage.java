package com.example.RandomNumberWordGenerator;


import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.File;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Random;
import java.util.List;

public class RandomNumberGeneratorImage {

    static class TextRect {
        int x, y, width, height;

        public TextRect(int x, int y, int width, int height) {
            this.x = x;
            this.y = y;
            this.width = width;
            this.height = height;
        }

        public boolean intersects(TextRect other) {
            return !(x + width < other.x || other.x + other.width < x || y + height < other.y || other.y + other.height < y);
        }
    }

    public static void main(String[] args) {
        try {
            // A4 size in pixels (approximately 300 DPI)
            int imageWidth = 2480;
            int imageHeight = 3508;

            // Create a directory to store the images
            String directoryName = "generated_images";
            File directory = new File(directoryName);
            if (!directory.exists()) {
                directory.mkdirs();
                System.out.println("Directory created: " + directoryName);
            }

            int numberOfImages = 20;

            for (int imageIndex = 0; imageIndex < numberOfImages; imageIndex++) {

                BufferedImage image = new BufferedImage(imageWidth, imageHeight, BufferedImage.TYPE_INT_RGB);
                Graphics2D g2d = image.createGraphics();

                // Enable anti-aliasing for smoother text
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                // Fill background
                g2d.setColor(Color.WHITE);
                g2d.fillRect(0, 0, imageWidth, imageHeight);

                Random random = new Random();
                List<TextRect> rects = new ArrayList<>(); // Keep track of text rectangles

                int numberOfNumbers = 200;

                // Create a list of numbers from 1 to 200
                List<Integer> numbers = new ArrayList<>();
                for (int i = 1; i <= 200; i++) {
                    numbers.add(i);
                }
                // Shuffle the list
                Collections.shuffle(numbers);

                for (int i = 0; i < numberOfNumbers; i++) {
                    int number = numbers.get(i); // Get the number from the shuffled list
                    String text = String.valueOf(number);

                    //  Font size range
                    int fontSize = random.nextInt(72) + 48; // Font size between 48 and 119
                    Font font = new Font("Arial", Font.PLAIN, fontSize);
                    g2d.setFont(font);

                    FontMetrics fm = g2d.getFontMetrics(font);
                    int textWidth = fm.stringWidth(text);
                    int textHeight = fm.getHeight();

                    int x, y;
                    TextRect newRect;
                    boolean collision;

                    // Try to find a non-overlapping position, with margin
                    int margin = 50; // Add a margin to keep numbers inside the printable area
                    int attempts = 0;
                    do {
                        x = random.nextInt(imageWidth - textWidth - 2 * margin) + margin; // Add margin on both sides
                        y = random.nextInt(imageHeight - textHeight - 2 * margin) + textHeight + margin;  // Baseline position, add margin on top and bottom
                        newRect = new TextRect(x, y - textHeight, textWidth, textHeight);

                        collision = false;
                        for (TextRect existingRect : rects) {
                            if (newRect.intersects(existingRect)) {
                                collision = true;
                                break;
                            }
                        }
                        attempts++;
                        if (attempts > 1000) {
                            System.out.println("Could not find non-overlapping position after 1000 attempts. Skipping number.");
                            collision = false; // Give up
                            break;
                        }

                    } while (collision);

                    if (!collision) { // Only draw if no collision
                        g2d.setColor(Color.BLACK);
                        g2d.drawString(text, x, y);
                        rects.add(newRect); // Add to the list of existing rectangles
                    }
                }

                g2d.dispose();

                // Save the image to the directory
                String fileName = String.format("%s/numbers_%02d.png", directoryName, imageIndex + 1); // Format filename
                File imageFile = new File(fileName);
                ImageIO.write(image, "png", imageFile);
                System.out.println("Image generated: " + fileName);
            }

            System.out.println("All images generated successfully!");

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

}
