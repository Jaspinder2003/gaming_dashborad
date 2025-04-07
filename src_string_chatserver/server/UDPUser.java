
package main.java.server;

import java.net.InetAddress;

public class UDPUser extends User {
    private InetAddress address;
    private int port;

    public UDPUser(String username, InetAddress address, int port) {
        super(username);
        this.address = address;
        this.port = port;
    }

    public InetAddress getAddress() {
        return address;
    }

    public int getPort() {
        return port;
    }
}
