package com.example.collegeromance.Matches;

import android.content.Context;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.example.collegeromance.Chat.ChatActivity;
import com.example.collegeromance.R;
import com.squareup.picasso.Picasso;

import java.util.List;


public class MatchesAdapter extends RecyclerView.Adapter<MatchesViewHolders>{
    public List<MatchesObject> matchesList;
    private Context context;


    public MatchesAdapter(List<MatchesObject> matchesList, Context context){
        this.matchesList = matchesList;
        this.context = context;
    }

    @Override
    public MatchesViewHolders onCreateViewHolder(ViewGroup parent, int viewType) {

        View layoutView = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_matches, null, false);
//        RecyclerView.LayoutParams lp = new RecyclerView.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
//        layoutView.setLayoutParams(lp);
        MatchesViewHolders rcv = new MatchesViewHolders(layoutView);

        return rcv;
    }

    @Override
    public void onBindViewHolder(MatchesViewHolders holder, int position) {
        MatchesObject object = matchesList.get(position);
        //holder.mMatchId.setText(matchesList.get(position).getUserId());
        holder.mMatchName.setText(matchesList.get(position).getName());
        if(!matchesList.get(position).getProfileImageUrl().equals("default")){
            Glide.with(context).load(object.profileImageUrl).into(holder.mMatchImage);
        }
        else{

                Picasso.get().load(R.drawable.avatar).into(holder.mMatchImage);


        }
        holder.itemView.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent intent = new Intent(view.getContext(), ChatActivity.class);
                Bundle b = new Bundle();
                b.putString("matchId", object.getUserId());
                intent.putExtras(b);
                intent.putExtra("nameeee", object.getName());
                intent.putExtra("reciverImg", object.getProfileImageUrl());
                intent.putExtra("uid", object.getUserId());
                view.getContext().startActivity(intent);
            }
        });
    }

    @Override
    public int getItemCount() {
        return this.matchesList.size();
    }
}