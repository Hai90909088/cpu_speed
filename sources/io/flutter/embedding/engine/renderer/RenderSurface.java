package io.flutter.embedding.engine.renderer;

/* JADX INFO: loaded from: classes.dex */
public interface RenderSurface {
    void attachToRenderer(FlutterRenderer flutterRenderer);

    void detachFromRenderer();

    FlutterRenderer getAttachedRenderer();

    void pause();
}
