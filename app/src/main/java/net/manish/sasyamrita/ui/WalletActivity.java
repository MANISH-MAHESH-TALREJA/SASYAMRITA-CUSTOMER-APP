package net.manish.sasyamrita.ui;

import static net.manish.sasyamrita.utility.SessionManager.currency;
import static net.manish.sasyamrita.utility.SessionManager.layoutdirectio;
import static net.manish.sasyamrita.utility.SessionManager.wallet;
import static net.manish.sasyamrita.utility.Utility.paymentsucsses;

import android.content.Intent;
import android.os.Build;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import com.bumptech.glide.Glide;
import net.manish.sasyamrita.R;
import net.manish.sasyamrita.model.Payment;
import net.manish.sasyamrita.model.PaymentItem;
import net.manish.sasyamrita.model.RestResponse;
import net.manish.sasyamrita.model.User;
import net.manish.sasyamrita.model.Wallet;
import net.manish.sasyamrita.retrofit.APIClient;
import net.manish.sasyamrita.retrofit.GetResult;
import net.manish.sasyamrita.utility.CustPrograssbar;
import net.manish.sasyamrita.utility.SessionManager;
import com.google.android.material.bottomsheet.BottomSheetDialog;
import com.google.gson.Gson;
import com.google.gson.JsonObject;

import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;

import net.manish.sasyamrita.databinding.ActivityWalletBinding;

import okhttp3.MediaType;
import okhttp3.RequestBody;
import retrofit2.Call;

public class WalletActivity extends RootActivity implements GetResult.MyListener {
    private ActivityWalletBinding binding;
    CustPrograssbar custPrograssbar;
    SessionManager sessionManager;
    User user;
    List<PaymentItem> paymentList = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityWalletBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        custPrograssbar = new CustPrograssbar();
        sessionManager = new SessionManager(WalletActivity.this);
        user = sessionManager.getUserDetails("");
        getWalletHistri();

