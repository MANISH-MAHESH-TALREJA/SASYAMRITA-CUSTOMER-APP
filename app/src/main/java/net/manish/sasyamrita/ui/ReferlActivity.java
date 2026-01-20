package net.manish.sasyamrita.ui;

import android.content.ClipboardManager;
import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;

import net.manish.sasyamrita.R;
import net.manish.sasyamrita.model.ResponseMessge;
import net.manish.sasyamrita.model.User;
import net.manish.sasyamrita.retrofit.APIClient;
import net.manish.sasyamrita.retrofit.GetResult;
import net.manish.sasyamrita.utility.CustPrograssbar;
import net.manish.sasyamrita.utility.SessionManager;
import com.google.gson.Gson;
import com.google.gson.JsonObject;

import org.json.JSONException;
import org.json.JSONObject;

import java.util.Objects;

import net.manish.sasyamrita.databinding.ActivityReferlBinding;

import okhttp3.MediaType;
import okhttp3.RequestBody;
import retrofit2.Call;

public class ReferlActivity extends RootActivity implements GetResult.MyListener {

    private ActivityReferlBinding binding;
    User user;
    SessionManager sessionManager;
    CustPrograssbar custPrograssbar;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityReferlBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        sessionManager = new SessionManager(ReferlActivity.this);

        custPrograssbar = new CustPrograssbar();
        user = sessionManager.getUserDetails("");
        getData();

        // Set click listeners
        binding.txtShare.setOnClickListener(this::onClick);
        binding.txtCode.setOnClickListener(this::onClick);
        binding.txtCopy.setOnClickListener(this::onClick);
        binding.imgBack.setOnClickListener(this::onClick);
    }

    private void getData() {
        try {
            custPrograssbar.prograssCreate(ReferlActivity.this);
            JSONObject jsonObject = new JSONObject();
            jsonObject.put("uid", user.getId());
            RequestBody bodyRequest = RequestBody.create(MediaType.parse("application/json"), jsonObject.toString());
            Call<JsonObject> call = APIClient.getInterface().getRefercode(bodyRequest);
            GetResult getResult = new GetResult();
            getResult.setMyListener(this);
            getResult.callForLogin(call, "1");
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
                ResponseMessge restResponse = gson.fromJson(result.toString(), ResponseMessge.class);
                if (restResponse.getResult().equalsIgnoreCase("true")) {
                    binding.txtT2.setText(getString(R.string.friend) + sessionManager.getStringData(SessionManager.currency) + restResponse.getRefercredit() + getString(R.string.ontheir));
                    binding.txtT3.setText(getString(R.string.youget) + sessionManager.getStringData(SessionManager.currency) + restResponse.getSignupcredit() + getString(R.string.onyour));
                    binding.txtCode.setText("" + restResponse.getCode());

                }

            }
        } catch (Exception e) {
            Log.e("Error", "" + e.toString());
        }
    }

    public void onClick(View view) {
        int id = view.getId();
        if (id == R.id.txt_share) {
            try {
                Intent shareIntent = new Intent(Intent.ACTION_SEND);
                shareIntent.setType("text/plain");
                shareIntent.putExtra(Intent.EXTRA_SUBJECT, getString(R.string.app_name));
                String shareMessage = "Hey! Now use our app to share with your family or friends. User will get wallet amount on your 1st successful order. Enter my referral code *" + binding.txtCode.getText().toString() + "* & Enjoy your shopping !!!";
                shareMessage = shareMessage + " https://play.google.com/store/apps/details?id=net.manish.sasyamrita";
                shareIntent.putExtra(Intent.EXTRA_TEXT, shareMessage);
                startActivity(Intent.createChooser(shareIntent, "choose one"));
            } catch (Exception e) {
                Log.e("error", Objects.requireNonNull(e.getMessage()));
            }
        } else if (id == R.id.txt_code) {
        } else if (id == R.id.txt_copy) {
            ClipboardManager cm = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
            cm.setText(binding.txtCode.getText().toString());
            Toast.makeText(ReferlActivity.this, getString(R.string.textcopy), Toast.LENGTH_LONG).show();
        } else if (id == R.id.img_back) {
            finish();
        }
    }
}