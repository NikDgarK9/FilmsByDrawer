package com.bsuir.justfordrawer;

import android.os.Bundle;
import android.text.TextUtils;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.CompoundButton;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.Switch;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.android.volley.AuthFailureError;
import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.Response;
import com.android.volley.VolleyError;
import com.android.volley.toolbox.JsonArrayRequest;
import com.android.volley.toolbox.JsonObjectRequest;
import com.android.volley.toolbox.Volley;
import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.OnFailureListener;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.firestore.CollectionReference;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;
import com.google.firebase.firestore.QuerySnapshot;
import com.squareup.picasso.Picasso;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class SecondFragment extends Fragment {
    private RequestQueue rQueue;
    private ImageView PreviewIco;
    private TextView TextTitle, TextYear, TextRating,TextGenres,TextCountries, TextDescription,noAwardsMessage;
    private ImageButton star_btn;
    private Switch SwitchWatched;
    private Switch SwitchWillWatch;
    boolean isStarFilled = false;
    private FirebaseFirestore db;
    FirebaseAuth mAuth;
    private CollectionReference moviesRef;
    private String imageUrl;

    private RecyclerView recyclerView,recyclerViewAwards;
    private StaffAdapter adapter;
    private List<Staff> staffList;

    private AwardAdapter awardAdapter;
    private List<Award> awardList;


    public SecondFragment() {
        // Required empty public constructor
    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        rQueue = Volley.newRequestQueue(getContext());
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        // Инициализация UI элементов
        PreviewIco = view.findViewById(R.id.previewIco);
        TextTitle = view.findViewById(R.id.textTitle);
        TextYear = view.findViewById(R.id.textYear);
        TextRating = view.findViewById(R.id.textRating);
        TextGenres =view.findViewById(R.id.textGenres);
        TextCountries=view.findViewById(R.id.textCountries);
        TextDescription = view.findViewById(R.id.textDescription);
        noAwardsMessage=view.findViewById(R.id.noAwardsMessage);
        star_btn=view.findViewById(R.id.star_btn);
        SwitchWatched=view.findViewById(R.id.switchWatched);
        SwitchWillWatch=view.findViewById(R.id.switchWillWatch);

        // Инициализация RecyclerView и списка "Персонала"
        recyclerView = view.findViewById(R.id.recyclerViewStaff);
        staffList = new ArrayList<>();
        adapter = new StaffAdapter(staffList);
        recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
        recyclerView.setAdapter(adapter);

        // Инициализация RecyclerView и списка "Наград"
        awardList = new ArrayList<>();
        awardAdapter = new AwardAdapter(awardList);
        recyclerViewAwards = view.findViewById(R.id.recyclerViewAwards);
        recyclerViewAwards.setLayoutManager(new LinearLayoutManager(getContext()));
        recyclerViewAwards.setAdapter(awardAdapter);

        db = FirebaseFirestore.getInstance();
        mAuth = FirebaseAuth.getInstance();
        if (mAuth.getCurrentUser() != null) {
            String userId = mAuth.getCurrentUser().getUid();
            moviesRef = db.collection("users").document(userId).collection("Movies");
        }

        // Получение данных из Bundle
        Bundle bundle = getArguments();
        if (bundle != null) {
            String title = bundle.getString("title");
            String year = bundle.getString("year");
            String rating = bundle.getString("rating");
            String genres = bundle.getString("genres");
            String description = bundle.getString("description");
            imageUrl = bundle.getString("imageUrl");

            TextTitle.setText(title);
            TextYear.setText(year);
            TextRating.setText(rating);
            TextGenres.setText(genres);
            TextDescription.setText(description);
            Picasso.get().load(imageUrl).into(PreviewIco);

            String filmId = bundle.getString("filmId");
            boolean isFromFavorites = bundle.getBoolean("isFromFavorites", false);
            if (isFromFavorites) {
                if(filmId!=null){
                // Если переход из избранного, загружаем данные из Firestore
                loadMovieFromFirestore(filmId);}else { Log.e("SecondFragment", "filmId is null");}
            } else {
                // Если переход не из избранного, выполняем обычный запрос к API
                jsonParse();
            }
        }



        star_btn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // Переключаем состояние звезды
                isStarFilled = !isStarFilled;

                // Обновляем изображение звезды немедленно
                star_btn.setImageResource(isStarFilled ? R.drawable.star_full : R.drawable.star_empty);

                // Сохраняем новое состояние в Firestore
                onClickStar();
            }
        });


        SwitchWatched.setOnCheckedChangeListener((buttonView, isChecked) -> {
            String movieID = getArguments().getString("filmId");
            if (isChecked) {
                SwitchWillWatch.setChecked(false);
                addMovieIfNotExists(movieID, "watched", true);
                updateMovieField("watched", true);
            } else {
                updateMovieField("watched", false);
            }
        });

        SwitchWillWatch.setOnCheckedChangeListener((buttonView, isChecked) -> {
            String movieID = getArguments().getString("filmId");
            if (isChecked) {
                SwitchWatched.setChecked(false);
                addMovieIfNotExists(movieID, "willWatch", true);
                updateMovieField("willWatch", true);
            } else {
                updateMovieField("willWatch", false);
            }
        });



        checkIfMovieExists();
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_second, container, false);

    }


    private void jsonParse() {
        // Получаем переданный ID фильма
        Bundle bundle = getArguments();
        if (bundle != null) {
            String filmId = bundle.getString("filmId");

            // Формируем URL с ID фильма
            String url = "https://kinopoiskapiunofficial.tech/api/v2.2/films/" + filmId;

            // Делаем запрос к API для получения данных фильма
            JsonObjectRequest request = new JsonObjectRequest(Request.Method.GET, url, null, new Response.Listener<JSONObject>() {
                @Override
                public void onResponse(JSONObject response) {
                    try {
                        JSONObject film = response;
                        imageUrl=film.getString("posterUrl");
                        Picasso.get().load(imageUrl).into(PreviewIco);

                        String titleExist = film.optString("nameRu","null");
                        if(titleExist != "null"){
                            TextTitle.setText(film.getString("nameRu"));
                        }else {
                            TextTitle.setText(film.getString("nameOriginal"));
                        }

                        // Для коректного отображения звезды
                        checkIfMovieExists();

                        double yearExist = film.optDouble("year",-1);
                        if(yearExist != -1){
                            TextYear.setText(film.getString("year"));
                        }else{
                            TextYear.setText("Год неизвестен");
                        }

                        // Получение рейтинга
                        double ratingKinopoisk = film.optDouble("ratingKinopoisk", -1); // -1 по умолчанию, если поле отсутствует
                        if (ratingKinopoisk != -1) {
                            TextRating.setText(String.valueOf(ratingKinopoisk));
                        } else {
                            TextRating.setText("Рейтинг не доступен");
                        }
                        // Извлекаем жанры
                        JSONArray genresArray = film.getJSONArray("genres");
                        List<String> genresList = new ArrayList<>();
                        for (int i = 0; i < genresArray.length(); i++) {
                            JSONObject genreObject = genresArray.getJSONObject(i);
                            String genre = genreObject.getString("genre");
                            genresList.add(genre);
                        }
                        String genres = TextUtils.join(", ", genresList);
                        TextGenres.setText(genres);
                        // Извлекаем страны
                        JSONArray countriesArray=film.getJSONArray("countries");
                        List<String> countriesList = new ArrayList<>();
                        for (int i=0; i < countriesArray.length(); i++){
                            JSONObject countryObject = countriesArray.getJSONObject(i);
                            String country = countryObject.getString("country");
                            countriesList.add(country);
                        }
                        String countries = TextUtils.join(", ", countriesList);
                        TextCountries.setText(countries);

                        String descriptionExist = film.optString("description","null");
                        if(descriptionExist != "null"){
                            TextDescription.setText(film.getString("description"));
                        }else {
                            TextDescription.setText("Описание отсутсвует");
                        }


                    } catch (JSONException e) {
                        e.printStackTrace();
                    }
                    getStaff(filmId);
                    getAwards(filmId);
                }
            }, new Response.ErrorListener() {
                @Override
                public void onErrorResponse(VolleyError error) {
                    // Обработка ошибки
                    error.printStackTrace();
                }
            }){
                @Override
                public Map<String, String> getHeaders() throws AuthFailureError {
                    Map<String, String> headers = new HashMap<>();
                    headers.put("X-API-KEY", "06c2ef39-a219-4b00-aa05-0e2712f15406");
                    return headers;
                }
            };

            // Добавляем запрос в очередь
            rQueue.add(request);
        }
    }

    private void getStaff(String filmId) {
        String url = "https://kinopoiskapiunofficial.tech/api/v1/staff?filmId=" + filmId;

        // Используем JsonArrayRequest вместо JsonObjectRequest
        JsonArrayRequest request = new JsonArrayRequest(Request.Method.GET, url, null,
                new Response.Listener<JSONArray>() {
                    @Override
                    public void onResponse(JSONArray response) {
                        staffList.clear(); // Очистка списка перед добавлением новых данных
                        try {
                            for (int i = 0; i < response.length(); i++) {
                                JSONObject staffJson = response.getJSONObject(i);
                                Staff staff = new Staff(
                                        staffJson.getString("staffId"),
                                        staffJson.getString("nameRu"),
                                        staffJson.getString("nameEn"),
                                        staffJson.optString("description"),
                                        staffJson.getString("posterUrl"),
                                        staffJson.getString("professionText")
                                );
                                staffList.add(staff);
                            }

                            // Уведомляем адаптер об изменениях данных
                            adapter.notifyDataSetChanged();

                        } catch (JSONException e) {
                            e.printStackTrace();
                        }
                    }
                },
                new Response.ErrorListener() {
                    @Override
                    public void onErrorResponse(VolleyError error) {
                        // Обработка ошибки
                        error.printStackTrace();
                    }
                }) {
            @Override
            public Map<String, String> getHeaders() throws AuthFailureError {
                Map<String, String> headers = new HashMap<>();
                headers.put("X-API-KEY", "06c2ef39-a219-4b00-aa05-0e2712f15406");
                return headers;
            }
        };

        rQueue.add(request);
    }
    private void getAwards(String filmId) {
        String url = "https://kinopoiskapiunofficial.tech/api/v2.2/films/" + filmId + "/awards";

        JsonObjectRequest request = new JsonObjectRequest(Request.Method.GET, url, null,
                new Response.Listener<JSONObject>() {
                    @Override
                    public void onResponse(JSONObject response) {
                        try {
                            JSONArray awardsArray = response.getJSONArray("items");
                            List<Award> awardsList = new ArrayList<>();
                            for (int i = 0; i < awardsArray.length(); i++) {
                                JSONObject awardJson = awardsArray.getJSONObject(i);
                                String awardName = awardJson.getString("name");
                                boolean win = awardJson.getBoolean("win");
                                String nominationName = awardJson.getString("nominationName");
                                int awardYear = awardJson.getInt("year");


                                Award award = new Award(awardName, win, nominationName, awardYear);
                                awardsList.add(award);
                            }

                            // Обновление адаптера для наград
                            awardAdapter.updateAwards(awardsList);

                            // Проверяем, есть ли награды
                            if (awardsList.isEmpty()) {
                                // Если наград нет, показываем сообщение
                                recyclerViewAwards.setVisibility(View.GONE);
                                noAwardsMessage.setVisibility(View.VISIBLE);
                            } else {
                                // Если награды есть, показываем RecyclerView
                                recyclerViewAwards.setVisibility(View.VISIBLE);
                                noAwardsMessage.setVisibility(View.GONE);
                            }

                        } catch (JSONException e) {
                            e.printStackTrace();
                        }
                    }
                },
                new Response.ErrorListener() {
                    @Override
                    public void onErrorResponse(VolleyError error) {
                        error.printStackTrace();
                    }
                }) {
            @Override
            public Map<String, String> getHeaders() throws AuthFailureError {
                Map<String, String> headers = new HashMap<>();
                headers.put("X-API-KEY", "06c2ef39-a219-4b00-aa05-0e2712f15406");
                return headers;
            }
        };

        rQueue.add(request);
    }

    private void loadMovieFromFirestore(String filmId) {
        // Получаем ссылку на документ фильма
        moviesRef.document(filmId).get().addOnCompleteListener(task -> {
            if (task.isSuccessful() && task.getResult() != null) {
                Movie movie = task.getResult().toObject(Movie.class);
                if (movie != null) {
                    // Заполняем UI элементами данными из Firestore
                    TextTitle.setText(movie.getTitle());
                    TextYear.setText(movie.getYear());
                    TextRating.setText(movie.getRating());
                    TextGenres.setText(movie.getGenres());
                    TextCountries.setText(movie.getCountries());
                    TextDescription.setText(movie.getDescription());
                    Picasso.get().load(movie.getImageUrl()).into(PreviewIco);

                    // Загружаем подколлекции
                    getStaffFirestore(filmId);
                    getAwardsFirestore(filmId);
                }
            }
        });
    }

    private void getStaffFirestore(String filmId) {
        // Чтение подколлекции staff
        moviesRef.document(filmId).collection("staff").get().addOnCompleteListener(task -> {
            if (task.isSuccessful()) {
                staffList.clear();
                for (QueryDocumentSnapshot document : task.getResult()) {
                    Staff staff = document.toObject(Staff.class);
                    staffList.add(staff);
                }
                adapter.notifyDataSetChanged(); // Обновляем адаптер, если у вас есть соответствующий адаптер для staff
            }
        });
    }

    private void getAwardsFirestore(String filmId) {
        // Чтение подколлекции awards
        moviesRef.document(filmId).collection("awards").get().addOnCompleteListener(task -> {
            if (task.isSuccessful()) {
                awardList.clear();
                for (QueryDocumentSnapshot document : task.getResult()) {
                    Award award = document.toObject(Award.class);
                    awardList.add(award);
                }
                awardAdapter.notifyDataSetChanged(); // Обновляем адаптер для наград

                // Проверяем, есть ли награды
                if (awardList.isEmpty()) {
                    // Если наград нет, показываем сообщение
                    recyclerViewAwards.setVisibility(View.GONE);
                    noAwardsMessage.setVisibility(View.VISIBLE);
                } else {
                    // Если награды есть, показываем RecyclerView
                    recyclerViewAwards.setVisibility(View.VISIBLE);
                    noAwardsMessage.setVisibility(View.GONE);
                }
            } else {
                Log.e("SecondFragment", "Error getting awards: ", task.getException());
            }
        });
    }
