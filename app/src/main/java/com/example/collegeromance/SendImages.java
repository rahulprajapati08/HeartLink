package com.example.collegeromance;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.viewpager.widget.ViewPager;

import android.content.ClipData;
import android.content.Intent;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import com.example.collegeromance.Chat.ChatObject;
import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;
import com.google.firebase.storage.FirebaseStorage;
import com.google.firebase.storage.StorageReference;

import java.net.URI;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.net.URISyntaxException;
public class SendImages extends AppCompatActivity {
    private static final int PICK_IMAGES_REQUEST = 1;
    private static final int MAX_SELECTED_IMAGES = 5; // Set your desired maximum number of selected images

    private ViewPager viewPager;
    private ImagePagerAdapter imagePagerAdapter;
    private List<String> selectedImageUrls;
    List<Uri> uploadimg;
    long unqFile = System.currentTimeMillis();
    FirebaseStorage firebaseStorage = FirebaseStorage.getInstance();
    FirebaseDatabase firebaseDatabase = FirebaseDatabase.getInstance();
    FirebaseAuth auth = FirebaseAuth.getInstance();
    public  static String senderimg;
    public  static String reciverImg;


    String senderroom , reciverroom,reciverimg;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_send_images);
        viewPager = findViewById(R.id.viewPager);
        selectedImageUrls = new ArrayList<>();
        uploadimg = new ArrayList<>();

        // Add a button or any UI element to trigger image selection
        ImageButton selectImagesButton = findViewById(R.id.selectImagesButton);
        ImageButton sendimagebtn = findViewById(R.id.sendImagesButton);

        senderroom = getIntent().getStringExtra("senderroom");
        reciverroom = getIntent().getStringExtra("reciverroom");
        reciverimg = getIntent().getStringExtra("reciverpic");
        selectImagesButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                openGallery();
            }
        });



        sendimagebtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                onBackPressed();
                sendImages(unqFile);
            }
        });
        DatabaseReference reference = firebaseDatabase.getReference().child("Users").child(auth.getUid());
        reference.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                senderimg = snapshot.child("profileImageUrl").getValue().toString();
                reciverImg = reciverimg;
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {

            }
        });
    }

    private void openGallery() {
        Intent intent;
        if (Build.VERSION.SDK_INT < 19) {
            intent = new Intent(Intent.ACTION_GET_CONTENT);
            intent.setType("image/*");
            intent.putExtra(Intent.EXTRA_ALLOW_MULTIPLE, true);
        } else {
            intent = new Intent(Intent.ACTION_OPEN_DOCUMENT);
            intent.addCategory(Intent.CATEGORY_OPENABLE);
            intent.setType("image/*");
            intent.putExtra(Intent.EXTRA_ALLOW_MULTIPLE, true);
        }

        startActivityForResult(Intent.createChooser(intent, "Select Pictures"), PICK_IMAGES_REQUEST);
    }

    private void sendImages(long unqFile){
        StorageReference storageReference = FirebaseStorage.getInstance().getReference(senderroom + "/Media/Images/" + auth.getUid() + "/" + unqFile);

        for(int i=0;i<selectedImageUrls.size();i++){
            Log.d("Firebase Database","Uplaodimg2 "+selectedImageUrls);
            storageReference.putFile(uploadimg.get(i)).addOnSuccessListener(taskSnapshot -> {
                storageReference.getDownloadUrl().addOnSuccessListener(uri -> {
                    String imageURL = uri.toString();
                    String senderId = auth.getUid();
                    String messageType = "Image";
                    Date date = new Date();
                    ChatObject Message = new ChatObject(imageURL, senderId, date.getTime() , messageType);
                    firebaseDatabase.getReference().child("chats")
                            .child(senderroom)
                            .child("messages")
                            .push().setValue(Message)
                            .addOnCompleteListener(new OnCompleteListener<Void>() {
                                @Override
                                public void onComplete(@NonNull Task<Void> task) {
                                    firebaseDatabase.getReference().child("chats")
                                            .child(reciverroom)
                                            .child("messages")
                                            .push().setValue(Message)
                                            .addOnCompleteListener(new OnCompleteListener<Void>() {
                                                @Override
                                                public void onComplete(@NonNull Task<Void> task) {
                                                    // Voice message sent successfully
                                                }
                                            });
                                }
                            });
                });
            }).addOnFailureListener(exception ->{

            });

        }
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        if (requestCode == PICK_IMAGES_REQUEST && resultCode == RESULT_OK) {
            if (data != null) {
                ClipData clipData = data.getClipData();
                if (clipData != null) {
                    // Handle multiple image selection
                    for (int i = 0; i < clipData.getItemCount(); i++) {
                        if (selectedImageUrls.size() < MAX_SELECTED_IMAGES) {
                            Uri imageUri = clipData.getItemAt(i).getUri();
                            uploadimg.add(imageUri);
                            selectedImageUrls.add(imageUri.toString());
                        } else {
                            // Show a message or toast indicating the maximum limit reached
                            Toast.makeText(this, "Maximum number of images reached", Toast.LENGTH_SHORT).show();
                            break;
                        }
                    }
                    Log.d("Firebase Database","Uplaodimg1 "+uploadimg);
                } else {
                    // Handle single image selection
                    if (selectedImageUrls.size() < MAX_SELECTED_IMAGES) {
                        Uri imageUri = data.getData();
                        uploadimg.add(imageUri);
                        selectedImageUrls.add(imageUri.toString());
                    } else {
                        // Show a message or toast indicating the maximum limit reached
                        Toast.makeText(this, "Maximum number of images reached", Toast.LENGTH_SHORT).show();
                    }
                }

                updateCarousel();
            }
        }
    }

    private void updateCarousel() {
        TextView info = findViewById(R.id.select_info);
        TextView swipe = findViewById(R.id.swipe_text);
        ImageView swipe_img = findViewById(R.id.swipe_img);
        // Update the ViewPager with the selected images
        if(!selectedImageUrls.isEmpty()){
            info.setVisibility(View.INVISIBLE);
        }
        if (selectedImageUrls.size()==1){
            swipe.setVisibility(View.INVISIBLE);
            swipe_img.setVisibility(View.INVISIBLE);
        }
        if (selectedImageUrls.size()>1){
            swipe.setVisibility(View.VISIBLE);
            swipe_img.setVisibility(View.VISIBLE);
        }

        imagePagerAdapter = new ImagePagerAdapter(this, selectedImageUrls);
        viewPager.setAdapter(imagePagerAdapter);
    }
}