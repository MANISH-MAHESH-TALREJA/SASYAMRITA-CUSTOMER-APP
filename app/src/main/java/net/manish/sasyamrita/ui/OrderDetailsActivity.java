package net.manish.sasyamrita.ui;

import android.content.Context;
import android.graphics.Color;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.recyclerview.widget.DefaultItemAnimator;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import net.manish.sasyamrita.R;
import net.manish.sasyamrita.model.OrderProductDataItem;
import net.manish.sasyamrita.model.OrderProductListItem;
import net.manish.sasyamrita.model.RestResponse;
import net.manish.sasyamrita.model.SubOrder;
import net.manish.sasyamrita.model.TotaldatesItem;
import net.manish.sasyamrita.model.User;
import net.manish.sasyamrita.retrofit.APIClient;
import net.manish.sasyamrita.retrofit.GetResult;
import net.manish.sasyamrita.utility.CustPrograssbar;
import net.manish.sasyamrita.utility.SessionManager;
import com.google.gson.Gson;
import com.google.gson.JsonObject;

import org.json.JSONObject;

import java.util.List;

import net.manish.sasyamrita.databinding.ActivityOrderDetailsBinding;
import net.manish.sasyamrita.databinding.AdapterProductItemBinding;
import net.manish.sasyamrita.databinding.AdapterDateItemBinding;

import okhttp3.MediaType;
import okhttp3.RequestBody;
import retrofit2.Call;

public class OrderDetailsActivity extends RootActivity implements GetResult.MyListener {

    private ActivityOrderDetailsBinding binding;
    CustPrograssbar custPrograssbar;
    SessionManager sessionManager;
    User user;
    String oid;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityOrderDetailsBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        custPrograssbar = new CustPrograssbar();
        sessionManager = new SessionManager(OrderDetailsActivity.this);

        user = sessionManager.getUserDetails("");
        oid = getIntent().getStringExtra("oid");
        binding.recyclerProduct.setLayoutManager(new LinearLayoutManager(OrderDetailsActivity.this, LinearLayoutManager.HORIZONTAL, false));
        binding.recyclerProduct.setItemAnimator(new DefaultItemAnimator());

        // Set click listeners
        binding.imgBack.setOnClickListener(this::onClick);
        binding.btnCancel.setOnClickListener(this::onClick);

