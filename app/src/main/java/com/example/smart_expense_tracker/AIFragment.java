package com.example.smart_expense_tracker;

import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.RadioGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.cardview.widget.CardView;
import androidx.fragment.app.Fragment;

import com.example.smart_expense_tracker.databinding.FragmentAiBinding;
import com.google.android.material.floatingactionbutton.ExtendedFloatingActionButton;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.Random;

public class AIFragment extends Fragment {

    private FragmentAiBinding binding;
    private boolean isAnalyzing = false;
    private Handler handler = new Handler(Looper.getMainLooper());
    private List<AnalysisResult> analysisResults;
    private int selectedTimePeriod = 1; // 0: 周, 1: 月, 2: 年

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        binding = FragmentAiBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        initViews();
        loadAnalysisResults();
    }

    private void initViews() {
        binding.tvBack.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                navigateBackToHome();
            }
        });

        binding.fabAnalyze.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (!isAnalyzing) {
                    startAnalysis();
                }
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
                if (isAnalyzing) {
                    showAnalysisResult();
                }
            }
        });

        binding.cardReport.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
            }
        });
    }

    private void navigateBackToHome() {
        if (getActivity() != null) {
            getActivity().getSupportFragmentManager().popBackStack();
        }
    }

    private void loadAnalysisResults() {
        analysisResults = new ArrayList<>();
        analysisResults.add(new AnalysisResult(
                "消费结构分析",
                "本月您的消费主要集中在餐饮和购物两个类别，分别占比45%和30%。交通和其他支出占比相对较小。建议您可以适当减少购物支出，将更多资金用于储蓄或投资。"
        ));
        analysisResults.add(new AnalysisResult(
                "预算执行情况",
                "截至目前，您本月的预算执行率为17%，剩余预算金额为¥1,326.80。整体来看，您的支出控制在合理范围内，但仍有进一步优化的空间。"
        ));
        analysisResults.add(new AnalysisResult(
                "消费习惯建议",
                "根据您的消费记录分析，建议您：1）设定每周餐饮支出上限；2）减少冲动购物，购物前先加入购物车冷静24小时；3）选择更经济的交通方式。"
        ));
        analysisResults.add(new AnalysisResult(
                "储蓄目标建议",
                "建议您设定每月储蓄目标为收入的20%。目前您每月有¥331.70的可用额度，可以通过优化消费结构来提高储蓄比例，实现财务自由的目标。"
        ));
    }

    private void startAnalysis() {
        isAnalyzing = true;
        binding.fabAnalyze.setEnabled(false);
        binding.fabAnalyze.setText("分析中...");
        binding.layoutLoading.setVisibility(View.VISIBLE);
        binding.tvAnalysisTitle.setText("AI正在分析您的消费数据...");
        binding.tvAnalysisContent.setText("请稍候，正在生成个性化分析报告...");

        handler.postDelayed(new Runnable() {
            @Override
            public void run() {
                showAnalysisResult();
            }
        }, 2000);
    }

    private void showAnalysisResult() {
        isAnalyzing = false;
        binding.fabAnalyze.setEnabled(true);
        binding.fabAnalyze.setText("重新分析");
        binding.layoutLoading.setVisibility(View.GONE);

        SimpleDateFormat sdf = new SimpleDateFormat("yyyy年M月d日 HH:mm", Locale.CHINA);
        String currentTime = sdf.format(new Date());

        binding.tvAnalysisTitle.setText("分析完成 - " + currentTime);
        binding.tvAnalysisContent.setText(generateAnalysisText());
    }

    private String generateAnalysisText() {
        StringBuilder sb = new StringBuilder();
        Random random = new Random();

        int totalExpense;
        int days;
        String timePeriodText;
        String timePeriodName;

        switch (selectedTimePeriod) {
            case 0:
                totalExpense = 450;
                days = 7;
                timePeriodText = "本周";
                timePeriodName = "周";
                break;
            case 2:
                totalExpense = 2850;
                days = 365;
                timePeriodText = "本年";
                timePeriodName = "年";
                break;
            default:
                totalExpense = 273;
                days = 28;
                timePeriodText = "本月";
                timePeriodName = "月";
                break;
        }

        int foodExpense = (int)(totalExpense * 0.45);
        int shoppingExpense = (int)(totalExpense * 0.30);
        int transportExpense = (int)(totalExpense * 0.15);
        int otherExpense = totalExpense - foodExpense - shoppingExpense - transportExpense;

        sb.append("📊 ").append(timePeriodText).append("消费分析报告\n\n");
        sb.append("【消费概览】\n");
        sb.append("• ").append(timePeriodText).append("总支出：¥").append(totalExpense).append("\n");
        sb.append("• 餐饮支出：¥").append(foodExpense).append("（").append(45).append("%）\n");
        sb.append("• 购物支出：¥").append(shoppingExpense).append("（").append(30).append("%）\n");
        sb.append("• 交通支出：¥").append(transportExpense).append("（").append(15).append("%）\n");
        sb.append("• 其他支出：¥").append(otherExpense).append("（").append(10).append("%）\n\n");

        sb.append("【消费趋势】\n");
        sb.append("• 日均支出：¥").append(String.format("%.2f", (double) totalExpense / days)).append("\n");
        sb.append("• 最大单笔支出：¥").append(50 + random.nextInt(100)).append("\n");
        sb.append("• 消费高峰时段：晚间18:00-22:00\n\n");

        sb.append("【AI建议】\n");
        sb.append("1. 餐饮消费占比偏高，建议适当减少外卖频率，自己做饭可节省30%支出\n");
        sb.append("2. 购物支出主要集中在周末，建议设立购物冷静期，避免冲动消费\n");
        sb.append("3. 交通支出合理，但可以关注公交地铁优惠活动\n");
        sb.append("4. 建议下").append(timePeriodName).append("储蓄目标设定为¥").append(totalExpense / 5).append("，目前预算执行良好，有望超额完成\n\n");

        sb.append("【下").append(timePeriodName).append("展望】\n");
        sb.append("预计下").append(timePeriodName).append("支出将与本").append(timePeriodName).append("持平或略低，建议继续关注大额支出项目，").append("保持良好的消费习惯。");

        return sb.toString();
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
        handler.removeCallbacksAndMessages(null);
    }

    public static class AnalysisResult {
        private String title;
        private String content;

        public AnalysisResult(String title, String content) {
            this.title = title;
            this.content = content;
        }

        public String getTitle() {
            return title;
        }

        public void setTitle(String title) {
            this.title = title;
        }

        public String getContent() {
            return content;
        }

        public void setContent(String content) {
            this.content = content;
        }
    }
}
