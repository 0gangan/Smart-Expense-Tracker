package com.example.smart_expense_tracker;

import android.app.DatePickerDialog;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.bottomsheet.BottomSheetDialog;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;
import java.util.Locale;

public class HomeContentFragment extends Fragment {

    private View rootView;
    private TransactionAdapter transactionAdapter;
    private List<TransactionItem> transactionList;
    private BottomSheetDialog bottomSheetDialog;
    private View bottomSheetView;
    private String selectedCategory = "";
    private String selectedAccount = "默认账户";
    private String selectedBook = "默认账本";
    private String selectedDate = "今天";
    private EditText etAmount;
    private Button btnRecord, btnAiAssistant;
    private ImageButton btnStatistics;
    private TextView tvAccount, tvBook, tvDate, tvSelectedCategory;
    private LinearLayout layoutFood, layoutShopping, layoutTransport, layoutOther;

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        rootView = inflater.inflate(R.layout.fragment_home_content, container, false);
        return rootView;
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        initViews();
        setupRecyclerView();
        updateMonthSummary();
        updateTodayInfo();
    }

    private void initViews() {
        btnRecord = rootView.findViewById(R.id.btnRecord);
        btnAiAssistant = rootView.findViewById(R.id.btnAiAssistant);
        btnStatistics = rootView.findViewById(R.id.btnStatistics);

        btnRecord.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showAddTransactionBottomSheet();
            }
        });

        btnAiAssistant.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                navigateToAIFragment();
            }
        });

        btnStatistics.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                navigateToStatisticsFragment();
            }
        });
    }

    private void setupRecyclerView() {
        RecyclerView recyclerView = rootView.findViewById(R.id.recyclerViewTransactions);
        transactionList = new ArrayList<>();
        transactionAdapter = new TransactionAdapter(transactionList);

        recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
        recyclerView.setAdapter(transactionAdapter);

        loadTransactionData();
    }

    private void loadTransactionData() {
        transactionList.clear();

        TransactionItem item1 = new TransactionItem();
        item1.setDate("12月27日 (周六)");
        item1.setTime("19:37");
        item1.setCategory("餐饮-快餐");
        item1.setAmount("-¥0.00");
        item1.setRemark("");
        transactionList.add(item1);

        TransactionItem item2 = new TransactionItem();
        item2.setDate("12月8日 (周一)");
        item2.setTime("20:00");
        item2.setCategory("餐饮-快餐");
        item2.setAmount("-¥10.50");
        item2.setRemark("中午吃了面14,晚上吃泡面花了10.5");
        transactionList.add(item2);

        transactionAdapter.notifyDataSetChanged();
    }

    private void updateMonthSummary() {
        TextView tvTotalExpense = rootView.findViewById(R.id.tvTotalExpense);
        TextView tvIncome = rootView.findViewById(R.id.tvIncome);
        TextView tvBalance = rootView.findViewById(R.id.tvBalance);
        TextView tvTodayAvailable = rootView.findViewById(R.id.tvTodayAvailable);
        TextView tvBudgetPercent = rootView.findViewById(R.id.tvBudgetPercent);
        TextView tvBudgetRemaining = rootView.findViewById(R.id.tvBudgetRemaining);
        ProgressBar progressBudget = rootView.findViewById(R.id.progressBudget);
        ProgressBar progressToday = rootView.findViewById(R.id.progressToday);

        tvTotalExpense.setText("¥273.20");
        tvIncome.setText("收入 ¥0.00");
        tvBalance.setText("结余 -¥273.20");
        tvTodayAvailable.setText("¥331.70");
        tvBudgetPercent.setText("17%");
        tvBudgetRemaining.setText("剩余 ¥1326.80");

        progressBudget.setProgress(17);
        progressToday.setProgress(50);
    }

    private void updateTodayInfo() {
        TextView tvTodayDate = rootView.findViewById(R.id.tvTodayDate);
        TextView tvTodayExpenseIncome = rootView.findViewById(R.id.tvTodayExpenseIncome);

        Calendar calendar = Calendar.getInstance();
        SimpleDateFormat dateFormat = new SimpleDateFormat("M月d日 (E)", Locale.CHINA);
        String dateStr = "今天 " + dateFormat.format(calendar.getTime());

        tvTodayDate.setText(dateStr);
        tvTodayExpenseIncome.setText("支出 ¥0.00 | 收入 ¥0.00");
    }

    private void navigateToAIFragment() {
        if (getActivity() != null) {
            getActivity().getSupportFragmentManager().beginTransaction()
                    .replace(R.id.nav_host_fragment_content_main, new AIFragment())
                    .addToBackStack(null)
                    .commit();
        }
    }

    private void navigateToStatisticsFragment() {
        if (getActivity() != null) {
            getActivity().getSupportFragmentManager().beginTransaction()
                    .replace(R.id.nav_host_fragment_content_main, new StatisticsFragment())
                    .addToBackStack(null)
                    .commit();
        }
    }

    private void showAddTransactionBottomSheet() {
        bottomSheetDialog = new BottomSheetDialog(requireContext());
        bottomSheetView = LayoutInflater.from(requireContext()).inflate(
                R.layout.bottom_sheet_add_transaction, null);

        initBottomSheetViews();
        setupCategorySelection();
        setupButtonListeners();

        bottomSheetDialog.setContentView(bottomSheetView);
        bottomSheetDialog.show();
    }

    private void initBottomSheetViews() {
        tvSelectedCategory = bottomSheetView.findViewById(R.id.tvSelectedCategory);
        etAmount = bottomSheetView.findViewById(R.id.etAmount);
        tvAccount = bottomSheetView.findViewById(R.id.tvAccount);
        tvBook = bottomSheetView.findViewById(R.id.tvBook);
        tvDate = bottomSheetView.findViewById(R.id.tvDate);
        layoutFood = bottomSheetView.findViewById(R.id.layoutFood);
        layoutShopping = bottomSheetView.findViewById(R.id.layoutShopping);
        layoutTransport = bottomSheetView.findViewById(R.id.layoutTransport);
        layoutOther = bottomSheetView.findViewById(R.id.layoutOther);

        tvAccount.setText(selectedAccount);
        tvBook.setText(selectedBook);
        tvDate.setText(selectedDate);
    }

    private void setupCategorySelection() {
        layoutFood.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                selectedCategory = "餐饮";
                updateCategoryDisplay();
            }
        });

        layoutShopping.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                selectedCategory = "购物";
                updateCategoryDisplay();
            }
        });

        layoutTransport.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                selectedCategory = "交通";
                updateCategoryDisplay();
            }
        });

        layoutOther.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                selectedCategory = "其他";
                updateCategoryDisplay();
            }
        });
    }

    private void updateCategoryDisplay() {
        tvSelectedCategory.setText(selectedCategory);
        tvSelectedCategory.setTextColor(getResources().getColor(R.color.black, null));
    }

    private void setupButtonListeners() {
        LinearLayout layoutAccount = bottomSheetView.findViewById(R.id.layoutAccount);
        LinearLayout layoutBook = bottomSheetView.findViewById(R.id.layoutBook);
        LinearLayout layoutDate = bottomSheetView.findViewById(R.id.layoutDate);
        Button btnCancel = bottomSheetView.findViewById(R.id.btnCancel);
        Button btnSave = bottomSheetView.findViewById(R.id.btnSave);

        layoutAccount.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showAccountSelector();
            }
        });

        layoutBook.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showBookSelector();
            }
        });

        layoutDate.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showDatePicker();
            }
        });

        btnCancel.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                bottomSheetDialog.dismiss();
            }
        });

        btnSave.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                saveTransaction();
            }
        });
    }

    private void showAccountSelector() {
        String[] accounts = new String[]{"默认账户", "支付宝", "微信", "银行卡"};
        new AlertDialog.Builder(requireContext())
                .setTitle("选择账户")
                .setItems(accounts, (dialog, which) -> {
                    selectedAccount = accounts[which];
                    tvAccount.setText(selectedAccount);
                })
                .show();
    }

    private void showBookSelector() {
        String[] books = new String[]{"默认账本", "个人账本", "家庭账本", "旅行账本"};
        new AlertDialog.Builder(requireContext())
                .setTitle("选择账本")
                .setItems(books, (dialog, which) -> {
                    selectedBook = books[which];
                    tvBook.setText(selectedBook);
                })
                .show();
    }

    private void showDatePicker() {
        Calendar calendar = Calendar.getInstance();
        new DatePickerDialog(requireContext(),
                (view, year, month, dayOfMonth) -> {
                    selectedDate = (month + 1) + "月" + dayOfMonth + "日";
                    tvDate.setText(selectedDate);
                },
                calendar.get(Calendar.YEAR),
                calendar.get(Calendar.MONTH),
                calendar.get(Calendar.DAY_OF_MONTH)).show();
    }

    private void saveTransaction() {
        String amountStr = etAmount.getText().toString().trim();
        if (amountStr.isEmpty()) {
            Toast.makeText(getContext(), "请输入金额", Toast.LENGTH_SHORT).show();
            return;
        }

        if (selectedCategory.isEmpty()) {
            Toast.makeText(getContext(), "请选择分类", Toast.LENGTH_SHORT).show();
            return;
        }

        Toast.makeText(getContext(), "保存成功: " + selectedCategory + " - ¥" + amountStr, Toast.LENGTH_SHORT).show();
        bottomSheetDialog.dismiss();
    }
}
