package ir.shariaty.travelplanner;

import android.app.AlertDialog;
import android.content.Intent;
import android.os.Bundle;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.firestore.EventListener;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.FirebaseFirestoreException;
import com.google.firebase.firestore.QueryDocumentSnapshot;
import com.google.firebase.firestore.QuerySnapshot;

import java.util.ArrayList;
import java.util.List;

import ir.shariaty.travelplanner.adapters.TripAdapter;
import ir.shariaty.travelplanner.models.Trip;
import com.google.android.material.floatingactionbutton.FloatingActionButton;

public class TripListActivity extends AppCompatActivity {

    private RecyclerView recyclerView;
    private TripAdapter tripAdapter;
    private List<Trip> tripList;

    private FirebaseFirestore db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_trip_list);

        recyclerView = findViewById(R.id.recyclerViewTrips);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        tripList = new ArrayList<>();
        tripAdapter = new TripAdapter(this, tripList);
        recyclerView.setAdapter(tripAdapter);

        db = FirebaseFirestore.getInstance();

        loadTrips();
        FloatingActionButton fab = findViewById(R.id.fabAddTrip);
        fab.setOnClickListener(v -> {
            Intent intent = new Intent(TripListActivity.this, AddTripActivity.class);
            startActivity(intent);
        });




    }

    private void loadTrips() {
        db.collection("trips")
                .addSnapshotListener((value, error) -> {
                    if (error != null) {
                        Toast.makeText(this, "خطا در دریافت سفرها: " + error.getMessage(), Toast.LENGTH_SHORT).show();
                        return;
                    }

                    if (value != null) {
                        tripList.clear();
                        for (var doc : value.getDocuments()) {
                            Trip trip = doc.toObject(Trip.class);
                            if(trip != null) {
                                tripList.add(trip);
                            }
                        }
                        tripAdapter.notifyDataSetChanged();
                    }
                });

    }
    private void confirmDelete(int position) {
        new AlertDialog.Builder(this)
                .setTitle("حذف سفر")
                .setMessage("آیا از حذف این سفر مطمئن هستید؟")
                .setPositiveButton("بله", (dialog, which) -> deleteTrip(position))
                .setNegativeButton("خیر", null)
                .show();
    }

    private void deleteTrip(int position) {
        Trip trip = tripList.get(position);

        db.collection("trips")
                .whereEqualTo("destination", trip.getDestination())
                .whereEqualTo("startDate", trip.getStartDate())
                .whereEqualTo("endDate", trip.getEndDate())
                .get()
                .addOnSuccessListener(query -> {
                    for (QueryDocumentSnapshot doc : query) {
                        doc.getReference().delete();
                    }
                    Toast.makeText(this, "سفر حذف شد", Toast.LENGTH_SHORT).show();
                    loadTrips();
                })
                .addOnFailureListener(e -> Toast.makeText(this, "حذف ناموفق: " + e.getMessage(), Toast.LENGTH_SHORT).show());
    }
}
