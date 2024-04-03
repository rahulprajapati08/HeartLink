package com.example.collegeromance.Chat;

import static com.example.collegeromance.Chat.ChatActivity.reciverIImg;
import static com.example.collegeromance.Chat.ChatActivity.senderImg;
import static com.example.collegeromance.SendImages.reciverImg;
import static com.example.collegeromance.SendImages.senderimg;

import android.app.AlertDialog;
import android.app.Dialog;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.Color;

import android.graphics.drawable.Drawable;
import android.media.MediaPlayer;
import android.net.Uri;
import android.os.Environment;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.SeekBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.example.collegeromance.R;
import com.google.firebase.auth.FirebaseAuth;
import com.squareup.picasso.Picasso;
import com.squareup.picasso.Target;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

import de.hdodenhof.circleimageview.CircleImageView;


public class ChatAdapter extends RecyclerView.Adapter {
    Context context;

    long unqFile = System.currentTimeMillis();
    ArrayList<ChatObject> messagesAdpterArrayList;
    private static final int ITEM_SEND=1;
    private static final int ITEM_RECIVE=2;

    private static final int ITEM_VOICE_SEND = 3;
    private static final int ITEM_VOICE_RECEIVE = 4;

    private static  final int ITEM_IMAGE_SEND = 5;
    private static  final int ITEM_IMAGE_RECEIVE = 6;

    public ChatAdapter(Context context, ArrayList<ChatObject> messagesAdpterArrayList) {
        this.context = context;
        this.messagesAdpterArrayList = messagesAdpterArrayList;
    }

