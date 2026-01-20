package net.manish.sasyamrita.ui;

import android.content.Context;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ListPopupWindow;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.recyclerview.widget.StaggeredGridLayoutManager;

import net.manish.sasyamrita.R;
import net.manish.sasyamrita.adepter.ProductMainAdapter;
import net.manish.sasyamrita.adepter.SubCategoryAdapter;
import net.manish.sasyamrita.model.CatlistItem;
import net.manish.sasyamrita.model.SubCategory;
import net.manish.sasyamrita.model.User;
import net.manish.sasyamrita.retrofit.APIClient;
import net.manish.sasyamrita.retrofit.GetResult;
import net.manish.sasyamrita.utility.CustPrograssbar;
import net.manish.sasyamrita.utility.SessionManager;
import com.google.gson.Gson;
import com.google.gson.JsonObject;

import org.json.JSONObject;

import java.util.ArrayList;

import net.manish.sasyamrita.databinding.ActivityProductListBinding;

import okhttp3.MediaType;
import okhttp3.RequestBody;
import retrofit2.Call;

public class ProductListActivity extends RootActivity implements SubCategoryAdapter.RecyclerTouchListener, GetResult.MyListener {

    private ActivityProductListBinding binding;
    CustPrograssbar custPrograssbar;
    SessionManager sessionManager;
    User user;
    CatlistItem item;
    ProductMainAdapter productMainAdapter;
    public static ProductListActivity activity;

    public static ProductListActivity getInstance() {
        return activity;
    }

    ArrayList<CatlistItem> catlistItems = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityProductListBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        activity = this;
        custPrograssbar = new CustPrograssbar();
        sessionManager = new SessionManager(ProductListActivity.this);

        user = sessionManager.getUserDetails("");
        catlistItems = getIntent().getParcelableArrayListExtra("list");
        item = getIntent().getParcelableExtra("myclass");
        binding.txtTitle.setText("" + item.getTitle());

        // Set click listeners
        binding.imgBack.setOnClickListener(this::onClick);
        binding.lvlBrowse.setOnClickListener(this::onClick);

        getProduct();
    }

    private void getProduct() {
        custPrograssbar.prograssCreate(ProductListActivity.this);
        JSONObject jsonObject = new JSONObject();
        try {

            jsonObject.put("uid", user.getId());
            jsonObject.put("cityid", sessionManager.getStringData(SessionManager.cityid));
            jsonObject.put("catid", item.getId());

        } catch (Exception e) {
            e.printStackTrace();
        }
        RequestBody bodyRequest = RequestBody.create(MediaType.parse("application/json"), jsonObject.toString());
        Call<JsonObject> call = APIClient.getInterface().sSubList(bodyRequest);
        GetResult getResult = new GetResult();
        getResult.setMyListener(this);
        getResult.callForLogin(call, "1");

    }

    @Override
    public void onClickSubCategoryItem(String item, int position) {
        binding.recyclerProduct.getLayoutManager().scrollToPosition(position);
    }

    public void onClick(View view) {
        if (view.getId() == R.id.img_back) {
            finish();
        } else if (view.getId() == R.id.lvl_browse) {
            setPopUpWindow(binding.lvlBrowse);
        }
    }

    @Override
    public void callback(JsonObject result, String callNo) {
        try {
            custPrograssbar.closePrograssBar();
            if (callNo.equalsIgnoreCase("1")) {
                Gson gson = new Gson();
                SubCategory category = gson.fromJson(result.toString(), SubCategory.class);
                if (category.getResult().equalsIgnoreCase("true")) {

                    StaggeredGridLayoutManager mLayoutManager1 = new StaggeredGridLayoutManager(1, GridLayoutManager.HORIZONTAL);
                    binding.recyclerSubcat.setLayoutManager(mLayoutManager1);

                    GridLayoutManager mLayoutManager3 = new GridLayoutManager(this, 1);
                    mLayoutManager3.setOrientation(LinearLayoutManager.VERTICAL);
                    binding.recyclerProduct.setLayoutManager(mLayoutManager3);

                    SubCategoryAdapter subCategoryAdapter = new SubCategoryAdapter(ProductListActivity.this, category.getSubcatproductlist(), this);
                    binding.recyclerSubcat.setAdapter(subCategoryAdapter);
                    productMainAdapter = new ProductMainAdapter(ProductListActivity.this, category.getSubcatproductlist());
                    binding.recyclerProduct.setAdapter(productMainAdapter);
                } else {
                    binding.imgNotfound.setVisibility(View.VISIBLE);
                }

            }
        } catch (Exception e) {
            e.toString();
        }
    }

    public void notifiyChange() {
        productMainAdapter.notifyDataSetChanged();
    }


    private void setPopUpWindow(View v) {

        ListPopupWindow popupWindow;
        popupWindow = new ListPopupWindow(this);

        StableArrayAdapter adapter = new StableArrayAdapter(this, R.layout.item_menu);
        popupWindow.setAnchorView(v);
        popupWindow.setAdapter(adapter);
        popupWindow.setWidth(500);
        popupWindow.setBackgroundDrawable(getResources().getDrawable(R.drawable.rounded_browse));
        popupWindow.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            @Override
            public void onItemClick(AdapterView<?> parent, View view, int position, long id) {
                popupWindow.dismiss();


                item.setId(catlistItems.get(position).getId());
                item.setCatImg(catlistItems.get(position).getCatImg());
                item.setTitle(catlistItems.get(position).getTitle());
                binding.txtTitle.setText("" + item.getTitle());
                getProduct();
            }
        });
        popupWindow.show();


    }

    public class StableArrayAdapter extends ArrayAdapter<String> {

        LayoutInflater lInflater;

        public StableArrayAdapter(@NonNull Context context, int resource) {
            super(context, resource);
        }

        @Override
        public View getView(final int position, View convertView, final ViewGroup parent) {
            // используем созданные, но не используемые view
            lInflater = getLayoutInflater();
            View view = lInflater.inflate(R.layout.item_menu, null);

            ((TextView) view.findViewById(R.id.shoe_select_text)).setText("" + catlistItems.get(position).getTitle());
            return view;
        }

        @Override
        public long getItemId(int position) {
            return catlistItems.size();
        }

        @Override
        public boolean hasStableIds() {
            return true;
        }

        @Override
        public int getCount() {
            return catlistItems.size();
        }

    }
}