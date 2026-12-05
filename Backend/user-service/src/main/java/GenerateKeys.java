import java.security.*;
import java.util.Base64;
import java.nio.file.*;

public class GenerateKeys {

    public static void main(String[] args) throws Exception {

        KeyPairGenerator generator = KeyPairGenerator.getInstance("RSA");
        generator.initialize(2048);

        KeyPair keyPair = generator.generateKeyPair();

        String privateKey = Base64.getMimeEncoder(64, new byte[]{'\n'})
                .encodeToString(keyPair.getPrivate().getEncoded());

        String publicKey = Base64.getMimeEncoder(64, new byte[]{'\n'})
                .encodeToString(keyPair.getPublic().getEncoded());

        Path directory = Paths.get("src/main/resources/keys");
        Files.createDirectories(directory);

        Files.writeString(directory.resolve("private_key.pem"),
                "-----BEGIN PRIVATE KEY-----\n" + privateKey +
                        "\n-----END PRIVATE KEY-----");

        Files.writeString(directory.resolve("public_key.pem"),
                "-----BEGIN PUBLIC KEY-----\n" + publicKey +
                        "\n-----END PUBLIC KEY-----");

        System.out.println("RSA keys generated successfully!");
    }
}