    @NonNull
    @Override
    public RecyclerView.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view;
        switch (viewType) {
            case ITEM_SEND:
                view = LayoutInflater.from(context).inflate(R.layout.sender_layout, parent, false);
                return new senderVierwHolder(view);
            case ITEM_RECIVE:
                view = LayoutInflater.from(context).inflate(R.layout.reciver_layout, parent, false);
                return new reciverViewHolder(view);
            case ITEM_VOICE_SEND:
                // Use a different layout for sender voice messages
                view = LayoutInflater.from(context).inflate(R.layout.voice_sender_layout, parent, false);
                return new VoiceSenderViewHolder(view);
            case ITEM_VOICE_RECEIVE:
                // Use a different layout for receiver voice messages
                view = LayoutInflater.from(context).inflate(R.layout.voice_receiver_layout, parent, false);
                return new VoiceReceiverViewHolder(view);
            case ITEM_IMAGE_SEND:
                view = LayoutInflater.from(context).inflate(R.layout.sendimagelayout, parent, false);
                return new SendImageViewHolder(view);
            case ITEM_IMAGE_RECEIVE:
                view = LayoutInflater.from(context).inflate(R.layout.reciveimagelayout, parent, false);
                return new ReciverImageViewHolder(view);
            default:
                // Handle other view types or throw an exception
                throw new IllegalArgumentException("Invalid view type");
        }

    }

    @Override
    public void onBindViewHolder(@NonNull RecyclerView.ViewHolder holder, int position) {
        ChatObject messages = messagesAdpterArrayList.get(position);
        holder.itemView.setOnLongClickListener(new View.OnLongClickListener() {
            @Override
            public boolean onLongClick(View view) {
                new AlertDialog.Builder(context).setTitle("Delete")
                        .setMessage("Are you sure you want to delete this message?")
                        .setPositiveButton("Yes", new DialogInterface.OnClickListener() {
                            @Override
                            public void onClick(DialogInterface dialogInterface, int i) {

                            }
                        }).setNegativeButton("No", new DialogInterface.OnClickListener() {
                            @Override
                            public void onClick(DialogInterface dialogInterface, int i) {
                                dialogInterface.dismiss();
                            }
                        }).show();

                return false;
            }
        });
        if (holder instanceof VoiceSenderViewHolder) {
            VoiceSenderViewHolder voiceSenderViewHolder = (VoiceSenderViewHolder) holder;
            if (senderImg.equals("default")){
                Picasso.get().load(R.drawable.user).into(voiceSenderViewHolder.circleImageView);}
            else{
                Picasso.get().load(senderImg).into(voiceSenderViewHolder.circleImageView);
            }
            ((VoiceSenderViewHolder) holder).play.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    MediaPlayer mediaPlayer = new MediaPlayer();
                    try {
                        mediaPlayer.setDataSource(messages.getMessage());
                        mediaPlayer.prepare();
                        mediaPlayer.start();
                    } catch (IOException e) {
                        e.printStackTrace();
                    }
                    voiceSenderViewHolder.pause.setVisibility(View.VISIBLE);
                    voiceSenderViewHolder.play.setVisibility(View.INVISIBLE);
                    voiceSenderViewHolder.pause.setOnClickListener(new View.OnClickListener() {
                        @Override
                        public void onClick(View view) {
                            mediaPlayer.pause();
                            voiceSenderViewHolder.pause.setVisibility(View.INVISIBLE);
                            voiceSenderViewHolder.play.setVisibility(View.VISIBLE);
                        }
                    });
                    voiceSenderViewHolder.seekBar.setMax(mediaPlayer.getDuration());
                    voiceSenderViewHolder.seekBar.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
                        @Override
                        public void onProgressChanged(SeekBar seekBar, int i, boolean b) {

                        }

                        @Override
                        public void onStartTrackingTouch(SeekBar seekBar) {

                        }

                        @Override
                        public void onStopTrackingTouch(SeekBar seekBar) {
                            mediaPlayer.seekTo(seekBar.getProgress());
                        }
                    });
                    Thread updateSeek;
                    updateSeek = new Thread(){
                        @Override
                        public void run() {
                            int currentPosition = 0;
                            try{
                                while(currentPosition<mediaPlayer.getDuration()){
                                    currentPosition = mediaPlayer.getCurrentPosition();
                                    voiceSenderViewHolder.seekBar.setProgress(currentPosition);
                                    sleep(800);
                                }
                            }
                            catch (Exception e){
                                e.printStackTrace();
                            }
                        }
                    };
                    updateSeek.start();

                }

            });


        } else if (holder instanceof reciverViewHolder) {
            reciverViewHolder receiverViewHolder = (reciverViewHolder) holder;
            receiverViewHolder.msgtxt.setText(messages.getMessage());
            if (reciverIImg.equals("default")){
                Picasso.get().load(R.drawable.user).into(receiverViewHolder.circleImageView);
            }else{
            Picasso.get().load(reciverIImg).into(receiverViewHolder.circleImageView);}
            // Bind data to reciverViewHolder
        }
        else if (holder instanceof SendImageViewHolder) {
            SendImageViewHolder sendImageHolder = (SendImageViewHolder) holder;
            // Bind data for sender image layout
            if (senderImg.equals("default")){
            Picasso.get().load(R.drawable.user).into(sendImageHolder.circleImageView);}
            else{
                Picasso.get().load(senderImg).into(sendImageHolder.circleImageView);
            }
            Picasso.get().load(messages.getMessage()).into(sendImageHolder.imageView);
            sendImageHolder.imageView.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    openImageInDialog(messages.getMessage());
                }
            });
        } else if (holder instanceof ReciverImageViewHolder) {
            ReciverImageViewHolder receiveImageHolder = (ReciverImageViewHolder) holder;
            // Bind data for receiver image layout
            if (reciverIImg.equals("default")){
                Picasso.get().load(R.drawable.user).into(receiveImageHolder.circleImageView);
            }else{
                Picasso.get().load(reciverIImg).into(receiveImageHolder.circleImageView);}
            Picasso.get().load(messages.getMessage()).into(receiveImageHolder.imageView);
            receiveImageHolder.imageView.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    openImageInDialog(messages.getMessage());
                }
            });
        }
        else if (holder instanceof senderVierwHolder) {
            senderVierwHolder sendViewHolder = (senderVierwHolder) holder;
            sendViewHolder.msgtxt.setText(messages.getMessage());
            if (senderImg.equals("default")){
                Picasso.get().load(R.drawable.user).into(sendViewHolder.circleImageView);}
            else{
                Picasso.get().load(senderImg).into(sendViewHolder.circleImageView);
            }
            // Bind data to reciverViewHolder
        }else if (holder instanceof VoiceReceiverViewHolder) {
            VoiceReceiverViewHolder voicereceiveViewHolder = (VoiceReceiverViewHolder) holder;
            if (reciverIImg.equals("default")){
                Picasso.get().load(R.drawable.user).into(voicereceiveViewHolder.circleImageView);
            }else{
                Picasso.get().load(reciverIImg).into(voicereceiveViewHolder.circleImageView);}
            ((VoiceReceiverViewHolder) holder).play.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    MediaPlayer mediaPlayer = new MediaPlayer();
                    try {
                        mediaPlayer.setDataSource(messages.getMessage());
                        mediaPlayer.prepare();
                        mediaPlayer.start();
                    } catch (IOException e) {
                        e.printStackTrace();
                    }
                    voicereceiveViewHolder.pause.setVisibility(View.VISIBLE);
                    voicereceiveViewHolder.play.setVisibility(View.INVISIBLE);
                    voicereceiveViewHolder.pause.setOnClickListener(new View.OnClickListener() {
                        @Override
                        public void onClick(View view) {
                            mediaPlayer.pause();
                            voicereceiveViewHolder.pause.setVisibility(View.INVISIBLE);
                            voicereceiveViewHolder.play.setVisibility(View.VISIBLE);
                        }
                    });
                    voicereceiveViewHolder.seekBar.setMax(mediaPlayer.getDuration());
                    voicereceiveViewHolder.seekBar.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
                        @Override
                        public void onProgressChanged(SeekBar seekBar, int i, boolean b) {

                        }

                        @Override
                        public void onStartTrackingTouch(SeekBar seekBar) {

                        }

                        @Override
                        public void onStopTrackingTouch(SeekBar seekBar) {
                            mediaPlayer.seekTo(seekBar.getProgress());
                        }
                    });
                    Thread updateSeek;
                    updateSeek = new Thread(){
                        @Override
                        public void run() {
                            int currentPosition = 0;
                            try{
                                while(currentPosition<mediaPlayer.getDuration()){
                                    currentPosition = mediaPlayer.getCurrentPosition();
                                    voicereceiveViewHolder.seekBar.setProgress(currentPosition);
                                    sleep(800);
                                }
                            }
                            catch (Exception e){
                                e.printStackTrace();
                            }
                        }
                    };
                    updateSeek.start();

                }
            });


        }



    }

    private void openImageInDialog(String imageUrl) {
        Dialog dialog = new Dialog(context);
        dialog.setContentView(R.layout.dialog_image_preview);

        ImageView imageViewPreview = dialog.findViewById(R.id.imageViewPreview);
        Picasso.get().load(imageUrl).into(imageViewPreview);

        // You can add more features to the dialog, such as pinch-to-zoom, etc.

        dialog.show();

        ImageButton download = dialog.findViewById(R.id.download_btn);
        download.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Picasso.get().load(imageUrl).into(new Target() {
                    @Override
                    public void onBitmapLoaded(Bitmap bitmap, Picasso.LoadedFrom from) {
                        // Save the bitmap to the device
                        saveBitmapToGallery(bitmap);
                    }

                    @Override
                    public void onBitmapFailed(Exception e, Drawable errorDrawable) {
                        // Handle the failure
                        Toast.makeText(context, "Failed to download image", Toast.LENGTH_SHORT).show();
                    }

                    @Override
                    public void onPrepareLoad(Drawable placeHolderDrawable) {
                        // Handle image loading (if needed)
                    }
                });
            }
        });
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
            context.sendBroadcast(mediaScanIntent);

            Toast.makeText(context, "Saved", Toast.LENGTH_SHORT).show();
        } catch (IOException e) {
            e.printStackTrace();
            Toast.makeText(context, "Failed to save image", Toast.LENGTH_SHORT).show();
        }
    }


    @Override
    public int getItemCount() {
        return messagesAdpterArrayList.size();
    }

    @Override
    public int getItemViewType(int position) {
        ChatObject messages = messagesAdpterArrayList.get(position);
        if (FirebaseAuth.getInstance().getCurrentUser() != null) {
            String currentUserId = FirebaseAuth.getInstance().getCurrentUser().getUid();

            if (currentUserId.equals(messages.getSenderId())) {
                return "voice".equals(messages.getType()) ? ITEM_VOICE_SEND :
                        "Image".equals(messages.getType()) ? ITEM_IMAGE_SEND : ITEM_SEND;
            } else {
                return "voice".equals(messages.getType()) ? ITEM_VOICE_RECEIVE :
                        "Image".equals(messages.getType()) ? ITEM_IMAGE_RECEIVE : ITEM_RECIVE;
            }
        } else {
            // Handle the case when the current user is null (or not authenticated) appropriately
            return super.getItemViewType(position);
        }
    }




    static class  senderVierwHolder extends RecyclerView.ViewHolder {

        CircleImageView circleImageView;
        TextView msgtxt;
        public senderVierwHolder(@NonNull View itemView) {
            super(itemView);
            circleImageView = itemView.findViewById(R.id.profilerggg);
            msgtxt = itemView.findViewById(R.id.msgsendertyp);


        }
    }

    class reciverViewHolder extends RecyclerView.ViewHolder {
        CircleImageView circleImageView;
        TextView msgtxt;
        public reciverViewHolder(@NonNull View itemView) {
            super(itemView);
            circleImageView = itemView.findViewById(R.id.pro);
            msgtxt = itemView.findViewById(R.id.recivertextset);
        }
    }

    public class VoiceSenderViewHolder extends RecyclerView.ViewHolder {
        ImageButton play , pause;
        SeekBar seekBar;
        CircleImageView circleImageView;
        public VoiceSenderViewHolder(@NonNull View itemView) {
            super(itemView);
            // Initialize views related to sender voice messages if needed
            play = itemView.findViewById(R.id.play_btn);
            pause = itemView.findViewById(R.id.pause_btn);
            seekBar = itemView.findViewById(R.id.seekbar);
            circleImageView = itemView.findViewById(R.id.pro);
        }
    }

    public class VoiceReceiverViewHolder extends RecyclerView.ViewHolder {
        ImageButton play,pause;
        SeekBar seekBar;
        CircleImageView circleImageView;
        public VoiceReceiverViewHolder(@NonNull View itemView) {
            super(itemView);
            // Initialize views related to receiver voice messages if needed
            play = itemView.findViewById(R.id.play_btn);
            seekBar = itemView.findViewById(R.id.seekbar);
            pause = itemView.findViewById(R.id.pause_btn);
            circleImageView = itemView.findViewById(R.id.pro);
        }
    }

    public class SendImageViewHolder extends RecyclerView.ViewHolder{
        ImageView imageView;
        CircleImageView circleImageView;

        public SendImageViewHolder(@NonNull View itemView) {
            super(itemView);
            imageView = itemView.findViewById(R.id.senderimg);
            circleImageView = itemView.findViewById(R.id.profilerggg);

        }
    }
    public class ReciverImageViewHolder extends RecyclerView.ViewHolder{
        ImageView imageView;
        CircleImageView circleImageView;

        public ReciverImageViewHolder(@NonNull View itemView) {
            super(itemView);
            imageView = itemView.findViewById(R.id.reciverimg);
            circleImageView = itemView.findViewById(R.id.pro);

        }
    }

}