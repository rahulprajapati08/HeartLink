package com.example.collegeromance;

import android.app.Dialog;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.drawable.Drawable;
import android.net.Uri;
import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;

import android.os.Environment;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import com.example.collegeromance.Matches.MatchesObject;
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

import de.hdodenhof.circleimageview.CircleImageView;


public class ProfileFragment extends Fragment {

    CircleImageView profilepic;
    TextView Pname,age,looking,about,interest,location;
    DatabaseReference databaseReference;
    FirebaseDatabase database;
    FirebaseAuth auth;
    Button edit;
    String currentUId;
    long unqFile = System.currentTimeMillis();

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        // Inflate the layout for this fragment
        View view = inflater.inflate(R.layout.fragment_profile, container, false);
        profilepic = view.findViewById(R.id.imageView2);
        Pname = view.findViewById(R.id.profilename);
        age = view.findViewById(R.id.profileage);
        looking = view.findViewById(R.id.looking_for_desc);
        location = view.findViewById(R.id.profilelocation);
        about = view.findViewById(R.id.about_desc);
        interest = view.findViewById(R.id.intersts_desc);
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
        edit = view.findViewById(R.id.edit_profile);
        edit.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent intent = new Intent(getContext(), SettingsActivity.class);
                startActivity(intent);

            }
        });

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
                    if(userId.equals(currentUId)){
                        if(dataSnapshot.child("name").getValue()!=null){
                            name = dataSnapshot.child("name").getValue().toString();
                            Pname.setText(name);
                        }
                        if(dataSnapshot.child("profileImageUrl").getValue()!=null){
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
                        if(dataSnapshot.child("age").getValue()!=null){
                            Age = dataSnapshot.child("age").getValue().toString();
                            age.setText(Age);
                        }
                        if(dataSnapshot.child("looking_for").getValue()!=null){
                            Looking = dataSnapshot.child("looking_for").getValue().toString();
                            looking.setText(Looking);
                        }
                        if(dataSnapshot.child("location").getValue()!=null){
                            Location = dataSnapshot.child("location").getValue().toString();
                            location.setText(Location);
                        }
                        if(dataSnapshot.child("interests").getValue()!=null){
                            Interst = dataSnapshot.child("interests").getValue().toString();
                            interest.setText(Interst);
                        }
                        if(dataSnapshot.child("about").getValue()!=null){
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
        return view;
    }

    private void openImageInDialog(String imageUrl) {
        Dialog dialog = new Dialog(getContext());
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
            getContext().sendBroadcast(mediaScanIntent);

            Toast.makeText(getContext(), "Saved", Toast.LENGTH_SHORT).show();
        } catch (IOException e) {
            e.printStackTrace();
            Toast.makeText(getContext(), "Failed to save image", Toast.LENGTH_SHORT).show();
        }
    }
}