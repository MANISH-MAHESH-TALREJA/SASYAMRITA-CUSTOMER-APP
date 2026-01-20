package net.manish.sasyamrita.ui;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;

import net.manish.sasyamrita.R;
import net.manish.sasyamrita.databinding.ActivityCompleOrderBinding;

public class CompleOrderActivity extends RootActivity {

    private ActivityCompleOrderBinding binding;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityCompleOrderBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        binding.imgBack.setOnClickListener(this::onClick);
        binding.btnMyorder.setOnClickListener(this::onClick);
    }

    public void onClick(View view) {
        if (view.getId() == R.id.img_back || view.getId() == R.id.btn_myorder) {
            Intent intent = new Intent(this, HomeActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP);
            startActivity(intent);
            finish();
        }
    }
}