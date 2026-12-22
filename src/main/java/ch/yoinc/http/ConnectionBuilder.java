package ch.yoinc.http;

public class ConnectionBuilder {
    public String carthageUrl;
    public String bungieUrl;
    protected String bungieKey;
    protected String botSecret;

    public ConnectionBuilder bungieSettings(String bungieUrl, String bungieKey) {
        this.bungieUrl = bungieUrl;
        this.bungieKey = bungieKey;
        return this;
    }

    /**
     * @throws IllegalArgumentException if the bot secret is null or blank
     */
    public ConnectionBuilder carthageSettings(String carthageUrl, String botSecret) {
        if (botSecret == null || botSecret.isBlank()) {
            throw new IllegalArgumentException("discord.secret is not configured");
        }
        this.carthageUrl = carthageUrl;
        this.botSecret = botSecret.strip();
        return this;
    }

    public Connection build() {
        Connection connection = new Connection();
        connection.bungieUrl = this.bungieUrl;
        connection.bungieKey = this.bungieKey;
        connection.carthageUrl = this.carthageUrl;
        connection.botSecret = this.botSecret;
        return connection;
    }
}
