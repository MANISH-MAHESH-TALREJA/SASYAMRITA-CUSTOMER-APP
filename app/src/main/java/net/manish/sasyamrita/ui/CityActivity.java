package net.manish.sasyamrita.ui;

import static net.manish.sasyamrita.utility.SessionManager.cityid;
import static net.manish.sasyamrita.utility.SessionManager.cityname;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;

import androidx.recyclerview.widget.DefaultItemAnimator;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import net.manish.sasyamrita.R;
import net.manish.sasyamrita.adepter.CityAdapter;
import net.manish.sasyamrita.model.City;
import net.manish.sasyamrita.retrofit.APIClient;
import net.manish.sasyamrita.retrofit.GetResult;
import net.manish.sasyamrita.utility.CustPrograssbar;
import net.manish.sasyamrita.utility.SessionManager;
import com.google.gson.Gson;
import com.google.gson.JsonObject;

import org.json.JSONObject;

import net.manish.sasyamrita.databinding.ActivityCityBinding;

import okhttp3.MediaType;
import okhttp3.RequestBody;
import retrofit2.Call;

public class CityActivity extends RootActivity implements CityAdapter.RecyclerTouchListener, GetResult.MyListener {
    private ActivityCityBinding binding;
    CityAdapter adapter;
    CustPrograssbar custPrograssbar;
    SessionManager sessionManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityCityBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        sessionManager = new SessionManager(CityActivity.this);

        custPrograssbar = new CustPrograssbar();

        binding.recycleCity.setLayoutManager(new GridLayoutManager(this, 3));
        binding.recycleCity.setItemAnimator(new DefaultItemAnimator());

        binding.txtCountinus.setOnClickListener(this::onClick);
        
        getcityList();
    }

    private void getcityList() {
        custPrograssbar.prograssCreate(this);
        JSONObject jsonObject = new JSONObject();
        RequestBody bodyRequest = RequestBody.create(MediaType.parse("application/json"), jsonObject.toString());
        Call<JsonObject> call = APIClient.getInterface().dCity(bodyRequest);
        GetResult getResult = new GetResult();
        getResult.setMyListener(this);
        getResult.callForLogin(call, "1");

    }

    @Override
    public void onClickCityItem(String id, String name) {

        sessionManager.setStringData(cityid, id);
        sessionManager.setStringData(cityname, name);


    }

    public void onClick(View view) {
        if (view.getId() == R.id.txt_countinus) {
            if (sessionManager.getStringData(cityid) == null || sessionManager.getStringData(cityid).equalsIgnoreCase("0")) {
                Toast.makeText(CityActivity.this, getResources().getString(R.string.selectcity), Toast.LENGTH_LONG).show();
            } else {

                startActivity(new Intent(CityActivity.this, HomeActivity.class).setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK));
                finish();
            }
        }
    }

    @Override
    public void callback(JsonObject result, String callNo) {
        try {
            custPrograssbar.closePrograssBar();
            if (callNo.equalsIgnoreCase("1")) {
                Gson gson = new Gson();
                City city = gson.fromJson(result.toString(), City.class);
                if (city.getResult().equalsIgnoreCase("true")) {
                    adapter = new CityAdapter(CityActivity.this, city.getCityitem(), this);
                    binding.recycleCity.setAdapter(adapter);
                }
            }


        } catch (Exception e) {
            e.toString();
        }
    }

    @Override
    public void onBackPressed() {

    }
}