package net.manish.sasyamrita.ui;

import static net.manish.sasyamrita.utility.SessionManager.layoutdirectio;
import static net.manish.sasyamrita.utility.SessionManager.wallet;

import android.content.Context;
import android.graphics.Color;
import android.os.Build;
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
import androidx.recyclerview.widget.GridLayoutManager;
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
import com.google.android.material.bottomsheet.BottomSheetDialog;
import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;

import org.json.JSONObject;

import java.util.List;

import net.manish.sasyamrita.databinding.ActivitySubOrderDetailsBinding;
import net.manish.sasyamrita.databinding.AdapterProductItemBinding;
import net.manish.sasyamrita.databinding.AdapterDateItemBinding;

import okhttp3.MediaType;
import okhttp3.RequestBody;
import retrofit2.Call;

public class SubOrderDetailsActivity extends RootActivity implements GetResult.MyListener {

    private ActivitySubOrderDetailsBinding binding;
    ProductAdapter productAdapter;
    CustPrograssbar custPrograssbar;
    SessionManager sessionManager;
    User user;
    String oid;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivitySubOrderDetailsBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        custPrograssbar = new CustPrograssbar();
        sessionManager = new SessionManager(SubOrderDetailsActivity.this);
        user = sessionManager.getUserDetails("");
        oid = getIntent().getStringExtra("oid");
        binding.recyclerProduct.setLayoutManager(new LinearLayoutManager(SubOrderDetailsActivity.this, LinearLayoutManager.HORIZONTAL, false));
        binding.recyclerProduct.setItemAnimator(new DefaultItemAnimator());

        binding.recyclerDate.setLayoutManager(new LinearLayoutManager(SubOrderDetailsActivity.this, LinearLayoutManager.HORIZONTAL, false));
        binding.recyclerDate.setItemAnimator(new DefaultItemAnimator());
        
        // Set click listeners
        binding.imgBack.setOnClickListener(this::onClick);
        binding.imgSkip.setOnClickListener(this::onClick);
        binding.btnCancel.setOnClickListener(this::onClick);
        
