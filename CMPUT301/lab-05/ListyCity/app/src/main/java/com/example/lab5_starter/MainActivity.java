package com.example.lab5_starter;

import android.annotation.SuppressLint;
import android.os.Bundle;
import android.util.Log;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.ListView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.firebase.firestore.CollectionReference;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.FirebaseFirestoreException;
import com.google.firebase.firestore.QueryDocumentSnapshot;
import com.google.firebase.firestore.QuerySnapshot;


import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

public class MainActivity extends AppCompatActivity implements CityDialogFragment.CityDialogListener {

    private Button addCityButton;
    private Button deleteButton;

    private ListView cityListView;

    private ArrayList<City> cityArrayList;
    private ArrayAdapter<City> cityArrayAdapter;
    private FirebaseFirestore db;

    private CollectionReference citiesRef;

    private City selectedCity = null;
    private int selectedIndex = -1;


    @SuppressLint("MissingInflatedId")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        // Set views
        addCityButton = findViewById(R.id.buttonAddCity);
        deleteButton = findViewById(R.id.buttonDelete);
        cityListView = findViewById(R.id.listviewCities);


        // create city array
        cityArrayList = new ArrayList<>();
        cityArrayAdapter = new CityArrayAdapter(this, cityArrayList);
        cityListView.setAdapter(cityArrayAdapter);

        cityListView.setChoiceMode(ListView.CHOICE_MODE_SINGLE);


        //        addDummyData();
        db = FirebaseFirestore.getInstance();
        citiesRef = db.collection("cities");



        citiesRef.addSnapshotListener((QuerySnapshot value, FirebaseFirestoreException error) -> {
            if (error != null) {
                Log.e("Firestore", error.toString());
                return;
            }

            // Always clear so deletions and empty DB reflect in UI
            cityArrayList.clear();

            if (value != null && !value.isEmpty()) {
                for (QueryDocumentSnapshot snapshot : value) {
                    String name = snapshot.getString("name");
                    String province = snapshot.getString("province");

                    if (name != null && province != null) {
                        cityArrayList.add(new City(name, province));
                    }
                }
            }
            cityArrayAdapter.notifyDataSetChanged();

            if (selectedCity != null) {
                boolean stillExists = false;
                for (City c : cityArrayList) {
                    if (c != null && c.getName() != null && c.getName().equals(selectedCity.getName())) {
                        stillExists = true;
                        break;
                    }
                }
                if (!stillExists) {
                    selectedCity = null;
                    selectedIndex = -1;
                    cityListView.clearChoices();
                }
            }
        });


        // set listeners
        addCityButton.setOnClickListener(view -> {
            CityDialogFragment cityDialogFragment = new CityDialogFragment();
            cityDialogFragment.show(getSupportFragmentManager(),"Add City");
        });

        cityListView.setOnItemClickListener((adapterView, view, position, id) -> {
            selectedIndex = position;
            selectedCity = cityArrayAdapter.getItem(position);
            cityListView.setItemChecked(position, true);
        });

        deleteButton.setOnClickListener(v -> {
            if (selectedCity == null) {
                Toast.makeText(this, "Select a city first.", Toast.LENGTH_SHORT).show();
                return;
            }

            // Delete from Firestore. Listener will update UI.
            citiesRef.document(selectedCity.getName()).delete();

            Toast.makeText(this, "Deleted: " + selectedCity.getName(), Toast.LENGTH_SHORT).show();

            // Clear selection immediately for better UX
            selectedCity = null;
            selectedIndex = -1;
            cityListView.clearChoices();
            cityArrayAdapter.notifyDataSetChanged();
        });


        cityListView.setOnItemLongClickListener((parent, view, position, id) -> {
            City city = cityArrayAdapter.getItem(position);
            if (city == null) return true;

            // Delete from Firestore (listener updates UI)
            citiesRef.document(city.getName()).delete();
            Toast.makeText(this, "Deleted: " + city.getName(), Toast.LENGTH_SHORT).show();
            return true;
        });

    }

    @Override
    public void updateCity(City city) {
        cityArrayList.add(city);
        cityArrayAdapter.notifyDataSetChanged();

        // Updating the database using delete + addition

        DocumentReference doRef = citiesRef.document(city.getName());
        Map<String, Object> data = new HashMap<>();
        data.put("name", city.getName());
        data.put("province", city.getProvince());

        doRef.set(data);
    }

    @Override
    public void updateCity(City city, String title, String year) {
        cityArrayList.add(city);
        cityArrayAdapter.notifyDataSetChanged();

        DocumentReference docRef = citiesRef.document(city.getName());

        Map<String, Object> data = new HashMap<>();
        data.put("name", city.getName());
        data.put("province", city.getProvince());

        docRef.set(data);

    }

    @Override
    public void addCity(City city){
        cityArrayList.add(city);
        cityArrayAdapter.notifyDataSetChanged();
        DocumentReference docRef = citiesRef.document(city.getName());

        java.util.Map<String, Object> data = new java.util.HashMap<>();
        data.put("name", city.getName());
        data.put("province", city.getProvince());
        docRef.set(data);

    }
}
