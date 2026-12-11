package vn.htdeveloper.winlator.alsaserver;

import vn.htdeveloper.winlator.xconnector.Client;
import vn.htdeveloper.winlator.xconnector.ConnectionHandler;


public class ALSAClientConnectionHandler implements ConnectionHandler {

    private final boolean reflectorMode;
    public ALSAClientConnectionHandler(boolean reflectorMode) {
        this.reflectorMode = reflectorMode;
    }

    @Override
    public void handleNewConnection(Client client) {
        client.createIOStreams();

        ALSAClient alsaClient = new ALSAClient();
        alsaClient.setReflectorMode(this.reflectorMode);
        client.setTag(alsaClient);
    }

    @Override
    public void handleConnectionShutdown(Client client) {
        ((ALSAClient)client.getTag()).release();
    }
}