        getSubcription(oid);
    }

    private void getSubcription(String oid) {
        custPrograssbar.prograssCreate(SubOrderDetailsActivity.this);
        JSONObject jsonObject = new JSONObject();
        try {
            jsonObject.put("uid", user.getId());
            jsonObject.put("order_id", oid);

        } catch (Exception e) {
            e.printStackTrace();
        }
        RequestBody bodyRequest = RequestBody.create(MediaType.parse("application/json"), jsonObject.toString());
        Call<JsonObject> call = APIClient.getInterface().getSubcriptionItem(bodyRequest);
        GetResult getResult = new GetResult();
        getResult.setMyListener(this);
        getResult.callForLogin(call, "1");

    }

    private void getOrderCancle(String oid) {
        custPrograssbar.prograssCreate(this);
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
                productAdapter = new ProductAdapter(this, subOrder.getOrderProduct().getOrderProductData());
                binding.recyclerProduct.setAdapter(productAdapter);
                OrderProductListItem productListItem = subOrder.getOrderProduct();
                binding.txtSubtotal.setText(sessionManager.getStringData(SessionManager.currency) + productListItem.getOrderSubTotal());
                binding.txtDeliverychard.setText(sessionManager.getStringData(SessionManager.currency) + productListItem.getDeliveryCharge());
                binding.txtCoupnamouunt.setText(sessionManager.getStringData(SessionManager.currency) + productListItem.getCouponAmount());
                binding.txtTotal.setText(sessionManager.getStringData(SessionManager.currency) + productListItem.getOrderTotal());
                if(productListItem.getWalletAmount().equalsIgnoreCase("0")){
                    binding.txtPmethod.setText(productListItem.getPMethodName() + " (" + productListItem.getOrderTransactionId() + ")");
                }else {
                    binding.txtPmethod.setText(productListItem.getPMethodName() + " (" + productListItem.getWalletAmount() + ")");
                }

                binding.txtAddress.setText("" + productListItem.getCustomerAddress());
                if (productListItem.getAdditionalNote().equalsIgnoreCase("")) {
                    binding.cmdNote.setVisibility(View.GONE);
                } else {
                    binding.cmdNote.setVisibility(View.VISIBLE);
                    binding.txtNote.setText("" + productListItem.getAdditionalNote());
                }
                if (productListItem.getOrderStatus().equalsIgnoreCase("Pending")) {
                    binding.btnCancel.setVisibility(View.GONE);
                } else {
                    binding.btnCancel.setVisibility(View.GONE);
                }
                OrderProductDataItem dataItem = subOrder.getOrderProduct().getOrderProductData().get(0);
                binding.recyclerDate.setAdapter(new DateAdapter(this, dataItem.getTotaldates()));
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
                binding.txtSdate.setText("" + dataItem.getStartdate());
                binding.tdelivery.setText("" + dataItem.getTotaldelivery());
                binding.txtStime.setText("" + dataItem.getDeliveryTimeslot());
            } else if (callNo.equalsIgnoreCase("2")) {
                Gson gson = new Gson();
                RestResponse restResponse = gson.fromJson(result.toString(), RestResponse.class);
                Toast.makeText(this, restResponse.getResponseMsg(), Toast.LENGTH_LONG).show();
                if (restResponse.getResult().equalsIgnoreCase("true")) {
                    finish();
                    if (MySubcriptionListActivity.getInstance() != null) {
                        MySubcriptionListActivity.getInstance().getSubcription();
                    }
                }
            } else if (callNo.equalsIgnoreCase("3")) {
                Gson gson = new Gson();
                RestResponse restResponse = gson.fromJson(result.toString(), RestResponse.class);
                Toast.makeText(this, restResponse.getResponseMsg(), Toast.LENGTH_LONG).show();
                if (restResponse.getResult().equalsIgnoreCase("true")) {
                    sessionManager.setIntData(wallet, Integer.parseInt(restResponse.getWallet()));
                    finish();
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
                binding.recyclerDate.setAdapter(new DateAdapter(context, item.getTotaldates()));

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
                binding.txtSdate.setText("" + item.getStartdate());
                binding.tdelivery.setText("" + item.getTotaldelivery());
                binding.txtStime.setText("" + item.getDeliveryTimeslot());
            });
        }

        public class BannerHolder extends RecyclerView.ViewHolder {
            AdapterProductItemBinding binding;
            public BannerHolder(@NonNull AdapterProductItemBinding binding) {
                super(binding.getRoot());
                this.binding = binding;
            }
        }

        public int getItemCount() {
            return itemList.size();
        }

        public OrderProductDataItem getDatelist() {
            return itemList.get(selectedPosition);
        }
    }

    public class DateAdapter extends RecyclerView.Adapter<DateAdapter.DateHolder> {
        private Context context;
        private List<TotaldatesItem> mDateList;

        public DateAdapter(Context context, List<TotaldatesItem> mBanner) {
            this.context = context;
            this.mDateList = mBanner;
        }

        @NonNull
        @Override
        public DateHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            AdapterDateItemBinding itemBinding = AdapterDateItemBinding.inflate(LayoutInflater.from(context), parent, false);
            return new DateHolder(itemBinding);
        }

        @Override
        public void onBindViewHolder(@NonNull DateHolder holder, int position) {
            holder.binding.txtDate.setText(mDateList.get(position).getFormatDate().substring(0, 3) + "\n" + mDateList.get(position).getFormatDate().substring(4, 6));
            if (mDateList.get(position).getIsComplete() == 1) {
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
            return mDateList.size();
        }

        public class DateHolder extends RecyclerView.ViewHolder {
            AdapterDateItemBinding binding;
            public DateHolder(@NonNull AdapterDateItemBinding binding) {
                super(binding.getRoot());
                this.binding = binding;
            }
        }
    }

    public void onClick(View view) {
        int id = view.getId();
        if (id == R.id.img_back) {
            finish();
        } else if (id == R.id.img_skip) {
            openTime();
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

    public void openTime() {

        BottomSheetDialog mBottomSheetDialog = new BottomSheetDialog(this);
        View sheetView = getLayoutInflater().inflate(R.layout.skip_layout, null);
        mBottomSheetDialog.setContentView(sheetView);
        if(sessionManager.getBooleanData(layoutdirectio)){
            
                sheetView.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        }
        mBottomSheetDialog.show();
        TextView txtSkip = sheetView.findViewById(R.id.txt_skip);
        TextView txtExtend = sheetView.findViewById(R.id.txt_extend);
        RecyclerView recyclerView = sheetView.findViewById(R.id.recycler_date);

        GridLayoutManager mLayoutManager4 = new GridLayoutManager(this, 4);
        List<TotaldatesItem> totaldates;
        OrderProductDataItem dataItem = productAdapter.getDatelist();
        totaldates = dataItem.getTotaldates();
        recyclerView.setLayoutManager(mLayoutManager4);
        recyclerView.setAdapter(new SkipDateAdapter(this, totaldates));

        txtSkip.setOnClickListener(v -> {

            AlertDialog myDelete = new AlertDialog.Builder(this)
                    .setTitle(getString(R.string.skin))
                    .setMessage(getString(R.string.producttoday))
                    .setPositiveButton(getString(R.string.yes), (dialog, whichButton) -> {
                        dialog.dismiss();
                        JSONObject jsonObject = new JSONObject();
                        try {

                            jsonObject.put("uid", user.getId());
                            jsonObject.put("order_id", oid);
                            jsonObject.put("item_id", dataItem.getSubscribeId());
                            jsonObject.put("total", dataItem.getProductTotal());
                            jsonObject.put("status", "skip");
                            JsonArray array = new JsonArray();
                            for (int i = 0; i < totaldates.size(); i++) {
                                if (totaldates.get(i).getIsSelect() == 1) {
                                    array.add(totaldates.get(i).getDate());
                                }
                            }
                            jsonObject.put("sday", array);


                        } catch (Exception e) {
                            e.printStackTrace();
                        }
                        skipOrderitem(jsonObject);
                        mBottomSheetDialog.cancel();

                    })
                    .setNegativeButton(getString(R.string.no), (dialog, which) -> {
                        dialog.dismiss();

                    })
                    .create();
            myDelete.setCancelable(false);
            myDelete.show();


        });

        txtExtend.setOnClickListener(v -> {

            AlertDialog myDelete = new AlertDialog.Builder(this)
                    .setTitle(getString(R.string.skin))
                    .setMessage(getString(R.string.producttoday))
                    .setPositiveButton(getString(R.string.yes), (dialog, whichButton) -> {
                        dialog.dismiss();
                        JSONObject jsonObject = new JSONObject();
                        try {
                            jsonObject.put("uid", user.getId());
                            jsonObject.put("item_id", dataItem.getSubscribeId());
                            jsonObject.put("status", "extended");
                            JsonArray array = new JsonArray();
                            for (int i = 0; i < totaldates.size(); i++) {
                                if (totaldates.get(i).getIsSelect() == 1) {
                                    array.add(totaldates.get(i).getDate());
                                }
                            }
                            jsonObject.put("sday", array);

                        } catch (Exception e) {
                            e.printStackTrace();
                        }
                        skipOrderitem(jsonObject);
                        mBottomSheetDialog.cancel();
                    })
                    .setNegativeButton(getString(R.string.no), (dialog, which) -> {
                        dialog.dismiss();

                    })
                    .create();
            myDelete.setCancelable(false);
            myDelete.show();
        });
    }
    private void skipOrderitem(JSONObject jsonObject) {
        custPrograssbar.prograssCreate(this);
        RequestBody bodyRequest = RequestBody.create(MediaType.parse("application/json"), jsonObject.toString());
        Call<JsonObject> call = APIClient.getInterface().setSkipday(bodyRequest);
        GetResult getResult = new GetResult();
        getResult.setMyListener(this);
        getResult.callForLogin(call, "3");
    }
    public class SkipDateAdapter extends RecyclerView.Adapter<SkipDateAdapter.DateHolder> {
        private Context context;
        private List<TotaldatesItem> mDateList;
        int pposion = -1;

        public SkipDateAdapter(Context context, List<TotaldatesItem> mBanner) {
            this.context = context;
            this.mDateList = mBanner;
        }
        @NonNull
        @Override
        public DateHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            AdapterDateItemBinding itemBinding = AdapterDateItemBinding.inflate(LayoutInflater.from(context), parent, false);
            return new DateHolder(itemBinding);
        }

        @Override
        public void onBindViewHolder(@NonNull DateHolder holder, int position) {
            holder.binding.txtDate.setText(mDateList.get(position).getFormatDate().substring(0, 3) + "\n" + mDateList.get(position).getFormatDate().substring(4, 6));
            if (mDateList.get(position).getIsComplete() == 1) {
                holder.binding.txtDate.setBackground(getResources().getDrawable(R.drawable.rounded_box2));
                holder.binding.txtDate.setTextColor(getResources().getColor(R.color.black));
                holder.binding.imgRight.setVisibility(View.VISIBLE);
                holder.binding.imgRight.setImageResource(R.drawable.ic_delivered);
            }else {
                if (mDateList.get(position).getIsSelect() == 1) {
                    holder.binding.txtDate.setBackground(getResources().getDrawable(R.drawable.border_border));
                    holder.binding.txtDate.setTextColor(getResources().getColor(R.color.colorPrimary));
                    holder.binding.imgRight.setVisibility(View.VISIBLE);
                    holder.binding.imgRight.setImageResource(R.drawable.ic_selected_city);
                } else {
                    holder.binding.txtDate.setBackground(getResources().getDrawable(R.drawable.rounded_box));
                    holder.binding.txtDate.setTextColor(getResources().getColor(R.color.colorgrey));
                    holder.binding.imgRight.setVisibility(View.GONE);
                }
            }
            holder.binding.txtDate.setOnClickListener(v -> {
                if(mDateList.get(position).getIsComplete()==0){
                    if (mDateList.get(position).getIsSelect() == 0) {
                        mDateList.get(position).setIsSelect(1);
                        pposion = position;
                        notifyDataSetChanged();
                    } else {
                        TotaldatesItem item = mDateList.get(position);
                        item.setIsSelect(0);
                        mDateList.set(position, item);
                        notifyDataSetChanged();
                    }
                }
            });
        }

        @Override
        public int getItemCount() {
            return mDateList.size();
        }

        public class DateHolder extends RecyclerView.ViewHolder {
            AdapterDateItemBinding binding;
            public DateHolder(@NonNull AdapterDateItemBinding binding) {
                super(binding.getRoot());
                this.binding = binding;
            }
        }
    }
}