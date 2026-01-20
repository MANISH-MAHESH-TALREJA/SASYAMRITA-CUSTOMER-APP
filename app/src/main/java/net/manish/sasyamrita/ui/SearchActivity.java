package net.manish.sasyamrita.ui;

import android.os.Bundle;
import android.view.View;
import android.view.inputmethod.EditorInfo;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;

import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import net.manish.sasyamrita.R;
import net.manish.sasyamrita.adepter.ProductChaildAdapter;
import net.manish.sasyamrita.model.Searchproduct;
import net.manish.sasyamrita.model.User;
import net.manish.sasyamrita.retrofit.APIClient;
import net.manish.sasyamrita.retrofit.GetResult;
import net.manish.sasyamrita.utility.CustPrograssbar;
import net.manish.sasyamrita.utility.SessionManager;
import com.google.gson.Gson;
import com.google.gson.JsonObject;

import org.json.JSONObject;

import net.manish.sasyamrita.databinding.ActivitySearchBinding;

import okhttp3.MediaType;
import okhttp3.RequestBody;
import retrofit2.Call;

public class SearchActivity extends RootActivity implements GetResult.MyListener {

    private ActivitySearchBinding binding;
    CustPrograssbar custPrograssbar;
    User user;
    SessionManager sessionManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivitySearchBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        custPrograssbar = new CustPrograssbar();
        sessionManager = new SessionManager(SearchActivity.this);
        user = sessionManager.getUserDetails("");
        GridLayoutManager mLayoutManager1 = new GridLayoutManager(this, 1);
        mLayoutManager1.setOrientation(LinearLayoutManager.VERTICAL);
        binding.recyclerProduct.setLayoutManager(mLayoutManager1);
        binding.edSearch.setOnEditorActionListener((v, actionId, event) -> {
            if (actionId == EditorInfo.IME_ACTION_SEARCH) {
                //do here your stuff f
                getProduct();
                return true;
            }
            return false;
        });
        binding.imgBack.setOnClickListener(this::onClick);
    }

    private void getProduct() {

        custPrograssbar.prograssCreate(this);
        JSONObject jsonObject = new JSONObject();
        try {

            jsonObject.put("uid", user.getId());
            jsonObject.put("cityid", sessionManager.getStringData(SessionManager.cityid));
            jsonObject.put("keyword", binding.edSearch.getText().toString());

        } catch (Exception e) {
            e.printStackTrace();
        }
        RequestBody bodyRequest = RequestBody.create(MediaType.parse("application/json"), jsonObject.toString());
        Call<JsonObject> call = APIClient.getInterface().search(bodyRequest);
        GetResult getResult = new GetResult();
        getResult.setMyListener(this);
        getResult.callForLogin(call, "1");

    }

    public void onClick(View view) {
        if (view.getId() == R.id.img_back) {
            finish();
        }
    }

    @Override
    public void callback(JsonObject result, String callNo) {
        try {
            custPrograssbar.closePrograssBar();
            if (callNo.equalsIgnoreCase("1")) {
                Gson gson = new Gson();
                Searchproduct searchproduct = gson.fromJson(result.toString(), Searchproduct.class);
                if (searchproduct.getResult().equalsIgnoreCase("true")) {
                    binding.recyclerProduct.setAdapter(new ProductChaildAdapter(this, searchproduct.getProductdata()));
                    binding.recyclerProduct.setVisibility(View.VISIBLE);
                    binding.lvlNotfound.setVisibility(View.GONE);
                } else {
                    binding.recyclerProduct.setVisibility(View.GONE);

                    binding.lvlNotfound.setVisibility(View.VISIBLE);
                }
            }
        } catch (Exception e) {
e.toString();
        }

    }
}