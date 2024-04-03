package com.example.collegeromance.Chat;

import android.content.Context;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.example.collegeromance.Matches.MatchesObject;
import com.example.collegeromance.R;
import com.squareup.picasso.Picasso;


import java.util.ArrayList;


import de.hdodenhof.circleimageview.CircleImageView;

public class ChatlistAdapter extends RecyclerView.Adapter<ChatlistAdapter.MyViewHolder> {

    Context context;
    ArrayList<MatchesObject> list;


    public ChatlistAdapter(Context context,ArrayList<MatchesObject> list ) {
        this.context = context;

        this.list = list;


    }

    @NonNull
    @Override
    public MyViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v= LayoutInflater.from(context).inflate(R.layout.chatlist , parent , false);
        return new MyViewHolder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull MyViewHolder holder, int position) {
        MatchesObject user = list.get(position);





        holder.name.setText(user.getName());

        if (user.getProfileImageUrl().equals("default")){
            Picasso.get().load(R.drawable.avatar).into(holder.userimg);
        }else{
        Picasso.get().load(user.getProfileImageUrl()).into(holder.userimg);}

        holder.itemView.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent intent = new Intent(context, ChatActivity.class);
                String pic = "https://firebasestorage.googleapis.com/v0/b/college-romance.appspot.com/o/avatar.png?alt=media&token=6513ceba-83d6-40d9-a72a-07fec22c0fe5";
                intent.putExtra("uid",user.getUserId());
                intent.putExtra("nameeee",user.getName());
                if (user.getProfileImageUrl().equals("default")){
                    intent.putExtra("reciverImg",pic);
                }
                else{
                    intent.putExtra("reciverImg",user.getProfileImageUrl());
                }

                context.startActivity(intent);

            }
        });
    }



    @Override
    public int getItemCount() {
        if (list != null) {
            return list.size();
        } else {
            return 0;
        }
    }


    public static class MyViewHolder extends RecyclerView.ViewHolder{
        TextView name;
        CircleImageView userimg;

        public MyViewHolder(@NonNull View itemView) {
            super(itemView);
            name = itemView.findViewById(R.id.user_name_text);

            userimg = itemView.findViewById(R.id.recent_chat_profile);
        }
    }
}