package de.familienplaner.family;

import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;

import javax.imageio.ImageIO;

import org.springframework.stereotype.Component;

import de.familienplaner.common.ApiException;

/**
 * Turns an uploaded photo into a small JPEG (at most {@value #MAX_EDGE} pixels on the longer side), so that the
 * database stays small (decision 0002). Re-encoding also removes metadata such as GPS position (NFA-21).
 */
@Component
public class PhotoProcessor {

    public static final int MAX_EDGE = 400;
    public static final String CONTENT_TYPE = "image/jpeg";

    public byte[] process(byte[] upload) {
        BufferedImage source;
        try {
            source = ImageIO.read(new ByteArrayInputStream(upload));
        } catch (IOException e) {
            source = null;
        }
        if (source == null) {
            throw ApiException.badRequest("PHOTO_UNREADABLE",
                    "Das Foto konnte nicht gelesen werden. Bitte nimm ein JPEG- oder PNG-Bild.");
        }

        double scale = Math.min(1.0, (double) MAX_EDGE / Math.max(source.getWidth(), source.getHeight()));
        int width = Math.max(1, (int) Math.round(source.getWidth() * scale));
        int height = Math.max(1, (int) Math.round(source.getHeight() * scale));

        // JPEG has no transparency: draw on a white background
        BufferedImage target = new BufferedImage(width, height, BufferedImage.TYPE_INT_RGB);
        Graphics2D graphics = target.createGraphics();
        try {
            graphics.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BICUBIC);
            graphics.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
            graphics.setColor(java.awt.Color.WHITE);
            graphics.fillRect(0, 0, width, height);
            graphics.drawImage(source, 0, 0, width, height, null);
        } finally {
            graphics.dispose();
        }

        ByteArrayOutputStream out = new ByteArrayOutputStream();
        try {
            if (!ImageIO.write(target, "jpg", out)) {
                throw new IllegalStateException("No JPEG writer available");
            }
        } catch (IOException e) {
            throw new IllegalStateException("Writing JPEG into memory failed", e);
        }
        return out.toByteArray();
    }
}
