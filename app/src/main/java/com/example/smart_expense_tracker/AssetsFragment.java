package com.example.smart_expense_tracker;

import android.os.Bundle;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.cardview.widget.CardView;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.smart_expense_tracker.databinding.FragmentAssetsBinding;

import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class AssetsFragment extends Fragment {

    private FragmentAssetsBinding binding;
    private AccountAdapter accountAdapter;
    private List<AccountItem> accountList;
    private double totalAssets = 0;
    private double totalLiabilities = 0;

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        binding = FragmentAssetsBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        initViews();
        loadAccountData();
    }

    private void initViews() {
        binding.recyclerViewAccounts.setLayoutManager(new LinearLayoutManager(getContext()));

        binding.btnAddAccount.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showAddAccountDialog();
            }
        });

        binding.cardEmpty.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showAddAccountDialog();
            }
        });
    }

    private void loadAccountData() {
        accountList = new ArrayList<>();

        accountList.add(new AccountItem("储蓄卡", "招商银行", 5000.00, AccountType.SAVINGS_CARD));
        accountList.add(new AccountItem("微信", "微信钱包", 2000.00, AccountType.WECHAT));
        accountList.add(new AccountItem("支付宝", "支付宝余额", 1000.00, AccountType.ALIPAY));

        updateUI();
    }

    private void updateUI() {
        totalAssets = 0;
        totalLiabilities = 0;

        for (AccountItem account : accountList) {
            totalAssets += account.getAmount();
        }

        NumberFormat nf = NumberFormat.getCurrencyInstance(Locale.CHINA);

        binding.tvNetAssets.setText(nf.format(totalAssets - totalLiabilities));
        binding.tvTotalAssets.setText(nf.format(totalAssets));
        binding.tvTotalLiabilities.setText(nf.format(totalLiabilities));

        accountAdapter = new AccountAdapter(accountList);
        binding.recyclerViewAccounts.setAdapter(accountAdapter);

        if (accountList.isEmpty()) {
            binding.cardEmpty.setVisibility(View.VISIBLE);
            binding.recyclerViewAccounts.setVisibility(View.GONE);
        } else {
            binding.cardEmpty.setVisibility(View.GONE);
            binding.recyclerViewAccounts.setVisibility(View.VISIBLE);
        }
    }

    private void showAddAccountDialog() {
        String[] accountTypes = {"储蓄卡", "微信", "支付宝", "其他"};
        int[] icons = {
                android.R.drawable.ic_menu_myplaces,
                android.R.drawable.ic_menu_send,
                android.R.drawable.ic_menu_edit,
                android.R.drawable.ic_menu_more
        };

        new androidx.appcompat.app.AlertDialog.Builder(requireContext())
                .setTitle("选择账户类型")
                .setItems(accountTypes, (dialog, which) -> {
                    showAmountInputDialog(accountTypes[which], icons[which]);
                })
                .setNegativeButton("取消", null)
                .show();
    }

    private void showAmountInputDialog(String accountType, int iconRes) {
        View dialogView = LayoutInflater.from(requireContext()).inflate(
                R.layout.dialog_amount_input, null);

        EditText etAmount = dialogView.findViewById(R.id.etAmount);
        EditText etRemark = dialogView.findViewById(R.id.etRemark);
        TextView tvAccountType = dialogView.findViewById(R.id.tvAccountType);
        ImageView ivAccountIcon = dialogView.findViewById(R.id.ivAccountIcon);

        tvAccountType.setText(accountType);
        ivAccountIcon.setImageResource(iconRes);

        new AlertDialog.Builder(requireContext())
                .setTitle("添加" + accountType)
                .setView(dialogView)
                .setPositiveButton("保存", (dialog, which) -> {
                    String amountStr = etAmount.getText().toString().trim();
                    String remark = etRemark.getText().toString().trim();

                    if (TextUtils.isEmpty(amountStr)) {
                        Toast.makeText(requireContext(), "请输入金额", Toast.LENGTH_SHORT).show();
                        return;
                    }

                    double amount;
                    try {
                        amount = Double.parseDouble(amountStr);
                    } catch (NumberFormatException e) {
                        Toast.makeText(requireContext(), "金额格式不正确", Toast.LENGTH_SHORT).show();
                        return;
                    }

                    AccountType type;
                    switch (accountType) {
                        case "储蓄卡":
                            type = AccountType.SAVINGS_CARD;
                            break;
                        case "微信":
                            type = AccountType.WECHAT;
                            break;
                        case "支付宝":
                            type = AccountType.ALIPAY;
                            break;
                        default:
                            type = AccountType.OTHER;
                    }

                    AccountItem newAccount = new AccountItem(
                            accountType,
                            remark.isEmpty() ? accountType : remark,
                            amount,
                            type
                    );

                    accountList.add(0, newAccount);
                    updateUI();
                    Toast.makeText(requireContext(), "账户添加成功", Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton("取消", null)
                .show();
    }

    private void deleteAccount(int position) {
        new androidx.appcompat.app.AlertDialog.Builder(requireContext())
                .setTitle("删除账户")
                .setMessage("确定要删除该账户吗？")
                .setPositiveButton("确定", (dialog, which) -> {
                    accountList.remove(position);
                    updateUI();
                    Toast.makeText(requireContext(), "账户已删除", Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton("取消", null)
                .show();
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }

    public enum AccountType {
        SAVINGS_CARD,
        WECHAT,
        ALIPAY,
        OTHER
    }

    public static class AccountItem {
        private String type;
        private String name;
        private double amount;
        private AccountType accountType;

        public AccountItem(String type, String name, double amount, AccountType accountType) {
            this.type = type;
            this.name = name;
            this.amount = amount;
            this.accountType = accountType;
        }

        public String getType() {
            return type;
        }

        public void setType(String type) {
            this.type = type;
        }

        public String getName() {
            return name;
        }

        public void setName(String name) {
            this.name = name;
        }

        public double getAmount() {
            return amount;
        }

        public void setAmount(double amount) {
            this.amount = amount;
        }

        public AccountType getAccountType() {
            return accountType;
        }

        public void setAccountType(AccountType accountType) {
            this.accountType = accountType;
        }
    }

    private class AccountAdapter extends RecyclerView.Adapter<AccountAdapter.ViewHolder> {

        private List<AccountItem> items;
        private NumberFormat nf = NumberFormat.getCurrencyInstance(Locale.CHINA);

        public AccountAdapter(List<AccountItem> items) {
            this.items = items;
        }

        @NonNull
        @Override
        public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            View view = LayoutInflater.from(parent.getContext())
                    .inflate(R.layout.item_account, parent, false);
            return new ViewHolder(view);
        }

        @Override
        public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
            AccountItem item = items.get(position);
            holder.tvAccountName.setText(item.getName());
            holder.tvAccountRemark.setText(nf.format(item.getAmount()));

            int iconRes;
            switch (item.getAccountType()) {
                case SAVINGS_CARD:
                    iconRes = android.R.drawable.ic_menu_myplaces;
                    break;
                case WECHAT:
                    iconRes = android.R.drawable.ic_menu_send;
                    break;
                case ALIPAY:
                    iconRes = android.R.drawable.ic_menu_edit;
                    break;
                default:
                    iconRes = android.R.drawable.ic_menu_more;
            }
            holder.ivAccountIcon.setImageResource(iconRes);

            holder.btnDeleteAccount.setOnClickListener(v -> deleteAccount(position));
        }

        @Override
        public int getItemCount() {
            return items.size();
        }

        class ViewHolder extends RecyclerView.ViewHolder {
            ImageView ivAccountIcon;
            TextView tvAccountName;
            TextView tvAccountRemark;
            ImageButton btnDeleteAccount;

            ViewHolder(@NonNull View itemView) {
                super(itemView);
                ivAccountIcon = itemView.findViewById(R.id.ivAccountIcon);
                tvAccountName = itemView.findViewById(R.id.tvAccountName);
                tvAccountRemark = itemView.findViewById(R.id.tvAccountRemark);
                btnDeleteAccount = itemView.findViewById(R.id.btnDeleteAccount);
            }
        }
    }
}
