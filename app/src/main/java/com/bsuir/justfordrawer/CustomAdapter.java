package com.bsuir.justfordrawer;

import android.content.Context;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.fragment.app.FragmentManager;
import androidx.fragment.app.FragmentTransaction;
import androidx.navigation.NavController;
import androidx.navigation.Navigation;
import androidx.recyclerview.widget.RecyclerView;

import com.squareup.picasso.Picasso;

import java.util.ArrayList;

public class CustomAdapter extends RecyclerView.Adapter<CustomAdapter.MyViewHolder> {

    private Context context;
    ArrayList<String>
            id,
            title,
            rating,
            year,
            urlImage;

    private FragmentManager fragmentManager;
    private String sourceFragment;

    private SecondFragment secondFragment = new SecondFragment();

    CustomAdapter(Context context,
                  ArrayList<String> id,
                  ArrayList<String> title,
                  ArrayList<String> rating,
                  ArrayList<String> urlImage,
                  ArrayList<String> year,
                  FragmentManager fragmentManager,
                  String sourceFragment){
        this.context=context;
        this.id=id;
        this.title=title;
        this.rating=rating;
        this.year=year;
        this.urlImage=urlImage;

        this.fragmentManager =fragmentManager;
        this.sourceFragment = sourceFragment;
    }

    @NonNull
    @Override
    public MyViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        LayoutInflater inflater = LayoutInflater.from(context);
        View view = inflater.inflate(R.layout.row, parent,false);
        return new MyViewHolder(view);
    }


    @Override
    public void onBindViewHolder(@NonNull MyViewHolder holder, int position) {
        String imageUrl = urlImage.get(holder.getAdapterPosition());
        Picasso.get()
                .load(imageUrl.toString())
                .into(holder.PreviewIco);
        holder.TextTitle.setText(String.valueOf(title.get(holder.getAdapterPosition())));
        holder.TextRating.setText(String.valueOf(rating.get(holder.getAdapterPosition())));
        holder.TextYear.setText(String.valueOf(year.get(holder.getAdapterPosition())));

        // Обработка клика по элементу
        holder.ROW.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View view) {
                NavController navController = Navigation.findNavController(view);
                if ("FirstFragment".equals(sourceFragment)) {
                    navController.navigate(R.id.action_nav_firstFragment_to_nav_secondFragment,
                            createBundle(id.get(holder.getAdapterPosition())));
                } else if ("FragmentManageSearch".equals(sourceFragment)) {
                    navController.navigate(R.id.action_fragment_manage_search_to_secondFragment,
                            createBundle(id.get(holder.getAdapterPosition())));
                }
            }
        });
    }
    private Bundle createBundle(String filmId) {
        Bundle bundle = new Bundle();
        bundle.putString("filmId", filmId);
        return bundle;
    }

    @Override
    public int getItemCount() {
        return title.size();
    }

    public class MyViewHolder extends RecyclerView.ViewHolder {

        LinearLayout ROW;

        ImageView PreviewIco;
        TextView
                TextTitle,
                TextRating,
                TextYear;

        public MyViewHolder(@NonNull View itemView) {
            super(itemView);
            PreviewIco = itemView.findViewById(R.id.previewIco);
            TextTitle = itemView.findViewById(R.id.textTitle);
            TextRating = itemView.findViewById(R.id.textRating);
            TextYear = itemView.findViewById(R.id.textYear);
            ROW = itemView.findViewById(R.id.row);
        }
    }
}