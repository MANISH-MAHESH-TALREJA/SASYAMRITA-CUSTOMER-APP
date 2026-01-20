package net.manish.sasyamrita.ui;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;

import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import net.manish.sasyamrita.R;
import net.manish.sasyamrita.adepter.CategoryAdapter;
import net.manish.sasyamrita.model.CatlistItem;
import net.manish.sasyamrita.databinding.ActivityCategoryBinding;

import java.util.ArrayList;

public class CategoryActivity extends RootActivity implements CategoryAdapter.RecyclerTouchListener {
    private ActivityCategoryBinding binding;
    ArrayList<CatlistItem> catlistItems;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityCategoryBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        catlistItems=getIntent().getParcelableArrayListExtra("mylist");
        GridLayoutManager mLayoutManager1 = new GridLayoutManager(this, 3);
        mLayoutManager1.setOrientation(LinearLayoutManager.VERTICAL);
        binding.recyclerCategory.setLayoutManager(mLayoutManager1);
        binding.recyclerCategory.setAdapter(new CategoryAdapter(CategoryActivity.this, catlistItems, this, "fhsk"));
        
        binding.imgBack.setOnClickListener(this::onClick);
    }

    @Override
    public void onClickCategoryItem(CatlistItem item, int position) {
        startActivity(new Intent(CategoryActivity.this, ProductListActivity.class)
                .putParcelableArrayListExtra("list", catlistItems)
                .putExtra("myclass", item));
    }

    public void onClick(View view) {
        if (view.getId() == R.id.img_back) {
            finish();
        }
    }
}