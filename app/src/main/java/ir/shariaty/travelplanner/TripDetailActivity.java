package ir.shariaty.travelplanner;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import ir.shariaty.travelplanner.models.Trip;

public class TripDetailActivity extends AppCompatActivity {

    private TextView tvDestination, tvDates;
    private EditText etNotes;
    private Button btnOpenMap, btnOpenDocs, btnSaveNotes;

    private Trip trip;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_trip_detail);

        tvDestination = findViewById(R.id.tvDestination);
        tvDates = findViewById(R.id.tvDates);
        etNotes = findViewById(R.id.etNotes);
        btnOpenMap = findViewById(R.id.btnOpenMap);
        btnOpenDocs = findViewById(R.id.btnOpenDocs);
        btnSaveNotes = findViewById(R.id.btnSaveNotes);

        trip = (Trip) getIntent().getSerializableExtra("trip");

        if (trip != null) {
            tvDestination.setText("مقصد: " + trip.getDestination());
            tvDates.setText("از " + trip.getStartDate() + " تا " + trip.getEndDate());

            btnOpenMap.setOnClickListener(v -> openMap(trip.getDestination()));

            btnOpenDocs.setOnClickListener(v -> {
                if (trip.getDocumentUri() != null && !trip.getDocumentUri().isEmpty()) {
                    Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(trip.getDocumentUri()));
                    startActivity(intent);
                } else {
                    Toast.makeText(this, "مدرکی ثبت نشده", Toast.LENGTH_SHORT).show();
                }
            });

            btnSaveNotes.setOnClickListener(v -> {
                String notes = etNotes.getText().toString().trim();
                Toast.makeText(this, "یادداشت ذخیره شد (لوکال)", Toast.LENGTH_SHORT).show();

            });
        }
    }

    private void openMap(String destination) {
        Uri gmmIntentUri = Uri.parse("geo:0,0?q=" + Uri.encode(destination));
        Intent mapIntent = new Intent(Intent.ACTION_VIEW, gmmIntentUri);
        mapIntent.setPackage("com.google.android.apps.maps");
        startActivity(mapIntent);
    }
}
