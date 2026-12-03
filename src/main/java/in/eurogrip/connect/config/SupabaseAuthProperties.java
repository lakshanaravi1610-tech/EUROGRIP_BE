package in.eurogrip.connect.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.util.StringUtils;

@ConfigurationProperties(prefix = "app.supabase")
public class SupabaseAuthProperties {

    private String url = "";
    private String anonKey = "";

    public String getUrl() {
        return url;
    }

    public void setUrl(String url) {
        this.url = url == null ? "" : url.trim().replaceAll("/+$", "");
    }

    public String getAnonKey() {
        return anonKey;
    }

    public void setAnonKey(String anonKey) {
        this.anonKey = anonKey == null ? "" : anonKey.trim();
    }

    public boolean isConfigured() {
        return StringUtils.hasText(url) && StringUtils.hasText(anonKey);
    }

    public boolean isPartiallyConfigured() {
        return StringUtils.hasText(url) != StringUtils.hasText(anonKey);
    }
}
