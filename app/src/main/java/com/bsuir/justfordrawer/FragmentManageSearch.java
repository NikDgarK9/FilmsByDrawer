package com.bsuir.justfordrawer;

import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.android.volley.AuthFailureError;
import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.Response;
import com.android.volley.VolleyError;
import com.android.volley.toolbox.JsonObjectRequest;
import com.android.volley.toolbox.Volley;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

public class FragmentManageSearch extends Fragment {

    private RequestQueue rQueue;
    private Toast successful;
    private Toast failed;
    private RecyclerView recyclerView;
    private CustomAdapter customAdapter;
    private FragmentManager fragmentManager;
    private String genreId,countryId, order, ratingFrom, ratingTo, yearFrom, yearTo;

    ArrayList<String> id = new ArrayList<>(),
            title = new ArrayList<>(),
            rating = new ArrayList<>(),
            urlImage = new ArrayList<>(),
            year = new ArrayList<>();

    public FragmentManageSearch() {
        // Required empty public constructor
    }
    public FragmentManageSearch(FragmentManager fragmentManager) {
        this.fragmentManager = fragmentManager;
    }
    @Override public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (getArguments() != null) {
            genreId = getArguments().getString("genreId");
            countryId = getArguments().getString("countryId"); // Получаем ID страны
            order = getArguments().getString("order");
            ratingFrom = getArguments().getString("ratingFrom");
            ratingTo = getArguments().getString("ratingTo");
            yearFrom = getArguments().getString("yearFrom");
            yearTo = getArguments().getString("yearTo");
        }
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        // Inflate the layout for this fragment
        return inflater.inflate(R.layout.fragment_manage_search, container, false);
    }
    @Override public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        super.onViewCreated(view, savedInstanceState);
        rQueue = Volley.newRequestQueue(view.getContext());
        successful = Toast.makeText(view.getContext(), "Ok", Toast.LENGTH_SHORT);
        failed = Toast.makeText(view.getContext(), "Fail", Toast.LENGTH_SHORT);
        recyclerView = view.findViewById(R.id.recyclerView);

        customAdapter = new CustomAdapter(view.getContext(), id, title, rating, urlImage, year, fragmentManager,"FragmentManageSearch");
        recyclerView.setAdapter(customAdapter);
        recyclerView.setLayoutManager(new LinearLayoutManager(view.getContext()));

        fetchFilteredMovies();
    }

    private void fetchFilteredMovies() {
//        String url = String.format("https://kinopoiskapiunofficial.tech/api/v2.2/films?genres=%s&order=%s&type=FILM&ratingFrom=%s&ratingTo=%s&yearFrom=%s&yearTo=%s&page=1",
//                genreId, order, ratingFrom, ratingTo, yearFrom, yearTo);
        String url;
        if (countryId != null && !countryId.isEmpty() && !countryId.equals("Страна не выбрана")) {
            // Если страна выбрана
            url = String.format("https://kinopoiskapiunofficial.tech/api/v2.2/films?countries=%s&genres=%s&order=%s&type=ALL&ratingFrom=%s&ratingTo=%s&yearFrom=%s&yearTo=%s&page=1",
                    countryId, genreId, order, ratingFrom, ratingTo, yearFrom, yearTo);
        } else {
            // Если страна не выбрана
            url = String.format("https://kinopoiskapiunofficial.tech/api/v2.2/films?genres=%s&order=%s&type=FILM&ratingFrom=%s&ratingTo=%s&yearFrom=%s&yearTo=%s&page=1",
                    genreId, order, ratingFrom, ratingTo, yearFrom, yearTo);
        }

        JsonObjectRequest request = new JsonObjectRequest(Request.Method.GET, url, null, new Response.Listener<JSONObject>() {
            @Override public void onResponse(JSONObject response) {
                try {
                    id.clear();
                    title.clear();
                    rating.clear();
                    urlImage.clear();
                    year.clear();

                    JSONArray filmsArray = response.getJSONArray("items");
                    for (int i = 0; i < filmsArray.length(); i++) {
                        JSONObject film = filmsArray.getJSONObject(i);
                        id.add(film.getString("kinopoiskId"));

                        String titleExist = film.optString("nameRu","null");
                        if(titleExist != "null"){
                            title.add(film.getString("nameRu"));
                        }else {
                            title.add(film.getString("nameOriginal"));
                        }

                        double ratingExist = film.optDouble("ratingKinopoisk",-1);
                        if(ratingExist != -1){
                            rating.add(film.getString("ratingKinopoisk"));
                        }else {
                            rating.add("Рейтинг не доступен");
                        }

                        urlImage.add(film.getString("posterUrlPreview"));

                        double yearExist = film.optDouble("year",-1);
                        if(yearExist != -1){
                            year.add(film.getString("year"));
                        }else {
                            year.add("Не вышел");
                        }

                    }

                } catch (JSONException e) {
                    e.printStackTrace();
                }
                successful.show();
                customAdapter.notifyDataSetChanged();
            }
        }, new Response.ErrorListener() {
            @Override public void onErrorResponse(VolleyError error) {
                failed.show();
            }
        }) {
            @Override public Map<String, String> getHeaders() throws AuthFailureError {
                Map<String, String> headers = new HashMap<>();
                headers.put("X-API-KEY", "06c2ef39-a219-4b00-aa05-0e2712f15406");
                return headers;
            }
        };
        rQueue.add(request);
    }
}