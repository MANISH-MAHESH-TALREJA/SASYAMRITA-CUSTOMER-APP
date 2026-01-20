package net.manish.sasyamrita.ui;

import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.recyclerview.widget.DefaultItemAnimator;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import net.manish.sasyamrita.R;
import net.manish.sasyamrita.model.User;
import net.manish.sasyamrita.model.Wallet;
import net.manish.sasyamrita.model.WalletitemItem;
import net.manish.sasyamrita.retrofit.APIClient;
import net.manish.sasyamrita.retrofit.GetResult;
import net.manish.sasyamrita.utility.CustPrograssbar;
import net.manish.sasyamrita.utility.SessionManager;
import com.google.gson.Gson;
import com.google.gson.JsonObject;

import org.json.JSONObject;

import java.util.List;

import net.manish.sasyamrita.databinding.ActivityWallateHistryBinding;

import okhttp3.MediaType;
import okhttp3.RequestBody;
import retrofit2.Call;

public class WallateHistryActivity extends RootActivity implements GetResult.MyListener {

    private ActivityWallateHistryBinding binding;
    CustPrograssbar custPrograssbar;
    SessionManager sessionManager;
    User user;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityWallateHistryBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        sessionManager = new SessionManager(WallateHistryActivity.this);
        user = sessionManager.getUserDetails("");
        custPrograssbar = new CustPrograssbar();

        binding.recyclerView.setLayoutManager(new GridLayoutManager(WallateHistryActivity.this, 1));
        binding.recyclerView.setItemAnimator(new DefaultItemAnimator());
        
        // Set click listeners
        binding.imgBack.setOnClickListener(this::onClick);
        
        getHistry();
    }

    private void getHistry() {
        custPrograssbar.prograssCreate(WallateHistryActivity.this);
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
        getResult.callForLogin(call, "1");

    }

    @Override
    public void callback(JsonObject result, String callNo) {
        try {
            custPrograssbar.closePrograssBar();
            if (callNo.equalsIgnoreCase("1")) {
                Gson gson = new Gson();
                Wallet walletHistry = gson.fromJson(result.toString(), Wallet.class);
                if (walletHistry.getResult().equalsIgnoreCase("true")) {
                    if(walletHistry.getWalletitem().isEmpty()){
                        binding.recyclerView.setVisibility(View.GONE);
                        binding.lvlNotfound.setVisibility(View.VISIBLE);
                    }else {
                        HistryAdp histryAdp = new HistryAdp(walletHistry.getWalletitem());
                        binding.recyclerView.setAdapter(histryAdp);
                    }
                } else {
                    binding.recyclerView.setVisibility(View.GONE);
                    binding.lvlNotfound.setVisibility(View.VISIBLE);
                }
            }
        } catch (Exception e) {
            Log.e("Error", "-->" + e.toString());
        }
    }


    public class HistryAdp extends RecyclerView.Adapter<HistryAdp.MyViewHolder> {
        private List<WalletitemItem> list;

        public class MyViewHolder extends RecyclerView.ViewHolder {
            public TextView txtNo;
            public TextView txtMessage;
            public TextView txtStatus;
            public TextView txtAmount;

            public MyViewHolder(View view) {
                super(view);
                txtNo = (TextView) view.findViewById(R.id.txt_no);
                txtMessage = (TextView) view.findViewById(R.id.txt_message);
                txtStatus = (TextView) view.findViewById(R.id.txt_status);
                txtAmount = (TextView) view.findViewById(R.id.txt_amount);
            }
        }

        public HistryAdp(List<WalletitemItem> list) {
            this.list = list;

        }

        @Override
        public MyViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
            View itemView = LayoutInflater.from(parent.getContext())
                    .inflate(R.layout.item_histry, parent, false);
            return new MyViewHolder(itemView);
        }

        @Override
        public void onBindViewHolder(final MyViewHolder holder, int position) {

            WalletitemItem category = list.get(position);
            holder.txtNo.setText(String.valueOf(position+1));
            holder.txtMessage.setText(category.getMessage());
            holder.txtStatus.setText(category.getStatus());
            holder.txtAmount.setText(sessionManager.getStringData(SessionManager.currency) + category.getAmt());


        }

        @Override
        public int getItemCount() {
            return list.size();
        }
    }

    public void onClick(View view) {
        if (view.getId() == R.id.img_back) {
            finish();
        }
    }
}