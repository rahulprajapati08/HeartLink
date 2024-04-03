package com.example.collegeromance;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import android.app.Dialog;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.drawable.Drawable;
import android.net.Uri;
import android.os.Bundle;
import android.os.Environment;
import android.view.View;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;
import com.squareup.picasso.Picasso;
import com.squareup.picasso.Target;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;

public class otherUserProfile extends AppCompatActivity {
    ImageView profilepic;
    long unqFile = System.currentTimeMillis();
    TextView Pname,age,looking,about,interest,location;
    DatabaseReference databaseReference;
    FirebaseDatabase database;
    FirebaseAuth auth;
    ImageButton matchbtn;
    String val;
    String otherid , currentUId;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_other_user_profile);
        profilepic = findViewById(R.id.other_profile);
        Pname = findViewById(R.id.other_name);
        otherid = getIntent().getStringExtra("otheruserid");
        val = getIntent().getStringExtra("intentvalue");
//        if(val.equals("5")){
//            matchbtn.setVisibility(View.INVISIBLE);
//        }else{
//            matchbtn.setVisibility(View.VISIBLE);
//        }
        age = findViewById(R.id.other_age);
        looking = findViewById(R.id.other_looking);
        location = findViewById(R.id.other_location);
        about = findViewById(R.id.other_about);
        interest = findViewById(R.id.other_interest);
        matchbtn = findViewById(R.id.match);
        databaseReference = FirebaseDatabase.getInstance().getReference("Users");
        auth = FirebaseAuth.getInstance();
        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
        if (user != null) {
            // User is signed in, proceed with using user.getUid()
            currentUId = user.getUid();
            // Rest of your code...
        } else {
            // User is not signed in, handle accordingly
        }
        database = FirebaseDatabase.getInstance();
        databaseReference.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                for (DataSnapshot dataSnapshot : snapshot.getChildren()){
                    String userId = dataSnapshot.getKey();
                    String name = "";
                    String profileImageUrl = "";
                    String Age="";
                    String Location="";
                    String Looking="";
                    String About="";
                    String Interst="";
                    if(userId.equals(otherid)) {
                        if (dataSnapshot.child("name").getValue() != null) {
                            name = dataSnapshot.child("name").getValue().toString();
                            Pname.setText(name);
                        }
                        if (dataSnapshot.child("profileImageUrl").getValue() != null) {
                            profileImageUrl = dataSnapshot.child("profileImageUrl").getValue().toString();
                            if(profileImageUrl.equals("default")){
                                Picasso.get().load(R.drawable.avatar).into(profilepic);
                            }else{
                                Picasso.get().load(profileImageUrl).into(profilepic);}
                            String finalProfileImageUrl = profileImageUrl;
                            profilepic.setOnClickListener(new View.OnClickListener() {
                                @Override
                                public void onClick(View view) {
                                    openImageInDialog(finalProfileImageUrl);
                                }
                            });
                        }
                        if (dataSnapshot.child("age").getValue() != null) {
                            Age = dataSnapshot.child("age").getValue().toString();
                            age.setText(Age);
                        }
                        if (dataSnapshot.child("looking_for").getValue() != null) {
                            Looking = dataSnapshot.child("looking_for").getValue().toString();
                            looking.setText(Looking);
                        }
                        if (dataSnapshot.child("location").getValue() != null) {
                            Location = dataSnapshot.child("location").getValue().toString();
                            location.setText(Location);
                        }
                        if (dataSnapshot.child("interests").getValue() != null) {
                            Interst = dataSnapshot.child("interests").getValue().toString();
                            interest.setText(Interst);
                        }
                        if (dataSnapshot.child("about").getValue() != null) {
                            About = dataSnapshot.child("about").getValue().toString();
                            about.setText(About);
                        }
                    }



                }



            }



            @Override
            public void onCancelled(@NonNull DatabaseError error) {

            }
        });

        matchbtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                databaseReference.child(otherid).child("connections").child("yeps").child(currentUId).setValue(true);
                isConnectionMatch(otherid);
            }
        });


    }

    private void openImageInDialog(String imageUrl) {
        Dialog dialog = new Dialog(otherUserProfile.this);
        dialog.setContentView(R.layout.profile_img_preview);

        ImageView imageViewPreview = dialog.findViewById(R.id.imageViewPreview);
        Picasso.get().load(imageUrl).into(imageViewPreview);

        // You can add more features to the dialog, such as pinch-to-zoom, etc.

        dialog.show();



    }

    private void saveBitmapToGallery(Bitmap bitmap) {
        String fileName = unqFile+".png"; // You can generate a unique filename
        File file = new File(Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_PICTURES), fileName);

        try {
            FileOutputStream fos = new FileOutputStream(file);
            bitmap.compress(Bitmap.CompressFormat.PNG, 100, fos);
            fos.flush();
            fos.close();

            // Notify the gallery that a new file has been added
            Intent mediaScanIntent = new Intent(Intent.ACTION_MEDIA_SCANNER_SCAN_FILE);
            mediaScanIntent.setData(Uri.fromFile(file));
            otherUserProfile.this.sendBroadcast(mediaScanIntent);

            Toast.makeText(otherUserProfile.this, "Saved", Toast.LENGTH_SHORT).show();
        } catch (IOException e) {
            e.printStackTrace();
            Toast.makeText(otherUserProfile.this, "Failed to save image", Toast.LENGTH_SHORT).show();
        }
    }

    private void isConnectionMatch(String userId) {
        DatabaseReference currentUserConnectionsDb = databaseReference.child(currentUId).child("connections").child("yeps").child(userId);
        currentUserConnectionsDb.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot dataSnapshot) {
                if (dataSnapshot.exists()){
                    Toast.makeText(otherUserProfile.this, "new Connection", Toast.LENGTH_LONG).show();

                    String key = FirebaseDatabase.getInstance().getReference().child("Chat").push().getKey();

                    databaseReference.child(dataSnapshot.getKey()).child("connections").child("matches").child(currentUId).child("ChatId").setValue(key);
                    databaseReference.child(currentUId).child("connections").child("matches").child(dataSnapshot.getKey()).child("ChatId").setValue(key);
                }
            }

            @Override
            public void onCancelled(DatabaseError databaseError) {
            }
        });
    }
}