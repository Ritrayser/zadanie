package com.crisishelp.config;

/**
 * Конфигурация прокси для анонимности.
 *
 * @author CrisisHelp Team
 * @version 2.0
 */
public class ProxyConfig {
    private boolean enabled = false;
    private String host = "";
    private int port = 8080;
    private String protocol = "HTTP";

    /**
     * Применяет настройки прокси к системным свойствам.
     */
    public void applyProxy() {
        if (!enabled || host.isEmpty()) {
            System.clearProperty("http.proxyHost");
            System.clearProperty("http.proxyPort");
            System.clearProperty("https.proxyHost");
            System.clearProperty("https.proxyPort");
            System.out.println("[PROXY] Прокси отключён");
            return;
        }

        System.setProperty("http.proxyHost", host);
        System.setProperty("http.proxyPort", String.valueOf(port));
        System.setProperty("https.proxyHost", host);
        System.setProperty("https.proxyPort", String.valueOf(port));
        System.out.println("[PROXY] Прокси применён: " + host + ":" + port);
    }

    // Getters and Setters
    public boolean isEnabled() { return enabled; }
    public void setEnabled(boolean enabled) { this.enabled = enabled; }
    public String getHost() { return host; }
    public void setHost(String host) { this.host = host; }
    public int getPort() { return port; }
    public void setPort(int port) { this.port = port; }
    public String getProtocol() { return protocol; }
    public void setProtocol(String protocol) { this.protocol = protocol; }
}