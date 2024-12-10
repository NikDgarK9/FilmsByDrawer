package com.bsuir.justfordrawer;

import android.os.Bundle;

import androidx.fragment.app.Fragment;
import androidx.navigation.NavController;
import androidx.navigation.Navigation;

import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.SeekBar;
import android.widget.Spinner;

import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

public class FragmentSettings extends Fragment {
    private Spinner genreSpinner,orderSpinner,countrySpinner;
    private SeekBar ratingSeekBarFrom, ratingSeekBarTo;
    private EditText yearFromEditText, yearToEditText;
    private Button applyButton;
    private Map<String, String> genreMap;
    private Map<String, String> orderMap;
    private Map<String, String> countryMap;


    public FragmentSettings() {
        // Required empty public constructor
    }



    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        genreMap = new HashMap<>();
        countryMap=new HashMap<>();

        }
    private void fetchGenresFromFirestore() {
        FirebaseFirestore db = FirebaseFirestore.getInstance();
        db.collection("Genres")
                .get()
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        for (QueryDocumentSnapshot document : task.getResult()) {
                            String genre = document.getString("genre");
                            String id = document.getId(); // Получаем ID документа
                            genreMap.put(genre, id); // Сохраняем жанр и его ID в map
                        }
                        setupGenreSpinner(); // Настраиваем Spinner после получения данных
                    } else {
                        // Обработка ошибок
                        Log.d("ERR","Error on fetchGenresFromFirestore");
                    }
                });
    }
    private void fetchCountriesFromFirestore() {
        FirebaseFirestore db = FirebaseFirestore.getInstance();
        db.collection("Countries")
                .get()
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        for (QueryDocumentSnapshot document : task.getResult()) {
                            String country = document.getString("country");
                            String id = document.getId(); // Получаем ID документа
                            countryMap.put(country, id); // Сохраняем страну и ее ID в map
                        }
                        setupCountrySpinner(); // Настраиваем Spinner после получения данных
                    } else {
                        // Обработка ошибок
                        Log.d("ERR","Error on fetchCountriesFromFirestore");
                    }
                });
    }


    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_settings, container, false);

        setupOrderMap();
        genreSpinner = view.findViewById(R.id.genre_spinner);
        countrySpinner = view.findViewById(R.id.country_spinner);
        orderSpinner = view.findViewById(R.id.order_spinner);
        ratingSeekBarFrom = view.findViewById(R.id.rating_seekbarFrom);
        ratingSeekBarTo = view.findViewById(R.id.rating_seekbarTo);
        yearFromEditText = view.findViewById(R.id.year_from_edittext);
        yearToEditText = view.findViewById(R.id.year_to_edittext);

        fetchGenresFromFirestore();// Получаем жанры из Firestore
        fetchCountriesFromFirestore();// Получаем страны из Firestore

        setupOrderSpinner();

        applyButton = view.findViewById(R.id.apply_button);
        applyButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String selectedGenre = (String) genreSpinner.getSelectedItem();
                String genreId = genreMap.get(selectedGenre); // Получаем ID жанра
                String selectedCountry = (String) countrySpinner.getSelectedItem();
                String countryId = countryMap.get(selectedCountry); // Получаем ID страны
                String selectedOrder = (String) orderSpinner.getSelectedItem();
                String orderId = String.valueOf(orderMap.get(selectedOrder));
                String ratingFrom = String.valueOf(ratingSeekBarFrom.getProgress());
                String ratingTo = String.valueOf(ratingSeekBarTo.getProgress());
                String yearFrom = yearFromEditText.getText().toString();
                String yearTo = yearToEditText.getText().toString();

                Bundle args = new Bundle();
                args.putString("genreId", genreId); // Передаем ID жанра
                args.putString("countryId",countryId);
                args.putString("order", orderId);
                args.putString("ratingFrom", ratingFrom);
                args.putString("ratingTo", ratingTo);
                args.putString("yearFrom", yearFrom);
                args.putString("yearTo", yearTo);

                NavController navController = Navigation.findNavController(view);
                navController.navigate(R.id.action_fragment_settings_to_fragment_manage_search, args);

            }
        });

        return view;
    }
    private void setupGenreSpinner() {
        ArrayAdapter<String> adapter = new ArrayAdapter<>(getContext(), android.R.layout.simple_spinner_item, new ArrayList<>(genreMap.keySet()));
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        genreSpinner.setAdapter(adapter);
    }
    private void setupCountrySpinner() {
        ArrayList<String> countryList = new ArrayList<>(countryMap.keySet());
        countryList.add(0, "Страна не выбрана"); // Добавляем вариант "Страна не выбрана"

        ArrayAdapter<String> adapter = new ArrayAdapter<>(getContext(), android.R.layout.simple_spinner_item, countryList);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        countrySpinner.setAdapter(adapter);
    }

    private void setupOrderSpinner() {
        String[] orders = {"Рейтингу", "Кол-ву отзывов", "Годам"};
        ArrayAdapter<String> adapter = new ArrayAdapter<>(getContext(), android.R.layout.simple_spinner_item, orders);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        orderSpinner.setAdapter(adapter);
    }

    private void setupOrderMap(){
        orderMap = new HashMap<>();
        orderMap.put("Рейтингу","RATING");
        orderMap.put("Кол-ву отзывов","NUM_VOTE");
        orderMap.put("Годам","YEAR");
    }

}