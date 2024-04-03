package com.example.collegeromance.Matches;


import android.content.Intent;
import android.os.Bundle;

import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.recyclerview.widget.RecyclerView;

import com.example.collegeromance.Chat.ChatActivity;
import com.example.collegeromance.R;

import de.hdodenhof.circleimageview.CircleImageView;


public class MatchesViewHolders extends RecyclerView.ViewHolder implements View.OnClickListener{
    public TextView mMatchId, mMatchName;
    public CircleImageView mMatchImage;
    public MatchesViewHolders(View itemView) {
        super(itemView);
        itemView.setOnClickListener(this);

        //mMatchId = (TextView) itemView.findViewById(R.id.Matchid);
        mMatchName = (TextView) itemView.findViewById(R.id.MatchName);

        mMatchImage = (CircleImageView) itemView.findViewById(R.id.MatchImage);
    }

    @Override
    public void onClick(View view) {
        Intent intent = new Intent(view.getContext(), ChatActivity.class);
        Bundle b = new Bundle();
        b.putString("matchId", mMatchId.getText().toString());
        intent.putExtras(b);
        intent.putExtra("nameeee",mMatchName.getText().toString());
        //MatchesObject matchesObject = matchesList.get(getAdapterPosition());
        //intent.putExtra("reciverImg", matchesObject.getProfileImageUrl());
        intent.putExtra("uid",mMatchId.getText().toString());
        view.getContext().startActivity(intent);
    }
}