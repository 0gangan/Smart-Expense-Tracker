package com.example.smart_expense_tracker;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentTransaction;

public class HomeFragment extends Fragment {

    private View rootView;
    private ImageButton btnHome;
    private ImageButton btnAssets;
    private int currentFragmentIndex = 0;

    private final Fragment homeContentFragment = new HomeContentFragment();
    private final Fragment assetsFragment = new AssetsFragment();

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        rootView = inflater.inflate(R.layout.fragment_home, container, false);
        return rootView;
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        initViews();
        setupButtons();
        loadInitialFragment();
    }

    private void initViews() {
        btnHome = rootView.findViewById(R.id.btnHome);
        btnAssets = rootView.findViewById(R.id.btnAssets);
    }

    private void setupButtons() {
        btnHome.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                switchToFragment(0);
            }
        });

        btnAssets.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                switchToFragment(1);
            }
        });
    }

    private void loadInitialFragment() {
        FragmentTransaction transaction = getChildFragmentManager().beginTransaction();
        transaction.replace(R.id.fragmentContainer, homeContentFragment);
        transaction.commit();
    }

    private void switchToFragment(int index) {
        if (index == currentFragmentIndex) {
            return;
        }

        Fragment targetFragment = (index == 0) ? homeContentFragment : assetsFragment;
        FragmentTransaction transaction = getChildFragmentManager().beginTransaction();

        transaction.replace(R.id.fragmentContainer, targetFragment);
        transaction.commit();

        currentFragmentIndex = index;
    }
}
