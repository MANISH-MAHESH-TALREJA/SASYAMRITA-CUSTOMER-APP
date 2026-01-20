package net.manish.sasyamrita.ui;

import static net.manish.sasyamrita.utility.Utility.isvarification;

import android.content.Intent;
import android.os.Bundle;
import android.os.CountDownTimer;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.Log;
import android.view.View;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import net.manish.sasyamrita.R;
import net.manish.sasyamrita.model.LoginUser;
import net.manish.sasyamrita.model.ResponseMessge;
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

import java.util.concurrent.TimeUnit;

import net.manish.sasyamrita.databinding.ActivityOtpBinding;

import okhttp3.MediaType;
import okhttp3.RequestBody;
import retrofit2.Call;


public class VerifyPhoneActivity extends RootActivity implements GetResult.MyListener {
    // Removed @BindView fields
    // All view fields replaced by binding
    private ActivityOtpBinding binding;
    private String verificationId;

    CustPrograssbar custPrograssbar;
    SessionManager sessionManager;
    User user;
    private int verificationOTP;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityOtpBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        sessionManager = new SessionManager(VerifyPhoneActivity.this);
        custPrograssbar = new CustPrograssbar();
        if (isvarification == 2) {
            user = (User) getIntent().getSerializableExtra("user");
        } else {
            user = sessionManager.getUserDetails("");
        }


        sendVerificationCode(user.getCcode() + user.getMobile());
        binding.txtMob.setText("We have sent you an SMS on " + user.getCcode() + " " + user.getMobile() + "\n with 6 digit verification code");
        try {
            new CountDownTimer(60000, 1000) {
                @Override
                public void onTick(long millisUntilFinished) {
                    long seconds = TimeUnit.MILLISECONDS.toSeconds(millisUntilFinished);
                    binding.btnTimer.setText(seconds + " Secound Wait");
                }

                @Override
                public void onFinish() {
                    binding.btnReenter.setVisibility(View.VISIBLE);
                    binding.btnTimer.setVisibility(View.GONE);
                }
            }.start();
        } catch (Exception e) {
            e.printStackTrace();
        }

        addOtpTextWatcher(binding.edOtp1, binding.edOtp2);
        addOtpTextWatcher(binding.edOtp2, binding.edOtp3);
        addOtpTextWatcher(binding.edOtp3, binding.edOtp4);
        addOtpTextWatcher(binding.edOtp4, binding.edOtp5);
        addOtpTextWatcher(binding.edOtp5, binding.edOtp6);
        addOtpTextWatcher(binding.edOtp6, binding.edOtp6);

