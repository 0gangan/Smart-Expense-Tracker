package com.example.smart_expense_tracker;

import android.graphics.Typeface;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.RadioGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.example.smart_expense_tracker.databinding.FragmentStatisticsBinding;
import com.example.smart_expense_tracker.view.CategoryPieChartView;
import com.example.smart_expense_tracker.view.DailyExpenseBarChartView;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;
import java.util.Locale;

public class StatisticsFragment extends Fragment {

    private FragmentStatisticsBinding binding;
    private int selectedTimePeriod = 1;

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        binding = FragmentStatisticsBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        initViews();
        setupListeners();
        updateUI();
    }

    private void initViews() {
        updatePeriodTitle();
        updateExpenseData();
        setupPieChart();
    }

    private void setupListeners() {
        binding.tvBack.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                navigateBack();
            }
        });

        binding.rgTimePeriod.setOnCheckedChangeListener(new RadioGroup.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(RadioGroup group, int checkedId) {
                if (checkedId == R.id.rbWeek) {
                    selectedTimePeriod = 0;
                } else if (checkedId == R.id.rbMonth) {
                    selectedTimePeriod = 1;
                } else if (checkedId == R.id.rbYear) {
                    selectedTimePeriod = 2;
                }
                updateUI();
            }
        });
    }

    private void updateUI() {
        updatePeriodTitle();
        updateExpenseData();
        setupPieChart();
    }

    private void updatePeriodTitle() {
        Calendar calendar = Calendar.getInstance();
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy年M月", Locale.CHINA);

        String title;
        switch (selectedTimePeriod) {
            case 0:
                title = getWeekRange(calendar);
                break;
            case 2:
                title = calendar.get(Calendar.YEAR) + "年";
                break;
            default:
                title = sdf.format(calendar.getTime());
                break;
        }
        binding.tvPeriodTitle.setText(title);
    }

    private String getWeekRange(Calendar calendar) {
        int year = calendar.get(Calendar.YEAR);
        int month = calendar.get(Calendar.MONTH) + 1;
        int day = calendar.get(Calendar.DAY_OF_MONTH);
        int dayOfWeek = calendar.get(Calendar.DAY_OF_WEEK);

        int firstDayOfWeek = day - dayOfWeek + 1;
        if (firstDayOfWeek < 1) {
            firstDayOfWeek = 1;
        }

        return year + "年" + month + "月" + firstDayOfWeek + "日-" + day + "日";
    }

    private void updateExpenseData() {
        float totalExpense, income, balance;

        switch (selectedTimePeriod) {
            case 0:
                totalExpense = 450f;
                income = 0f;
                break;
            case 2:
                totalExpense = 8500f;
                income = 15000f;
                break;
            default:
                totalExpense = 273.20f;
                income = 0f;
                break;
        }

        balance = income - totalExpense;

        binding.tvExpense.setText("¥" + String.format("%.2f", totalExpense));
        binding.tvIncome.setText("¥" + String.format("%.2f", income));
        binding.tvBalance.setText("¥" + String.format("%.2f", balance));

        if (balance < 0) {
            binding.tvBalance.setTextColor(0xFFE74C3C);
            binding.tvBalance.setText("¥" + String.format("%.2f", balance));
        } else {
            binding.tvBalance.setTextColor(0xFF27AE60);
        }

        updateBarChart();
    }

    private void updateBarChart() {
        List<Float> expenses = new ArrayList<>();

        switch (selectedTimePeriod) {
            case 0:
                for (int i = 0; i < 7; i++) {
                    expenses.add((float) (Math.random() * 80 + 20));
                }
                break;
            case 2:
                for (int i = 0; i < 12; i++) {
                    expenses.add((float) (Math.random() * 1000 + 500));
                }
                break;
            default:
                for (int i = 0; i < 31; i++) {
                    expenses.add((float) (Math.random() * 50 + 5));
                }
                break;
        }

        binding.barChartView.setData(expenses);
    }

    private void setupPieChart() {
        float[] percentages;

        switch (selectedTimePeriod) {
            case 0:
                percentages = new float[]{0.40f, 0.35f, 0.15f, 0.10f};
                break;
            case 2:
                percentages = new float[]{0.50f, 0.25f, 0.15f, 0.10f};
                break;
            default:
                percentages = new float[]{0.45f, 0.30f, 0.15f, 0.10f};
                break;
        }

        binding.pieChartView.setPercentages(percentages);

        binding.tvFoodPercent.setText(String.format("%.0f%%", percentages[0] * 100));
        binding.tvShoppingPercent.setText(String.format("%.0f%%", percentages[1] * 100));
        binding.tvTransportPercent.setText(String.format("%.0f%%", percentages[2] * 100));
        binding.tvOtherPercent.setText(String.format("%.0f%%", percentages[3] * 100));
    }

    private void navigateBack() {
        if (getActivity() != null) {
            getActivity().getSupportFragmentManager().popBackStack();
        }
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
