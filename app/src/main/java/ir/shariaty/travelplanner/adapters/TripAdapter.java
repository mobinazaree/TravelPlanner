package ir.shariaty.travelplanner.adapters;

import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

import ir.shariaty.travelplanner.R;
import ir.shariaty.travelplanner.TripDetailActivity;
import ir.shariaty.travelplanner.models.Trip;

public class TripAdapter extends RecyclerView.Adapter<TripAdapter.TripViewHolder> {

    private Context context;
    private List<Trip> tripList;

    public TripAdapter(Context context, List<Trip> tripList) {
        this.context = context;
        this.tripList = tripList;
    }

    @NonNull
    @Override
    public TripViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_trip, parent, false);
        return new TripViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull TripViewHolder holder, int position) {
        Trip trip = tripList.get(position);
        holder.tvDestination.setText(trip.getDestination());
        holder.tvDates.setText(trip.getStartDate() + " - " + trip.getEndDate());

        String docUri = trip.getDocumentUri();
        if(docUri == null || docUri.isEmpty()){
            holder.tvDocUri.setText("بدون مدارک");
            holder.tvDocUri.setOnClickListener(null);
        } else {
            holder.tvDocUri.setText("مشاهده مدارک");
            holder.tvDocUri.setOnClickListener(v -> {
                try {
                    Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(docUri));
                    context.startActivity(intent);
                } catch (Exception e) {
                    Toast.makeText(context, "نمی‌توان فایل را باز کرد", Toast.LENGTH_SHORT).show();
                }
            });
        }
        holder.itemView.setOnClickListener(v -> {
            Intent intent = new Intent(context, TripDetailActivity.class);
            intent.putExtra("trip", trip);
            context.startActivity(intent);
        });
    }

    @Override
    public int getItemCount() {
        return tripList.size();
    }

    public static class TripViewHolder extends RecyclerView.ViewHolder {
        TextView tvDestination, tvDates, tvDocUri;

        public TripViewHolder(@NonNull View itemView) {
            super(itemView);
            tvDestination = itemView.findViewById(R.id.tvDestination);
            tvDates = itemView.findViewById(R.id.tvDates);
            tvDocUri = itemView.findViewById(R.id.tvDocUri);
        }
    }
}
