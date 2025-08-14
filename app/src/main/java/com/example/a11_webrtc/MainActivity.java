package com.example.a11_webrtc;

import static com.example.a11_webrtc.NicknameSet.socket;

import androidx.activity.OnBackPressedCallback;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.LinearLayoutManager;

import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Color;
import android.media.AudioManager;
import android.os.Bundle;
import android.os.Handler;
import android.util.Log;

import com.example.a11_webrtc.databinding.ActivityMainBinding;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;
import org.webrtc.AudioSource;
import org.webrtc.AudioTrack;
import org.webrtc.Camera1Enumerator;
import org.webrtc.Camera2Enumerator;
import org.webrtc.CameraEnumerator;
import org.webrtc.CameraVideoCapturer;
import org.webrtc.DataChannel;
import org.webrtc.DefaultVideoDecoderFactory;
import org.webrtc.DefaultVideoEncoderFactory;
import org.webrtc.EglBase;
import org.webrtc.IceCandidate;
import org.webrtc.MediaConstraints;
import org.webrtc.MediaStream;
import org.webrtc.MediaStreamTrack;
import org.webrtc.PeerConnection;
import org.webrtc.PeerConnectionFactory;
import org.webrtc.RTCStatsCollectorCallback;
import org.webrtc.RTCStatsReport;
import org.webrtc.RendererCommon;
import org.webrtc.RtpReceiver;
import org.webrtc.RtpSender;
import org.webrtc.RtpTransceiver;
import org.webrtc.SdpObserver;
import org.webrtc.SessionDescription;
import org.webrtc.SoftwareVideoDecoderFactory;
import org.webrtc.SoftwareVideoEncoderFactory;
import org.webrtc.SurfaceTextureHelper;
import org.webrtc.SurfaceViewRenderer;
import org.webrtc.VideoCapturer;
import org.webrtc.VideoDecoderFactory;
import org.webrtc.VideoEncoderFactory;
import org.webrtc.VideoSource;
import org.webrtc.VideoTrack;

import java.net.URISyntaxException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;

import io.socket.client.IO;
import io.socket.client.Socket;

public class MainActivity extends AppCompatActivity {
    private ActivityMainBinding binding;
    private static final int MY_PERMISSIONS_REQUEST_CAMERA_AND_AUDIO = 1;

    //    private PeerConnectionFactory factory;
    private PeerConnection peerConnection;
    //    private Socket socket;
//    private EglBase eglBase;
    private EglBase.Context eglBaseContext;
    private VideoCapturer videoCapturer;
    private AudioSource audioSource;
    private VideoSource videoSource;
    private VideoTrack localVideoTrack;
    private AudioTrack localAudioTrack;

    public static final String VIDEO_TRACK_ID = "ARDAMSv0";
    public static final String AUDIO_TRACK_ID = "ODDTAK3Q";
    SurfaceTextureHelper surfaceTextureHelper;
    EglBase rootEglBase;
    public PeerConnectionFactory peerConnectionFactory;
    List<PeerConnection.IceServer> iceServers;
    ArrayList<String> userNicknames = new ArrayList();
    HashMap<String, String> userId_nick_hash = new HashMap<>();
    //    private UserAdapter userListAdapter;
//    private UserAdapter requestListAdapter;
//    String myId;
    String myNick;
    String roomName;
    VideoTrack remoteVideoTrack;

    Boolean isFrontCam = true;
    Boolean isSoundOn = true;
    Boolean isWindowOn = true;
    private RtpSender videoTrackSender;
    private RtpSender audioTrackSender;

    //    private final String IP_ADDRESS = "192.168.0.168"; //2학원
    //    private final String IP_ADDRESS = "192.168.0.26"; //3학원
    //    private final String IP_ADDRESS = "192.168.0.4"; //집


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        Intent intent = getIntent();
        myNick = intent.getStringExtra("nickname");
        roomName = intent.getStringExtra("roomName");
        binding.myNickname.setText(myNick);
        binding.room.setText(roomName);
//        setAdapter();

        //시그널링 서버에 내 닉네임 전송
        sendMyNickname(myNick);

        Log.d("socket", "시그널링 서버에 내 닉네임 전송");


