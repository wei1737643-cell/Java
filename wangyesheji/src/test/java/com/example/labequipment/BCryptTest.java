package com.example.labequipment;

import com.example.labequipment.security.PasswordEncoderUtil;
import org.junit.jupiter.api.Test;

public class BCryptTest {
    @Test
    public void generateHashes() {
        String adminHash = PasswordEncoderUtil.encode("admin123");
        String userHash = PasswordEncoderUtil.encode("123456");
        System.out.println("ADMIN_HASH=" + adminHash);
        System.out.println("USER_HASH=" + userHash);
        System.out.println("ADMIN_MATCH=" + PasswordEncoderUtil.matches("admin123", adminHash));
        System.out.println("USER_MATCH=" + PasswordEncoderUtil.matches("123456", userHash));
    }
}
