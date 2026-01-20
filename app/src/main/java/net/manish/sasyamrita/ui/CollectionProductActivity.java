package net.manish.sasyamrita.ui;

import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import net.manish.sasyamrita.R;
import net.manish.sasyamrita.adepter.ProductChaildAdapter;
import net.manish.sasyamrita.model.ProductdataItem;

import java.util.ArrayList;

import net.manish.sasyamrita.databinding.ActivityCollectionProductBinding;

public class CollectionProductActivity extends RootActivity {
    // Removed @BindView fields
    // All view fields replaced by binding
    private ActivityCollectionProductBinding binding;
    
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityCollectionProductBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        GridLayoutManager mLayoutManager1 = new GridLayoutManager(this, 1);
        mLayoutManager1.setOrientation(LinearLayoutManager.VERTICAL);
        binding.recyclerCollection.setLayoutManager(mLayoutManager1);
        ArrayList<ProductdataItem> productdata=getIntent().getParcelableArrayListExtra("mylist");

        binding.recyclerCollection.setAdapter(new ProductChaildAdapter(this, productdata));
        
        // Set click listener
        binding.imgBack.setOnClickListener(this::onClick);
    }

    // Removed @OnClick annotation
    public void onClick(View view) {
        if (view.getId() == R.id.img_back) {
            finish();
        }
    }
}