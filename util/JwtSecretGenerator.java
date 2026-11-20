
import java.security.SecureRandom;
import java.util.Base64;

public class JwtSecretGenerator {
    public static void main(String[] args) {
        byte[] secret = new byte[32];

        new SecureRandom().nextBytes(secret);

        String base64Secret = Base64.getEncoder()
                .encodeToString(secret);

        System.out.println(base64Secret);
    }
}
