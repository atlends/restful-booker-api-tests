package com.atlends.booker.config;

/**
 * Testlerin ortam ayarları tek bir yerde.
 * Her değer komut satırından değiştirilebilir, örneğin:
 *   mvn test -DmaxResponseTimeMs=2000
 *   mvn test -DbaseUri=http://localhost:3001
 */
public final class ApiConfig {

    public static final String BASE_URI =
            System.getProperty("baseUri", "https://restful-booker.herokuapp.com");

    /** Her isteğin en fazla bu kadar milisaniyede cevap vermesini bekliyoruz. */
    public static final long MAX_RESPONSE_TIME_MS =
            Long.getLong("maxResponseTimeMs", 3000L);

    /** Restful-Booker'ın dokümantasyonunda verilen herkese açık test kullanıcısı. */
    public static final String USERNAME = System.getProperty("authUser", "admin");
    public static final String PASSWORD = System.getProperty("authPassword", "password123");

    private ApiConfig() {
        // Sadece sabit tutan bir sınıf; nesnesi oluşturulmaz.
    }
}
