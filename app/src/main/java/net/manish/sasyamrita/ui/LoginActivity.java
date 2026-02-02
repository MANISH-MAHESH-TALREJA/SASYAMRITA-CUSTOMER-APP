package net.manish.sasyamrita.ui;

import static net.manish.sasyamrita.utility.Utility.isvarification;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.text.method.HideReturnsTransformationMethod;
import android.text.method.PasswordTransformationMethod;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import net.manish.sasyamrita.R;
import net.manish.sasyamrita.model.Country;
import net.manish.sasyamrita.model.CountryCodeItem;
import net.manish.sasyamrita.model.LoginUser;
import net.manish.sasyamrita.model.ResponseMessge;
import net.manish.sasyamrita.model.User;
import net.manish.sasyamrita.retrofit.APIClient;
import net.manish.sasyamrita.retrofit.GetResult;
import net.manish.sasyamrita.utility.CustPrograssbar;
import net.manish.sasyamrita.utility.SessionManager;
import com.google.firebase.FirebaseApp;
import com.google.gson.Gson;
import com.google.gson.JsonObject;
import com.onesignal.OneSignal;

import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;

import net.manish.sasyamrita.databinding.ActivityLoginBinding;

import okhttp3.MediaType;
import okhttp3.RequestBody;
import retrofit2.Call;

public class LoginActivity extends RootActivity implements GetResult.MyListener {
    // Removed @BindView fields
    // All view fields replaced by binding
    private ActivityLoginBinding binding;
    CustPrograssbar custPrograssbar;
    SessionManager sessionManager;
    List<CountryCodeItem> cCodes = new ArrayList<>();
    String codeSelect;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityLoginBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        FirebaseApp.initializeApp(this);

        custPrograssbar = new CustPrograssbar();
        sessionManager = new SessionManager(LoginActivity.this);

