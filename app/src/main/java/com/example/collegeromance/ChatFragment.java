package com.example.collegeromance;

import android.annotation.SuppressLint;
import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import com.example.collegeromance.Chat.ChatlistAdapter;
import com.example.collegeromance.Matches.MatchesActivity;
import com.example.collegeromance.Matches.MatchesAdapter;
import com.example.collegeromance.Matches.MatchesObject;
import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;
import com.google.firebase.messaging.FirebaseMessaging;
import com.google.firebase.messaging.FirebaseMessagingService;

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;


public class ChatFragment extends Fragment {

    private RecyclerView mRecyclerView;
    private RecyclerView.Adapter mMatchesAdapter;
    private RecyclerView.LayoutManager mMatchesLayoutManager;
    private String cusrrentUserID;
    Set<MatchesObject> listset;
    public static ArrayList<String> chatrooms;
    Set<String> chatset;
    public String reciverimg, reciverUid,reciverName,SenderUID;
    public String senderRoom,reciverRoom;
    FirebaseAuth auth;

    FirebaseDatabase database;
    DatabaseReference chatroom;
    DatabaseReference databaseReference;
    ArrayList<MatchesObject> list;
    ChatlistAdapter adapter;
    String userId;
    TextView nomatch,nochat;
    private DatabaseReference mUserDatabase;
    RecyclerView userlist;
    @SuppressLint("MissingInflatedId")
    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        // Inflate the layout for this fragment
        View view = inflater.inflate(R.layout.fragment_chat, container, false);
        list = new ArrayList<>();
        listset = new HashSet<>();
        nochat=view.findViewById(R.id.no_chat);
        nomatch = view.findViewById(R.id.no_match);
        cusrrentUserID = FirebaseAuth.getInstance().getCurrentUser().getUid();
        auth = FirebaseAuth.getInstance();
        database = FirebaseDatabase.getInstance();
        chatroom = database.getReference("chats");
        chatrooms = new ArrayList<>();
        chatset = new HashSet<>();
        databaseReference = FirebaseDatabase.getInstance().getReference("Users");
        mRecyclerView = (RecyclerView) view.findViewById(R.id.recyclerViewStories);
        mRecyclerView.setNestedScrollingEnabled(false);
        mRecyclerView.setHasFixedSize(true);
        userId = auth.getCurrentUser().getUid();

        mUserDatabase = FirebaseDatabase.getInstance().getReference().child("Users").child(userId);

        mMatchesLayoutManager = new LinearLayoutManager(getContext(),LinearLayoutManager.HORIZONTAL, false);
        mRecyclerView.setLayoutManager(mMatchesLayoutManager);
        mRecyclerView.addItemDecoration(new MatchDecoration(10));
        mMatchesAdapter = new MatchesAdapter(getDataSetMatches(), getContext());
        mRecyclerView.setAdapter(mMatchesAdapter);

        userlist = view.findViewById(R.id.recyclerView);
        userlist.setHasFixedSize(true);
        userlist.setLayoutManager(new LinearLayoutManager(getContext()));
        adapter = new ChatlistAdapter(getContext(), list);
        userlist.setAdapter(adapter);

