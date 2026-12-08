package com.yihengquan.cpuspeed.flutter;

import io.flutter.plugin.common.MethodChannel;
import kotlin.Metadata;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.internal.FunctionReferenceImpl;

/* JADX INFO: compiled from: SimpleMethodChannel.kt */
/* JADX INFO: loaded from: classes.dex */
@Metadata(bv = {1, 0, 3}, d1 = {"\u0000\b\n\u0000\n\u0002\u0018\u0002\n\u0000\u0010\u0000\u001a\u00020\u0001¢\u0006\u0002\b\u0002"}, d2 = {"<anonymous>", "Lio/flutter/plugin/common/MethodChannel;", "invoke"}, k = 3, mv = {1, 4, 2})
final /* synthetic */ class SimpleMethodChannel$channel$2 extends FunctionReferenceImpl implements Function0<MethodChannel> {
    SimpleMethodChannel$channel$2(SimpleMethodChannel simpleMethodChannel) {
        super(0, simpleMethodChannel, SimpleMethodChannel.class, "setupChannel", "setupChannel()Lio/flutter/plugin/common/MethodChannel;", 0);
    }

    /* JADX WARN: Can't rename method to resolve collision */
    @Override // kotlin.jvm.functions.Function0
    public final MethodChannel invoke() {
        return ((SimpleMethodChannel) this.receiver).setupChannel();
    }
}
