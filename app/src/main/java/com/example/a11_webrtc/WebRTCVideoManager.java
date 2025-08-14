package com.example.a11_webrtc;


import org.webrtc.EglBase;
import org.webrtc.SurfaceViewRenderer;
import org.webrtc.VideoTrack;

public class WebRTCVideoManager {
    private SurfaceViewRenderer localRenderer; // 로컬 비디오를 위한 렌더러
    private SurfaceViewRenderer remoteRenderer; // 원격 비디오를 위한 렌더러
    private EglBase.Context eglBaseContext;

    public WebRTCVideoManager(SurfaceViewRenderer localRenderer, SurfaceViewRenderer remoteRenderer) {
        this.localRenderer = localRenderer;
        this.remoteRenderer = remoteRenderer;

        // EGL 컨텍스트 초기화
        eglBaseContext = EglBase.create().getEglBaseContext();
        localRenderer.init(eglBaseContext, null);
        remoteRenderer.init(eglBaseContext, null);
    }

    public void attachLocalStream(VideoTrack localVideoTrack) {
        localVideoTrack.addSink(localRenderer);
    }

    public void attachRemoteStream(VideoTrack remoteVideoTrack) {
        remoteVideoTrack.addSink(remoteRenderer);
    }

    // 오디오 관리 및 설정은 별도의 AudioManager 설정을 통해 진행
}