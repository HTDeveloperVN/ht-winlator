package vn.htdeveloper.winlator.xserver;

public interface XLock extends AutoCloseable {
    @Override
    void close();
}
