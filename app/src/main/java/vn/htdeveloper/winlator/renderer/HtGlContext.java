package vn.htdeveloper.winlator.renderer;

// HT_WV14: dem the he EGL context. Moi lan onSurfaceCreated (context moi,
// ke ca sau Home resume khi driver huy context cu du preserve=true) thi
// bump(). Tai nguyen GL (texture/program/buffer/FBO) ghi generation luc tao;
// lech generation nghia la id cu da chet, phai tao lai.
public final class HtGlContext {
    private static volatile int generation = 0;

    private HtGlContext() {}

    public static int current() {
        return generation;
    }

    public static void bump() {
        generation++;
    }
}
