package com.testlab.itlabbookingsystem.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.recyclerview.widget.RecyclerView;
import com.testlab.itlabbookingsystem.R;
import com.testlab.itlabbookingsystem.models.UsageLog;
import com.testlab.itlabbookingsystem.utils.DateTimeUtils;
import java.util.List;

public class UsageLogAdapter extends RecyclerView.Adapter<UsageLogAdapter.ViewHolder> {

    private List<UsageLog> usageLogs;

    public void setUsageLogs(List<UsageLog> logs) {
        this.usageLogs = logs;
        notifyDataSetChanged();
    }

    @Override
    public ViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_usage_log, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(ViewHolder holder, int position) {
        UsageLog log = usageLogs.get(position);
        holder.bind(log);
    }

    @Override
    public int getItemCount() {
        return usageLogs != null ? usageLogs.size() : 0;
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        private TextView tvResource, tvAction, tvTimestamp;

        ViewHolder(View itemView) {
            super(itemView);
            tvResource = itemView.findViewById(R.id.tvResource);
            tvAction = itemView.findViewById(R.id.tvAction);
            tvTimestamp = itemView.findViewById(R.id.tvTimestamp);
        }

        void bind(UsageLog log) {
            tvResource.setText(log.getResourceUsed());
            tvAction.setText(log.getAction());
            tvTimestamp.setText(DateTimeUtils.formatDateTime(log.getTimestamp()));
        }
    }
}