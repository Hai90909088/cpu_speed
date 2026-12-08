package io.flutter.embedding.engine.systemchannels;

import android.os.Build;
import android.view.InputDevice;
import android.view.KeyEvent;
import com.google.firebase.analytics.FirebaseAnalytics;
import io.flutter.Log;
import io.flutter.plugin.common.BasicMessageChannel;
import io.flutter.plugin.common.BinaryMessenger;
import io.flutter.plugin.common.JSONMessageCodec;
import java.util.HashMap;
import java.util.Map;
import org.json.JSONException;
import org.json.JSONObject;

/* JADX INFO: loaded from: classes.dex */
public class KeyEventChannel {
    private static final String TAG = "KeyEventChannel";
    public final BasicMessageChannel<Object> channel;
    private EventResponseHandler eventResponseHandler;

    public interface EventResponseHandler {
        void onKeyEventHandled(KeyEvent keyEvent);

        void onKeyEventNotHandled(KeyEvent keyEvent);
    }

    public void setEventResponseHandler(EventResponseHandler eventResponseHandler) {
        this.eventResponseHandler = eventResponseHandler;
    }

    public KeyEventChannel(BinaryMessenger binaryMessenger) {
        this.channel = new BasicMessageChannel<>(binaryMessenger, "flutter/keyevent", JSONMessageCodec.INSTANCE);
    }

    BasicMessageChannel.Reply<Object> createReplyHandler(final KeyEvent keyEvent) {
        return new BasicMessageChannel.Reply() { // from class: io.flutter.embedding.engine.systemchannels.-$$Lambda$KeyEventChannel$ks_N3mtKlEyd7XxJih2Mvfzln-Y
            @Override // io.flutter.plugin.common.BasicMessageChannel.Reply
            public final void reply(Object obj) {
                this.f$0.lambda$createReplyHandler$0$KeyEventChannel(keyEvent, obj);
            }
        };
    }

    public /* synthetic */ void lambda$createReplyHandler$0$KeyEventChannel(KeyEvent keyEvent, Object obj) {
        EventResponseHandler eventResponseHandler = this.eventResponseHandler;
        if (eventResponseHandler == null) {
            return;
        }
        try {
            if (obj == null) {
                eventResponseHandler.onKeyEventNotHandled(keyEvent);
            } else if (((JSONObject) obj).getBoolean("handled")) {
                this.eventResponseHandler.onKeyEventHandled(keyEvent);
            } else {
                this.eventResponseHandler.onKeyEventNotHandled(keyEvent);
            }
        } catch (JSONException e) {
            Log.e(TAG, "Unable to unpack JSON message: " + e);
            this.eventResponseHandler.onKeyEventNotHandled(keyEvent);
        }
    }

    public void keyUp(FlutterKeyEvent flutterKeyEvent) {
        HashMap map = new HashMap();
        map.put("type", "keyup");
        map.put("keymap", "android");
        encodeKeyEvent(flutterKeyEvent, map);
        this.channel.send(map, createReplyHandler(flutterKeyEvent.event));
    }

    public void keyDown(FlutterKeyEvent flutterKeyEvent) {
        HashMap map = new HashMap();
        map.put("type", "keydown");
        map.put("keymap", "android");
        encodeKeyEvent(flutterKeyEvent, map);
        this.channel.send(map, createReplyHandler(flutterKeyEvent.event));
    }

    private void encodeKeyEvent(FlutterKeyEvent flutterKeyEvent, Map<String, Object> map) {
        int productId;
        map.put("flags", Integer.valueOf(flutterKeyEvent.event.getFlags()));
        int vendorId = 0;
        map.put("plainCodePoint", Integer.valueOf(flutterKeyEvent.event.getUnicodeChar(0)));
        map.put("codePoint", Integer.valueOf(flutterKeyEvent.event.getUnicodeChar()));
        map.put("keyCode", Integer.valueOf(flutterKeyEvent.event.getKeyCode()));
        map.put("scanCode", Integer.valueOf(flutterKeyEvent.event.getScanCode()));
        map.put("metaState", Integer.valueOf(flutterKeyEvent.event.getMetaState()));
        if (flutterKeyEvent.complexCharacter != null) {
            map.put(FirebaseAnalytics.Param.CHARACTER, flutterKeyEvent.complexCharacter.toString());
        }
        map.put(FirebaseAnalytics.Param.SOURCE, Integer.valueOf(flutterKeyEvent.event.getSource()));
        InputDevice device = InputDevice.getDevice(flutterKeyEvent.event.getDeviceId());
        if (device == null || Build.VERSION.SDK_INT < 19) {
            productId = 0;
        } else {
            vendorId = device.getVendorId();
            productId = device.getProductId();
        }
        map.put("vendorId", Integer.valueOf(vendorId));
        map.put("productId", Integer.valueOf(productId));
        map.put("deviceId", Integer.valueOf(flutterKeyEvent.event.getDeviceId()));
        map.put("repeatCount", Integer.valueOf(flutterKeyEvent.event.getRepeatCount()));
    }

    public static class FlutterKeyEvent {
        public final Character complexCharacter;
        public final KeyEvent event;

        public FlutterKeyEvent(KeyEvent keyEvent) {
            this(keyEvent, null);
        }

        public FlutterKeyEvent(KeyEvent keyEvent, Character ch) {
            this.event = keyEvent;
            this.complexCharacter = ch;
        }
    }
}
