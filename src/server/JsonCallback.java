package server;

import java.util.Map;

public interface JsonCallback {
    void onDataReceived(Map<String, String> data);
}
