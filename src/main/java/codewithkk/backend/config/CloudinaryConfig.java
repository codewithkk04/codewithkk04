package codewithkk.backend.config;

import com.cloudinary.Cloudinary;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnExpression;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.HashMap;
import java.util.Map;

/**
 * Creates the Cloudinary client only when all three credentials are present.
 * When they are absent the bean is not created at all, so FileUploadService's
 * {@code @Autowired(required = false)} cleanly falls back to local disk instead
 * of receiving a null placeholder bean.
 */
@Configuration
@ConditionalOnExpression(
        "'${cloudinary.cloud-name:}' != '' and "
                + "'${cloudinary.api-key:}' != '' and "
                + "'${cloudinary.api-secret:}' != ''")
public class CloudinaryConfig {

    @Value("${cloudinary.cloud-name}")
    private String cloudName;

    @Value("${cloudinary.api-key}")
    private String apiKey;

    @Value("${cloudinary.api-secret}")
    private String apiSecret;

    @Bean
    public Cloudinary cloudinary() {
        Map<String, String> config = new HashMap<>();
        config.put("cloud_name", cloudName);
        config.put("api_key", apiKey);
        config.put("api_secret", apiSecret);
        return new Cloudinary(config);
    }
}
