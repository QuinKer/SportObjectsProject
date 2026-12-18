package org.example;

import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.util.Map;

public class SportChart {
    public void saveBarChart(Map<String, Integer> regionCounts, String outputFile) throws IOException {
        int rowHeight = 24;
        int topMargin = 70;
        int bottomMargin = 40;
        int leftMargin = 330;
        int rightMargin = 90;
        int width = 1200;
        int height = topMargin + bottomMargin + regionCounts.size() * rowHeight;

        BufferedImage image = new BufferedImage(width, height, BufferedImage.TYPE_INT_RGB);
        Graphics2D g = image.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

        g.setColor(Color.WHITE);
        g.fillRect(0, 0, width, height);

        g.setColor(new Color(30, 30, 30));
        g.setFont(new Font("SansSerif", Font.BOLD, 18));
        g.drawString("Количество объектов спорта по регионам РФ (Москва и МО объединены)", 30, 40);

        int maxVal = regionCounts.values().stream().mapToInt(Integer::intValue).max().orElse(1);
        int maxBarWidth = width - leftMargin - rightMargin;

        g.setFont(new Font("SansSerif", Font.PLAIN, 13));
        FontMetrics fm = g.getFontMetrics();

        int y = topMargin;
        for (Map.Entry<String, Integer> entry : regionCounts.entrySet()) {
            String region = entry.getKey();
            int count = entry.getValue();

            g.setColor(new Color(240, 240, 240));
            g.drawLine(20, y + rowHeight - 2, width - 20, y + rowHeight - 2);

            g.setColor(new Color(40, 40, 40));
            int textWidth = fm.stringWidth(region);
            g.drawString(region, leftMargin - textWidth - 12, y + 16);

            int barWidth = Math.max(2, (int) ((double) count / maxVal * maxBarWidth));
            g.setColor(new Color(65, 105, 225));
            g.fillRect(leftMargin, y + 4, barWidth, rowHeight - 8);

            g.setColor(new Color(40, 40, 40));
            g.drawString(String.valueOf(count), leftMargin + barWidth + 8, y + 16);

            y += rowHeight;
        }

        g.dispose();
        String fileName = outputFile.endsWith(".png") ? outputFile : outputFile + ".png";
        ImageIO.write(image, "png", new File(fileName));
    }
}
