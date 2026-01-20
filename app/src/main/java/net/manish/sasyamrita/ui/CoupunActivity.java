package net.manish.sasyamrita.ui;

import static net.manish.sasyamrita.utility.SessionManager.coupon;
import static net.manish.sasyamrita.utility.SessionManager.couponid;

import android.os.Bundle;
import android.view.View;
import android.widget.Toast;

import androidx.recyclerview.widget.DefaultItemAnimator;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import net.manish.sasyamrita.R;
import net.manish.sasyamrita.adepter.CouponAdp;
import net.manish.sasyamrita.model.Coupon;
import net.manish.sasyamrita.model.Couponlist;
import net.manish.sasyamrita.model.RestResponse;
import net.manish.sasyamrita.model.User;
import net.manish.sasyamrita.retrofit.APIClient;
import net.manish.sasyamrita.retrofit.GetResult;
import net.manish.sasyamrita.utility.CustPrograssbar;
import net.manish.sasyamrita.utility.SessionManager;
import com.google.gson.Gson;
import com.google.gson.JsonObject;

import org.json.JSONException;
import org.json.JSONObject;

import net.manish.sasyamrita.databinding.ActivityCoupunBinding;

import okhttp3.MediaType;
import okhttp3.RequestBody;
import retrofit2.Call;


public class CoupunActivity extends RootActivity implements GetResult.MyListener, CouponAdp.RecyclerTouchListener {
    private ActivityCoupunBinding binding;
    User user;
    SessionManager sessionManager;
    int amount = 0;
    CustPrograssbar custPrograssbar;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityCoupunBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        sessionManager=new SessionManager(this);

        amount = getIntent().getIntExtra("amount", 0);

        custPrograssbar = new CustPrograssbar();

        user = sessionManager.getUserDetails("");
        binding.recyclerView.setLayoutManager(new GridLayoutManager(this, 1));
        binding.recyclerView.setItemAnimator(new DefaultItemAnimator());

        // Set click listener
        binding.imgBack.setOnClickListener(this::onClick);
        
        getCoupuns();

    }

    private void getCoupuns() {
        custPrograssbar.prograssCreate(CoupunActivity.this);
        try {
            JSONObject jsonObject = new JSONObject();
            jsonObject.put("uid", user.getId());
            RequestBody bodyRequest = RequestBody.create(MediaType.parse("application/json"), jsonObject.toString());
            Call<JsonObject> call = APIClient.getInterface().getCouponList(bodyRequest);
            GetResult getResult = new GetResult();
            getResult.setMyListener(this);
            getResult.callForLogin(call, "1");
        } catch (JSONException e) {
            e.printStackTrace();
        }


    }

    private void chalkCoupons(String cid) {
        try {
            custPrograssbar.prograssCreate(CoupunActivity.this);
            JSONObject jsonObject = new JSONObject();
            jsonObject.put("uid", user.getId());
            jsonObject.put("cid", cid);
            RequestBody bodyRequest = RequestBody.create(MediaType.parse("application/json"), jsonObject.toString());
            Call<JsonObject> call = APIClient.getInterface().checkCoupon(bodyRequest);
            GetResult getResult = new GetResult();
            getResult.setMyListener(this);
            getResult.callForLogin(call, "2");
        } catch (JSONException e) {
            e.printStackTrace();
        }


    }

    @Override
    public void callback(JsonObject result, String callNo) {
        try {
            custPrograssbar.closePrograssBar();
            if (callNo.equalsIgnoreCase("1")) {
                Gson gson = new Gson();
                Coupon coupon = gson.fromJson(result.toString(), Coupon.class);
                if (coupon.getResult().equalsIgnoreCase("true")) {
                    CouponAdp couponAdp = new CouponAdp(this, coupon.getCouponlist(), this, amount);
                    binding.recyclerView.setAdapter(couponAdp);
                } else {
                    Toast.makeText(CoupunActivity.this, coupon.getResponseMsg(), Toast.LENGTH_LONG).show();
                    finish();
                }
            } else if (callNo.equalsIgnoreCase("2")) {
                Gson gson = new Gson();
                RestResponse response = gson.fromJson(result.toString(), RestResponse.class);
                Toast.makeText(CoupunActivity.this, response.getResponseMsg(), Toast.LENGTH_LONG).show();
                if (response.getResult().equalsIgnoreCase("true")) {
                    finish();
                } else {
                    sessionManager.setIntData(coupon, 0);

                }
            }

        } catch (Exception e) {
            sessionManager.setIntData(coupon, 0);

        }

    }

    @Override
    public void onClickItem(View v, Couponlist coupon) {
        try {
            if (coupon.getMinAmt() < amount) {
                sessionManager.setIntData(SessionManager.coupon, Integer.parseInt(coupon.getCValue()));
                sessionManager.setIntData(couponid, Integer.parseInt(coupon.getId()));
                chalkCoupons(coupon.getId());
            } else {
                Toast.makeText(CoupunActivity.this, getResources().getString(R.string.sorrycoupon), Toast.LENGTH_LONG).show();
            }
        } catch (Exception e) {
            e.printStackTrace();

        }


    }
    
    public void onClick(View view) {
        if (view.getId() == R.id.img_back) {
            finish();
        }
    }

}