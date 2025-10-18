package com.phamdinhthuan.example205.security.jwt;

import java.nio.charset.StandardCharsets;
import java.security.Key;
import java.util.Date;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Component;

import com.phamdinhthuan.example205.security.service.UserDetailsImpl;
import io.jsonwebtoken.*;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;

@Component
public class JwtUtils {
    private static final Logger logger = LoggerFactory.getLogger(JwtUtils.class);

    @Value("${bezkoder.app.jwtSecret}")
    private String jwtSecret;

    @Value("${bezkoder.app.jwtExpirationMs}")
    private int jwtExpirationMs;

    public String generateJwtToken(Authentication authentication) {
        UserDetailsImpl userPrincipal = (UserDetailsImpl) authentication.getPrincipal();

        return Jwts.builder()
                // .setSubject(userPrincipal.getId().toString()) // Lưu userId vào subject
                .setSubject(userPrincipal.getUsername()) 
                .claim("user_Id", userPrincipal.getId())  
                .setIssuedAt(new Date())
                .setExpiration(new Date((new Date()).getTime() + jwtExpirationMs))
                .signWith(key(), SignatureAlgorithm.HS256)
                .compact();
    }

    private Key key() {
        return Keys.hmacShaKeyFor(Decoders.BASE64.decode(jwtSecret));
    }

    public String getUserNameFromJwtToken(String token) {
        return Jwts.parserBuilder().setSigningKey(key()).build()
                .parseClaimsJws(token).getBody().getSubject();
    }

    public boolean validateJwtToken(String authToken) {
        try {
            Jwts.parserBuilder().setSigningKey(key()).build().parse(authToken);
            return true;
        } catch (MalformedJwtException e) {
            logger.error("Invalid JWT token: {}", e.getMessage());
        } catch (ExpiredJwtException e) {
            logger.error("JWT token is expired: {}", e.getMessage());
        } catch (UnsupportedJwtException e) {
            logger.error("JWT token is unsupported: {}", e.getMessage());
        } catch (IllegalArgumentException e) {
            logger.error("JWT claims string is empty: {}", e.getMessage());
        }
        return false;
    }


    public Integer getUserIdFromJwtToken(String token) {
        try {
            // Giải mã chuỗi jwtSecret từ base64
            Key key = Keys.hmacShaKeyFor(Decoders.BASE64.decode(jwtSecret));
    
            // Parse JWT và lấy Claims
            Claims claims = Jwts.parserBuilder()
                    .setSigningKey(key)
                    .build()
                    .parseClaimsJws(token)
                    .getBody();
    
            // Trả về userId từ Claims (giả sử 'userId' được lưu trong claim)
            return claims.get("user_Id", Integer.class);  // 'userId' là tên claim trong token
        } catch (ExpiredJwtException e) {
            // Token hết hạn
            throw new RuntimeException("Token hết hạn!");
        } catch (UnsupportedJwtException e) {
            // Token không hỗ trợ
            throw new RuntimeException("Token không hợp lệ!");
        } catch (MalformedJwtException e) {
            // Token bị thay đổi
            throw new RuntimeException("Token bị thay đổi!");
        } catch (Exception e) {
            // Bắt tất cả các lỗi khác
            throw new RuntimeException("Có lỗi xảy ra khi giải mã token: " + e.getMessage());
        }
    }
    
    
}
