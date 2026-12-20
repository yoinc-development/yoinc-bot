package ch.yoinc.http;

public class ConnectionBuilder {
    public String carthageUrl;
    public String bungieUrl;
    protected String bungieKey;

    public ConnectionBuilder bungieSettings(String bungieUrl, String bungieKey) {
        this.bungieUrl = bungieUrl;
        this.bungieKey = bungieKey;
        return this;
    }

    public ConnectionBuilder carthageSettings(String carthageUrl) {
        this.carthageUrl = carthageUrl;
        return this;
    }

    public Connection build() {
        Connection connection = new Connection();
        connection.bungieUrl = this.bungieUrl;
        connection.bungieKey = this.bungieKey;
        connection.carthageUrl = this.carthageUrl;
        return connection;
    }
}
