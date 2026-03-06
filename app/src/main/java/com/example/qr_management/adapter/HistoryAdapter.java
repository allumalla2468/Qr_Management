package com.example.qr_management.adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.example.qr_management.R;
import com.example.qr_management.model.HistoryItem;

import java.util.List;

public class HistoryAdapter extends RecyclerView.Adapter<HistoryAdapter.ViewHolder>{

    Context context;
    List<HistoryItem> historyList;

    public HistoryAdapter(Context context, List<HistoryItem> historyList){
        this.context = context;
        this.historyList = historyList;
    }

    @Override
    public ViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context)
                .inflate(R.layout.item_history,parent,false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(ViewHolder holder, int position) {

        HistoryItem item = historyList.get(position);

        holder.tvTitle.setText(item.bookId.title);

        holder.tvIssueDate.setText("Issued : " + item.issueTime);

        if(item.returnTime != null){
            holder.tvReturnDate.setText("Returned : " + item.returnTime);
        }else{
            holder.tvReturnDate.setText("Returned : Not returned yet");
        }

        holder.tvStatus.setText("Status : " + item.status);

        Glide.with(context)
                .load(item.bookId.image)
                .into(holder.imgBook);
    }

    @Override
    public int getItemCount() {
        return historyList.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder{

        TextView tvTitle,tvIssueDate,tvReturnDate,tvStatus;
        ImageView imgBook;

        public ViewHolder(View itemView){
            super(itemView);

            tvTitle = itemView.findViewById(R.id.tvTitle);
            tvIssueDate = itemView.findViewById(R.id.tvIssueDate);
            tvReturnDate = itemView.findViewById(R.id.tvReturnDate);
            tvStatus = itemView.findViewById(R.id.tvStatus);
            imgBook = itemView.findViewById(R.id.imgBook);
        }
    }
}