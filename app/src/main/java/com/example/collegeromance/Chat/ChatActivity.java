package com.example.collegeromance.Chat;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.Manifest;
import android.content.ContextWrapper;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.media.MediaPlayer;
import android.media.MediaRecorder;
import android.net.Uri;
import android.os.Bundle;

import com.bumptech.glide.Glide;
import com.devlomi.record_view.OnBasketAnimationEnd;
import com.devlomi.record_view.OnBasketAnimationEnd;
import com.devlomi.record_view.OnRecordClickListener;
import com.devlomi.record_view.OnRecordListener;

import com.devlomi.record_view.RecordButton;
import com.devlomi.record_view.RecordView;
import com.example.collegeromance.R;

import android.os.Environment;
import android.os.SystemClock;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.Chronometer;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.RelativeLayout;
import android.widget.TextView;
import android.widget.Toast;

import com.example.collegeromance.SendImages;
import com.example.collegeromance.otherUserProfile;
import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.ChildEventListener;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;
import com.example.collegeromance.Matches.MatchesActivity;
import com.example.collegeromance.Matches.MatchesAdapter;
import com.example.collegeromance.Matches.MatchesObject;
import com.example.collegeromance.R;
import com.example.collegeromance.Chat.ChatAdapter;
import com.google.firebase.storage.FirebaseStorage;
import com.google.firebase.storage.StorageReference;
import com.squareup.picasso.Picasso;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import androidx.databinding.DataBindingUtil;
import androidx.databinding.ViewDataBinding;

import org.json.JSONObject;

import okhttp3.Call;
import okhttp3.Callback;
import okhttp3.MediaType;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.RequestBody;
import okhttp3.Response;

public class ChatActivity extends AppCompatActivity {




    EditText messageInput;
    ImageButton sendMessageBtn;
    ImageButton backBtn;
    TextView otherUsername;

    ImageView imageView;
    String reciverimg, reciverUid,reciverName,SenderUID;


    long unqFile = System.currentTimeMillis();
    FirebaseDatabase database;
    FirebaseAuth firebaseAuth;
    public  static String senderImg;
    public  static String reciverIImg;



    String senderRoom,reciverRoom;
    RecyclerView messageAdpter;


    ImageButton recordbtn;
    ImageButton stopbtn , camera;

    private static final int PERMISSION_REQUEST_CODE = 123;


    Chronometer chronometer;
    private long pauseOffset;
    private boolean running;

    ArrayList<ChatObject> messagesArrayList;
    ChatAdapter mmessagesAdpter;

