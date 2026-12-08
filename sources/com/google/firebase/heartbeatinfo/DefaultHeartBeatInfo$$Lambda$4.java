package com.google.firebase.heartbeatinfo;

import com.google.firebase.components.ComponentContainer;
import com.google.firebase.components.ComponentFactory;

/* JADX INFO: loaded from: classes.dex */
final /* synthetic */ class DefaultHeartBeatInfo$$Lambda$4 implements ComponentFactory {
    private static final DefaultHeartBeatInfo$$Lambda$4 instance = new DefaultHeartBeatInfo$$Lambda$4();

    private DefaultHeartBeatInfo$$Lambda$4() {
    }

    @Override // com.google.firebase.components.ComponentFactory
    public Object create(ComponentContainer componentContainer) {
        return DefaultHeartBeatInfo.lambda$component$4(componentContainer);
    }
}