        // Socket.IO 연결
        try {
////            socket = IO.socket("http://127.0.0.1:3000"); // 서버 URL
//            socket = IO.socket("http://192.168.0.4:3000"); // 서버 URL 집
////            socket = IO.socket("http://192.168.0.168:3000"); // 서버 URL 2학원
//            socket.connect();


            socket.on("mediaOffer", args -> {
                // mediaOffer 이벤트 처리
                Log.d("socket", "다른 유저로부터 mediaOffer 전송 받음");
                JSONObject offerData = (JSONObject) args[0];
                final String sdp;
                final String fromId; //offer를 보낸 유저의 id
                try {
                    sdp = offerData.getString("offer");
                    fromId = offerData.getString("from"); // 오퍼를 보낸 피어의 ID
                } catch (JSONException e) {
                    throw new RuntimeException(e);
                }

                if (peerConnection == null) {
                    Log.d("peerConnection", "peerConnection null값 ");
                    initializePeerConnection();
                    addMediaTrack(localVideoTrack, localAudioTrack); //peerConnection객체에 트랙 설정
                }

                // 상대가 보낸 sdp를 peerConnection에 설정
                peerConnection.setRemoteDescription(new SdpObserver() {
                    @Override
                    public void onCreateSuccess(SessionDescription sdp) {
                        //SessionDescription 객체 생성이 성공했을 때 호출
                        Log.d("socket", "SessionDescription 객체 생성 성공");
                    }

                    @Override
                    public void onSetSuccess() {
                        //상대가 보낸 sdp가 성공적으로 peerConnection에 설정되면 호출
                        Log.d("socket", "상대가 보낸 sdp가 성공적으로 peerConnection에 설정");
                        // 앤서 생성
                        peerConnection.createAnswer(new SdpObserver() {
                            @Override
                            public void onCreateSuccess(SessionDescription sessionDescription) {
                                //앤서가 성공적으로 생성되면 호출
                                Log.d("socket", "answer sdp가 성공적으로 생성");
                                // 로컬 설명으로 앤서 설정
                                peerConnection.setLocalDescription(this, sessionDescription);

                                sendMediaAnswer(sessionDescription, fromId);
                            }

                            @Override
                            public void onSetSuccess() {
                                // answer sdp가 PeerConnection 객체에 성공적으로 설정되었을 때 호출
                                Log.d("socket", "answer sdp가 PeerConnection 객체에 성공적으로 설정");

                            }

                            @Override
                            public void onCreateFailure(String error) {
                                //SDP 생성에 실패했을 때 호출
                                Log.d("socket", "answer sdp 생성 실패");
                            }

                            @Override
                            public void onSetFailure(String error) {
                                //SDP 설정에 실패했을 때 호출
                                Log.d("socket", "answer sdp 설정 실패");
                            }
                        }, new MediaConstraints());
                    }

                    @Override
                    public void onCreateFailure(String error) {
                        Log.d("socket", "SessionDescription 객체 생성 실패");
                    }

                    @Override
                    public void onSetFailure(String error) {
                        Log.d("socket", "상대가 보낸 sdp peerConnection에 설정 실패");
                    }
                }, new SessionDescription(SessionDescription.Type.OFFER, sdp));
            }).on("mediaAnswer", args -> {
                // mediaAnswer 이벤트 처리
                Log.d("socket", "다른 유저로부터 mediaAnswer 전송 받음");
                JSONObject answerData = (JSONObject) args[0];
                final String sdp;
                try {
                    sdp = answerData.getString("answer");
                } catch (JSONException e) {
                    throw new RuntimeException(e);
                }


                if (peerConnection == null) {
                    Log.d("peerConnection", "peerConnection null값 ");
                    initializePeerConnection();
                    addMediaTrack(localVideoTrack, localAudioTrack); //peerConnection객체에 트랙 설정
                }

                peerConnection.setRemoteDescription(new SdpObserver() {
                    @Override
                    public void onCreateSuccess(SessionDescription sdp) {
                        Log.d("socket", "SessionDescription 객체 생성 성공");
                    }

                    @Override
                    public void onSetSuccess() {
                        Log.d("socket", "상대가 보낸 sdp가 성공적으로 peerConnection에 설정");
                    }

                    @Override
                    public void onCreateFailure(String error) {
                        Log.d("socket", "SessionDescription 객체 생성 실패");
                    }

                    @Override
                    public void onSetFailure(String error) {
                        Log.d("socket", "상대가 보낸 sdp peerConnection에 설정 실패");
                    }
                }, new SessionDescription(SessionDescription.Type.ANSWER, sdp));
            }).on("remotePeerIceCandidate", args -> {
                // iceCandidate 이벤트 처리
//                Log.d("socket", "iceCandidate@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@");
                JSONObject data = (JSONObject) args[0];
                try {
                    if (data != null && peerConnection != null) {
                        //원격 피어로부터 받은 ICE 후보자
                        IceCandidate remoteIceCandidate = new IceCandidate(
                                data.getString("sdpMid"),
                                data.getInt("sdpMLineIndex"),
                                data.getString("sdp")
                        );
//                        Log.d("socket", "sdpMLineIndex : " + data.getString("sdpMLineIndex"));
////                        Log.d("socket","sdpMid : " + data.getInt("sdpMid"));
//                        Log.d("socket", "sdp : " + data.getString("sdp"));
                        peerConnection.addIceCandidate(remoteIceCandidate);
                    }
                } catch (JSONException e) {
                    throw new RuntimeException(e);
                }
            }).on(Socket.EVENT_DISCONNECT, args -> {
                // 연결 끊김 시 처리
                Log.d("socket", "소켓 연결 끊김");

            }).on("update-user-list", args -> { //연결된 유저 리스트가 업데이트 된 경우
                JSONArray arrayData = (JSONArray) args[0];
                Log.d("socket", "유저 리스트 업데이트 data");
                Log.d("socket", "유저 리스트 data: " + arrayData);
                userNicknames.clear(); //리스트 리셋

                try {
                    for (int i = 0; i < arrayData.length(); i++) {
                        String nickname = arrayData.getString(i);
                        if (!nickname.equals(myNick)) { //내 닉네임은 리스트에 추가하지 않음
                            userNicknames.add(nickname);
                        }
                    }
                    // 여기에서 userIds 리스트를 사용
                } catch (JSONException e) {
                    e.printStackTrace();
                }
                Log.d("socket", "유저 리스트 userIds: " + userNicknames);


                runOnUiThread(new Runnable() {
                    @Override
                    public void run() {
                        //연결된 유저가 2명 이상인 경우
                        if (userNicknames.size() >= 1) {
                            Log.d("socket", "유저 수 2명 이상: " + userNicknames); //나 + 상대
                            binding.connectBtn.setBackgroundColor(Color.parseColor("#224FF4"));
                            binding.connectBtn.setClickable(true);
                            binding.otherNickname.setText(userNicknames.get(0));

                        } else { //1명 이하인 경우
                            Log.d("socket", "유저 수 1명 이하: " + userNicknames);
                            binding.connectBtn.setBackgroundColor(Color.parseColor("#9D9D9D"));
                            binding.connectBtn.setClickable(false);

                            binding.otherNickname.setText("");
                        }
                    }
                });


            }).on("completeLeave", args -> { //방 나가기 완료
                Log.d("socket", "completeLeave ");
//                disconnectPeerConnection();
                clearResource();

                //---!!!!!!!! 에러 원인. 연결 종료하고 나가기 하면 에러나는 이유는???

//                socket.disconnect(); //----!!!!!!!
                finish();
            }).on("peerDisconnect", args -> { //상대가 방을 나가거나 네트워크가 끊기면 상대와 연결 해제
                Log.d("socket", "peerDisconnect. 상대방이 연결을 끊음");
                binding.disconBtn.setBackgroundColor(Color.parseColor("#9D9D9D"));
                binding.disconBtn.setClickable(false);
                runOnUiThread(() -> {
                    disconnectPeerConnection(); //리소스 정리
                });


            });

        } catch (Exception e) {
            e.printStackTrace();
        }

//        //새로운 EglBase 인스턴스를 생성합니다. 이는 OpenGL ES 컨텍스트를 제공합니다.
//        rootEglBase = EglBase.create();
//        //rootEglBase에서 EGL 컨텍스트를 가져와 eglBaseContext에 할당합니다.
//        eglBaseContext = rootEglBase.getEglBaseContext();
//        //SurfaceTextureHelper는 Android의 WebRTC 라이브러리에서 비디오 프레임 처리에 사용되는 중요한 클래스입니다.
//        // 이 클래스의 주요 역할은 비디오 프레임의 텍스처를 관리하고 OpenGL ES(Embedded Systems) 컨텍스트에서 비디오 프레임을 효율적으로 처리하는 것입니다.
//        //Thread.currentThread().getName()는 현재 스레드의 이름을 제공하고, eglBaseContext는 OpenGL ES 컨텍스트를 나타냅니다.
//        // 이를 통해 SurfaceTextureHelper는 비디오 프레임 처리를 위한 별도의 스레드와 컨텍스트를 설정합니다.
//        surfaceTextureHelper = SurfaceTextureHelper.create(Thread.currentThread().getName(), eglBaseContext);
//        peerConnectionFactory = initializePeerConnectionFactory();
//        iceServers = createIceServerList();
//        initializePeerConnection();
//        localVideoTrack = getLocalVideoTrack(true); //videoTrack 초기화
//        localAudioTrack = getLocalAudioTrack(); //audioTack 초기화
//        addMediaTrack(peerConnection, localVideoTrack, localAudioTrack); //peerConnection객체에 트랙 설정

