package vn.htdeveloper.winlator.xserver.events;

import vn.htdeveloper.winlator.xserver.Bitmask;
import vn.htdeveloper.winlator.xserver.Window;

public class ButtonRelease extends InputDeviceEvent {
    public ButtonRelease(byte detail, Window root, Window event, Window child, short rootX, short rootY, short eventX, short eventY, Bitmask state) {
        super(5, detail, root, event, child, rootX, rootY, eventX, eventY, state);
    }
}
