package io.flutter.embedding.engine.systemchannels;

import io.flutter.Log;
import io.flutter.embedding.engine.FlutterJNI;
import io.flutter.embedding.engine.dart.DartExecutor;
import io.flutter.plugin.common.BasicMessageChannel;
import io.flutter.plugin.common.StandardMessageCodec;
import io.flutter.view.AccessibilityBridge;
import java.util.HashMap;

/* JADX INFO: loaded from: classes.dex */
public class AccessibilityChannel {
    private static final String TAG = "AccessibilityChannel";
    public final BasicMessageChannel<Object> channel;
    public final FlutterJNI flutterJNI;
    private AccessibilityMessageHandler handler;
    private final BasicMessageChannel.MessageHandler<Object> parsingMessageHandler = new BasicMessageChannel.MessageHandler<Object>() { // from class: io.flutter.embedding.engine.systemchannels.AccessibilityChannel.1
        /* JADX WARN: Failed to restore switch over string. Please report as a decompilation issue */
        @Override // io.flutter.plugin.common.BasicMessageChannel.MessageHandler
        public void onMessage(Object obj, BasicMessageChannel.Reply<Object> reply) {
            String str;
            if (AccessibilityChannel.this.handler == null) {
                return;
            }
            HashMap map = (HashMap) obj;
            String str2 = (String) map.get("type");
            HashMap map2 = (HashMap) map.get("data");
            Log.v(AccessibilityChannel.TAG, "Received " + str2 + " message.");
            byte b = -1;
            switch (str2.hashCode()) {
                case -1140076541:
                    if (str2.equals("tooltip")) {
                        b = 3;
                    }
                    break;
                case -649620375:
                    if (str2.equals("announce")) {
                        b = 0;
                    }
                    break;
                case 114595:
                    if (str2.equals("tap")) {
                        b = 1;
                    }
                    break;
                case 114203431:
                    if (str2.equals("longPress")) {
                        b = 2;
                    }
                    break;
            }
            if (b == 0) {
                String str3 = (String) map2.get("message");
                if (str3 != null) {
                    AccessibilityChannel.this.handler.announce(str3);
                }
            } else if (b == 1) {
                Integer num = (Integer) map.get("nodeId");
                if (num != null) {
                    AccessibilityChannel.this.handler.onTap(num.intValue());
                }
            } else if (b == 2) {
                Integer num2 = (Integer) map.get("nodeId");
                if (num2 != null) {
                    AccessibilityChannel.this.handler.onLongPress(num2.intValue());
                }
            } else if (b == 3 && (str = (String) map2.get("message")) != null) {
                AccessibilityChannel.this.handler.onTooltip(str);
            }
            reply.reply(null);
        }
    };

    public interface AccessibilityMessageHandler extends FlutterJNI.AccessibilityDelegate {
        void announce(String str);

        void onLongPress(int i);

        void onTap(int i);

        void onTooltip(String str);
    }

    public AccessibilityChannel(DartExecutor dartExecutor, FlutterJNI flutterJNI) {
        BasicMessageChannel<Object> basicMessageChannel = new BasicMessageChannel<>(dartExecutor, "flutter/accessibility", StandardMessageCodec.INSTANCE);
        this.channel = basicMessageChannel;
        basicMessageChannel.setMessageHandler(this.parsingMessageHandler);
        this.flutterJNI = flutterJNI;
    }

    public void onAndroidAccessibilityEnabled() {
        this.flutterJNI.setSemanticsEnabled(true);
    }

    public void onAndroidAccessibilityDisabled() {
        this.flutterJNI.setSemanticsEnabled(false);
    }

    public void setAccessibilityFeatures(int i) {
        this.flutterJNI.setAccessibilityFeatures(i);
    }

    public void dispatchSemanticsAction(int i, AccessibilityBridge.Action action) {
        this.flutterJNI.dispatchSemanticsAction(i, action);
    }

    public void dispatchSemanticsAction(int i, AccessibilityBridge.Action action, Object obj) {
        this.flutterJNI.dispatchSemanticsAction(i, action, obj);
    }

    public void setAccessibilityMessageHandler(AccessibilityMessageHandler accessibilityMessageHandler) {
        this.handler = accessibilityMessageHandler;
        this.flutterJNI.setAccessibilityDelegate(accessibilityMessageHandler);
    }
}
