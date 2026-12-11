package vn.htdeveloper.winlator.xserver.extensions;

import vn.htdeveloper.winlator.xconnector.XInputStream;
import vn.htdeveloper.winlator.xconnector.XOutputStream;
import vn.htdeveloper.winlator.xserver.XClient;
import vn.htdeveloper.winlator.xserver.errors.XRequestError;

import java.io.IOException;

public interface Extension {
    String getName();

    byte getMajorOpcode();

    byte getFirstErrorId();

    byte getFirstEventId();

    void handleRequest(XClient client, XInputStream inputStream, XOutputStream outputStream) throws IOException, XRequestError;
}
