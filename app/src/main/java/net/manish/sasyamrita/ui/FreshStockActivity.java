package net.manish.sasyamrita.ui;

import android.os.Bundle;
import android.view.View;

import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import net.manish.sasyamrita.R;
import net.manish.sasyamrita.adepter.FreashStockAdapter;
import net.manish.sasyamrita.model.ProductdataItem;
import net.manish.sasyamrita.utility.ProductDetail;

import java.util.ArrayList;

import net.manish.sasyamrita.databinding.ActivityFreshStockBinding;

public class FreshStockActivity extends RootActivity implements FreashStockAdapter.RecyclerTouchListener {
    private ActivityFreshStockBinding binding;
    
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityFreshStockBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        ArrayList<ProductdataItem> catlistItems=getIntent().getParcelableArrayListExtra("mylist");
        GridLayoutManager mLayoutManager1 = new GridLayoutManager(this, 3);
        mLayoutManager1.setOrientation(LinearLayoutManager.VERTICAL);
        binding.recyclerFreshstock.setLayoutManager(mLayoutManager1);
        binding.recyclerFreshstock.setAdapter(new FreashStockAdapter(FreshStockActivity.this,catlistItems, this, "fhsk"));
        
        binding.imgBack.setOnClickListener(this::onClick);
    }
    
    public void onClick(View view) {
        if (view.getId() == R.id.img_back) {
            finish();
        }
    }

    @Override
    public void onClickFreashStockItem(ProductdataItem item, int position) {
        new ProductDetail().bottonAddtoCard(this,item);
    }
}