        getUserMatchId();
        if (resultsMatches.isEmpty()){
            nomatch.setVisibility(View.VISIBLE);
        }else{
            nomatch.setVisibility(View.GONE);
        }
        FetchChatList();
        if (list.isEmpty()){
            nochat.setVisibility(View.VISIBLE);
        }else{
            nochat.setVisibility(View.GONE);
        }
        getFCMtoken();
        return view;
    }

    void getFCMtoken(){
        FirebaseMessaging.getInstance().getToken().addOnCompleteListener(new OnCompleteListener<String>() {
            @Override
            public void onComplete(@NonNull Task<String> task) {
                if (task.isSuccessful()){
                    String token = task.getResult();
                    Log.i("My token",token);
                    Map userInfo = new HashMap();
                    userInfo.put("fcmtoken",token);
                    mUserDatabase.updateChildren(userInfo);


            }}
        });
    }

    private void getUserMatchId() {

        DatabaseReference matchDb = FirebaseDatabase.getInstance().getReference().child("Users").child(cusrrentUserID).child("connections").child("matches");
        matchDb.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot dataSnapshot) {
                if (dataSnapshot.exists()){
                    for(DataSnapshot match : dataSnapshot.getChildren()){
                        FetchMatchInformation(match.getKey());
                    }
                }
            }

            @Override
            public void onCancelled(DatabaseError databaseError) {

            }
        });
    }

    private void FetchMatchInformation(String key) {
        DatabaseReference userDb = FirebaseDatabase.getInstance().getReference().child("Users").child(key);
        userDb.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot dataSnapshot) {
                if (dataSnapshot.exists()){
                    String userId = dataSnapshot.getKey();
                    String name = "";
                    String profileImageUrl = "";
                    if(dataSnapshot.child("name").getValue()!=null){
                        name = dataSnapshot.child("name").getValue().toString();
                    }
                    if(dataSnapshot.child("profileImageUrl").getValue()!=null){
                        profileImageUrl = dataSnapshot.child("profileImageUrl").getValue().toString();

                    }


                    MatchesObject obj = new MatchesObject(userId, name, profileImageUrl);
                    resultsMatches.add(obj);
                    mMatchesAdapter.notifyDataSetChanged();
                }
                if (resultsMatches.isEmpty()){
                    nomatch.setVisibility(View.VISIBLE);
                }else{
                    nomatch.setVisibility(View.GONE);
                }
            }

            @Override
            public void onCancelled(DatabaseError databaseError) {

            }
        });

    }

    public void FetchChatList(){
        chatroom.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                for (DataSnapshot dataSnapshot : snapshot.getChildren()) {
                    String chatroom = dataSnapshot.getKey();
                    reciverUid = chatroom.replace(cusrrentUserID, "");
                    senderRoom = cusrrentUserID + reciverUid;
                    reciverRoom = reciverUid + cusrrentUserID;

                    if (chatset.add(chatroom)){
                        chatrooms.add(chatroom);}
                }
                Log.d("FirebaseData", "reciver: " + senderRoom );
                adapter.notifyDataSetChanged();
                databaseReference.addValueEventListener(new ValueEventListener() {
                    @Override
                    public void onDataChange(@NonNull DataSnapshot snapshot) {
                        for (DataSnapshot dataSnapshot : snapshot.getChildren()){
                            String userId = dataSnapshot.getKey();
                            String name = "";
                            String profileImageUrl = "";
                            if(dataSnapshot.child("name").getValue()!=null){
                                name = dataSnapshot.child("name").getValue().toString();
                            }
                            if(dataSnapshot.child("profileImageUrl").getValue()!=null){
                                profileImageUrl = dataSnapshot.child("profileImageUrl").getValue().toString();
                            }


                            MatchesObject obj = new MatchesObject(userId, name, profileImageUrl);
                            Log.d("FirebaseData", "reciver: " + obj.getUserId() );

                            for (String chatroom : chatrooms){
                                if (chatroom.contains(cusrrentUserID) && chatroom.contains(obj.getUserId()) && !obj.getUserId().equals(cusrrentUserID)){

                                    if (listset.add(obj)){
                                        list.add(obj);}
                                }}
                            System.out.println(list);

                        }
                        if (list.isEmpty()){
                            nochat.setVisibility(View.VISIBLE);
                        }else{
                            nochat.setVisibility(View.GONE);
                        }

                        adapter.notifyDataSetChanged();

                    }



                    @Override
                    public void onCancelled(@NonNull DatabaseError error) {

                    }
                });



            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {

            }

        });}


    private ArrayList<MatchesObject> resultsMatches = new ArrayList<MatchesObject>();
    private List<MatchesObject> getDataSetMatches() {
        return resultsMatches;
    }
}