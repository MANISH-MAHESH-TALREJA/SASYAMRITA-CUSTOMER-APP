package net.manish.sasyamrita.ui;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.MenuItem;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import net.manish.sasyamrita.R;
import net.manish.sasyamrita.model.Country;
import net.manish.sasyamrita.model.CountryCodeItem;
import net.manish.sasyamrita.model.ResponseMessge;
import net.manish.sasyamrita.model.RestResponse;
import net.manish.sasyamrita.model.User;
import net.manish.sasyamrita.retrofit.APIClient;
import net.manish.sasyamrita.retrofit.GetResult;
import net.manish.sasyamrita.utility.CustPrograssbar;
import net.manish.sasyamrita.utility.SessionManager;
import net.manish.sasyamrita.utility.Utility;
import com.google.gson.Gson;
import com.google.gson.JsonObject;

import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;

import net.manish.sasyamrita.databinding.ActivityForgotBinding;

import okhttp3.MediaType;
import okhttp3.RequestBody;
import retrofit2.Call;


public class ForgotActivity extends RootActivity implements GetResult.MyListener {
    // Removed @BindView fields
    // All view fields replaced by binding
    private ActivityForgotBinding binding;
    SessionManager sessionManager;
    CustPrograssbar custPrograssbar;
    List<CountryCodeItem> cCodes = new ArrayList<>();
    String codeSelect;

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == android.R.id.home) {// app icon in action bar clicked; go home
            finish();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityForgotBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        custPrograssbar = new CustPrograssbar();
        sessionManager = new SessionManager(ForgotActivity.this);

        getCode();
        binding.spinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                codeSelect = cCodes.get(position).getCcode();
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
                Log.e("tem", parent.toString());
            }
        });
        
        // Set click listeners
        binding.btnSend.setOnClickListener(this::onViewClicked);
        binding.imgBack.setOnClickListener(this::onViewClicked);
    }

    // Removed @OnClick annotation
    public void onViewClicked(View view) {
        if (view.getId() == R.id.btn_send) {
            forgotPassword();
        }
        if (view.getId() == R.id.img_back) {
            finish();
        }
    }

    private void getCode() {
        JSONObject jsonObject = new JSONObject();
        RequestBody bodyRequest = RequestBody.create(MediaType.parse("application/json"), jsonObject.toString());
        Call<JsonObject> call = APIClient.getInterface().getCodelist(bodyRequest);
        GetResult getResult = new GetResult();
        getResult.setMyListener(this);
        getResult.callForLogin(call, "2");
    }

    public boolean validation() {
        if (binding.edMobile.getText().toString().isEmpty()) {
            binding.edMobile.setError("Enter Mobile");
            return false;
        }
        return true;
    }

    private void forgotPassword() {
        JSONObject jsonObject = new JSONObject();
        try {
            jsonObject.put("mobile", binding.edMobile.getText().toString());
            jsonObject.put("ccode", codeSelect);

            RequestBody bodyRequest = RequestBody.create(MediaType.parse("application/json"), jsonObject.toString());
            Call<JsonObject> call = APIClient.getInterface().getMobileCheck(bodyRequest);
            GetResult getResult = new GetResult();
            getResult.setMyListener(this);
            getResult.callForLogin(call, "1");
            custPrograssbar.prograssCreate(ForgotActivity.this);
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
                ResponseMessge response = gson.fromJson(result.toString(), ResponseMessge.class);
                if (response.getResult().equals("true")) {
                    Toast.makeText(ForgotActivity.this, getString(R.string.pleasechknumber) , Toast.LENGTH_LONG).show();
                } else {
                    if (response.getOtpAuth().equalsIgnoreCase("No")) {
                        Intent intent = new Intent(this, ChanegPasswordActivity.class);
                        intent.putExtra("phone", binding.edMobile.getText().toString());
                        startActivity(intent);
                    } else {
                        Utility.isvarification = 0;
                        User user = new User();
                        user.setCcode(codeSelect);
                        user.setMobile("" + binding.edMobile.getText().toString());
                        sessionManager.setUserDetails("", user);
                        startActivity(new Intent(ForgotActivity.this, VerifyPhoneActivity.class));
                    }
                }
            } else if (callNo.equalsIgnoreCase("2")) {
                Gson gson = new Gson();
                Country contry = gson.fromJson(result.toString(), Country.class);
                cCodes = contry.getCountryCode();
                List<String> list = new ArrayList<>();
                for (int i = 0; i < cCodes.size(); i++) {
                    if (cCodes.get(i).getStatus().equalsIgnoreCase("1")) {
                        list.add(cCodes.get(i).getCcode());
                    }
                }
                ArrayAdapter<String> dataAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, list);
                dataAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
                binding.spinner.setAdapter(dataAdapter);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
