package vn.htdeveloper.winlator.xenvironment.components;

import vn.htdeveloper.winlator.xenvironment.EnvironmentComponent;
import vn.htdeveloper.winlator.xconnector.XConnectorEpoll;
import vn.htdeveloper.winlator.xconnector.UnixSocketConfig;
import vn.htdeveloper.winlator.xserver.XClientConnectionHandler;
import vn.htdeveloper.winlator.xserver.XClientRequestHandler;
import vn.htdeveloper.winlator.xserver.XServer;

public class XServerComponent extends EnvironmentComponent {
    private XConnectorEpoll connector;
    private final XServer xServer;
    private final UnixSocketConfig socketConfig;

    public XServerComponent(XServer xServer, UnixSocketConfig socketConfig) {
        this.xServer = xServer;
        this.socketConfig = socketConfig;
    }

    @Override
    public void start() {
        if (connector != null) return;
        connector = new XConnectorEpoll(socketConfig, new XClientConnectionHandler(xServer), new XClientRequestHandler());
        connector.setInitialInputBufferCapacity(262144);
        connector.setCanReceiveAncillaryMessages(true);
        connector.start();
    }

    @Override
    public void stop() {
        if (connector != null) {
            connector.stop();
            connector = null;
        }
    }

    public XServer getXServer() {
        return xServer;
    }
}
