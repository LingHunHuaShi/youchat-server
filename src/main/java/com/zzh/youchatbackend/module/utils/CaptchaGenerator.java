package com.zzh.youchatbackend.module.utils;

import java.io.ByteArrayOutputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.security.SecureRandom;
import java.util.Base64;
import java.util.Map;
import java.util.zip.CRC32;
import java.util.zip.DeflaterOutputStream;

public final class CaptchaGenerator {
   private static final String ALPHABET = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789";
   private static final int CODE_LENGTH = 5;
   private static final int WIDTH = 150;
   private static final int HEIGHT = 50;
   private static final SecureRandom RANDOM = new SecureRandom();
   private static final Map<Character, String[]> FONT = Map.ofEntries(
      Map.entry('A', new String[]{"01110", "10001", "10001", "11111", "10001", "10001", "10001"}),
      Map.entry('B', new String[]{"11110", "10001", "10001", "11110", "10001", "10001", "11110"}),
      Map.entry('C', new String[]{"01111", "10000", "10000", "10000", "10000", "10000", "01111"}),
      Map.entry('D', new String[]{"11110", "10001", "10001", "10001", "10001", "10001", "11110"}),
      Map.entry('E', new String[]{"11111", "10000", "10000", "11110", "10000", "10000", "11111"}),
      Map.entry('F', new String[]{"11111", "10000", "10000", "11110", "10000", "10000", "10000"}),
      Map.entry('G', new String[]{"01111", "10000", "10000", "10111", "10001", "10001", "01111"}),
      Map.entry('H', new String[]{"10001", "10001", "10001", "11111", "10001", "10001", "10001"}),
      Map.entry('J', new String[]{"00111", "00010", "00010", "00010", "10010", "10010", "01100"}),
      Map.entry('K', new String[]{"10001", "10010", "10100", "11000", "10100", "10010", "10001"}),
      Map.entry('L', new String[]{"10000", "10000", "10000", "10000", "10000", "10000", "11111"}),
      Map.entry('M', new String[]{"10001", "11011", "10101", "10101", "10001", "10001", "10001"}),
      Map.entry('N', new String[]{"10001", "11001", "10101", "10011", "10001", "10001", "10001"}),
      Map.entry('P', new String[]{"11110", "10001", "10001", "11110", "10000", "10000", "10000"}),
      Map.entry('Q', new String[]{"01110", "10001", "10001", "10001", "10101", "10010", "01101"}),
      Map.entry('R', new String[]{"11110", "10001", "10001", "11110", "10100", "10010", "10001"}),
      Map.entry('S', new String[]{"01111", "10000", "10000", "01110", "00001", "00001", "11110"}),
      Map.entry('T', new String[]{"11111", "00100", "00100", "00100", "00100", "00100", "00100"}),
      Map.entry('U', new String[]{"10001", "10001", "10001", "10001", "10001", "10001", "01110"}),
      Map.entry('V', new String[]{"10001", "10001", "10001", "10001", "10001", "01010", "00100"}),
      Map.entry('W', new String[]{"10001", "10001", "10001", "10101", "10101", "11011", "10001"}),
      Map.entry('X', new String[]{"10001", "10001", "01010", "00100", "01010", "10001", "10001"}),
      Map.entry('Y', new String[]{"10001", "10001", "01010", "00100", "00100", "00100", "00100"}),
      Map.entry('Z', new String[]{"11111", "00001", "00010", "00100", "01000", "10000", "11111"}),
      Map.entry('2', new String[]{"01110", "10001", "00001", "00110", "01000", "10000", "11111"}),
      Map.entry('3', new String[]{"11110", "00001", "00001", "01110", "00001", "00001", "11110"}),
      Map.entry('4', new String[]{"00010", "00110", "01010", "10010", "11111", "00010", "00010"}),
      Map.entry('5', new String[]{"11111", "10000", "10000", "11110", "00001", "00001", "11110"}),
      Map.entry('6', new String[]{"01110", "10000", "10000", "11110", "10001", "10001", "01110"}),
      Map.entry('7', new String[]{"11111", "00001", "00010", "00100", "01000", "01000", "01000"}),
      Map.entry('8', new String[]{"01110", "10001", "10001", "01110", "10001", "10001", "01110"}),
      Map.entry('9', new String[]{"01110", "10001", "10001", "01111", "00001", "00001", "01110"})
   );

   private CaptchaGenerator() {
   }