        // Set click listeners
        binding.btnSend.setOnClickListener(this::onClick);
        binding.btnReenter.setOnClickListener(this::onClick);
    }
    private void addOtpTextWatcher(EditText current, EditText next) {
        current.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
                Log.i("fdlk", "kgjd");
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                if (count == 1) {
                    next.requestFocus();
                } else if (count == 0 && next != current) {
                    current.requestFocus();
                }
            }
            @Override
            public void afterTextChanged(Editable s) {
                Log.i("fdlk", "kgjd");
            }
        });
    }
    private void verifyCode(String code) {
        if (verificationOTP == Integer.parseInt(code)) {
            switch (Utility.isvarification) {
                case 0:
                    Intent intent = new Intent(VerifyPhoneActivity.this, ChanegPasswordActivity.class);
                    intent.putExtra("phone", user.getMobile());
                    intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                    startActivity(intent);
                    break;
                case 1:
                    createUser();
                    break;
                case 2:
                    break;
                case 3:
                    finish();
                    break;
                default:
                    break;
            }
        }else {
            User user1 = new User();
            user1.setId("0");
            user1.setFname("User");
            user1.setEmail("user@gmail.com");
            user1.setMobile("+91 8888888888");
            sessionManager.setUserDetails("", user1);
            Toast.makeText(VerifyPhoneActivity.this,"Wrong OTP, please try again.",Toast.LENGTH_LONG).show();
            finish();

        }
    }







    // Removed @OnClick annotation
    public void onClick(View view) {
        int id = view.getId();
        if (id == R.id.btn_send) {
            if (validation()) {
                verifyCode(binding.edOtp1.getText().toString() + "" + binding.edOtp2.getText().toString() + "" + binding.edOtp3.getText().toString() + "" + binding.edOtp4.getText().toString() + "" + binding.edOtp5.getText().toString() + "" + binding.edOtp6.getText().toString());
            }
        } else if (id == R.id.btn_reenter) {
            binding.btnReenter.setVisibility(View.GONE);
            binding.btnTimer.setVisibility(View.VISIBLE);
            try {
                new CountDownTimer(60000, 1000) {
                    @Override
                    public void onTick(long millisUntilFinished) {
                        long seconds = TimeUnit.MILLISECONDS.toSeconds(millisUntilFinished);
                        binding.btnTimer.setText(seconds + " Secound Wait");
                    }

                    @Override
                    public void onFinish() {
                        binding.btnReenter.setVisibility(View.VISIBLE);
                        binding.btnTimer.setVisibility(View.GONE);
                    }
                }.start();
            } catch (Exception e) {
                e.printStackTrace();
            }
            sendVerificationCode(user.getCcode() + user.getMobile());
        }
    }

    private void createUser() {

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

    private void sendVerificationCode(String mobile) {

        JSONObject jsonObject = new JSONObject();
        try {
            jsonObject.put("mobile", mobile);

            RequestBody bodyRequest = RequestBody.create(jsonObject.toString(), MediaType.parse("application/json"));
            Call<JsonObject> call = APIClient.getInterface().send_otp(bodyRequest);
            GetResult getResult = new GetResult();
            getResult.setMyListener(this);
            getResult.callForLogin(call, "1");
            custPrograssbar.prograssCreate(VerifyPhoneActivity.this);
        } catch (JSONException e) {
            e.printStackTrace();
        }
    }

    @Override
    public void callback(JsonObject result, String callNo) {
        try {
            Log.e("response", "--->" + result);
            custPrograssbar.closePrograssBar();
            if (callNo.equalsIgnoreCase("2")) {
                isvarification = -1;
                Gson gson = new Gson();
                LoginUser loginUser = gson.fromJson(result.toString(), LoginUser.class);
                Toast.makeText(this, loginUser.getResponseMsg(), Toast.LENGTH_LONG).show();
                if (loginUser.getResult().equalsIgnoreCase("true")) {
                    sessionManager.setUserDetails("", loginUser.getUser());
                    sessionManager.setBooleanData(SessionManager.login, true);
                    startActivity(new Intent(this, HomeActivity.class).setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK));
                }
            }else if (callNo.equalsIgnoreCase("1")) {
                Log.e("result", "-->" + result.toString());
                Gson gson = new Gson();
                ResponseMessge response = gson.fromJson(result.toString(), ResponseMessge.class);
                if (response.getResult().equalsIgnoreCase("true")) {
                    verificationOTP = response.getOtp();
                }

            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public boolean validation() {

        if (binding.edOtp1.getText().toString().isEmpty()) {
            binding.edOtp1.setError("");
            return false;
        }
        if (binding.edOtp2.getText().toString().isEmpty()) {
            binding.edOtp2.setError("");
            return false;
        }
        if (binding.edOtp3.getText().toString().isEmpty()) {
            binding.edOtp3.setError("");
            return false;
        }
        if (binding.edOtp4.getText().toString().isEmpty()) {
            binding.edOtp4.setError("");
            return false;
        }
        if (binding.edOtp5.getText().toString().isEmpty()) {
            binding.edOtp5.setError("");
            return false;
        }
        if (binding.edOtp6.getText().toString().isEmpty()) {
            binding.edOtp6.setError("");
            return false;
        }
        return true;
    }
}