        // AudioManager 인스턴스를 얻습니다.
        AudioManager audioManager = (AudioManager) getSystemService(Context.AUDIO_SERVICE);

        // 스피커 폰 모드를 활성화합니다.
        audioManager.setSpeakerphoneOn(true);


//        socket.disconnect();


        //연결 버튼
        binding.connectBtn.setOnClickListener(v -> {
            sendOffer();
        });


        //연결 종료버튼 클릭
        binding.disconBtn.setOnClickListener(v -> {
            socket.emit("peerDisconnect", roomName, myNick); //연결 해제
            binding.disconBtn.setBackgroundColor(Color.parseColor("#9D9D9D"));
            binding.disconBtn.setClickable(false);
            disconnectPeerConnection();
        });


        //나가기 버튼
        binding.finishBtn.setOnClickListener(v -> {
            socket.emit("leaveRoom", roomName, myNick);
        });

        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                socket.emit("leaveRoom", roomName, myNick);
            }
        });


        //카메라 전환
        binding.switchCam.setOnClickListener(v ->{
            switchCamera();
        });

        //소리 on/off
        binding.soundSetBtn.setOnClickListener(v -> {
            isSoundOn = !isSoundOn;
            if(isSoundOn){
                binding.soundSetBtn.setText("소리 off");

            } else {
                binding.soundSetBtn.setText("소리 on");
            }

            if (localAudioTrack != null) {
                localAudioTrack.setEnabled(isSoundOn);
            }

        });

        //화면 on/off
        binding.windowSetBtn.setOnClickListener(v -> {

            isWindowOn = !isWindowOn;
            if(isWindowOn){
                binding.windowSetBtn.setText("화면 off");

            } else {
                binding.windowSetBtn.setText("화면 on");
            }

            if (localVideoTrack != null) {
                localVideoTrack.setEnabled(isWindowOn);
            }



        });


        //새로운 EglBase 인스턴스를 생성합니다. 이는 OpenGL ES 컨텍스트를 제공합니다.
        rootEglBase = EglBase.create();
        //rootEglBase에서 EGL 컨텍스트를 가져와 eglBaseContext에 할당합니다.
        eglBaseContext = rootEglBase.getEglBaseContext();
        //SurfaceTextureHelper는 Android의 WebRTC 라이브러리에서 비디오 프레임 처리에 사용되는 중요한 클래스입니다.
        // 이 클래스의 주요 역할은 비디오 프레임의 텍스처를 관리하고 OpenGL ES(Embedded Systems) 컨텍스트에서 비디오 프레임을 효율적으로 처리하는 것입니다.
        //Thread.currentThread().getName()는 현재 스레드의 이름을 제공하고, eglBaseContext는 OpenGL ES 컨텍스트를 나타냅니다.
        // 이를 통해 SurfaceTextureHelper는 비디오 프레임 처리를 위한 별도의 스레드와 컨텍스트를 설정합니다.
        surfaceTextureHelper = SurfaceTextureHelper.create(Thread.currentThread().getName(), eglBaseContext);
        peerConnectionFactory = initializePeerConnectionFactory();
        iceServers = createIceServerList();
        initializePeerConnection();

        Log.d("onResume", "mediaTrack 초기화 @@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@");
        localVideoTrack = getLocalVideoTrack(true); //videoTrack 초기화
        localAudioTrack = getLocalAudioTrack(); //audioTack 초기화
        addMediaTrack(localVideoTrack, localAudioTrack); //peerConnection객체에 트랙 설정

        // 권한 확인 및 요청
        checkAndRequestPermissions();

    }


    private void checkAndRequestPermissions() {
        if (ContextCompat.checkSelfPermission(this, android.Manifest.permission.CAMERA) != PackageManager.PERMISSION_GRANTED
                || ContextCompat.checkSelfPermission(this, android.Manifest.permission.RECORD_AUDIO) != PackageManager.PERMISSION_GRANTED) {

            ActivityCompat.requestPermissions(this,
                    new String[]{android.Manifest.permission.CAMERA, android.Manifest.permission.RECORD_AUDIO},
                    MY_PERMISSIONS_REQUEST_CAMERA_AND_AUDIO);
        } else {
            Log.d("permission", "권한 확인");

            addSinkVideoTrack();

        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == MY_PERMISSIONS_REQUEST_CAMERA_AND_AUDIO) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED && grantResults[1] == PackageManager.PERMISSION_GRANTED) {
                // 권한이 허용됐을 때 실행할 코드

                Log.d("permission", "권한 확인");

                addSinkVideoTrack();

            } else {
                // 권한이 거부됐을 때 실행할 코드
                Log.d("permission", "권한 거부");

            }
        }
    }


    public void addSinkVideoTrack() {

        //renderer.setMirror(false); 이 코드는 안드로이드에서 WebRTC 비디오 스트리밍을 다룰 때 사용되는 SurfaceViewRenderer 객체의 한 기능을 설정하는 부분입니다.
        //renderer 객체의 미러링을 비활성화합니다. 이는 비디오 스트림을 미러링하지 않고 원본 그대로 표시하겠다는 의미입니다.
        //미러링은 화면에 표시되는 이미지나 비디오를 거울처럼 반전시키는 것을 의미합니다. 특히, 전면 카메라(셀피 카메라)로 촬영할 때 많이 사용됩니다.
        // 사용자가 화면을 볼 때 자신의 모습이 실제 거울에 비친 것처럼 보이게 하기 위해 이미지를 수평으로 반전시킵니다.
        binding.myVideo.setMirror(false);

        //renderer 객체를 초기화합니다. 여기서 eglBaseContext는 OpenGL ES 컨텍스트를 나타냅니다. 이는 비디오 렌더링에 사용됩니다.
        //RendererCommon.RendererEvents()는 비디오 렌더링 이벤트에 대한 콜백을 정의하는 익명 클래스입니다.
        //onFirstFrameRendered: 첫 프레임이 렌더링될 때 호출됩니다. 여기서는 로그를 출력합니다.
        //onFrameResolutionChanged: 프레임의 해상도나 회전이 변경될 때 호출됩니다. 여기서도 로그를 출력합니다.
        binding.myVideo.init(eglBaseContext, new RendererCommon.RendererEvents() {
            //첫 번째 프레임이 렌더링되면 콜백이 실행됩니다.
            @Override
            public void onFirstFrameRendered() {
                Log.i("RendererEvents", "onFirstFrameRendered");
//                box.setVisiProfile(false);

            }

            //렌더링된 프레임 해상도 또는 회전이 변경되면 콜백이 실행됩니다.
            @Override
            public void onFrameResolutionChanged(int i, int i1, int i2) {
                Log.i("RendererEvents", "onFrameResolutionChanged");

            }

        });


        // 비디오 트랙을 renderer에 연결합니다. true는 전면 카메라를 사용하겠다는 의미입니다.
        localVideoTrack.addSink(binding.myVideo);
    }

    //이 메소드는 Android 앱에서 WebRTC를 사용하여 로컬 비디오 트랙을 생성하는 과정을 담고 있습니다.
    // 내 기기의 (카메라 소스로 얻은) video track을 반환한다.
    //getLocalVideo라는 공개 메소드를 정의합니다. 이 메소드는 boolean 타입의 status 매개변수를 받아, 이를 기반으로 앞 또는 뒤 카메라를 선택합니다.
    public VideoTrack getLocalVideoTrack(boolean status) {
        // 앞 카메라 요청
        //createCameraCapturer 메소드를 호출하여 VideoCapturer 객체를 초기화합니다. status 값에 따라 전면 또는 후면 카메라를 선택합니다.
        videoCapturer = createCameraCapturer(status);
        Log.w("createCameraCapturer", videoCapturer.toString());

        //이 코드 부분은 WebRTC 기반 애플리케이션에서 비디오 소스를 생성하는 과정을 다룹니다.
        //여기서 createVideoSource 메소드는 VideoSource 객체를 생성합니다.
        // VideoSource 객체는 비디오 데이터의 소스를 나타내며, 이 데이터는 나중에 통신 상대방에게 전송됩니다.
        //videoCapturer.isScreencast()는 VideoCapturer 객체의 메소드로,
        // 현재 캡처 중인 것이 스크린 캐스팅(화면 공유)인지 아니면 카메라 캡처인지를 나타냅니다.
        // 스크린 캐스팅이라면 이 메소드는 true를 반환하고, 그렇지 않으면 false를 반환합니다.
        VideoSource videoSource = peerConnectionFactory.createVideoSource(videoCapturer.isScreencast());

        //videoCapturer를 초기화합니다
        //surfaceTextureHelper: 비디오 프레임을 처리하고 텍스처로 관리하는 데 사용됩니다. 이는 비디오 프레임을 OpenGL ES 컨텍스트에서 렌더링하기 위해 필요합니다.
        //videoSource.getCapturerObserver(): VideoSource의 캡처 관찰자(observer)를 가져옵니다.
        // 이 관찰자는 비디오 캡처 이벤트(예: 캡처 시작, 캡처 중지, 프레임 도착 등)를 수신하고 처리합니다.
        videoCapturer.initialize(surfaceTextureHelper, getApplicationContext(), videoSource.getCapturerObserver());
        /* 비디오 프레임 처리
        비디오 프레임 처리는 이러한 각각의 프레임을 캡처, 변환, 표시 또는 저장하는 작업을 의미합니다.
        예를 들어, 카메라에서 캡처한 원시 비디오 데이터를 압축하거나, 특정 형식으로 변환하는 작업 등이 포함됩니다.*/


        // 비디오 캡쳐 : getUserMedia 로 스트림 받아오기 시작?

        //videoCapturer 객체의 startCapture 메소드를 호출하여 비디오 캡처를 시작합니다.
        //240, 320, 30은 비디오 캡처의 설정을 나타냅니다:
        //첫 번째 숫자 240은 비디오의 너비(픽셀 단위)입니다.
        //두 번째 숫자 320은 비디오의 높이(픽셀 단위)입니다.
        //세 번째 숫자 30은 초당 프레임 수(FPS)를 의미합니다.
        //이 설정은 카메라가 캡처할 비디오의 해상도와 프레임 속도를 지정합니다.
        videoCapturer.startCapture(600, 480, 10);

        //peerConnectionFactory 객체를 사용하여 새로운 VideoTrack를 생성합니다. 이 VideoTrack는 캡처된 비디오 스트림을 나타냅니다.
        //VIDEO_TRACK_ID는 이 비디오 트랙의 고유 식별자(ID)입니다. 이 ID는 트랙을 구별하는 데 사용됩니다.
        //videoSource는 VideoCapturer에서 생성된 비디오 소스를 나타냅니다. 이 소스는 위에서 초기화된 VideoCapturer를 통해 캡처된 비디오 데이터를 제공합니다.
        localVideoTrack = peerConnectionFactory.createVideoTrack(VIDEO_TRACK_ID, videoSource);

        return localVideoTrack;

    }


    //이 코드는 Android 앱에서 카메라를 사용하여 비디오 캡쳐 객체를 생성하는 과정을 담고 있습니다
    //이 메소드는 boolean 타입의 매개변수 isFront를 받아, 전면 카메라를 사용할 것인지, 후면 카메라를 사용할 것인지를 결정합니다.
    private VideoCapturer createCameraCapturer(boolean isFront) {

        /*API 버전: Camera1Enumerator는 구버전 Camera1 API를, Camera2Enumerator는 새로운 Camera2 API를 사용합니다.
        기능성: Camera2 API는 더 많은 기능과 세밀한 제어를 제공하지만, 구현이 복잡합니다.
        호환성: Camera1 API는 오래된 Android 기기와 더 호환되며, Camera2 API는 새로운 기기에서 더 잘 작동합니다.*/

        //Camera1Enumerator 객체를 생성합니다. 이 객체는 사용 가능한 카메라 장치를 열거(목록화)하는 데 사용됩니다. false 매개변수는 기본 카메라 API를 사용하겠다는 의미입니다.
        Camera1Enumerator enumerator = new Camera1Enumerator(false);
        //사용 가능한 카메라 장치의 이름 목록을 가져옵니다.
        final String[] deviceNames = enumerator.getDeviceNames();

        // 사용 가능한 각 카메라 장치에 대해 반복문을 실행합니다.
        for (String deviceName : deviceNames) {

            //isFront가 true이면 전면 카메라, false이면 후면 카메라를 확인합니다.
            if (isFront ? enumerator.isFrontFacing(deviceName) : enumerator.isBackFacing(deviceName)) {

                //해당 카메라 장치를 사용하여 VideoCapturer 객체를 생성합니다.
                //CameraEventsHandler는 카메라 관련 이벤트를 처리하는 핸들러입니다.
                VideoCapturer videoCapturer = enumerator.createCapturer(deviceName, new CameraVideoCapturer.CameraEventsHandler() {
                    @Override
                    public void onCameraError(String s) {
                        Log.w("onCameraError", s);
                    }

                    @Override
                    public void onCameraDisconnected() {
                        Log.w("onCameraDisconnected", "");

                    }

                    @Override
                    public void onCameraFreezed(String s) {
                        Log.w("onCameraFreezed", s);

                    }

                    @Override
                    public void onCameraOpening(String s) {
                        Log.w("onCameraOpening", s);

                    }

                    @Override
                    public void onFirstFrameAvailable() {
                        Log.w("onFirstFrameAvailable", "");

                    }

                    @Override
                    public void onCameraClosed() {
                        Log.w("onCameraClosed", "");
                    }
                });

                //만약 VideoCapturer 객체가 성공적으로 생성되었다면, 이 객체를 반환합니다.
                if (videoCapturer != null) {
                    return videoCapturer;
                }
            }
        }

        //사용 가능한 카메라가 없거나, 적절한 VideoCapturer 객체를 생성하지 못했을 경우, null을 반환합니다.
        return null;

    }


    private void sendMediaOffer(SessionDescription localPeerOffer, String to) {
        Log.d("socket", "offer sdp 전송");
        JSONObject offerData = new JSONObject();
        try {
            offerData.put("offer", localPeerOffer.description);
            offerData.put("from", myNick); //사용자의 id
            offerData.put("to", to);

            socket.emit("mediaOffer", roomName, offerData);

        } catch (JSONException e) {
            e.printStackTrace();
        }
    }

    private void sendMediaAnswer(SessionDescription localPeerAnswer, String to) {
        Log.d("socket", "answer sdp 전송");
        try {
            JSONObject answerData = new JSONObject();
            answerData.put("answer", localPeerAnswer.description);
            answerData.put("from", myNick);//사용자의 id
            answerData.put("to", to);
            socket.emit("mediaAnswer", roomName, answerData);
        } catch (JSONException e) {
            e.printStackTrace();
        }
    }

    private void sendMyNickname(String my_nick) {
        Log.d("socket", "닉네임 시그널링 서버로 전송, nick : " + my_nick);
        try {
            JSONObject nickData = new JSONObject();
            nickData.put("nickname", my_nick);
            socket.emit("addUserNick", roomName, nickData);
        } catch (JSONException e) {
            e.printStackTrace();
        }
    }


