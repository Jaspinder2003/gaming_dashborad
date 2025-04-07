
package server;

import java.net.InetSocketAddress;

public class UDPUser extends User {
    private InetSocketAddress address;

    public UDPUser(String username, InetSocketAddress address) {
        super(username, null);
        this.address = address;
    }

    public InetSocketAddress getAddress() {
        return address;
    }
}
