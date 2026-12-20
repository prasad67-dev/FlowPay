
package com.cfs.flowpay.common;

import java.security.SecureRandom;
import java.util.Base64;

public final class SecretGenerator {

    private static final SecureRandom RANDOM = new SecureRandom();

    private SecretGenerator() {
    }

    public static String generate(String prefix) {

        byte[] bytes = new byte[32];
        RANDOM.nextBytes(bytes);

        String secret = Base64.getUrlEncoder()
                .withoutPadding()
                .encodeToString(bytes);

        return prefix + "_" + secret;
    }
}