//    private void setAdapter() {
//        LinearLayoutManager layoutManager = new LinearLayoutManager(getApplicationContext());
//        layoutManager.setOrientation(LinearLayoutManager.VERTICAL); //방향설정
//
//        //연결 가능한 유저 리스트 어뎁터
//        userListAdapter = new UserAdapter(MainActivity.this, userNicknames);
//        binding.userList.setLayoutManager(layoutManager);
//        binding.userList.setAdapter(userListAdapter);
//
//    }

    //peerConnection 객체 초기화 메소드
    private void initializePeerConnection() {
        // WebRTC 연결을 설정할 때 사용되는 RTCConfiguration 객체를 생성하는 부분
        //iceServers는 ICE(Interactive Connectivity Establishment) 서버의 목록을 포함하는 변수
        //이 목록에는 STUN(세션 트래버설 유틸리티즈 네트워킹) 서버와 TURN(트래버설 Using Relays around NAT) 서버의 주소가 포함될 수 있음
        PeerConnection.RTCConfiguration rtcConfig = new PeerConnection.RTCConfiguration(iceServers);
        // PeerConnection 초기화
        peerConnection = peerConnectionFactory.createPeerConnection(rtcConfig, new PeerConnection.Observer() {
            @Override
            public void onSignalingChange(PeerConnection.SignalingState signalingState) {
                // 시그널링 상태가 변경될 때 호출
                Log.d("peerConnection", "시그널링 상태 변경: " + signalingState.toString());

            }

            @Override
            public void onIceConnectionChange(PeerConnection.IceConnectionState iceConnectionState) {
                //ICE 연결 상태가 변경될 때 호출
                Log.d("peerConnection", "ICE 연결 상태 변경: " + iceConnectionState.toString());


                    if(iceConnectionState == PeerConnection.IceConnectionState.CONNECTED){
                        binding.disconBtn.setBackgroundColor(Color.parseColor("#224FF4")); //활성화
                        binding.disconBtn.setClickable(true);

                    } else if(iceConnectionState == PeerConnection.IceConnectionState.DISCONNECTED ||
                        iceConnectionState == PeerConnection.IceConnectionState.FAILED ||
                        iceConnectionState == PeerConnection.IceConnectionState.CLOSED) {
                        binding.disconBtn.setBackgroundColor(Color.parseColor("#9D9D9D"));
                        binding.disconBtn.setClickable(false);
                    }

            }

            @Override
            public void onIceConnectionReceivingChange(boolean var1) {
                //ICE 연결이 새로운 스트림을 수신하고 있는지의 여부가 변경될 때 호출
                Log.d("peerConnection", "ICE 연결이 새로운 스트림을 수신하고 있는지 여부 변경");
            }

            @Override
            public void onIceGatheringChange(PeerConnection.IceGatheringState iceGatheringState) {
                //ICE 후보자 수집 과정의 상태가 변경될 때 호출
                Log.d("peerConnection", "ICE 후보자 수집 상태 변경: " + iceGatheringState.toString());
//
//                peerConnection.getStats(new RTCStatsCollectorCallback() {
//                    @Override
//                    public void onStatsDelivered(RTCStatsReport report) {
//                        Log.d("peerConnection", "RTCStatsReport : " + report);
//                    }
//                });
            }

            @Override
            public void onIceCandidate(IceCandidate candidate) {
                Log.d("peerConnection", "새로운 ICE 후보자 발견");
                // ICE 후보자 정보를 JSON 형식으로 변환
                JSONObject candidateData = new JSONObject();
                try {
                    for (int i = 0; i < userNicknames.size(); i++) {
                        if (!userNicknames.get(i).equals(myNick)) { //사용자를 제외한 다른 유저들에게 offer sdp 전송
//                            Log.d("peerConnection", "candidate 수집 : " + candidate);
//                            Log.d("peerConnection", "sdpMLineIndex : " + candidate.sdpMLineIndex);
//                            Log.d("peerConnection", "sdpMid : " + candidate.sdpMid);
//                            Log.d("peerConnection", "sdp : " + candidate.sdp);

                            candidateData.put("type", candidate);
                            candidateData.put("sdpMLineIndex", candidate.sdpMLineIndex);
                            candidateData.put("sdpMid", candidate.sdpMid);
                            candidateData.put("sdp", candidate.sdp);

                            candidateData.put("from", myNick);
                            candidateData.put("to", userNicknames.get(i));

                            Log.d("peerConnection", "내 닉네임 : " + myNick);
                            Log.d("peerConnection", "상대 유저의 닉네임 : " + userNicknames.get(i));
                            // Socket.IO 클라이언트 라이브러리를 사용하여 시그널링 서버로 메시지 전송
                            socket.emit("iceCandidate", roomName, candidateData);
                        }
                    }

                } catch (JSONException e) {
                    e.printStackTrace();
                }
            }

            @Override
            public void onIceCandidatesRemoved(IceCandidate[] var1) {
                //하나 이상의 ICE 후보자가 제거될 때 호출
                Log.d("peerConnection", "ICE 후보자가 제거");
            }

            @Override
            public void onAddStream(MediaStream var1) {

            }


            @Override
            public void onRemoveStream(MediaStream var1) {
                Log.d("peerConnection", "미디어 스트림이 연결에서 제거");
                //미디어 스트림이 연결에서 제거될 때 호출
            }

            @Override
            public void onDataChannel(DataChannel var1) {
                //새로운 데이터 채널이 피어 연결에 추가될 때 호출
            }

            @Override
            public void onRenegotiationNeeded() {
                Log.d("peerConnection", "peerConnection 협상필요");
            }


            @Override
            public void onAddTrack(RtpReceiver rtpReceiver, MediaStream[] mediaStreams) {

            }


            @Override
            public void onTrack(RtpTransceiver transceiver) {
                PeerConnection.Observer.super.onTrack(transceiver);

                Log.d("peerConnection", "onTrack");
                MediaStreamTrack track = transceiver.getReceiver().track();
                if (track.kind().equals("audio")) {
                    // 오디오 트랙을 처리하는 코드
                    //따로 처리를 하지 않아도 소리는 자동으로 처리됨
                    AudioTrack remoteAudioTrack = (AudioTrack) track;
                    remoteAudioTrack.setVolume(1.0);
                    // 오디오 트랙에 대한 추가적인 처리
                    remoteAudioTrack.setEnabled(true);

                    Log.d("peerConnection", "Remote Audio Track Linked");
                } else if (track.kind().equals("video")) {
                    // 비디오 트랙을 처리하는 기존 코드
                    remoteVideoTrack = (VideoTrack) track;
                    runOnUiThread(() -> {
                        initializeOtherVideo(); //상대방 화면을 띄울 SurfaceViewRenderer 초기화
                        if (remoteVideoTrack != null) {
                            remoteVideoTrack.addSink(binding.otherVideo);
                            Log.d("peerConnection", "Remote Video Track Linked");
                        }
                    });
                }

            }


//            @Override
//            public void onRemoveTrack(RtpReceiver receiver) {
//                PeerConnection.Observer.super.onRemoveTrack(receiver);
//                Log.d("peerConnection", "onRemoveTrack. 연결 중지");
//                disconnectPeerConnection();
//            }
        });
    }

    private PeerConnectionFactory initializePeerConnectionFactory() {
        //PeerConnectionFactory를 초기화합니다. 이 클래스는 WebRTC 연결을 위한 주요 팩토리 역할을 합니다.
        //setEnableInternalTracer(true)는 내부 추적 기능을 활성화하여 디버깅과 성능 모니터링을 용이하게 합니다.
        PeerConnectionFactory.initialize(PeerConnectionFactory.InitializationOptions
                .builder(getApplicationContext())

                .setEnableInternalTracer(true)
//                .setEnableInternalTracer(false)

                .createInitializationOptions());

        //PeerConnectionFactory의 옵션을 설정합니다.
        //Options 객체를 생성하기만 하고, 그 속성이나 구체적인 옵션을 설정하지는 않습니다.
        //PeerConnectionFactory.Options 클래스는 WebRTC 연결을 만들고 관리할 때 사용되는 다양한 설정을 제공합니다.
        // 이 옵션들은 네트워크 행위, 보안 설정, 성능 최적화 등과 관련된 것들일 수 있습니다.
        // 예를 들어, 네트워크 연결 방식, STUN/TURN 서버 설정, 데이터 채널 설정, 오디오/비디오 처리와 관련된 설정 등이 포함될 수 있습니다.
        PeerConnectionFactory.Options options = new PeerConnectionFactory.Options();
        //현재 설정된 옵션을 로그로 출력합니다.
        Log.i("options : ", options.toString());

        //비디오 인코더 및 디코더 팩토리의 선언입니다. 이들은 비디오 스트림의 인코딩 및 디코딩을 담당합니다.
        VideoEncoderFactory encoderFactory;
        VideoDecoderFactory decoderFactory;
        //소프트웨어 기반 비디오 인코더 팩토리를 생성합니다.
        encoderFactory = new SoftwareVideoEncoderFactory();
        decoderFactory = new SoftwareVideoDecoderFactory();

        //PeerConnectionFactory의 인스턴스를 생성합니다.
        //설정된 옵션, 비디오 인코더 팩토리, 비디오 디코더 팩토리를 이용하여 팩토리를 구성합니다.
        //이 팩토리는 WebRTC 연결에 필요한 비디오 및 오디오 트랙을 생성하는 데 사용됩니다.
        PeerConnectionFactory factory = PeerConnectionFactory.builder()
                .setOptions(options)
                .setVideoEncoderFactory(encoderFactory)
                .setVideoDecoderFactory(decoderFactory)
                .createPeerConnectionFactory();

        return factory;
    }

    private List<PeerConnection.IceServer> createIceServerList() {
        List<PeerConnection.IceServer> iceServerList = Arrays.asList(
                PeerConnection.IceServer.builder("stun:stun.relay.metered.ca:80").createIceServer(),
                PeerConnection.IceServer.builder("turn:a.relay.metered.ca:80")
                        .setUsername("eb5fde088a338120ffd5120a")
                        .setPassword("nJX5+wSeQAmKDxax")
                        .createIceServer(),
                PeerConnection.IceServer.builder("turn:a.relay.metered.ca:80?transport=tcp")
                        .setUsername("eb5fde088a338120ffd5120a")
                        .setPassword("nJX5+wSeQAmKDxax")
                        .createIceServer(),
                PeerConnection.IceServer.builder("turn:a.relay.metered.ca:443")
                        .setUsername("eb5fde088a338120ffd5120a")
                        .setPassword("nJX5+wSeQAmKDxax")
                        .createIceServer(),
                PeerConnection.IceServer.builder("turn:a.relay.metered.ca:443?transport=tcp")
                        .setUsername("eb5fde088a338120ffd5120a")
                        .setPassword("nJX5+wSeQAmKDxax")
                        .createIceServer()
        );

        return iceServerList;
    }


    //피어간 연결을 종료하고 리소스를 정리하는 메소드
    private void disconnectPeerConnection() {
//        if (dataChannel != null) {
//            dataChannel.close();
//        }

//        // 비디오 렌더링 뷰를 초기화

        if(remoteVideoTrack != null){
            remoteVideoTrack.removeSink(binding.otherVideo);
            binding.otherVideo.clearImage();
        }


        if (peerConnection != null) {
            peerConnection.close();
            peerConnection = null;
        }

    }

    private void initializeOtherVideo() {
        binding.otherVideo.release();
        //SurfaceViewRenderer 초기화
        //renderer 객체를 초기화합니다. 여기서 eglBaseContext는 OpenGL ES 컨텍스트를 나타냅니다. 이는 비디오 렌더링에 사용됩니다.
        //RendererCommon.RendererEvents()는 비디오 렌더링 이벤트에 대한 콜백을 정의하는 익명 클래스입니다.
        //onFirstFrameRendered: 첫 프레임이 렌더링될 때 호출됩니다. 여기서는 로그를 출력합니다.
        //onFrameResolutionChanged: 프레임의 해상도나 회전이 변경될 때 호출됩니다. 여기서도 로그를 출력합니다.
        binding.otherVideo.setMirror(false);
        binding.otherVideo.init(eglBaseContext, new RendererCommon.RendererEvents() {
            //첫 번째 프레임이 렌더링되면 콜백이 실행됩니다.
            @Override
            public void onFirstFrameRendered() {
                Log.i("RendererEvents", "onFirstFrameRendered");
//                box.setVisiProfile(false);

            }

            //렌더링된 프레임 해상도 또는 회전이 변경되면 콜백이 실행됩니다.
            @Override
            public void onFrameResolutionChanged(int i, int i1, int i2) {
                Log.i("RendererEvents", "onFrameResolutionChanged");
            }
        });

    }


    private AudioTrack getLocalAudioTrack() {
        // 오디오 트랙을 생성하기 위한 오디오 소스 생성
        AudioSource audioSource = peerConnectionFactory.createAudioSource(new MediaConstraints());
        AudioTrack audioTrack = peerConnectionFactory.createAudioTrack(AUDIO_TRACK_ID, audioSource);
        return audioTrack;
    }

    private void addMediaTrack(VideoTrack videoTrack, AudioTrack audioTrack) {
        videoTrackSender = peerConnection.addTrack(videoTrack);
        Log.d("peerConnection", "peerConnection에 VideoTrack 추가");
        Log.d("peerConnection", "localVideoTrack : " + videoTrack);

        // PeerConnection 객체에 오디오 트랙 추가
        audioTrackSender = peerConnection.addTrack(audioTrack);
        peerConnection.getStats(new RTCStatsCollectorCallback() {
            @Override
            public void onStatsDelivered(RTCStatsReport report) {
                Log.d("peerConnection", "RTCStatsReport : " + report);
            }
        });
    }

    //카메라 전환 메소드
    public void switchCamera() {
        isFrontCam = !isFrontCam;

        if (videoCapturer != null) {
            try {
                videoCapturer.stopCapture();
            } catch (InterruptedException e) {
                e.printStackTrace();
            }
        }

        // 새로운 카메라 캡처 생성
        videoCapturer = createCameraCapturer(isFrontCam);
        VideoSource videoSource = peerConnectionFactory.createVideoSource(videoCapturer.isScreencast());
        videoCapturer.initialize(surfaceTextureHelper, getApplicationContext(), videoSource.getCapturerObserver());
        videoCapturer.startCapture(600, 480, 10);

        // 기존 비디오 트랙 업데이트
//        localVideoTrack.removeSink(binding.myVideo);
        localVideoTrack = peerConnectionFactory.createVideoTrack(VIDEO_TRACK_ID, videoSource);

        // 렌더러에 새로운 비디오 트랙 연결
        localVideoTrack.addSink(binding.myVideo);
//        peerConnection.removeTrack(videoTrackSender);
        // 새로운 트랙 생성 및 추가
        videoTrackSender = peerConnection.addTrack(localVideoTrack);


        sendOffer();


//        videoCapturer = createCameraCapturer(useFrontCamera); // 새 카메라로 초기화
//        VideoSource videoSource = peerConnectionFactory.createVideoSource(videoCapturer.isScreencast());
//        videoCapturer.initialize(surfaceTextureHelper, getApplicationContext(), videoSource.getCapturerObserver());
//        videoCapturer.startCapture(120, 120, 10); // 새 비디오 캡처 시작
//
//        localVideoTrack = peerConnectionFactory.createVideoTrack(VIDEO_TRACK_ID, videoSource); // 새 비디오 트랙 생성
//        peerConnection.addTrack(localVideoTrack); // PeerConnection에 새 비디오 트랙 추가
//
//        localVideoTrack.addSink(binding.myVideo); /
    }

    private void sendOffer(){
        //연결 종료 등의 이유로 peerConnection 객체가 null값인 경우 다시 초기화
        Log.d("onResume", "연결 버튼 클릭 @@@@@@@@@@@@@@@@@@@@@@@@@@@@@@@");
        if (peerConnection == null) {
            Log.d("peerConnection", "peerConnection null값 ");
            initializePeerConnection();
            addMediaTrack(localVideoTrack, localAudioTrack); //peerConnection객체에 트랙 설정
        }
        //createOffer 메소드를 호출할 때, WebRTC 프레임워크는 자동으로 해당 피어의 연결 설정에 대한 SDP 오퍼를 생성
        //createOffer: PeerConnection 객체에 SDP 오퍼(연결을 초기화하는데 필요한 메타데이터를 포함하는 정보)를 생성하도록 지시
        //이 메소드는 비동기적으로 작동하며, 결과는 SdpObserver를 통해 처리
        //SdpObserver 인터페이스는 주로 PeerConnection 객체에서 SDP 관련 작업(예: 오퍼 생성, 로컬/원격 설명 설정)의 콜백을 처리하기 위해 사용
        peerConnection.createOffer(new SdpObserver() {
            @Override
            public void onCreateSuccess(SessionDescription sessionDescription) {
                Log.d("createOffer", "sdp offer 성공적으로 생성");
                // SDP 오퍼 생성이 성공적으로 완료되면 호출되는 콜백. 생성된 SessionDescription 객체를 인자로 받음
                //setLocalDescription : WebRTC 피어 연결에서 해당 피어의 '로컬 설명(Local Description)'을 설정하는 데 사용
                peerConnection.setLocalDescription(this, sessionDescription);

                for (int i = 0; i < userNicknames.size(); i++) {
                    if (!userNicknames.get(i).equals(myNick)) { //사용자를 제외한 다른 유저들에게 offer sdp 전송
                        // 시그널링 서버에 오퍼 전송
                        Log.d("socket", "userIds : " + userNicknames);
                        Log.d("socket", "userIds.get(1) : " + userNicknames.get(i));
                        sendMediaOffer(sessionDescription, userNicknames.get(i));
                    }
                }
            }

            @Override
            public void onSetSuccess() {
                Log.d("createOffer", "setLocalDescription 또는 setRemoteDescription 메소드가 성공적으로 완료");
            }
            //setLocalDescription 또는 setRemoteDescription 메소드가 성공적으로 완료되었을 때 호출

            @Override
            public void onCreateFailure(String s) {
                Log.e("createOffer", "sdp offer생성 실패 : " + s);
            }
            // SDP 오퍼 생성에 실패했을 때 호출되는 콜백. 실패 이유를 설명하는 문자열 s를 인자로 받음

            @Override
            public void onSetFailure(String s) {
                Log.e("createOffer", "setLocalDescription 또는 setRemoteDescription 메소드 실행 실패: " + s);
            }
            //setLocalDescription 또는 setRemoteDescription 메소드 실행에 실패했을 때 호출. 실패 이유를 설명하는 문자열 s를 인자로 받음.

            //이 객체는 SDP 오퍼 생성 시 적용할 제약 조건을 정의. 제약 조건은 WebRTC 연결에 사용될 오디오, 비디오 미디어 스트림의 특성을 지정하는 데 사용
        }, new MediaConstraints());

    }


  private void clearResource(){

      if (localVideoTrack != null) {
          localVideoTrack.removeSink(binding.myVideo);
          localVideoTrack.dispose();
      }

      if (localAudioTrack != null) {
          localAudioTrack.dispose();
      }

      if (videoCapturer != null) {
          try {
              videoCapturer.stopCapture();
          } catch (InterruptedException e) {
              e.printStackTrace();
          }
      }

      if (peerConnection != null) {
          peerConnection.close();
          peerConnection = null;
      }

      binding.myVideo.release();
      binding.otherVideo.release();

  }


}