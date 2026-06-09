package com.example.ethiopiadestinations;

import android.content.Context;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import java.util.List;

public class DestinationAdapter extends RecyclerView.Adapter<DestinationAdapter.ViewHolder> {

    private Context context;
    private List<Destination> destinations;

    public DestinationAdapter(Context context, List<Destination> destinations) {
        this.context = context;
        this.destinations = destinations;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_destination, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Destination item = destinations.get(position);
        holder.tvTitle.setText(item.getTitle());
        holder.tvDesc.setText(item.getDescription());

        // Binds the image resource ID to the newly added ShapeableImageView
        holder.ivImage.setImageResource(item.getImageResId());

        holder.itemView.setOnClickListener(v -> {
            // Links to your immersive multi-media detail page layout
            Intent intent = new Intent(context, DetailActivity.class);
            intent.putExtra("DESTINATION_TITLE", item.getTitle());
            intent.putExtra("DESTINATION_DESC", item.getDescription());
            intent.putExtra("LAT", item.getLatitude());
            intent.putExtra("LNG", item.getLongitude());

            // Also pass the image reference to DetailActivity in case you want to display it there!
            intent.putExtra("DESTINATION_IMAGE", item.getImageResId());

            context.startActivity(intent);
        });
    }

    @Override
    public int getItemCount() {
        return destinations.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvTitle, tvDesc;
        ImageView ivImage; // Reference added here

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvTitle = itemView.findViewById(R.id.tv_item_title);
            tvDesc = itemView.findViewById(R.id.tv_item_desc);

            // Links to the image component ID we defined in item_destination.xml
            ivImage = itemView.findViewById(R.id.iv_item_image);
        }
    }
}