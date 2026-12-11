package vn.htdeveloper.winlator.xenvironment.components;

import android.util.SparseArray;

import vn.htdeveloper.winlator.alsaserver.ALSAClient;
import vn.htdeveloper.winlator.alsaserver.ALSAClientConnectionHandler;
import vn.htdeveloper.winlator.alsaserver.ALSARequestHandler;
import vn.htdeveloper.winlator.xconnector.Client;
import vn.htdeveloper.winlator.xconnector.UnixSocketConfig;
import vn.htdeveloper.winlator.xconnector.XConnectorEpoll;
import vn.htdeveloper.winlator.xenvironment.EnvironmentComponent;

public class ALSAServerComponent extends EnvironmentComponent {
    private XConnectorEpoll connector;
    private final UnixSocketConfig socketConfig;

    private final boolean reflectorMode;

    public ALSAServerComponent(UnixSocketConfig socketConfig, boolean reflectorMode) {
        this.socketConfig = socketConfig;
        this.reflectorMode = reflectorMode; // Store it
    }

    @Override
    public void start() {
        if (connector != null) return;
        ALSAClientConnectionHandler connectionHandler = new ALSAClientConnectionHandler(reflectorMode);
        connector = new XConnectorEpoll(socketConfig, connectionHandler, new ALSARequestHandler());
        connector.setMultithreadedClients(true);
        connector.start();
    }

    @Override
    public void stop() {
        if (connector != null) {
            connector.stop();
            connector = null;
        }
    }

    /**
     * This method is called from the Activity when an audio device change is detected.
     * It iterates through all active ALSA connections and notifies them.
     */
    public void notifyAudioDeviceChanged() {
        if (connector == null) {
            return;
        }

        // Use the new getter to access the list of clients
        SparseArray<Client> clients = connector.getConnectedClients();
        for (int i = 0; i < clients.size(); i++) {
            Client client = clients.valueAt(i);
            Object tag = client.getTag();
            // Check if the client's tag is an ALSAClient instance
            if (tag instanceof ALSAClient) {
                ((ALSAClient) tag).onAudioDeviceChanged();
            }
        }
    }
}

