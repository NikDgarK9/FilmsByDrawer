package com.bsuir.justfordrawer;

import android.content.Context;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.navigation.NavController;
import androidx.navigation.Navigation;
import androidx.recyclerview.widget.RecyclerView;
import com.squareup.picasso.Picasso;
import java.util.List;

public class FavoriteMoviesAdapter extends RecyclerView.Adapter<FavoriteMoviesAdapter.ViewHolder> {
    private Context context;
    private List<Movie> favoriteMovies;

    public FavoriteMoviesAdapter(Context context, List<Movie> favoriteMovies) {
        this.context = context;
        this.favoriteMovies = favoriteMovies;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.row, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Movie movie = favoriteMovies.get(position);
        holder.TextTitle.setText(movie.getTitle());
        holder.TextRating.setText(movie.getRating());
        holder.TextYear.setText(movie.getYear());
        Picasso.get().load(movie.getImageUrl()).into(holder.PreviewIco);
        // Обработка клика по элементу
         holder.itemView.setOnClickListener(new View.OnClickListener() {
        @Override public void onClick(View view) {
            NavController navController = Navigation.findNavController(view);
            navController.navigate(R.id.action_favoriteMoviesFragment_to_secondFragment,
                    createBundle(movie));
        }

        private Bundle createBundle(Movie movie) {
            Bundle bundle = new Bundle();
            bundle.putString("filmId", movie.getMovieID());
            bundle.putString("title", movie.getTitle());
            bundle.putString("year", movie.getYear());
            bundle.putString("rating", movie.getRating());
            bundle.putString("genres", movie.getGenres());
            bundle.putString("description", movie.getDescription());
            bundle.putString("imageUrl", movie.getImageUrl());

            bundle.putBoolean("isFromFavorites", true); // Указываем, что переход из избранного

            SecondFragment secondFragment = new SecondFragment();
            secondFragment.setArguments(bundle);

            return bundle;
        }
    });
    }

    @Override
    public int getItemCount() {
        return favoriteMovies.size();
    }

    public class ViewHolder extends RecyclerView.ViewHolder {
        ImageView PreviewIco;
        TextView TextTitle, TextRating, TextYear;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            PreviewIco = itemView.findViewById(R.id.previewIco);
            TextTitle = itemView.findViewById(R.id.textTitle);
            TextRating = itemView.findViewById(R.id.textRating);
            TextYear = itemView.findViewById(R.id.textYear);
        }
    }
}