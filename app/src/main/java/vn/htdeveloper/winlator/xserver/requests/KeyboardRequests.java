package vn.htdeveloper.winlator.xserver.requests;

import static vn.htdeveloper.winlator.xserver.Keyboard.KEYSYMS_PER_KEYCODE;
import static vn.htdeveloper.winlator.xserver.XClientRequestHandler.RESPONSE_CODE_SUCCESS;

import vn.htdeveloper.winlator.xconnector.XInputStream;
import vn.htdeveloper.winlator.xconnector.XOutputStream;
import vn.htdeveloper.winlator.xconnector.XStreamLock;
import vn.htdeveloper.winlator.xserver.Keyboard;
import vn.htdeveloper.winlator.xserver.XClient;
import vn.htdeveloper.winlator.xserver.errors.XRequestError;

import java.io.IOException;

public abstract class KeyboardRequests {
    public static void getKeyboardMapping(XClient client, XInputStream inputStream, XOutputStream outputStream) throws IOException, XRequestError {
        byte firstKeycode = inputStream.readByte();
        int count = inputStream.readUnsignedByte();
        inputStream.skip(2);

        try (XStreamLock lock = outputStream.lock()) {
            outputStream.writeByte(RESPONSE_CODE_SUCCESS);
            outputStream.writeByte(KEYSYMS_PER_KEYCODE);
            outputStream.writeShort(client.getSequenceNumber());
            outputStream.writeInt(count);
            outputStream.writePad(24);

            int i = firstKeycode - Keyboard.MIN_KEYCODE;
            while (count != 0) {
                outputStream.writeInt(client.xServer.keyboard.keysyms[i]);
                count--;
                i++;
            }
        }
    }

    public static void getModifierMapping(XClient client, XInputStream inputStream, XOutputStream outputStream) throws IOException, XRequestError {
        try (XStreamLock lock = outputStream.lock()) {
            outputStream.writeByte(RESPONSE_CODE_SUCCESS);
            outputStream.writeByte((byte)1);
            outputStream.writeShort(client.getSequenceNumber());
            outputStream.writeInt(2);
            outputStream.writePad(24);
            outputStream.writePad(8);
        }
    }
}