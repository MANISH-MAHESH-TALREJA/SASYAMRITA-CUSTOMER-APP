package net.manish.sasyamrita.ui;

import android.os.Bundle;
import android.view.View;

import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import net.manish.sasyamrita.R;
import net.manish.sasyamrita.adepter.DiscountAdapter;
import net.manish.sasyamrita.model.CouponlistItem;

import java.util.ArrayList;

import net.manish.sasyamrita.databinding.ActivityDiscountBinding;

public class DiscountActivity extends RootActivity implements DiscountAdapter.RecyclerTouchListener {
    private ActivityDiscountBinding binding;
    
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityDiscountBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        GridLayoutManager mLayoutManager1 = new GridLayoutManager(this, 2);
        mLayoutManager1.setOrientation(LinearLayoutManager.VERTICAL);
        ArrayList<CouponlistItem> catlistItems=getIntent().getParcelableArrayListExtra("mylist");

        binding.recyclerDiscount.setLayoutManager(mLayoutManager1);
        binding.recyclerDiscount.setAdapter(new DiscountAdapter(DiscountActivity.this,catlistItems, this, "fhsk"));
        
        binding.imgBack.setOnClickListener(this::onClick);
    }

    public void onClick(View view) {
        if (view.getId() == R.id.img_back) {
            finish();
        }
    }

    @Override
    public void onClickDiscountItem(String item, int position) {
    }
}