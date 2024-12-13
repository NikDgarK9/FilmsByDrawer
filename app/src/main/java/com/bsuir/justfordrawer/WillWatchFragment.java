package com.bsuir.justfordrawer;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.bsuir.justfordrawer.FavoriteMoviesAdapter;
import com.bsuir.justfordrawer.Movie;
import com.bsuir.justfordrawer.R;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.CollectionReference;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;

import java.util.ArrayList;
import java.util.List;

public class WillWatchFragment extends Fragment {
    private RecyclerView recyclerView;
    private FavoriteMoviesAdapter adapter;
    private List<Movie> willwatchMovies = new ArrayList<>();
    private FirebaseFirestore db;
    private CollectionReference moviesRef;

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        db = FirebaseFirestore.getInstance();
        FirebaseAuth mAuth = FirebaseAuth.getInstance();
        if (mAuth.getCurrentUser () != null) {
            String userId = mAuth.getCurrentUser ().getUid();
            moviesRef = db.collection("users").document(userId).collection("Movies");
        }
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_favorite, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view,savedInstanceState);
        recyclerView = view.findViewById(R.id.recyclerView);
        recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
        adapter = new FavoriteMoviesAdapter(getContext(), willwatchMovies);
        recyclerView.setAdapter(adapter);
        loadFavoriteMovies();
    }

    private void loadFavoriteMovies() {
        moviesRef.
                whereEqualTo("willWatch",true).
                get().addOnCompleteListener(task -> {
            if (task.isSuccessful()) {
                willwatchMovies.clear();
                for (QueryDocumentSnapshot document : task.getResult()) {
                    Movie movie = document.toObject(Movie.class);
                    willwatchMovies.add(movie);
                }
                adapter.notifyDataSetChanged();
            }
        });
    }
}