   public static CaptchaGenerator.GeneratedCaptcha generate() {
      StringBuilder code = new StringBuilder(5);

      for (int i = 0; i < 5; i++) {
         code.append("ABCDEFGHJKLMNPQRSTUVWXYZ23456789".charAt(RANDOM.nextInt("ABCDEFGHJKLMNPQRSTUVWXYZ23456789".length())));
      }

      byte[] rgb = new byte[22500];

      for (int i = 0; i < rgb.length; i += 3) {
         rgb[i] = -12;
         rgb[i + 1] = -9;
         rgb[i + 2] = -4;
      }

      for (int n = 0; n < 4; n++) {
         int x0 = RANDOM.nextInt(150);
         int y0 = RANDOM.nextInt(50);
         int x1 = RANDOM.nextInt(150);
         int y1 = RANDOM.nextInt(50);
         int r = 140 + RANDOM.nextInt(70);
         int g = 155 + RANDOM.nextInt(65);
         int b = 180 + RANDOM.nextInt(60);
         drawLine(rgb, x0, y0, x1, y1, r, g, b);
      }

      for (int n = 0; n < 120; n++) {
         int x = RANDOM.nextInt(150);
         int y = RANDOM.nextInt(50);
         setPixel(rgb, x, y, 160 + RANDOM.nextInt(60), 170 + RANDOM.nextInt(60), 190 + RANDOM.nextInt(50));
      }

      int scale = 4;
      int startX = 12;
      int stepX = 26;

      for (int idx = 0; idx < code.length(); idx++) {
         String[] glyph = FONT.get(code.charAt(idx));
         if (glyph != null) {
            int ox = startX + idx * stepX + RANDOM.nextInt(4) - 1;
            int oy = 9 + RANDOM.nextInt(6);
            int r = 25 + RANDOM.nextInt(50);
            int g = 45 + RANDOM.nextInt(70);
            int b = 110 + RANDOM.nextInt(90);

            for (int row = 0; row < glyph.length; row++) {
               String line = glyph[row];

               for (int col = 0; col < line.length(); col++) {
                  if (line.charAt(col) == '1') {
                     fillRect(rgb, ox + col * scale, oy + row * scale, scale, scale, r, g, b);
                  }
               }
            }
         }
      }

      byte[] png = encodePng(rgb, 150, 50);
      String dataUri = "data:image/png;base64," + Base64.getEncoder().encodeToString(png);
      return new CaptchaGenerator.GeneratedCaptcha(code.toString(), dataUri);
   }

   private static void setPixel(byte[] rgb, int x, int y, int r, int g, int b) {
      if (x >= 0 && x < 150 && y >= 0 && y < 50) {
         int idx = (y * 150 + x) * 3;
         rgb[idx] = (byte)r;
         rgb[idx + 1] = (byte)g;
         rgb[idx + 2] = (byte)b;
      }
   }

   private static void fillRect(byte[] rgb, int x, int y, int w, int h, int r, int g, int b) {
      for (int dy = 0; dy < h; dy++) {
         for (int dx = 0; dx < w; dx++) {
            setPixel(rgb, x + dx, y + dy, r, g, b);
         }
      }
   }

   private static void drawLine(byte[] rgb, int x0, int y0, int x1, int y1, int r, int g, int b) {
      int steps = Math.max(Math.abs(x1 - x0), Math.abs(y1 - y0));
      if (steps == 0) {
         setPixel(rgb, x0, y0, r, g, b);
      } else {
         for (int i = 0; i <= steps; i++) {
            int x = x0 + (x1 - x0) * i / steps;
            int y = y0 + (y1 - y0) * i / steps;
            setPixel(rgb, x, y, r, g, b);
         }
      }
   }

   private static byte[] encodePng(byte[] rgb, int width, int height) {
      try {
         ByteArrayOutputStream raw = new ByteArrayOutputStream(height * (1 + width * 3));

         for (int y = 0; y < height; y++) {
            raw.write(0);
            raw.write(rgb, y * width * 3, width * 3);
         }

         ByteArrayOutputStream idat = new ByteArrayOutputStream();

         try (DeflaterOutputStream dos = new DeflaterOutputStream(idat)) {
            dos.write(raw.toByteArray());
         }

         ByteArrayOutputStream out = new ByteArrayOutputStream();
         out.write(new byte[]{-119, 80, 78, 71, 13, 10, 26, 10});
         ByteArrayOutputStream ihdr = new ByteArrayOutputStream(13);
         DataOutputStream ihdrData = new DataOutputStream(ihdr);
         ihdrData.writeInt(width);
         ihdrData.writeInt(height);
         ihdrData.writeByte(8);
         ihdrData.writeByte(2);
         ihdrData.writeByte(0);
         ihdrData.writeByte(0);
         ihdrData.writeByte(0);
         writeChunk(out, "IHDR", ihdr.toByteArray());
         writeChunk(out, "IDAT", idat.toByteArray());
         writeChunk(out, "IEND", new byte[0]);
         return out.toByteArray();
      } catch (IOException var10) {
         throw new IllegalStateException("PNG encoding failed", var10);
      }
   }

   private static void writeChunk(ByteArrayOutputStream out, String type, byte[] data) throws IOException {
      DataOutputStream dos = new DataOutputStream(out);
      dos.writeInt(data.length);
      byte[] typeBytes = type.getBytes(StandardCharsets.US_ASCII);
      dos.write(typeBytes);
      dos.write(data);
      CRC32 crc = new CRC32();
      crc.update(typeBytes);
      crc.update(data);
      dos.writeInt((int)crc.getValue());
   }

   public static record GeneratedCaptcha(String code, String dataUri) {
   }
}