private void onClickStar() {
    String title = TextTitle.getText().toString();
    String year = TextYear.getText().toString();
    String rating = TextRating.getText().toString();
    String genres = TextGenres.getText().toString();
    String countries = TextCountries.getText().toString();
    String description = TextDescription.getText().toString();
    String movieID = getArguments().getString("filmId");

    moviesRef.document(movieID).get().addOnCompleteListener(new OnCompleteListener<DocumentSnapshot>() {
        @Override
        public void onComplete(@NonNull Task<DocumentSnapshot> task) {
            if (task.isSuccessful()) {
                DocumentSnapshot document = task.getResult();
                if (!document.exists()) {
                    // Фильм не существует, добавляем его
                    Movie newMovie = new Movie(movieID, title, year, rating, genres, countries, description, imageUrl, isStarFilled, false, false);
                    moviesRef.document(movieID).set(newMovie).addOnSuccessListener(aVoid -> {
                        Log.d("TAG", "Movie added with ID: " + movieID);
                    });
                    // Добавляем staff в подколлекцию
                    for (Staff staff : staffList) {
                        moviesRef.document(movieID).collection("staff").document(staff.getStaffId()).set(staff);
                    }
                    // Добавляем awards в подколлекцию
                    for (Award award : awardList) {
                        moviesRef.document(movieID).collection("awards").add(award);
                    }
                } else {
                    // Фильм существует, обновляем только поле isFavorite
                    moviesRef.document(movieID).update("favorite", isStarFilled);
                }
            }
        }
    });
}

