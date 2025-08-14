package com.example.a11_webrtc;

import static java.security.AccessController.getContext;

import androidx.appcompat.app.AppCompatActivity;

import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.Log;
import android.widget.Toast;

import com.example.a11_webrtc.databinding.ActivityMainBinding;
import com.example.a11_webrtc.databinding.ActivityNicknameSetBinding;

import org.json.JSONException;
import org.json.JSONObject;
import org.webrtc.IceCandidate;

import java.net.URISyntaxException;

import io.socket.client.IO;
import io.socket.client.Socket;

public class NicknameSet extends AppCompatActivity {
    private ActivityNicknameSetBinding binding;
    private String nick = "";
    private String roomName = "";
    public static Socket socket;


    @Override
    protected void onResume() {
        super.onResume();

        try {
                socket = IO.socket("http://192.168.0.139:3000"); // 서버 URL 2학원
//            socket = IO.socket("http://192.168.0.4:3000"); // 서버 URL 집
//            socket = IO.socket("http://192.168.0.26:3000"); // 서버 URL 3학원
        } catch (URISyntaxException e) {
            throw new RuntimeException(e);
        }
//            socket = IO.socket("http://192.168.0.168:3000"); // 서버 URL 2학원
        socket.connect();
        socket.on(Socket.EVENT_CONNECT, args -> {
            Log.d("socket", "시그널링 서버 연결 성공");
            // 연결 성공 시 처리
//                myId = socket.id(); //myId 변수에 유저의 id값 할당
        });

        //이 리스너 이벤트 메소드는 한 번만 추가
        socket.on("isJoin", args -> {
            String isJoin = (String) args[0];

            Log.d("socket", "서버에 룸 조인 요청에 대한 응답");

            if(isJoin.equals("true")){
                Intent intent = new Intent(NicknameSet.this, MainActivity.class);
                intent.putExtra("nickname", nick);
                intent.putExtra("roomName", roomName);
                startActivity(intent);
            } else {
                runOnUiThread(() -> {
                    Toast.makeText(this, "인원초과", Toast.LENGTH_SHORT).show();
                });
            }
        });

        //닉네임 입력
        binding.editNick.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence charSequence, int i, int i1, int i2) {
            }

            @Override
            public void onTextChanged(CharSequence charSequence, int i, int i1, int i2) {
            }

            @Override
            public void afterTextChanged(Editable editable) {
                nick = binding.editNick.getText().toString();

                if (!nick.equals("") && !roomName.equals("")) {
                    binding.button.setBackgroundColor(Color.parseColor("#224FF4"));
                    binding.button.setClickable(true);


                } else {
                    binding.button.setBackgroundColor(Color.parseColor("#9D9D9D"));
                    binding.button.setClickable(false);
                }
            }
        });


        binding.editRoom.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence charSequence, int i, int i1, int i2) {

            }

            @Override
            public void onTextChanged(CharSequence charSequence, int i, int i1, int i2) {

            }

            @Override
            public void afterTextChanged(Editable editable) {
                roomName = binding.editRoom.getText().toString();

                if (!nick.equals("") && !roomName.equals("")) {
                    binding.button.setBackgroundColor(Color.parseColor("#224FF4"));
                    binding.button.setClickable(true);


                } else {
                    binding.button.setBackgroundColor(Color.parseColor("#9D9D9D"));
                    binding.button.setClickable(false);
                }
            }
        });


        binding.button.setOnClickListener(v -> {

            Log.d("socket", " 서버에 룸 조인 요청");
            // 서버에 룸 조인 요청
            socket.emit("joinRoom", roomName, nick);

        });
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityNicknameSetBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

//        try {
//            socket = IO.socket("http://192.168.0.168:3000"); // 서버 URL 2학원
////            socket = IO.socket("http://192.168.0.4:3000"); // 서버 URL 집
////            socket = IO.socket("http://192.168.0.26:3000"); // 서버 URL 3학원
//        } catch (URISyntaxException e) {
//            throw new RuntimeException(e);
//        }
////            socket = IO.socket("http://192.168.0.168:3000"); // 서버 URL 2학원
//        socket.connect();
//        socket.on(Socket.EVENT_CONNECT, args -> {
//            Log.d("socket", "시그널링 서버 연결 성공");
//            // 연결 성공 시 처리
////                myId = socket.id(); //myId 변수에 유저의 id값 할당
//        });
//
//        //이 리스너 이벤트 메소드는 한 번만 추가
//        socket.on("isJoin", args -> {
//            String isJoin = (String) args[0];
//
//            Log.d("socket", "서버에 룸 조인 요청에 대한 응답");
//
//            if(isJoin.equals("true")){
//                Intent intent = new Intent(NicknameSet.this, MainActivity.class);
//                intent.putExtra("nickname", nick);
//                intent.putExtra("roomName", roomName);
//                startActivity(intent);
//            } else {
//                runOnUiThread(() -> {
//                    Toast.makeText(this, "인원초과", Toast.LENGTH_SHORT).show();
//                });
//            }
//        });
//
//        //닉네임 입력
//        binding.editNick.addTextChangedListener(new TextWatcher() {
//            @Override
//            public void beforeTextChanged(CharSequence charSequence, int i, int i1, int i2) {
//            }
//
//            @Override
//            public void onTextChanged(CharSequence charSequence, int i, int i1, int i2) {
//            }
//
//            @Override
//            public void afterTextChanged(Editable editable) {
//                nick = binding.editNick.getText().toString();
//
//                if (!nick.equals("") && !roomName.equals("")) {
//                    binding.button.setBackgroundColor(Color.parseColor("#224FF4"));
//                    binding.button.setClickable(true);
//
//
//                } else {
//                    binding.button.setBackgroundColor(Color.parseColor("#9D9D9D"));
//                    binding.button.setClickable(false);
//                }
//            }
//        });
//
//
//        binding.editRoom.addTextChangedListener(new TextWatcher() {
//            @Override
//            public void beforeTextChanged(CharSequence charSequence, int i, int i1, int i2) {
//
//            }
//
//            @Override
//            public void onTextChanged(CharSequence charSequence, int i, int i1, int i2) {
//
//            }
//
//            @Override
//            public void afterTextChanged(Editable editable) {
//                roomName = binding.editRoom.getText().toString();
//
//                if (!nick.equals("") && !roomName.equals("")) {
//                    binding.button.setBackgroundColor(Color.parseColor("#224FF4"));
//                    binding.button.setClickable(true);
//
//
//                } else {
//                    binding.button.setBackgroundColor(Color.parseColor("#9D9D9D"));
//                    binding.button.setClickable(false);
//                }
//            }
//        });
//
//
//        binding.button.setOnClickListener(v -> {
//
//            Log.d("socket", " 서버에 룸 조인 요청");
//            // 서버에 룸 조인 요청
//            socket.emit("joinRoom", roomName, nick);
//
//        });
    }

}