    MediaRecorder mediaRecorder;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_chat);
        database = FirebaseDatabase.getInstance();
        firebaseAuth = FirebaseAuth.getInstance();
        backBtn = findViewById(R.id.back_btn);
        reciverName = getIntent().getStringExtra("nameeee");
        reciverimg = getIntent().getStringExtra("reciverImg");
        reciverUid = getIntent().getStringExtra("uid");
        messagesArrayList = new ArrayList<>();

        sendMessageBtn = findViewById(R.id.message_send_btn);
        messageInput = findViewById(R.id.chat_message_input);

        otherUsername = findViewById(R.id.other_username);
        imageView = findViewById(R.id.profile_pic_layout);
        messageAdpter = findViewById(R.id.chat_recycler_view);
        LinearLayoutManager linearLayoutManager = new LinearLayoutManager(this);
        linearLayoutManager.setStackFromEnd(true);
        messageAdpter.setLayoutManager(linearLayoutManager);
        mmessagesAdpter = new ChatAdapter(ChatActivity.this, messagesArrayList);
        messageAdpter.setAdapter(mmessagesAdpter);
        String val = "5";

        if (reciverimg.equals("default")){
            Picasso.get().load(R.drawable.avatars).into(imageView);}
        else{
            Picasso.get().load(reciverimg).into(imageView);
        }
        otherUsername.setText("" + reciverName);
        otherUsername.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent intent = new Intent(ChatActivity.this, otherUserProfile.class);
                intent.putExtra("otheruserid",reciverUid);
                intent.putExtra("intentvalue",val);
                startActivity(intent);
                finish();
            }
        });

        recordbtn = findViewById(R.id.record_btn);
        stopbtn = findViewById(R.id.stop_btn);

        chronometer = findViewById(R.id.chronometer);
        camera = findViewById(R.id.camera);

        SenderUID = firebaseAuth.getUid();

        senderRoom = SenderUID + reciverUid;
        reciverRoom = reciverUid + SenderUID;

        DatabaseReference reference = database.getReference().child("Users").child(firebaseAuth.getUid());
        DatabaseReference chatreference = database.getReference().child("chats").child(senderRoom).child("messages");

        backBtn.setOnClickListener((v) -> {
            onBackPressed();
        });
        camera.setVisibility(View.VISIBLE);
        camera.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent intent = new Intent(ChatActivity.this , SendImages.class);
                intent.putExtra("senderroom",senderRoom);
                intent.putExtra("reciverroom",reciverRoom);
                intent.putExtra("reciverpic",reciverimg);
                startActivity(intent);
                finish();
            }
        });

        chatreference.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                messagesArrayList.clear();
                for (DataSnapshot dataSnapshot : snapshot.getChildren()) {
                    ChatObject messages = dataSnapshot.getValue(ChatObject.class);
                    messagesArrayList.add(messages);
                }
                mmessagesAdpter.notifyDataSetChanged();
             //   Log.d("Firebase Database","Messages"+messagesArrayList.get(0).getMessage());
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {

            }
        });
        reference.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                senderImg = snapshot.child("profileImageUrl").getValue().toString();
                if (reciverimg.equals("default")){
                reciverIImg = "https://firebasestorage.googleapis.com/v0/b/college-romance.appspot.com/o/avatar.png?alt=media&token=6513ceba-83d6-40d9-a72a-07fec22c0fe5";}
                else {
                    reciverIImg = reciverimg;
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {

            }
        });

        messageInput.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence charSequence, int i, int i1, int i2) {

            }

            @Override
            public void onTextChanged(CharSequence charSequence, int i, int i1, int i2) {
                if (charSequence.length()>0){
                    recordbtn.setVisibility(View.INVISIBLE);
                    stopbtn.setVisibility(View.INVISIBLE);
                    sendMessageBtn.setVisibility(View.VISIBLE);
                }
                else {
                    recordbtn.setVisibility(View.VISIBLE);
                    stopbtn.setVisibility(View.INVISIBLE);
                    sendMessageBtn.setVisibility(View.INVISIBLE);
                }
            }

            @Override
            public void afterTextChanged(Editable editable) {

            }
        });

        sendMessageBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                String message = messageInput.getText().toString();
                if (message.isEmpty()) {
                    Toast.makeText(ChatActivity.this, "Enter The Message First", Toast.LENGTH_SHORT).show();
                    return;
                }
                messageInput.setText("");
                Date date = new Date();
                ChatObject messagess = new ChatObject(message, SenderUID, date.getTime() , "text");

                database = FirebaseDatabase.getInstance();
                database.getReference().child("chats")
                        .child(senderRoom)
                        .child("messages")
                        .push().setValue(messagess).addOnCompleteListener(new OnCompleteListener<Void>() {
                            @Override
                            public void onComplete(@NonNull Task<Void> task) {
                                database.getReference().child("chats")
                                        .child(reciverRoom)
                                        .child("messages")
                                        .push().setValue(messagess).addOnCompleteListener(new OnCompleteListener<Void>() {
                                            @Override
                                            public void onComplete(@NonNull Task<Void> task) {

                                            }
                                        });
                            }
                        });
            sendNotification(message);
            }
        });



        if (isMicrophonePresent()){
            getMicrophonePermission();
        }




    }

    void sendNotification(String message){
        MatchesObject user = new MatchesObject();
        try {
            JSONObject jsonObject = new JSONObject();

            JSONObject notificationobj = new JSONObject();
            notificationobj.put("title", user.getName());
            notificationobj.put("body",message);

            JSONObject dataobj = new JSONObject();
            dataobj.put("userID",user.getUserId());

            jsonObject.put("notification",notificationobj);
            jsonObject.put("data",dataobj);
            jsonObject.put("to",user.getFcmtoken());
        }catch (Exception exception){

        }

    }
    void callAPI(JSONObject jsonObject){
        MediaType JSON = MediaType.get("application/json");

        OkHttpClient client = new OkHttpClient();
        String url = "https://fcm.googleapis.com/fcm/send";
        RequestBody body = RequestBody.create(jsonObject.toString(),JSON);
        Request request = new Request.Builder()
                .url(url)
                .post(body)
                .header("Authorization","Bearer AAAAOzgHbNU:APA91bH8tzflBnX0Pq4T9E6yKP-y7ro47YQgsg02mFyQuv11dRY8EFSeGtFdXwZB87C7j8QNMG5SIUj2fq-lWxBkDtrFp9d5cmWHcR_25PmF88xSSNsgjx8wWjcTigxPEO9Ee321Rhv4")
                .build();
        client.newCall(request).enqueue(new Callback() {
            @Override
            public void onFailure(@NonNull Call call, @NonNull IOException e) {

            }

            @Override
            public void onResponse(@NonNull Call call, @NonNull Response response) throws IOException {

            }
        });

    }



    public void btnrecordpressed(View v){
        try {
            mediaRecorder = new MediaRecorder();
            mediaRecorder.setAudioSource(MediaRecorder.AudioSource.MIC);
            mediaRecorder.setOutputFormat(MediaRecorder.OutputFormat.THREE_GPP);
            mediaRecorder.setOutputFile(getRecordingPath(unqFile));
            mediaRecorder.setAudioEncoder(MediaRecorder.AudioEncoder.AMR_NB);
            mediaRecorder.prepare();
            mediaRecorder.start();
            Toast.makeText(this, "Recording...", Toast.LENGTH_SHORT).show();
            recordbtn.setVisibility(View.INVISIBLE);
            stopbtn.setVisibility(View.VISIBLE);
            messageInput.setVisibility(View.INVISIBLE);
            chronometer.setVisibility(View.VISIBLE);
            chronometer.setBase(SystemClock.elapsedRealtime() - pauseOffset);
            chronometer.start();
            running = true;
            Log.d("Recording" , "path "+getRecordingPath(unqFile));
        }
        catch (Exception e){
            e.printStackTrace();
        }

    }
    public void btnstoppressed(View v){
        mediaRecorder.stop();
        mediaRecorder.release();
        mediaRecorder=null;
        recordbtn.setVisibility(View.VISIBLE);
        stopbtn.setVisibility(View.INVISIBLE);
        Toast.makeText(this, "Recording stopped", Toast.LENGTH_SHORT).show();
        chronometer.setBase(SystemClock.elapsedRealtime());
        pauseOffset = 0;
        messageInput.setVisibility(View.VISIBLE);
        chronometer.setVisibility(View.INVISIBLE);
        uploadVoiceMessage(unqFile);
    }

    private boolean isMicrophonePresent(){
        if(this.getPackageManager().hasSystemFeature(PackageManager.FEATURE_MICROPHONE)){
            return true;
        }
        else{
            return false;
        }
    }
    private void getMicrophonePermission(){
        if(ContextCompat.checkSelfPermission(this,Manifest.permission.RECORD_AUDIO)==PackageManager.PERMISSION_DENIED){
            ActivityCompat.requestPermissions(this,new String[]{Manifest.permission.RECORD_AUDIO},PERMISSION_REQUEST_CODE);
        }
    }

    private String getRecordingPath(long unqFile){
        ContextWrapper contextWrapper = new ContextWrapper(getApplicationContext());
        File musicDirectory = contextWrapper.getExternalFilesDir(Environment.DIRECTORY_MUSIC);

        File file = new File(musicDirectory , unqFile+".3gp");
        return file.getPath();
    }

    private void uploadVoiceMessage(long unqFile) {





        StorageReference storageReference = FirebaseStorage.getInstance().getReference(senderRoom + "/Media/Recording/" + firebaseAuth.getUid() + "/" + unqFile);



        // Upload the audio file to Firebase Storage
        storageReference.putFile(Uri.fromFile(new File(getRecordingPath(unqFile))))
                .addOnSuccessListener(taskSnapshot -> {
                    // File successfully uploaded
                    // Get the download URL of the uploaded file
                    storageReference.getDownloadUrl().addOnSuccessListener(uri -> {
                        String audioUrl = uri.toString();

        // Save voice message details to Firebase Database
        String senderId = firebaseAuth.getUid();
        String messageType = "voice";
        Date date = new Date();
        ChatObject voiceMessage = new ChatObject(audioUrl, senderId, date.getTime() , messageType);
        database.getReference().child("chats")
                .child(senderRoom)
                .child("messages")
                .push().setValue(voiceMessage)
                .addOnCompleteListener(new OnCompleteListener<Void>() {
                    @Override
                    public void onComplete(@NonNull Task<Void> task) {
                        database.getReference().child("chats")
                                .child(reciverRoom)
                                .child("messages")
                                .push().setValue(voiceMessage)
                                .addOnCompleteListener(new OnCompleteListener<Void>() {
                                    @Override
                                    public void onComplete(@NonNull Task<Void> task) {
                                        // Voice message sent successfully
                                    }
                                });
                    }
                });
                    });
                })
                .addOnFailureListener(exception -> {
                    // Handle unsuccessful uploads
                    // Log the error or notify the user
                });


        // Save voice message details to Firebase Database

    }
    }