private void checkIfMovieExists() {
    String movieID = getArguments().getString("filmId");
    moviesRef.document(movieID).get().addOnCompleteListener(task -> {
        if (task.isSuccessful()) {
            DocumentSnapshot document = task.getResult();
            if (document.exists()) {
                Boolean isFavorite = document.getBoolean("favorite");
                Boolean isWatched = document.getBoolean("watched");
                Boolean isWillWatch = document.getBoolean("willWatch");

                isStarFilled = (isFavorite != null && isFavorite);
                star_btn.setImageResource(isStarFilled ? R.drawable.star_full : R.drawable.star_empty);

                SwitchWatched.setChecked(isWatched != null && isWatched);
                SwitchWillWatch.setChecked(isWillWatch != null && isWillWatch);
            } else {
                isStarFilled = false;
                star_btn.setImageResource(R.drawable.star_empty);
                SwitchWatched.setChecked(false);
                SwitchWillWatch.setChecked(false);
            }
        } else {
            Log.w("TAG", "Error getting document", task.getException());
        }
    });
}
    private void addMovieIfNotExists(String movieID, String field, boolean value) {
        moviesRef.document(movieID).get().addOnCompleteListener(task -> {
            if (task.isSuccessful()) {
                DocumentSnapshot document = task.getResult();
                if (!document.exists()) {
                    // Фильм не существует, добавляем его
                    String title = TextTitle.getText().toString();
                    String year = TextYear.getText().toString();
                    String rating = TextRating.getText().toString();
                    String genres = TextGenres.getText().toString();
                    String countries = TextCountries.getText().toString();
                    String description = TextDescription.getText().toString();
                    Movie newMovie = new Movie(movieID, title, year, rating, genres,countries, description, imageUrl, false, false, false);
                    moviesRef.document(movieID).set(newMovie).addOnSuccessListener(aVoid -> {
                        Log.d("TAG", "Movie added with ID: " + movieID);
                    });
                    // Добавляем staff в подколлекцию
                    for (Staff staff : staffList) {
                        moviesRef.document(movieID).collection("staff").document(staff.getStaffId()).set(staff);
                    }
                    // Добавляем awards в подколлекцию
                    for (Award award : awardList) {
                        moviesRef.document(movieID).collection("awards").add(award);
                    }
                }
                // Обновляем поле (watched или willWatch)
                updateMovieField(field, value);
            }
        });
    }
    private void updateMovieField(String field, boolean value) {
        String movieID = getArguments().getString("filmId");
        moviesRef.document(movieID).update(field, value).addOnSuccessListener(aVoid -> {
            Log.d("TAG", "Updated " + field + " to " + value);
        }).addOnFailureListener(e -> {
            Log.w("TAG", "Error updating field", e);
        });
    }
}