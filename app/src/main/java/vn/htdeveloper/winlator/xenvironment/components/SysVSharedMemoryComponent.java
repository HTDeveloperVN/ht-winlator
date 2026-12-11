package vn.htdeveloper.winlator.xenvironment.components;

import vn.htdeveloper.winlator.sysvshm.SysVSHMConnectionHandler;
import vn.htdeveloper.winlator.sysvshm.SysVSHMRequestHandler;
import vn.htdeveloper.winlator.sysvshm.SysVSharedMemory;
import vn.htdeveloper.winlator.xconnector.UnixSocketConfig;
import vn.htdeveloper.winlator.xconnector.XConnectorEpoll;
import vn.htdeveloper.winlator.xenvironment.EnvironmentComponent;
import vn.htdeveloper.winlator.xserver.SHMSegmentManager;
import vn.htdeveloper.winlator.xserver.XServer;

public class SysVSharedMemoryComponent extends EnvironmentComponent {
    private XConnectorEpoll connector;
    public final UnixSocketConfig socketConfig;
    private SysVSharedMemory sysVSharedMemory;
    private final XServer xServer;

    public SysVSharedMemoryComponent(XServer xServer, UnixSocketConfig socketConfig) {
        this.xServer = xServer;
        this.socketConfig = socketConfig;
    }

    @Override
    public void start() {
        if (connector != null) return;
        sysVSharedMemory = new SysVSharedMemory();
        connector = new XConnectorEpoll(socketConfig, new SysVSHMConnectionHandler(sysVSharedMemory), new SysVSHMRequestHandler());
        connector.start();

        xServer.setSHMSegmentManager(new SHMSegmentManager(sysVSharedMemory));
    }

    @Override
    public void stop() {
        if (connector != null) {
            connector.stop();
            connector = null;
        }

        sysVSharedMemory.deleteAll();
    }
}
