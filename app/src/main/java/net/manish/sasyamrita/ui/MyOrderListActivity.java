package net.manish.sasyamrita.ui;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.recyclerview.widget.DefaultItemAnimator;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import net.manish.sasyamrita.R;
import net.manish.sasyamrita.adepter.MysucriptionAdapter;
import net.manish.sasyamrita.model.Order;
import net.manish.sasyamrita.model.OrderHistoryItem;
import net.manish.sasyamrita.model.User;
import net.manish.sasyamrita.retrofit.APIClient;
import net.manish.sasyamrita.retrofit.GetResult;
import net.manish.sasyamrita.utility.CustPrograssbar;
import net.manish.sasyamrita.utility.SessionManager;
import com.google.gson.Gson;
import com.google.gson.JsonObject;

import org.json.JSONObject;

import net.manish.sasyamrita.databinding.ActivityMyOrderListBinding;

import okhttp3.MediaType;
import okhttp3.RequestBody;
import retrofit2.Call;

public class MyOrderListActivity extends RootActivity implements GetResult.MyListener, MysucriptionAdapter.RecyclerTouchListener {
    private ActivityMyOrderListBinding binding;
    CustPrograssbar custPrograssbar;
    SessionManager sessionManager;
    User user;
    public static MyOrderListActivity activity;
    public static MyOrderListActivity getInstance(){
        return activity;
    }
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityMyOrderListBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        activity=this;
        custPrograssbar = new CustPrograssbar();
        sessionManager = new SessionManager(MyOrderListActivity.this);

        user = sessionManager.getUserDetails("");
        binding.recyclerView.setLayoutManager(new LinearLayoutManager(this));
        binding.recyclerView.setItemAnimator(new DefaultItemAnimator());
        binding.imgBack.setOnClickListener(this::onClick);
        getOrder();
    }

    public void getOrder() {
        custPrograssbar.prograssCreate(MyOrderListActivity.this);
        JSONObject jsonObject = new JSONObject();
        try {
            jsonObject.put("uid", user.getId());

        } catch (Exception e) {
            e.printStackTrace();
        }
        RequestBody bodyRequest = RequestBody.create(MediaType.parse("application/json"), jsonObject.toString());
        Call<JsonObject> call = APIClient.getInterface().getOrder(bodyRequest);
        GetResult getResult = new GetResult();
        getResult.setMyListener(this);
        getResult.callForLogin(call, "1");

    }

    @Override
    public void callback(JsonObject result, String callNo) {
        try {
            custPrograssbar.closePrograssBar();
            if (callNo.equalsIgnoreCase("1")) {
                Gson gson = new Gson();
                Order order = gson.fromJson(result.toString(), Order.class);
                if (order.getResult().equalsIgnoreCase("true")) {
                    if (order.getOrderHistory().isEmpty()) {
                        binding.lvlNotfound.setVisibility(View.VISIBLE);
                    } else {
                        binding.recyclerView.setAdapter(new MysucriptionAdapter(MyOrderListActivity.this, order.getOrderHistory(), this));
                    }
                } else {
                    binding.lvlNotfound.setVisibility(View.VISIBLE);

                }
            }
        } catch (Exception e) {
e.toString();
        }
    }

    @Override
    public void onClickOrderItem(OrderHistoryItem item, int position) {
        startActivity(new Intent(this, OrderDetailsActivity.class).putExtra("oid",item.getId()));

    }

    public void onClick(View view) {
        if (view.getId() == R.id.img_back) {
            finish();
        }
    }
}