        binding.txtLogin.setTextColor(getResources().getColor(R.color.black));
        binding.viewLogin.setBackgroundColor(getResources().getColor(R.color.colorPrimary));
        binding.txtSingup.setTextColor(getResources().getColor(R.color.colorgrey));
        binding.viewSing.setBackgroundColor(getResources().getColor(R.color.colorgrey1));
        binding.lvlLogin.setVisibility(View.VISIBLE);
        binding.lvlSign.setVisibility(View.GONE);
        binding.spinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                codeSelect = cCodes.get(position).getCcode();
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
            }
        });
        
        // Set click listeners
        binding.txtLogin.setOnClickListener(this::onClick);
        binding.txtSingup.setOnClickListener(this::onClick);
        binding.btnLogin.setOnClickListener(this::onClick);
        binding.btnSignup.setOnClickListener(this::onClick);
        binding.txtForgot.setOnClickListener(this::onClick);
        
        getCCode();
    }

    private void getCCode() {
        custPrograssbar.prograssCreate(LoginActivity.this);
        JSONObject jsonObject = new JSONObject();
        RequestBody bodyRequest = RequestBody.create(MediaType.parse("application/json"), jsonObject.toString());
        Call<JsonObject> call = APIClient.getInterface().getCodelist(bodyRequest);
        GetResult getResult = new GetResult();
        getResult.setMyListener(this);
        getResult.callForLogin(call, "1");

    }

    private void login() {
        custPrograssbar.prograssCreate(LoginActivity.this);
        JSONObject jsonObject = new JSONObject();
        try {
            jsonObject.put("mobile", binding.edEmail.getText().toString());
            jsonObject.put("password", binding.edPassword.getText().toString());
        } catch (Exception e) {
            e.printStackTrace();
        }
        RequestBody bodyRequest = RequestBody.create(MediaType.parse("application/json"), jsonObject.toString());
        Call<JsonObject> call = APIClient.getInterface().loginUser(bodyRequest);
        GetResult getResult = new GetResult();
        getResult.setMyListener(this);
        getResult.callForLogin(call, "2");

    }

    // Removed @OnClick annotation
    public void onClick(View view) {
        int id = view.getId();
        if (id == R.id.txt_login) {
            binding.txtLogin.setTextColor(getResources().getColor(R.color.colorAccent));
            binding.viewLogin.setBackgroundColor(getResources().getColor(R.color.colorPrimary));
            binding.txtSingup.setTextColor(getResources().getColor(R.color.colorgrey));
            binding.viewSing.setBackgroundColor(getResources().getColor(R.color.colorgrey1));
            binding.lvlLogin.setVisibility(View.VISIBLE);
            binding.lvlSign.setVisibility(View.GONE);
        } else if (id == R.id.txt_singup) {
            binding.txtLogin.setTextColor(getResources().getColor(R.color.colorgrey));
            binding.viewLogin.setBackgroundColor(getResources().getColor(R.color.colorgrey1));
            binding.txtSingup.setTextColor(getResources().getColor(R.color.colorAccent));
            binding.viewSing.setBackgroundColor(getResources().getColor(R.color.colorPrimary));
            binding.lvlLogin.setVisibility(View.GONE);
            binding.lvlSign.setVisibility(View.VISIBLE);
        } else if (id == R.id.btn_login) {
            if (validationCreate1()) {
                login();
            }
        } else if (id == R.id.btn_signup) {
            if (validationCreate()) {
                User user = new User();
                user.setCcode(codeSelect);
                user.setFname("" + binding.edFname.getText().toString());
                user.setMobile("" + binding.edMobile.getText().toString());
                user.setPassword("" + binding.edPasswordr.getText().toString());
                user.setRefercode("" + binding.edRefercode.getText().toString());
                sessionManager.setUserDetails("", user);
                mobilecheck();
            }
        } else if (id == R.id.txt_forgot) {
            startActivity(new Intent(LoginActivity.this, ForgotActivity.class));
        }
    }

    private void mobilecheck() {
        JSONObject jsonObject = new JSONObject();
        try {
            jsonObject.put("mobile", binding.edMobile.getText().toString());
            jsonObject.put("ccode", codeSelect);

            RequestBody bodyRequest = RequestBody.create(MediaType.parse("application/json"), jsonObject.toString());
            Call<JsonObject> call = APIClient.getInterface().getMobileCheck(bodyRequest);
            GetResult getResult = new GetResult();
            getResult.setMyListener(this);
            getResult.callForLogin(call, "3");
            custPrograssbar.prograssCreate(LoginActivity.this);
        } catch (JSONException e) {
            e.printStackTrace();
        }
    }

    private void createUser() {
        User user=sessionManager.getUserDetails("");
        custPrograssbar.prograssCreate(this);
        JSONObject jsonObject = new JSONObject();
        try {
            jsonObject.put("name", user.getFname());
            jsonObject.put("ccode", user.getCcode());
            jsonObject.put("mobile", user.getMobile());
            jsonObject.put("password", user.getPassword());
            jsonObject.put("refercode", user.getRefercode());
        } catch (Exception e) {
            e.printStackTrace();
        }
        RequestBody bodyRequest = RequestBody.create(MediaType.parse("application/json"), jsonObject.toString());
        Call<JsonObject> call = APIClient.getInterface().createUser(bodyRequest);
        GetResult getResult = new GetResult();
        getResult.setMyListener(this);
        getResult.callForLogin(call, "2");

    }

    public boolean validationCreate() {
        if (TextUtils.isEmpty(binding.edFname.getText().toString())) {
            binding.edFname.setError("Enter Name");
            return false;
        }
        if (TextUtils.isEmpty(binding.edMobile.getText().toString())) {
            binding.edMobile.setError("Enter Mobile");
            return false;
        }
        if (TextUtils.isEmpty(binding.edPasswordr.getText().toString())) {
            binding.edPasswordr.setError("Enter Password");
            return false;
        }
        return true;
    }

    public boolean validationCreate1() {
        if (TextUtils.isEmpty(binding.edEmail.getText().toString())) {
            binding.edEmail.setError("Enter Mobile");
            return false;
        }
        if (TextUtils.isEmpty(binding.edPassword.getText().toString())) {
            binding.edPassword.setError("Enter Password");
            return false;
        }
        return true;
    }

    public void showHidePass(View view) {
        if (view.getId() == R.id.img_showp) {
            if (binding.edPassword.getTransformationMethod().equals(PasswordTransformationMethod.getInstance())) {
                ((ImageView) (view)).setImageResource(R.drawable.ic_eye_closed);
                //Show Password
                binding.edPassword.setTransformationMethod(HideReturnsTransformationMethod.getInstance());
            } else {
                ((ImageView) (view)).setImageResource(R.drawable.ic_eye_open);
                //Hide Password
                binding.edPassword.setTransformationMethod(PasswordTransformationMethod.getInstance());
            }
        } else if (view.getId() == R.id.img_showpr) {
            if (binding.edPasswordr.getTransformationMethod().equals(PasswordTransformationMethod.getInstance())) {
                ((ImageView) (view)).setImageResource(R.drawable.ic_eye_closed);
                //Show Password
                binding.edPasswordr.setTransformationMethod(HideReturnsTransformationMethod.getInstance());
            } else {
                ((ImageView) (view)).setImageResource(R.drawable.ic_eye_open);
                //Hide Password
                binding.edPasswordr.setTransformationMethod(PasswordTransformationMethod.getInstance());
            }
        }
    }

    @Override
    public void callback(JsonObject result, String callNo) {
        try {
            custPrograssbar.closePrograssBar();
            if (callNo.equalsIgnoreCase("1")) {
                Gson gson = new Gson();
                Country country = gson.fromJson(result.toString(), Country.class);
                if (country.getResult().equalsIgnoreCase("true")) {
                    cCodes = country.getCountryCode();
                    List<String> arrayList = new ArrayList<>();
                    for (int i = 0; i < cCodes.size(); i++) {
                        if (cCodes.get(i).getStatus().equalsIgnoreCase("1")) {
                            arrayList.add(cCodes.get(i).getCcode());
                        }
                    }
                    ArrayAdapter<String> dataAdapter = new ArrayAdapter<>(this, R.layout.spinnercode_layout, arrayList);
                    dataAdapter.setDropDownViewResource(R.layout.spinnercode_layout);
                    binding.spinner.setAdapter(dataAdapter);
                }
            } else if (callNo.equalsIgnoreCase("2")) {
                Gson gson = new Gson();
                LoginUser loginUser = gson.fromJson(result.toString(), LoginUser.class);
                Toast.makeText(this, loginUser.getResponseMsg(), Toast.LENGTH_LONG).show();
                if (loginUser.getResult().equalsIgnoreCase("true")) {
                    OneSignal.sendTag("userid", loginUser.getUser().getId());
                    sessionManager.setBooleanData(SessionManager.intro, true);
                    sessionManager.setBooleanData(SessionManager.login, true);
                    sessionManager.setStringData(SessionManager.cityid, "0");
                    sessionManager.setUserDetails("", loginUser.getUser());
                    startActivity(new Intent(LoginActivity.this, CityActivity.class).setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK));
                }
            }else if(callNo.equalsIgnoreCase("3")){
                Gson gson = new Gson();
                System.out.println("I AM INSIDE RESPONSE : " + result.toString());
                ResponseMessge response = gson.fromJson(result.toString(), ResponseMessge.class);
                if (response.getResult().equals("true")) {
                    if (response.getOtpAuth().equalsIgnoreCase("No")) {
                        createUser();
                    }else {
                        isvarification = 1;
                        startActivity(new Intent(LoginActivity.this, VerifyPhoneActivity.class));
                    }
                }else {
                    Toast.makeText(LoginActivity.this, "" + response.getResponseMsg(), Toast.LENGTH_LONG).show();
                }
            }
        } catch (Exception e) {
            e.toString();
        }
    }
}