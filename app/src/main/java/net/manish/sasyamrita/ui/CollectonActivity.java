package net.manish.sasyamrita.ui;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;

import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import net.manish.sasyamrita.R;
import net.manish.sasyamrita.adepter.CollectionAdapter;
import net.manish.sasyamrita.model.CollectionItem;
import net.manish.sasyamrita.databinding.ActivityCollectonBinding;

import java.util.ArrayList;

public class CollectonActivity extends RootActivity implements CollectionAdapter.RecyclerTouchListener {
    private ActivityCollectonBinding binding;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityCollectonBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        ArrayList<CollectionItem> catlistItems = getIntent().getParcelableArrayListExtra("mylist");
        GridLayoutManager mLayoutManager3 = new GridLayoutManager(this, 2);
        mLayoutManager3.setOrientation(LinearLayoutManager.VERTICAL);
        binding.recyclerCollection.setLayoutManager(mLayoutManager3);
        binding.recyclerCollection.setAdapter(new CollectionAdapter(CollectonActivity.this, catlistItems, this, "viewall"));
        
        // Set click listener
        binding.imgBack.setOnClickListener(this::onClick);
    }

    public void onClick(View view) {
        if (view.getId() == R.id.img_back) {
            finish();
        }
    }

    @Override
    public void onClickCollectionItem(CollectionItem item, int position) {
        startActivity(new Intent(CollectonActivity.this, CollectionProductActivity.class).putParcelableArrayListExtra("mylist", item.getProductdata()));
    }
}