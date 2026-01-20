package net.manish.sasyamrita.ui;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.appcompat.widget.PopupMenu;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import net.manish.sasyamrita.R;
import net.manish.sasyamrita.locationpick.LocationGetActivity;
import net.manish.sasyamrita.locationpick.MapUtility;
import net.manish.sasyamrita.model.Address;
import net.manish.sasyamrita.model.AddressListItem;
import net.manish.sasyamrita.model.User;
import net.manish.sasyamrita.retrofit.APIClient;
import net.manish.sasyamrita.retrofit.GetResult;
import net.manish.sasyamrita.utility.CustPrograssbar;
import net.manish.sasyamrita.utility.SessionManager;
import com.google.gson.Gson;
import com.google.gson.JsonObject;

import org.json.JSONObject;

import java.util.List;

import net.manish.sasyamrita.databinding.ActivityAddressBinding;
import net.manish.sasyamrita.databinding.AddresssItemBinding;

import okhttp3.MediaType;
import okhttp3.RequestBody;
import retrofit2.Call;

public class AddressActivity extends RootActivity implements GetResult.MyListener {
    // Removed @BindView fields
    // All view fields replaced by binding
    private ActivityAddressBinding binding;
    SessionManager sessionManager;
    CustPrograssbar custPrograssbar;
    User user;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityAddressBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        custPrograssbar = new CustPrograssbar();
        sessionManager = new SessionManager(AddressActivity.this);

        user = sessionManager.getUserDetails("");
        LinearLayoutManager layoutManager = new LinearLayoutManager(AddressActivity.this, LinearLayoutManager.VERTICAL, false);
        binding.recycleAddress.setLayoutManager(layoutManager);
        
        // Set click listeners
        binding.imgBack.setOnClickListener(this::onClick);
        binding.txtAddaddress.setOnClickListener(this::onClick);
        
        getAddressList();
    }

    private void getAddressList() {
        custPrograssbar.prograssCreate(this);
        JSONObject jsonObject = new JSONObject();
        try {

            jsonObject.put("uid", user.getId());


        } catch (Exception e) {
            e.printStackTrace();
        }
        RequestBody bodyRequest = RequestBody.create(MediaType.parse("application/json"), jsonObject.toString());
        Call<JsonObject> call = APIClient.getInterface().getAddress(bodyRequest);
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
                Address address = gson.fromJson(result.toString(), Address.class);
                if (address.getResult().equalsIgnoreCase("true")) {
                    if (address.getAddressList().isEmpty()) {
                        binding.lvlNotfound.setVisibility(View.VISIBLE);
                        binding.recycleAddress.setVisibility(View.GONE);
                    } else {
                        binding.recycleAddress.setVisibility(View.VISIBLE);
                        binding.lvlNotfound.setVisibility(View.GONE);
                        binding.recycleAddress.setAdapter(new AdepterAddress(AddressActivity.this, address.getAddressList()));
                    }
                } else {
                    binding.lvlNotfound.setVisibility(View.VISIBLE);
                    binding.recycleAddress.setVisibility(View.GONE);

                }
            }
        } catch (Exception e) {
e.toString();
        }
    }

    // Removed @OnClick annotation
    public void onClick(View view) {
        int id = view.getId();
        if (id == R.id.img_back) {
            finish();
        } else if (id == R.id.txt_addaddress) {
            startActivity(new Intent(AddressActivity.this, LocationGetActivity.class)
                    .putExtra(MapUtility.latitude, 0.0)
                    .putExtra(MapUtility.longitude, 0.0)
                    .putExtra("atype", "Home")
                    .putExtra("newuser", "Newuser")
                    .putExtra("userid", user.getId())
                    .putExtra("aid", "0"));
        }
    }


    public class AdepterAddress extends RecyclerView.Adapter<AdepterAddress.BannerHolder> {
        private Context context;
        private List<AddressListItem> listItems;

        public AdepterAddress(Context context, List<AddressListItem> mBanner) {
            this.context = context;
            this.listItems = mBanner;
        }

        @NonNull
        @Override
        public BannerHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            AddresssItemBinding itemBinding = AddresssItemBinding.inflate(LayoutInflater.from(context), parent, false);
            return new BannerHolder(itemBinding);
        }

        @Override
        public void onBindViewHolder(@NonNull BannerHolder holder, int position) {
            holder.binding.txtTital.setText("" + listItems.get(position).getType());
            holder.binding.txtName.setText("" + listItems.get(position).getName() + "-" + listItems.get(position).getMobile());

            holder.binding.txtHomeaddress.setText(listItems.get(position).getHno() + listItems.get(position).getLandmark() + "," + listItems.get(position).getAddress());
            Glide.with(context).load(APIClient.baseUrl + "/" + listItems.get(position).getAddressImage()).into(holder.binding.imgBanner);
            holder.binding.imgMenu.setOnClickListener(v -> {
                PopupMenu popup = new PopupMenu(context, holder.binding.imgMenu);
                popup.inflate(R.menu.address_menu);
                popup.setOnMenuItemClickListener(item -> {
                    int itemId = item.getItemId();
                    if (itemId == R.id.menu_select) {
                        sessionManager.setIntData(SessionManager.address, position);
                    } else if (itemId == R.id.menu_edit) {
                        startActivity(new Intent(AddressActivity.this, LocationGetActivity.class)
                                .putExtra(MapUtility.latitude, listItems.get(position).getLatMap())
                                .putExtra(MapUtility.longitude, listItems.get(position).getLongMap())
                                .putExtra("landmark", listItems.get(position).getLandmark())
                                .putExtra("hno", listItems.get(position).getHno())
                                .putExtra("atype", listItems.get(position).getType())
                                .putExtra("newuser", "old")
                                .putExtra("userid", user.getId())
                                .putExtra("name", listItems.get(position).getName())
                                .putExtra("mobile", listItems.get(position).getMobile())
                                .putExtra("aid", listItems.get(position).getId()));
                    }
                    return false;
                });
                popup.show();
            });

        }

        @Override
        public int getItemCount() {
            return listItems.size();
        }

        public class BannerHolder extends RecyclerView.ViewHolder {
            // Removed @BindView fields
            // All view fields replaced by binding
            AddresssItemBinding binding;

            public BannerHolder(@NonNull AddresssItemBinding binding) {
                super(binding.getRoot());
                this.binding = binding;
            }
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (sessionManager != null) {
            getAddressList();
        }
    }
}