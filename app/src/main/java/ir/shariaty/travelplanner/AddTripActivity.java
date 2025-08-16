package ir.shariaty.travelplanner;

import android.app.AlarmManager;
import android.app.DatePickerDialog;
import android.app.PendingIntent;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import ir.shariaty.travelplanner.adapters.ItemAdapter;
import ir.shariaty.travelplanner.models.Item;

public class AddTripActivity extends AppCompatActivity {

    private static final int PICK_DOCUMENT_REQUEST = 1001;

    private EditText etDestination, etStartDate, etEndDate;
    private EditText etNewItem;
    private Button btnUploadDocs, btnSaveTrip, btnAddItem;
    private BottomNavigationView bottomNavigationView;
    private RecyclerView rvItems;

    private Uri documentUri;

    private FirebaseFirestore db;
    private List<Item> itemList;
    private ItemAdapter itemAdapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_trip);

        // اتصال ویوها
        etDestination = findViewById(R.id.etDestination);
        etStartDate = findViewById(R.id.etStartDate);
        etEndDate = findViewById(R.id.etEndDate);
        etNewItem = findViewById(R.id.etNewItem);
        btnAddItem = findViewById(R.id.btnAddItem);
        btnUploadDocs = findViewById(R.id.btnUploadDocs);
        btnSaveTrip = findViewById(R.id.btnSaveTrip);
        rvItems = findViewById(R.id.rvItems);
        bottomNavigationView = findViewById(R.id.bottom_navigation);

        db = FirebaseFirestore.getInstance();

        // To-Do List راه‌اندازی
        itemList = new ArrayList<>();
        itemAdapter = new ItemAdapter(itemList, () -> {});
        rvItems.setLayoutManager(new LinearLayoutManager(this));
        rvItems.setAdapter(itemAdapter);

        btnAddItem.setOnClickListener(v -> {
            String itemName = etNewItem.getText().toString().trim();
            if (!itemName.isEmpty()) {
                itemList.add(new Item(itemName));
                itemAdapter.notifyItemInserted(itemList.size() - 1);
                etNewItem.setText("");
            } else {
                Toast.makeText(this, "نام وسیله را وارد کنید", Toast.LENGTH_SHORT).show();
            }
        });

        etStartDate.setOnClickListener(v -> showDatePickerDialog(etStartDate));
        etEndDate.setOnClickListener(v -> showDatePickerDialog(etEndDate));

        btnUploadDocs.setOnClickListener(v -> {
            Intent intent = new Intent(Intent.ACTION_GET_CONTENT);
            intent.setType("*/*");
            startActivityForResult(Intent.createChooser(intent, "انتخاب فایل"), PICK_DOCUMENT_REQUEST);
        });

        btnSaveTrip.setOnClickListener(v -> saveTrip());

        bottomNavigationView.setSelectedItemId(R.id.nav_add);
        bottomNavigationView.setOnItemSelectedListener(item -> {
            int id = item.getItemId();
            if (id == R.id.nav_home) {
                startActivity(new Intent(this, MainActivity.class));
                overridePendingTransition(0, 0);
                return true;
            } else if (id == R.id.nav_add) {
                return true;
            } else if (id == R.id.nav_profile) {
                startActivity(new Intent(this, ProfileActivity.class));
                overridePendingTransition(0, 0);
                return true;
            }
            return false;
        });
    }

    private void showDatePickerDialog(EditText targetEditText) {
        final Calendar calendar = Calendar.getInstance();
        int year = calendar.get(Calendar.YEAR);
        int month = calendar.get(Calendar.MONTH);
        int day = calendar.get(Calendar.DAY_OF_MONTH);

        DatePickerDialog datePickerDialog = new DatePickerDialog(
                this,
                (view, selectedYear, selectedMonth, selectedDay) -> {
                    String selectedDate = selectedYear + "/" + (selectedMonth + 1) + "/" + selectedDay;
                    targetEditText.setText(selectedDate);
                },
                year, month, day
        );

        datePickerDialog.show();
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        if (requestCode == PICK_DOCUMENT_REQUEST && resultCode == RESULT_OK && data != null && data.getData() != null) {
            documentUri = data.getData();
            Toast.makeText(this, "فایل انتخاب شد", Toast.LENGTH_SHORT).show();
        }
    }

    private void saveTrip() {
        String destination = etDestination.getText().toString().trim();
        String startDate = etStartDate.getText().toString().trim();
        String endDate = etEndDate.getText().toString().trim();
        String docUriString = documentUri != null ? documentUri.toString() : "";

        if (destination.isEmpty() || startDate.isEmpty() || endDate.isEmpty()) {
            Toast.makeText(this, "لطفا همه اطلاعات را وارد کنید", Toast.LENGTH_SHORT).show();
            return;
        }

        List<String> itemNames = new ArrayList<>();
        for (Item item : itemList) {
            itemNames.add(item.getName() + (item.isDone() ? " ✅" : ""));
        }

        Map<String, Object> trip = new HashMap<>();
        trip.put("destination", destination);
        trip.put("startDate", startDate);
        trip.put("endDate", endDate);
        trip.put("documentUri", docUriString);
        trip.put("items", itemNames);

        db.collection("trips")
                .add(trip)
                .addOnSuccessListener(documentReference -> {
                    Toast.makeText(this, "سفر ذخیره شد", Toast.LENGTH_SHORT).show();


                    setAlarmReminder(startDate, destination);

                })
                .addOnFailureListener(e -> {
                    Toast.makeText(this, "خطا در ذخیره سفر: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                });
    }

    private void setAlarmReminder(String startDate, String destination) {
        try {
            String[] parts = startDate.split("/");
            int year = Integer.parseInt(parts[0]);
            int month = Integer.parseInt(parts[1]) - 1;
            int day = Integer.parseInt(parts[2]);

            Calendar cal = Calendar.getInstance();
            cal.set(year, month, day, 9, 0);
            cal.add(Calendar.DAY_OF_MONTH, -1);

            Intent intent = new Intent(this, AlarmReceiver.class);
            PendingIntent pendingIntent = PendingIntent.getBroadcast(
                    this, 0, intent, PendingIntent.FLAG_IMMUTABLE | PendingIntent.FLAG_UPDATE_CURRENT);

            AlarmManager alarmManager = (AlarmManager) getSystemService(ALARM_SERVICE);
            if (alarmManager != null) {
                alarmManager.setExact(AlarmManager.RTC_WAKEUP, cal.getTimeInMillis(), pendingIntent);
            }
        } catch (Exception e) {
            Toast.makeText(this, "آلارم تنظیم نشد", Toast.LENGTH_SHORT).show();
        }
    }
}
