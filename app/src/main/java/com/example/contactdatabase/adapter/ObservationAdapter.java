package com.example.contactdatabase.adapter;

import android.content.Context;
import android.view.*;
import android.widget.*;

import com.example.contactdatabase.Model.Observation;
import com.example.contactdatabase.R;

import java.util.List;

public class ObservationAdapter extends BaseAdapter {

    private Context ctx;
    private List<Observation> list;

    public ObservationAdapter(Context ctx, List<Observation> list) {
        this.ctx = ctx;
        this.list = list;
    }

    @Override
    public int getCount() { return list.size(); }

    @Override
    public Object getItem(int position) { return list.get(position); }

    @Override
    public long getItemId(int position) { return list.get(position).getId(); }

    @Override
    public View getView(int position, View convertView, ViewGroup parent) {
        ObsHolder holder;
        if (convertView == null) {
            convertView = LayoutInflater.from(ctx).inflate(R.layout.item_observation, parent, false);
            holder = new ObsHolder();
            holder.tvObs = convertView.findViewById(R.id.obsText);
            holder.tvTime = convertView.findViewById(R.id.obsTime);
            holder.tvComments = convertView.findViewById(R.id.obsComments);
            convertView.setTag(holder);
        } else {
            holder = (ObsHolder) convertView.getTag();
        }
        Observation o = list.get(position);
        holder.tvObs.setText(o.getObservation());
        holder.tvTime.setText(o.getObsTime());
        holder.tvComments.setText(o.getComments());
        return convertView;
    }

    static class ObsHolder {
        TextView tvObs, tvTime, tvComments;
    }
}

