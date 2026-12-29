package com.zzh.youchatbackend.module.media.service;

import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import javax.imageio.ImageIO;

public final class MediaThumbnailer {
   private MediaThumbnailer() {
   }

   public record ThumbnailResult(byte[] bytes, int originalWidth, int originalHeight) {
   }

   public static ThumbnailResult generateThumbnail(byte[] imageBytes, int maxDimension) {
      if (imageBytes == null || imageBytes.length == 0) {
         return null;
      }
      try {
         BufferedImage src = ImageIO.read(new ByteArrayInputStream(imageBytes));
         if (src == null) {
            return null;
         }
         int ow = src.getWidth();
         int oh = src.getHeight();
         int tw = ow;
         int th = oh;
         if (ow > maxDimension || oh > maxDimension) {
            if (ow >= oh) {
               tw = maxDimension;
               th = Math.max(1, (int)Math.round((double)oh * maxDimension / ow));
            } else {
               th = maxDimension;
               tw = Math.max(1, (int)Math.round((double)ow * maxDimension / oh));
            }
         }
         BufferedImage rgb = new BufferedImage(tw, th, BufferedImage.TYPE_INT_RGB);
         Graphics2D g = rgb.createGraphics();
         try {
            g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BICUBIC);
            g.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g.drawImage(src, 0, 0, tw, th, null);
         } finally {
            g.dispose();
         }
         ByteArrayOutputStream out = new ByteArrayOutputStream();
         if (!ImageIO.write(rgb, "jpg", out)) {
            return null;
         }
         return new ThumbnailResult(out.toByteArray(), ow, oh);
      } catch (Exception ignored) {
         return null;
      }
   }
}
