package com.example.collegeromance;

import android.graphics.Rect;
import android.view.View;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

public class MatchDecoration extends RecyclerView.ItemDecoration {
    int space;
    public MatchDecoration(int space){
        this.space=space;
    }

    @Override
    public void getItemOffsets(@NonNull Rect outRect, @NonNull View view, @NonNull RecyclerView parent, @NonNull RecyclerView.State state) {
        outRect.right = space;
        outRect.left = space;
    }
}