        getOrder(oid);
    }

    private void getOrder(String oid) {
        custPrograssbar.prograssCreate(OrderDetailsActivity.this);
        JSONObject jsonObject = new JSONObject();
        try {
            jsonObject.put("uid", user.getId());
            jsonObject.put("order_id", oid);

        } catch (Exception e) {
            e.printStackTrace();
        }
        RequestBody bodyRequest = RequestBody.create(MediaType.parse("application/json"), jsonObject.toString());
        Call<JsonObject> call = APIClient.getInterface().getOrderItme(bodyRequest);
        GetResult getResult = new GetResult();
        getResult.setMyListener(this);
        getResult.callForLogin(call, "1");

    }

    private void getOrderCancle(String oid) {
        custPrograssbar.prograssCreate(OrderDetailsActivity.this);
        JSONObject jsonObject = new JSONObject();
        try {
            jsonObject.put("uid", user.getId());
            jsonObject.put("order_id", oid);

        } catch (Exception e) {
            e.printStackTrace();
        }
        RequestBody bodyRequest = RequestBody.create(MediaType.parse("application/json"), jsonObject.toString());
        Call<JsonObject> call = APIClient.getInterface().getOrdercancle(bodyRequest);
        GetResult getResult = new GetResult();
        getResult.setMyListener(this);
        getResult.callForLogin(call, "2");

    }

    @Override
    public void callback(JsonObject result, String callNo) {
        try {
            custPrograssbar.closePrograssBar();
            if (callNo.equalsIgnoreCase("1")) {
                Gson gson = new Gson();
                SubOrder subOrder = gson.fromJson(result.toString(), SubOrder.class);

                binding.recyclerProduct.setAdapter(new ProductAdapter(this, subOrder.getOrderProduct().getOrderProductData()));
                OrderProductListItem productListItem = subOrder.getOrderProduct();
                binding.txtSubtotal.setText(sessionManager.getStringData(SessionManager.currency) + productListItem.getOrderSubTotal());
                binding.txtDeliverychard.setText(sessionManager.getStringData(SessionManager.currency) + productListItem.getDeliveryCharge());
                binding.txtCoupnamouunt.setText(sessionManager.getStringData(SessionManager.currency) + productListItem.getCouponAmount());
                binding.txtTotal.setText(sessionManager.getStringData(SessionManager.currency) + productListItem.getOrderTotal());
                binding.txtPmethod.setText(productListItem.getPMethodName() + " (" + productListItem.getOrderTransactionId() + ")");
                binding.txtStime.setText("" + productListItem.getDeliveryTimeslot());
                binding.txtAddress.setText("" + productListItem.getCustomerAddress());

                if (productListItem.getAdditionalNote().equalsIgnoreCase("")) {
                    binding.cmdNote.setVisibility(View.GONE);
                } else {
                    binding.cmdNote.setVisibility(View.VISIBLE);
                    binding.txtNote.setText("" + productListItem.getAdditionalNote());
                }
                if (productListItem.getOrderStatus().equalsIgnoreCase("Pending")) {
                    binding.btnCancel.setVisibility(View.VISIBLE);
                } else {
                    binding.btnCancel.setVisibility(View.GONE);
                }
                OrderProductDataItem dataItem = subOrder.getOrderProduct().getOrderProductData().get(0);

                if (Double.parseDouble(dataItem.getProductDiscount()) != 0) {
                    Double price = Double.parseDouble(dataItem.getProductPrice()) * Double.parseDouble(dataItem.getProductDiscount()) / 100;
                    price = Double.parseDouble(dataItem.getProductPrice()) - price;
                    binding.price.setText(sessionManager.getStringData(SessionManager.currency) + price);
                    binding.priced.setText(sessionManager.getStringData(SessionManager.currency) + dataItem.getProductPrice());
                    binding.priced.setVisibility(View.VISIBLE);
                } else {
                    binding.price.setText(sessionManager.getStringData(SessionManager.currency) + dataItem.getProductPrice());
                    binding.priced.setVisibility(View.GONE);
                }
                binding.txtItemtotal.setText(sessionManager.getStringData(SessionManager.currency) + dataItem.getProductTotal());
                binding.txtVariant.setText("" + dataItem.getProductVariation());
                binding.qty.setText("" + dataItem.getProductQuantity());

            } else if (callNo.equalsIgnoreCase("2")) {
                Gson gson = new Gson();
                RestResponse restResponse = gson.fromJson(result.toString(), RestResponse.class);
                Toast.makeText(this, restResponse.getResponseMsg(), Toast.LENGTH_LONG).show();
                if (restResponse.getResult().equalsIgnoreCase("true")) {
                    finish();
                    if(MyOrderListActivity.getInstance()!=null){
                        MyOrderListActivity.getInstance().getOrder();
                    }
                }
            }
        } catch (Exception e) {
            Log.e("Error", "-->" + e.toString());
        }
    }

    public class ProductAdapter extends RecyclerView.Adapter<ProductAdapter.BannerHolder> {
        private Context context;
        private List<OrderProductDataItem> itemList;
        int selectedPosition = 0;

        public ProductAdapter(Context context, List<OrderProductDataItem> mBanner) {
            this.context = context;
            this.itemList = mBanner;
        }

        @NonNull
        @Override
        public BannerHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            //View view = LayoutInflater.from(context).inflate(R.layout.adapter_product_item, parent, false);
            //return new BannerHolder(view);
            AdapterProductItemBinding itemBinding = AdapterProductItemBinding.inflate(LayoutInflater.from(context), parent, false);
            return new BannerHolder(itemBinding);
        }

        @Override
        public void onBindViewHolder(@NonNull BannerHolder holder, int position) {
            OrderProductDataItem item = itemList.get(position);

            if (selectedPosition == position)
                holder.itemView.setBackground(getResources().getDrawable(R.drawable.border_border));
            else
                holder.itemView.setBackgroundColor(Color.parseColor("#00FFC529"));

            holder.binding.txtName.setText("" + item.getProductName());
            Glide.with(context).load(APIClient.baseUrl + "/" + itemList.get(position).getProductImage()).thumbnail(Glide.with(context).load(R.drawable.ezgifresize)).centerCrop().into(holder.binding.imgProduct);
            holder.binding.imgProduct.setOnClickListener(v -> {
                selectedPosition = position;
                notifyDataSetChanged();

                if (Double.parseDouble(item.getProductDiscount()) != 0) {
                    Double price = Double.parseDouble(item.getProductPrice()) * Double.parseDouble(item.getProductDiscount()) / 100;
                    price = Double.parseDouble(item.getProductPrice()) - price;
                    binding.price.setText(sessionManager.getStringData(SessionManager.currency) + price);
                    binding.priced.setText(sessionManager.getStringData(SessionManager.currency) + item.getProductPrice());
                    binding.priced.setVisibility(View.VISIBLE);

                } else {
                    binding.price.setText(sessionManager.getStringData(SessionManager.currency) + item.getProductPrice());
                    binding.priced.setVisibility(View.GONE);
                }
                binding.txtItemtotal.setText(sessionManager.getStringData(SessionManager.currency) + item.getProductTotal());
                binding.txtVariant.setText("" + item.getProductVariation());
                binding.qty.setText("" + item.getProductQuantity());

            });

        }

        @Override
        public int getItemCount() {
            return itemList.size();
        }

        public class BannerHolder extends RecyclerView.ViewHolder {
            // @BindView(R.id.img_product)
            // ImageView imgProduct;
            // @BindView(R.id.txt_name)
            // TextView txtName;
            AdapterProductItemBinding binding;
            public BannerHolder(@NonNull AdapterProductItemBinding binding) {
                super(binding.getRoot());
                this.binding = binding;
            }
        }
    }

    public class DateAdapter extends RecyclerView.Adapter<DateAdapter.DateHolder> {
        private Context context;
        private List<TotaldatesItem> mBanner;

        public DateAdapter(Context context, List<TotaldatesItem> mBanner) {
            this.context = context;
            this.mBanner = mBanner;
        }

        @NonNull
        @Override
        public DateHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            //View view = LayoutInflater.from(context).inflate(R.layout.adapter_date_item, parent, false);
            //return new DateHolder(view);
            AdapterDateItemBinding itemBinding = AdapterDateItemBinding.inflate(LayoutInflater.from(context), parent, false);
            return new DateHolder(itemBinding);
        }

        @Override
        public void onBindViewHolder(@NonNull DateHolder holder, int position) {

            holder.binding.txtDate.setText(mBanner.get(position).getFormatDate().substring(0, 3) + "\n" + mBanner.get(position).getFormatDate().substring(4, 6));
            if (mBanner.get(position).getIsComplete() == 1) {
                holder.binding.txtDate.setBackground(getResources().getDrawable(R.drawable.border_border));
                holder.binding.txtDate.setTextColor(getResources().getColor(R.color.colorPrimary));
                holder.binding.imgRight.setVisibility(View.VISIBLE);
            } else {
                holder.binding.txtDate.setBackground(getResources().getDrawable(R.drawable.border));
                holder.binding.txtDate.setTextColor(getResources().getColor(R.color.colorgrey));
                holder.binding.imgRight.setVisibility(View.GONE);

            }
        }

        @Override
        public int getItemCount() {
            return mBanner.size();


        }

        public class DateHolder extends RecyclerView.ViewHolder {
            // @BindView(R.id.txt_date)
            // TextView txtDate;
            // @BindView(R.id.img_right)
            // ImageView imgRight;
            AdapterDateItemBinding binding;
            public DateHolder(@NonNull AdapterDateItemBinding binding) {
                super(binding.getRoot());
                this.binding = binding;
            }
        }
    }

    // Removed @OnClick annotation
    public void onClick(View view) {
        int id = view.getId();
        if (id == R.id.img_back) {
            finish();
        } else if (id == R.id.btn_cancel) {
            AlertDialog.Builder alertDialogBuilder = new AlertDialog.Builder(this);
            alertDialogBuilder.setMessage(getString(R.string.ordercancle));
            alertDialogBuilder.setPositiveButton(getString(R.string.yes),
                    (arg0, arg1) -> {
                        getOrderCancle(oid);
                    });

            alertDialogBuilder.setNegativeButton(getString(R.string.no), (dialog, which) -> finish());
            AlertDialog alertDialog = alertDialogBuilder.create();
            alertDialog.show();
        }
    }
}