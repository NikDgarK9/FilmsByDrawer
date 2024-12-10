package com.bsuir.justfordrawer;

import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class AwardAdapter extends RecyclerView.Adapter<AwardAdapter.AwardViewHolder> {
    private List<Award> awardList;

    public AwardAdapter(List<Award> awardsList) {
        this.awardList = awardsList;
    }

    @NonNull
    @Override
    public AwardViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_award, parent, false);
        return new AwardViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull AwardViewHolder holder, int position) {
        Award award = awardList.get(position);
        holder.bind(award);
    }

    @Override
    public int getItemCount() {
        return awardList.size();
    }

    public void updateAwards(List<Award> awards) {
        this.awardList.clear();
        this.awardList.addAll(awards);
        notifyDataSetChanged();
    }

    static class AwardViewHolder extends RecyclerView.ViewHolder {
        private TextView awardName;
        private TextView nominationName;
        private TextView year;
        private TextView awardResult;


        public AwardViewHolder(@NonNull View itemView) {
            super(itemView);
            awardName = itemView.findViewById(R.id.awardName);
            nominationName = itemView.findViewById(R.id.nominationName);
            year = itemView.findViewById(R.id.awardYear);
            awardResult = itemView.findViewById(R.id.awardResult);

        }

        public void bind(Award award) {
            awardName.setText(award.getAwardName());
            nominationName.setText(award.getNominationName());
            year.setText(String.valueOf(award.getAwardYear()));
            // Установка текста в зависимости от значения win
            if (award.isWin()) {
                awardResult.setText("Победитель");
                awardResult.setTextColor(Color.GREEN); // Установить цвет текста для победителя
            } else {
                awardResult.setText("Номинация");
                awardResult.setTextColor(Color.RED); // Установить цвет текста для номинации
            }

        }
    }
}