        // Set click listeners
        binding.btnAddmoney.setOnClickListener(this::onClick);
        binding.lvlHistry.setOnClickListener(this::onClick);
        binding.imgBack.setOnClickListener(this::onClick);
        binding.txtOne.setOnClickListener(this::onClick);
        binding.txtTwo.setOnClickListener(this::onClick);
        binding.txtTree.setOnClickListener(this::onClick);
        binding.txtFore.setOnClickListener(this::onClick);
    }
    private void getPayment() {
        custPrograssbar.prograssCreate(WalletActivity.this);
        JSONObject jsonObject = new JSONObject();
        RequestBody bodyRequest = RequestBody.create(MediaType.parse("application/json"), jsonObject.toString());
        Call<JsonObject> call = APIClient.getInterface().getPaymentList(bodyRequest);
        GetResult getResult = new GetResult();
        getResult.setMyListener(this);
        getResult.callForLogin(call, "1");
    }

    private void updateWallet(String w) {
        custPrograssbar.prograssCreate(this);
        JSONObject jsonObject = new JSONObject();
        try {
            jsonObject.put("uid", user.getId());
            jsonObject.put("wallet", w);
        } catch (Exception e) {
            e.printStackTrace();
        }
        RequestBody bodyRequest = RequestBody.create(MediaType.parse("application/json"), jsonObject.toString());
        Call<JsonObject> call = APIClient.getInterface().walletUp(bodyRequest);
        GetResult getResult = new GetResult();
        getResult.setMyListener(this);
        getResult.callForLogin(call, "2");
    }

    private void getWalletHistri() {
        custPrograssbar.prograssCreate(WalletActivity.this);

        JSONObject jsonObject = new JSONObject();

        try {
            jsonObject.put("uid", user.getId());
        } catch (Exception e) {
            e.printStackTrace();
        }
        RequestBody bodyRequest = RequestBody.create(MediaType.parse("application/json"), jsonObject.toString());
        Call<JsonObject> call = APIClient.getInterface().getHistry(bodyRequest);
        GetResult getResult = new GetResult();
        getResult.setMyListener(this);
        getResult.callForLogin(call, "3");

    }

    public void setData() {
        binding.edAmount.setText("100");
    }

    public void onClick(View view) {
        int id = view.getId();
        if (id == R.id.btn_addmoney) {
            getPayment();
        } else if (id == R.id.lvl_histry) {
            startActivity(new Intent(WalletActivity.this, WallateHistryActivity.class));
        } else if (id == R.id.img_back) {
            finish();
        } else if (id == R.id.txt_one) {
            binding.edAmount.setText("10");
        } else if (id == R.id.txt_two) {
            binding.edAmount.setText("100");
        } else if (id == R.id.txt_tree) {
            binding.edAmount.setText("200");
        } else if (id == R.id.txt_fore) {
            binding.edAmount.setText("250");
        }
    }


    @Override
    public void callback(JsonObject result, String callNo) {
        try {
            custPrograssbar.closePrograssBar();
            if (callNo.equalsIgnoreCase("1")) {
                Gson gson = new Gson();
                Payment payment = gson.fromJson(result.toString(), Payment.class);
                paymentList = new ArrayList<>();
                for (int i = 0; i < payment.getData().size(); i++) {
                    if (payment.getData().get(i).getpShow().equalsIgnoreCase("1")) {
                        paymentList.add(payment.getData().get(i));
                    }
                }
                bottonPaymentList();
            } else if (callNo.equalsIgnoreCase("2")) {
                Gson gson = new Gson();
                RestResponse response = gson.fromJson(result.toString(), RestResponse.class);
                Toast.makeText(this, response.getResponseMsg(), Toast.LENGTH_SHORT).show();
                if (response.getResult().equalsIgnoreCase("true")) {
                    recreate();
                } else {
                    Toast.makeText(this, response.getResponseMsg(), Toast.LENGTH_LONG).show();
                }
            } else if (callNo.equalsIgnoreCase("3")) {

                Gson gson = new Gson();
                Wallet walletHistry = gson.fromJson(result.toString(), Wallet.class);
                if (walletHistry.getResult().equalsIgnoreCase("true")) {
                    sessionManager.setIntData(wallet, Integer.parseInt(walletHistry.getWallets()));
                    binding.txtTotal.setText(sessionManager.getStringData(currency) + walletHistry.getWallets());
                }


            }
        } catch (Exception e) {
e.toString();
        }
    }

    public void bottonPaymentList() {
        double total = Double.parseDouble(binding.edAmount.getText().toString());
        BottomSheetDialog mBottomSheetDialog = new BottomSheetDialog(this);
        View sheetView = getLayoutInflater().inflate(R.layout.custome_payment, null);
        if(sessionManager.getBooleanData(layoutdirectio)){
            
                sheetView.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        }
        LinearLayout listView = sheetView.findViewById(R.id.lvl_list);
        TextView txtTotal = sheetView.findViewById(R.id.txt_total);
        txtTotal.setText(getString(R.string.itmetotal) + sessionManager.getStringData(currency) + total);
        for (int i = 0; i < paymentList.size(); i++) {
            LayoutInflater inflater = LayoutInflater.from(this);
            PaymentItem paymentItem = paymentList.get(i);
            View view = inflater.inflate(R.layout.custome_paymentitem, null);
            ImageView imageView = view.findViewById(R.id.img_icon);
            TextView txtTitle = view.findViewById(R.id.txt_title);
            TextView txtSubtitel = view.findViewById(R.id.txt_subtitel);
            txtTitle.setText("" + paymentList.get(i).getmTitle());
            txtSubtitel.setText("" + paymentList.get(i).getSubtitle());
            Glide.with(this).load(APIClient.baseUrl + "/" + paymentList.get(i).getmImg()).thumbnail(Glide.with(this).load(R.drawable.ezgifresize)).into(imageView);
            int finalI = i;
            view.setOnClickListener(v -> {

                try {
                    switch (paymentList.get(finalI).getmTitle()) {
                        case "Razorpay":
                            int temtoal = (int) Math.round(total);
                            startActivity(new Intent(this, RazerpayActivity.class).putExtra("amount", temtoal).putExtra("detail", paymentItem));
                            break;

                        case "Paypal":
                            startActivity(new Intent(this, PaypalActivity.class).putExtra("amount", total).putExtra("detail", paymentItem));
                            break;
                        case "Stripe":
                            startActivity(new Intent(this, StripPaymentActivity.class).putExtra("amount", total).putExtra("detail", paymentItem));
                            break;
                        case "FlutterWave":
                            mBottomSheetDialog.cancel();
                            startActivity(new Intent(this, FlutterwaveActivity.class).putExtra("amount", total));
                            break;
                        case "Paytm":
                            mBottomSheetDialog.cancel();
                            startActivity(new Intent(this, PaytmActivity.class).putExtra("amount", total));
                            break;
                        case "SenangPay":
                            mBottomSheetDialog.cancel();
                            startActivity(new Intent(this, SenangpayActivity.class).putExtra("amount", total).putExtra("detail", paymentItem));
                            break;
                        case "PayStack":
                            int temtoal1 = (int) Math.round(total);
                            mBottomSheetDialog.cancel();
                            startActivity(new Intent(this, PaystackActivity.class).putExtra("amount", temtoal1).putExtra("detail", paymentItem));
                            break;
                        default:
                            break;
                    }

                } catch (Exception e) {
                    e.printStackTrace();
                }
            });
            listView.addView(view);
        }
        mBottomSheetDialog.setContentView(sheetView);
        mBottomSheetDialog.show();
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (paymentsucsses == 1) {
            paymentsucsses = 0;
            updateWallet(binding.edAmount.getText().toString());
        }

    }
}