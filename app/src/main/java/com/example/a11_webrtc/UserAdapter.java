package com.example.a11_webrtc;

import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.graphics.Color;
import android.net.Uri;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.recyclerview.widget.RecyclerView;
import androidx.viewpager2.widget.ViewPager2;

import org.webrtc.SurfaceViewRenderer;

import java.util.ArrayList;
import java.util.HashMap;

public class UserAdapter extends RecyclerView.Adapter<UserAdapter.MyViewHolder>{
    private int selectedPosition = -1; // 초기에는 아무것도 선택되지 않음
//    private Context context;
    private ArrayList<String> userNicknames; //유저 id 리스트 (socket.io 아이디)

    public UserAdapter(ArrayList<String> userNicknames) {
//        this.context = context;
        this.userNicknames = userNicknames;
    }

    @NonNull
    @Override
    public MyViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_video_window, parent, false);
        //LayoutInflater는 XML 레이아웃 파일을 View 객체로 변환하는 클래스
        //from(context) 메서드를 통해 현재 Context에 연결된 LayoutInflater 인스턴스를 가져옴
        //inflate() 메서드는 XML 레이아웃 파일을 실제 View 객체로 변환하는 작업
        //parent는 생성된 뷰가 추가될 부모 뷰
        //false는 생성된 뷰가 parent에 즉시 추가되지 않도록 설정

        UserAdapter.MyViewHolder holder = new UserAdapter.MyViewHolder(view);//뷰홀더 객체 생성

        return holder;

    }

    @Override
    public void onBindViewHolder(@NonNull MyViewHolder holder, int position) {
        //유저의 id값 userId변수에 할당

//        holder.window.

    }

    @Override
    public int getItemCount() {
        return userNicknames.size();
    }


    public class MyViewHolder extends RecyclerView.ViewHolder {
        SurfaceViewRenderer window;

        public MyViewHolder(@NonNull View itemView) {
            super(itemView);
            this.window = itemView.findViewById(R.id.window);
        }
    }
}
