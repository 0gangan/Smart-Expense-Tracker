package com.example.smart_expense_tracker;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.smart_expense_tracker.databinding.ItemTransactionBinding;

import java.util.List;

/**
 * 交易记录RecyclerView适配器
 */
public class TransactionAdapter extends RecyclerView.Adapter<TransactionAdapter.TransactionViewHolder> {

    private List<TransactionItem> transactionList;

    public TransactionAdapter(List<TransactionItem> transactionList) {
        this.transactionList = transactionList;
    }

    @NonNull
    @Override
    public TransactionViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemTransactionBinding binding = ItemTransactionBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false);
        return new TransactionViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull TransactionViewHolder holder, int position) {
        TransactionItem item = transactionList.get(position);
        holder.bind(item);
    }

    @Override
    public int getItemCount() {
        return transactionList != null ? transactionList.size() : 0;
    }

    static class TransactionViewHolder extends RecyclerView.ViewHolder {
        private ItemTransactionBinding binding;

        public TransactionViewHolder(@NonNull ItemTransactionBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }

        public void bind(TransactionItem item) {
            binding.tvTransactionDate.setText(item.getDate());
            binding.tvTransactionTime.setText(item.getTime());
            binding.tvCategory.setText(item.getCategory());
            binding.tvAmount.setText(item.getAmount());

            if (item.getRemark() != null && !item.getRemark().isEmpty()) {
                binding.tvRemark.setText(item.getRemark());
                binding.tvRemark.setVisibility(View.VISIBLE);
            } else {
                binding.tvRemark.setVisibility(View.GONE);
            }
        }
    }
}

