package com.example.moonrune;

import android.annotation.SuppressLint;
import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

public class DataCommentAdapter extends RecyclerView.Adapter<DataCommentAdapter.ViewHolder> {
    //Declaration of needed variables
    Context context;
    private DataCommentAdapter.OnItemClickListener mListener;
    public WordComment[] infoData;

    //Constructor with setters
    public DataCommentAdapter(Context context, WordComment[] infoData){
        this.infoData = infoData;
        this.context = context;
    }
    //Which xml layout to use for a single cell
    @NonNull
    @Override
    public DataCommentAdapter.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.wordcommentcelldata, parent, false);
        return new DataCommentAdapter.ViewHolder(view);
    }

    //Sets items of fragment to the respective item in our input data
    @Override
    public void onBindViewHolder(@NonNull DataCommentAdapter.ViewHolder holder, @SuppressLint("RecyclerView") int position) {
        holder.osName.setText(infoData[position].getText());

        holder.itemView.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if (mListener != null) {
                    mListener.onItemClick(infoData[position]);
                }
            }
        });
    }

    //Gets the lenght of our inputdata
    @Override
    public int getItemCount() {
        return infoData.length;
    }



    public interface OnItemClickListener {
        void onItemClick(WordComment item);
    }

    public void setOnItemClickListener(DataCommentAdapter.OnItemClickListener listener) {
        mListener = listener;
    }

    //Gets items from xml to modify here in the adapter
    public class ViewHolder extends RecyclerView.ViewHolder {
        TextView osName;
        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            osName = itemView.findViewById(R.id.wordTitle);
        }
    }
}
