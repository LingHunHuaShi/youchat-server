package com.zzh.youchatbackend.module.media.controller;

import com.zzh.youchatbackend.common.annotation.AuthFilter;
import com.zzh.youchatbackend.common.entity.vo.ResponseVO;
import com.zzh.youchatbackend.common.token.AuthContext;
import com.zzh.youchatbackend.common.token.JwtTokenUtils;
import com.zzh.youchatbackend.module.media.entity.vo.MediaObjectVO;
import com.zzh.youchatbackend.module.media.entity.vo.PresignMediaRequest;
import com.zzh.youchatbackend.module.media.entity.vo.PresignUploadVO;
import com.zzh.youchatbackend.module.media.service.MediaService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import org.springframework.http.CacheControl;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping({"/media"})
@Validated
public class MediaController {
   private final MediaService mediaService;
   private final JwtTokenUtils jwtTokenUtils;

   public MediaController(MediaService mediaService, JwtTokenUtils jwtTokenUtils) {
      this.mediaService = mediaService;
      this.jwtTokenUtils = jwtTokenUtils;
   }

   @PostMapping({"/presign"})
   @AuthFilter
   public ResponseEntity<ResponseVO<PresignUploadVO>> presign(
      @Valid @RequestBody PresignMediaRequest request, HttpServletRequest httpRequest
   ) {
      String baseUrl = resolveApiBaseUrl(httpRequest);
      return ResponseEntity.ok(ResponseVO.success(this.mediaService.presign(AuthContext.requireUid(), request, baseUrl)));
   }

   @PutMapping({"/direct-upload/{mediaId}"})
   public ResponseEntity<ResponseVO<String>> directUpload(
      @PathVariable("mediaId") String mediaId,
      @RequestParam(defaultValue = "data") String variant,
      @RequestParam("exp") long exp,
      @RequestParam("sig") String sig,
      @RequestHeader(value = HttpHeaders.CONTENT_TYPE, required = false) String contentType,
      HttpServletRequest request
   ) throws IOException {
      byte[] bytes = request.getInputStream().readAllBytes();
      this.mediaService.handleDirectUpload(mediaId, variant, exp, sig, bytes, contentType);
      return ResponseEntity.ok(ResponseVO.success("uploaded"));
   }

   @PostMapping({"/{mediaId}/complete"})
   @AuthFilter
   public ResponseEntity<ResponseVO<MediaObjectVO>> complete(
      @PathVariable("mediaId") String mediaId, HttpServletRequest httpRequest
   ) {
      String baseUrl = resolveApiBaseUrl(httpRequest);
      return ResponseEntity.ok(ResponseVO.success(this.mediaService.complete(AuthContext.requireUid(), mediaId, baseUrl)));
   }

   @GetMapping({"/{mediaId}/meta"})
   @AuthFilter
   public ResponseEntity<ResponseVO<MediaObjectVO>> meta(
      @PathVariable("mediaId") String mediaId, HttpServletRequest httpRequest
   ) {
      return ResponseEntity.ok(ResponseVO.success(this.mediaService.getMeta(mediaId, resolveApiBaseUrl(httpRequest))));
   }

   @GetMapping({"/{mediaId}"})
   public ResponseEntity<byte[]> download(
      @PathVariable("mediaId") String mediaId,
      @RequestParam(defaultValue = "data") String variant,
      @RequestParam(required = false) Long exp,
      @RequestParam(required = false) String sig,
      @RequestHeader(value = HttpHeaders.AUTHORIZATION, required = false) String authHeader,
      @RequestHeader(value = HttpHeaders.RANGE, required = false) String rangeHeader
   ) {
      boolean authenticated = false;
      if (authHeader != null && authHeader.startsWith("Bearer ") && authHeader.length() > 7) {
         try {
            this.jwtTokenUtils.verifyAccessToken(authHeader.substring(7).trim());
            authenticated = true;
         } catch (Exception ignored) {
         }
      }
      boolean isThumb = "thumb".equalsIgnoreCase(variant);
      MediaService.DownloadData data = this.mediaService.download(mediaId, isThumb, exp, sig, authenticated);
      byte[] all = data.bytes();
      MediaType mediaType = parseMediaType(data.mimeType());

      HttpHeaders headers = new HttpHeaders();
      headers.setContentType(mediaType);
      headers.set(HttpHeaders.ACCEPT_RANGES, "bytes");
      headers.setCacheControl(CacheControl.maxAge(java.time.Duration.ofDays(1)).cachePrivate());
      headers.setETag("\"" + mediaId + "-" + variant + "-" + all.length + "\"");
      if (data.isFileAttachment() && data.fileName() != null) {
         String encoded = URLEncoder.encode(data.fileName(), StandardCharsets.UTF_8).replace("+", "%20");
         headers.set(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename*=UTF-8''" + encoded);
      }

      if (rangeHeader != null && rangeHeader.startsWith("bytes=") && all.length > 0) {
         String spec = rangeHeader.substring(6).split(",")[0].trim();
         String[] bounds = spec.split("-", -1);
         if (bounds.length == 2) {
            try {
               int start = bounds[0].isEmpty() ? 0 : Integer.parseInt(bounds[0]);
               int end = bounds[1].isEmpty() ? all.length - 1 : Math.min(all.length - 1, Integer.parseInt(bounds[1]));
               if (start >= 0 && start <= end && start < all.length) {
                  byte[] slice = Arrays.copyOfRange(all, start, end + 1);
                  headers.set(HttpHeaders.CONTENT_RANGE, "bytes " + start + "-" + end + "/" + all.length);
                  headers.setContentLength(slice.length);
                  return new ResponseEntity<>(slice, headers, HttpStatus.PARTIAL_CONTENT);
               }
            } catch (NumberFormatException ignored) {
            }
         }
      }

      headers.setContentLength(all.length);
      return new ResponseEntity<>(all, headers, HttpStatus.OK);
   }

   public static String resolveApiBaseUrl(HttpServletRequest req) {
      String proto = req.getHeader("X-Forwarded-Proto");
      if (proto == null || proto.isBlank()) {
         proto = req.getScheme();
      } else {
         proto = proto.split(",")[0].trim();
      }
      String host = req.getHeader("X-Forwarded-Host");
      if (host == null || host.isBlank()) {
         host = req.getHeader("Host");
      } else {
         host = host.split(",")[0].trim();
      }
      if (host == null || host.isBlank()) {
         int port = req.getServerPort();
         host = req.getServerName() + ((port == 80 || port == 443) ? "" : ":" + port);
      }
      String ctx = req.getContextPath() == null ? "" : req.getContextPath();
      return proto + "://" + host + ctx;
   }

   private static MediaType parseMediaType(String mime) {
      try {
         return MediaType.parseMediaType(mime);
      } catch (Exception e) {
         return MediaType.APPLICATION_OCTET_STREAM;
      }
   }
}
