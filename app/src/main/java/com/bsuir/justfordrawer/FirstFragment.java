package com.bsuir.justfordrawer;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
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
import com.google.android.material.floatingactionbutton.FloatingActionButton;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

///**
// * A simple {@link Fragment} subclass.
// * Use the {@link FirstFragment#newInstance} factory method to
// * create an instance of this fragment.
// */
public class FirstFragment extends Fragment{
    private RequestQueue rQueue;
    private Toast successful;
    private Toast failed;
    private RecyclerView recyclerView;
    private CustomAdapter customAdapter;
    private FragmentManager fragmentManager;
    private FloatingActionButton sButton;
    private EditText searchText;
    private String search="";
    ArrayList<String>
            id = new ArrayList<String>(),
            title = new ArrayList<String>(),
            rating = new ArrayList<String>(),
            urlImage = new ArrayList<String>(),
            year = new ArrayList<String>();



    public FirstFragment() {
        // Required empty public constructor
    }
    public FirstFragment(FragmentManager fragmentManager) {
        this.fragmentManager =fragmentManager;
        // Required empty public constructor
    }



    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        sButton=view.findViewById(R.id.searchButton);
        searchText=view.findViewById(R.id.editTextSearch);
        rQueue = Volley.newRequestQueue(view.getContext());
        successful = Toast.makeText(view.getContext(), "Ok", Toast.LENGTH_SHORT);
        failed = Toast.makeText(view.getContext(), "Fail", Toast.LENGTH_SHORT);
        recyclerView = view.findViewById(R.id.recyclerView);
        sButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                search=searchText.getText().toString();
                jsonParse(search);
                customAdapter.notifyDataSetChanged();
            }
        });

        customAdapter = new CustomAdapter(view.getContext(),id, title, rating, urlImage,year, fragmentManager,"FirstFragment");
        recyclerView.setAdapter(customAdapter);
        recyclerView.setLayoutManager(new LinearLayoutManager(view.getContext()));

    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        // Inflate the layout for this fragment
        return inflater.inflate(R.layout.fragment_first, container, false);
    }
    private void jsonParse(String search) {
        String url = "https://kinopoiskapiunofficial.tech/api/v2.1/films/search-by-keyword?keyword="+search+"&page=1";
        JsonObjectRequest request = new JsonObjectRequest(Request.Method.GET, url, null, new Response.Listener<JSONObject>() {
            @Override
            public void onResponse(JSONObject response) {
                try {
                    id.clear();
                    title.clear();
                    rating.clear();
                    urlImage.clear();
                    year.clear();

                    JSONArray filmsArray = response.getJSONArray("films");
                    for (int i = 0; i < filmsArray.length(); i++) {
                        JSONObject film = filmsArray.getJSONObject(i);
                        id.add(film.getString("filmId"));
                        String titleExist= film.optString("nameRu","null");
                        if(titleExist != "null"){
                            title.add(film.getString("nameRu"));
                        }else {
                            title.add(film.getString("nameOriginal"));
                        }

                        double ratingExist = film.optDouble("rating",-1);
                        if(ratingExist != -1){
                            rating.add(film.getString("rating"));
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
            @Override
            public void onErrorResponse(VolleyError error) {
                failed.show();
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

}