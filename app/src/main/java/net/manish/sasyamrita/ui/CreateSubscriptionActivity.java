package net.manish.sasyamrita.ui;

import static net.manish.sasyamrita.utility.SessionManager.layoutdirectio;
import static net.manish.sasyamrita.utility.SessionManager.login;

import android.content.Context;
import android.content.Intent;
import android.os.Build;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.DatePicker;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import net.manish.sasyamrita.R;
import net.manish.sasyamrita.adepter.DaysAdapter;
import net.manish.sasyamrita.adepter.RechargeAdapter;
import net.manish.sasyamrita.model.Days;
import net.manish.sasyamrita.model.Delivery;
import net.manish.sasyamrita.model.DeliverylistItem;
import net.manish.sasyamrita.model.Price;
import net.manish.sasyamrita.model.ProductdataItem;
import net.manish.sasyamrita.model.TimeDatum;
import net.manish.sasyamrita.model.Times;
import net.manish.sasyamrita.model.User;
import net.manish.sasyamrita.retrofit.APIClient;
import net.manish.sasyamrita.retrofit.GetResult;
import net.manish.sasyamrita.utility.CustPrograssbar;
import net.manish.sasyamrita.utility.MyDatabase;
import net.manish.sasyamrita.utility.SessionManager;
import com.google.android.material.bottomsheet.BottomSheetDialog;
import com.google.gson.Gson;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import org.json.JSONObject;

import java.io.StringWriter;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import net.manish.sasyamrita.databinding.ActivityCreateSubscriptionBinding;

import okhttp3.MediaType;
import okhttp3.RequestBody;
import retrofit2.Call;

public class CreateSubscriptionActivity extends RootActivity implements DaysAdapter.RecyclerTouchListener, GetResult.MyListener {
    private ActivityCreateSubscriptionBinding binding;
    List<Days> daylist = new ArrayList<>();
    DaysAdapter adapter;
    ProductdataItem item;
    ArrayList<Price>  prices;
    SessionManager sessionManager;
    MyDatabase myDatabase;
    CustPrograssbar custPrograssbar;
    User user;
    List<DeliverylistItem> deliverylist = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityCreateSubscriptionBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        sessionManager=new SessionManager(this);

        myDatabase = new MyDatabase(this);
        custPrograssbar = new CustPrograssbar();
        GridLayoutManager mLayoutManager3 = new GridLayoutManager(this, 1);
        mLayoutManager3.setOrientation(LinearLayoutManager.HORIZONTAL);
        binding.recycleDay.setLayoutManager(mLayoutManager3);
        item = getIntent().getParcelableExtra("myclass");
        prices =item.getmPrice();

        user = sessionManager.getUserDetails("");
        daylist.add(new Days(false, "M"));
        daylist.add(new Days(false, "T"));
        daylist.add(new Days(false, "W"));
        daylist.add(new Days(false, "T"));
        daylist.add(new Days(false, "F"));
        daylist.add(new Days(false, "S"));
        daylist.add(new Days(false, "S"));

        if (item.getDay() != null && !item.getDay().isEmpty()) {
            List<String> items = Arrays.asList(item.getDay().split("\\s*,\\s*"));
            for (int i = 0; i < items.size(); i++) {
                switch (items.get(i)) {
                    case "0":
                        daylist.set(0, new Days(true, "M"));
                        break;
                    case "1":
                        daylist.set(1, new Days(true, "T"));
                        break;
                    case "2":
                        daylist.set(2, new Days(true, "W"));
                        break;
                    case "3":
                        daylist.set(3, new Days(true, "T"));
                        break;
                    case "4":
                        daylist.set(4, new Days(true, "F"));
                        break;
                    case "5":
                        daylist.set(5, new Days(true, "S"));
                        break;
                    case "6":
                        daylist.set(6, new Days(true, "S"));
                        break;
                    default:
                        throw new IllegalStateException("Unexpected value: " + items.get(i));
                }
            }
        } else {
            daylist.set(0, new Days(true, "M"));
            daylist.set(1, new Days(true, "T"));
            daylist.set(2, new Days(true, "W"));
            daylist.set(3, new Days(true, "T"));
            daylist.set(4, new Days(true, "F"));
            daylist.set(5, new Days(true, "S"));
            daylist.set(6, new Days(true, "S"));

            StringWriter sw = new StringWriter();
            for (int i = 0; i < daylist.size(); i++) {
                if (daylist.get(i).isSelect()) {
                    String a = String.valueOf(i);
                    sw.append(a + ",");
                }
            }
            days = sw.toString();
            if (days.length() > 0) {
                days = days.substring(0, days.length() - 1);
                item.setDay(days);
            }
        }
        adapter = new DaysAdapter(CreateSubscriptionActivity.this, daylist, false);
        binding.recycleDay.setAdapter(adapter);

        if(item.getAtributid()==null && item.getProductVariation()==null){
            if (prices.size() <= 1) {
                Glide.with(CreateSubscriptionActivity.this).load(APIClient.baseUrl + "/" + item.getProductImg()).thumbnail(Glide.with(CreateSubscriptionActivity.this).load(R.drawable.ezgifresize)).centerCrop().into(binding.imgProduct);
                binding.txtTitle.setText("" + item.getProductTitle());
                binding.txtPrice.setText(sessionManager.getStringData(SessionManager.currency) + prices.get(0).getProductSprice());
                binding.txtPack.setText("" + prices.get(0).getProductType());
                binding.txtPack.setVisibility(View.VISIBLE);
                binding.spinner.setVisibility(View.GONE);

                if (item.getTdelivery() != null)
                    binding.txtRecharge.setText("" + item.getTdelivery());
                if (item.getSdate() != null)
                    binding.txtSdate.setText(getString(R.string.starting) + item.getSdate());
                if (item.getStime() != null)
                    binding.txtStime.setText("" + item.getStime());

                item.setProductRegularprice(prices.get(0).getProductPrice());
                item.setProductSubscribeprice(prices.get(0).getProductSprice());
                item.setProductDiscount(prices.get(0).getProductDiscount());
                item.setProductVariation(prices.get(0).getProductType());
                item.setAtributid(prices.get(0).getAttributeId());

                addsubcribData(binding.lvlAddcart, item, CreateSubscriptionActivity.this);
                getDeliveryboy();
            } else {
                binding.txtPack.setVisibility(View.GONE);
                binding.spinner.setVisibility(View.VISIBLE);
                List<String> arrayList = new ArrayList<>();

                for (int i = 0; i < prices.size(); i++) {
                    arrayList.add(prices.get(i).getProductType());
                }
                ArrayAdapter<String> dataAdapter = new ArrayAdapter<>(this, R.layout.spinner_layout, arrayList);
                dataAdapter.setDropDownViewResource(R.layout.spinner_layout);
                binding.spinner.setAdapter(dataAdapter);

                binding.spinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
                    @Override
                    public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                        item.setProductRegularprice(prices.get(position).getProductPrice());
                        item.setProductSubscribeprice(prices.get(position).getProductSprice());
                        item.setProductDiscount(prices.get(position).getProductDiscount());
                        item.setProductVariation(prices.get(position).getProductType());
                        item.setAtributid(prices.get(position).getAttributeId());

                        Glide.with(CreateSubscriptionActivity.this).load(APIClient.baseUrl + "/" + item.getProductImg()).thumbnail(Glide.with(CreateSubscriptionActivity.this).load(R.drawable.ezgifresize)).centerCrop().into(binding.imgProduct);
                        binding.txtTitle.setText("" + item.getProductTitle());
                        binding.txtPrice.setText(sessionManager.getStringData(SessionManager.currency) + prices.get(position).getProductSprice());
                        if (item.getTdelivery() != null)
                            binding.txtRecharge.setText("" + item.getTdelivery());
                        if (item.getSdate() != null)
                            binding.txtSdate.setText(getString(R.string.starting) + item.getSdate());
                        if (item.getStime() != null)
                            binding.txtStime.setText("" + item.getStime());

                        addsubcribData(binding.lvlAddcart, item, CreateSubscriptionActivity.this);
                        getDeliveryboy();
                    }

                    @Override
                    public void onNothingSelected(AdapterView<?> parent) {
                    }
                });
            }
        } else {
            Glide.with(CreateSubscriptionActivity.this).load(APIClient.baseUrl + "/" + item.getProductImg()).thumbnail(Glide.with(CreateSubscriptionActivity.this).load(R.drawable.ezgifresize)).centerCrop().into(binding.imgProduct);
            binding.txtTitle.setText("" + item.getProductTitle());
            binding.txtPrice.setText(sessionManager.getStringData(SessionManager.currency) + item.getProductSubscribeprice());
            binding.txtPack.setText("" + item.getProductVariation());
            binding.txtPack.setVisibility(View.VISIBLE);

            if (item.getTdelivery() != null)
                binding.txtRecharge.setText("" + item.getTdelivery());
            if (item.getSdate() != null)
                binding.txtSdate.setText(getString(R.string.starting) + item.getSdate());
            if (item.getStime() != null)
                binding.txtStime.setText("" + item.getStime());

            addsubcribData(binding.lvlAddcart, item, CreateSubscriptionActivity.this);
            getDeliveryboy();
        }

        // Set click listeners
        binding.imgBack.setOnClickListener(this::onClick);
        binding.lvlDays.setOnClickListener(this::onClick);
        binding.lvlRecharge.setOnClickListener(this::onClick);
        binding.lvlStartdate.setOnClickListener(this::onClick);
        binding.txtSubsubmit.setOnClickListener(this::onClick);
        binding.lvlSelecttime.setOnClickListener(this::onClick);
    }

    public void onClick(View view) {
        int id = view.getId();
        if (id == R.id.img_back) {
            finish();
        } else if (id == R.id.lvl_days) {
            selectDays();
        } else if (id == R.id.lvl_selecttime) {
            getTimeSlot();
        } else if (id == R.id.lvl_recharge) {
            binding.txtRecharge.setError(null);
            selectRecharge(deliverylist);
        } else if (id == R.id.lvl_startdate) {
            binding.txtSdate.setError(null);
            openCeleder();
        } else if (id == R.id.txt_subsubmit) {
            if (sessionManager.getBooleanData(login)) {
                if (item.getProductQty() == null || Integer.parseInt(item.getProductQty()) <= 0) {
                    Toast.makeText(this, getString(R.string.addqty), Toast.LENGTH_LONG).show();
                } else if (item.getTdeliverydigit() == null) {
                    binding.txtRecharge.setError("Selet");
                } else if (item.getSdate() == null) {
                    binding.txtSdate.setError("Selet");
                } else if (item.getStime() == null) {
                    binding.txtStime.setError("Selet");
                } else {
                    if (myDatabase.insertSubcription(item)) {
                        Toast.makeText(this, "Successfully subscribe product", Toast.LENGTH_LONG).show();
                        startActivity(new Intent(this, CartActivity.class));
                        finish();
                    }
                }
            } else {
                startActivity(new Intent(this, LoginActivity.class));
            }
        }
    }

    @Override
    public void onClickDaysItem(String item, int position) {


    }

    public void selectRecharge(List<DeliverylistItem> daysList) {
        RechargeAdapter rechargeAdapter;
        BottomSheetDialog mBottomSheetDialog = new BottomSheetDialog(this);
//
        View sheetView = getLayoutInflater().inflate(R.layout.recharge_layout, null);
        if(sessionManager.getBooleanData(layoutdirectio)){
            
                sheetView.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        }
        mBottomSheetDialog.setContentView(sheetView);
        RecyclerView recycleDay = sheetView.findViewById(R.id.recycle_day);
        TextView txtConfirm = sheetView.findViewById(R.id.txt_confirm);

        GridLayoutManager mLayoutManager3 = new GridLayoutManager(this, 1);
        mLayoutManager3.setOrientation(LinearLayoutManager.VERTICAL);
        recycleDay.setLayoutManager(mLayoutManager3);

        rechargeAdapter = new RechargeAdapter(CreateSubscriptionActivity.this, daysList);
        recycleDay.setAdapter(rechargeAdapter);

        mBottomSheetDialog.show();

        txtConfirm.setOnClickListener(v -> {

            binding.txtRecharge.setText(daysList.get(rechargeAdapter.getlist()).getTitle());
            item.setTdelivery(binding.txtRecharge.getText().toString());
            item.setTdeliverydigit(daysList.get(rechargeAdapter.getlist()).getDeDigit());

            mBottomSheetDialog.cancel();
        });

    }

    public void openCeleder() {

        BottomSheetDialog mBottomSheetDialog = new BottomSheetDialog(this);
        View sheetView = getLayoutInflater().inflate(R.layout.datepiker_layout, null);
        if(sessionManager.getBooleanData(layoutdirectio)){
            
                sheetView.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        }
        mBottomSheetDialog.setContentView(sheetView);
        DatePicker picker = sheetView.findViewById(R.id.datePicker1);
        TextView txtConfirm = sheetView.findViewById(R.id.txt_confirm);
        picker.setMinDate(System.currentTimeMillis());

        mBottomSheetDialog.show();

        txtConfirm.setOnClickListener(v -> {
            int day = picker.getDayOfMonth();
            int month = picker.getMonth() + 1;
            int year = picker.getYear();

            binding.txtSdate.setText("" + day + "-" + month + "-" + year + "");
            item.setSdate("" + binding.txtSdate.getText().toString());

            mBottomSheetDialog.cancel();
        });

    }

    public void openTime(List<TimeDatum> list) {

        BottomSheetDialog mBottomSheetDialog = new BottomSheetDialog(this);
        View sheetView = getLayoutInflater().inflate(R.layout.timepiker_layout, null);
        if(sessionManager.getBooleanData(layoutdirectio)){
            
                sheetView.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        }
        mBottomSheetDialog.setContentView(sheetView);

        TextView txtConfirm = sheetView.findViewById(R.id.txt_confirm);
        RadioGroup rdgTime = sheetView.findViewById(R.id.radiogroup);
        RadioButton rdbtn = null;
        for (int i = 0; i < list.size(); i++) {
            rdbtn = new RadioButton(this);
            rdbtn.setId(View.generateViewId());
            rdbtn.setText(list.get(i).getMintime() + " : " + list.get(i).getMaxtime());

            rdgTime.addView(rdbtn);
        }
        rdgTime.check(rdbtn.getId());
        mBottomSheetDialog.show();

        txtConfirm.setOnClickListener(v -> {

            int selectedId = rdgTime.getCheckedRadioButtonId();
            RadioButton selectTime = rdgTime.findViewById(selectedId);
            binding.txtStime.setText(selectTime.getText().toString());
            item.setStime("" + binding.txtStime.getText().toString());

            mBottomSheetDialog.cancel();
        });

    }


    public void selectDays() {
        DaysAdapter daysAdapter = new DaysAdapter(CreateSubscriptionActivity.this, daylist, true);
        BottomSheetDialog mBottomSheetDialog = new BottomSheetDialog(this);
        View sheetView = getLayoutInflater().inflate(R.layout.dayselect_layout, null);
        if(sessionManager.getBooleanData(layoutdirectio)){
            
                sheetView.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        }
        mBottomSheetDialog.setContentView(sheetView);
        RecyclerView recycleDay = sheetView.findViewById(R.id.recycle_day);
        TextView txtConfirm = sheetView.findViewById(R.id.txt_confirm);
        TextView txtDaily = sheetView.findViewById(R.id.txt_daily);
        TextView txtWeekdays = sheetView.findViewById(R.id.txt_weekdays);
        TextView txtWeekend = sheetView.findViewById(R.id.txt_weekend);
        GridLayoutManager mLayoutManager3 = new GridLayoutManager(this, 1);
        mLayoutManager3.setOrientation(LinearLayoutManager.HORIZONTAL);
        recycleDay.setLayoutManager(mLayoutManager3);
        recycleDay.setAdapter(daysAdapter);

        mBottomSheetDialog.show();
        txtDaily.setOnClickListener(v -> {
            daylist = new ArrayList<>();
            daylist.add(new Days(true, "M"));
            daylist.add(new Days(true, "T"));
            daylist.add(new Days(true, "W"));
            daylist.add(new Days(true, "T"));
            daylist.add(new Days(true, "F"));
            daylist.add(new Days(true, "S"));
            daylist.add(new Days(true, "S"));
            daysAdapter.setList(daylist);
            daysAdapter.notifyDataSetChanged();

        });

        txtWeekdays.setOnClickListener(v -> {
            daylist = new ArrayList<>();
            daylist.add(new Days(true, "M"));
            daylist.add(new Days(true, "T"));
            daylist.add(new Days(true, "W"));
            daylist.add(new Days(true, "T"));
            daylist.add(new Days(true, "F"));
            daylist.add(new Days(false, "S"));
            daylist.add(new Days(false, "S"));
            daysAdapter.setList(daylist);
            daysAdapter.notifyDataSetChanged();

        });

        txtWeekend.setOnClickListener(v -> {
            daylist = new ArrayList<>();
            daylist.add(new Days(false, "M"));
            daylist.add(new Days(false, "T"));
            daylist.add(new Days(false, "W"));
            daylist.add(new Days(false, "T"));
            daylist.add(new Days(false, "F"));
            daylist.add(new Days(true, "S"));
            daylist.add(new Days(true, "S"));
            daysAdapter.setList(daylist);
            daysAdapter.notifyDataSetChanged();

        });
        txtConfirm.setOnClickListener(v -> {
            daylist = daysAdapter.getlist();
            adapter.setList(daylist);
            adapter.notifyDataSetChanged();
            StringWriter sw = new StringWriter();
            for (int i = 0; i < daylist.size(); i++) {
                if (daylist.get(i).isSelect()) {
                    String a = String.valueOf(i);
                    sw.append(a + ",");
                }
            }
            days = sw.toString();
            if (days.length() > 0) {
                days = days.substring(0, days.length() - 1);
                item.setDay(days);
            }

            mBottomSheetDialog.cancel();
        });

    }

    String days = "0,1,2,3,4,5,6";

    private void getDeliveryboy() {
        custPrograssbar.prograssCreate(CreateSubscriptionActivity.this);
        JSONObject jsonObject = new JSONObject();
        try {

            jsonObject.put("uid", user.getId());

        } catch (Exception e) {
            e.printStackTrace();
        }
        RequestBody bodyRequest = RequestBody.create(MediaType.parse("application/json"), jsonObject.toString());
        Call<JsonObject> call = APIClient.getInterface().deliverylist(bodyRequest);
        GetResult getResult = new GetResult();
        getResult.setMyListener(this);
        getResult.callForLogin(call, "1");

    }

    private void getTimeSlot() {
        custPrograssbar.prograssCreate(this);
        JSONObject jsonObject = new JSONObject();
        JsonParser jsonParser = new JsonParser();
        Call<JsonObject> call = APIClient.getInterface().getTimeslot((JsonObject) jsonParser.parse(jsonObject.toString()));
        GetResult getResult = new GetResult();
        getResult.setMyListener(this);
        getResult.callForLogin(call, "4");
    }


    @Override
    public void callback(JsonObject result, String callNo) {
        try {
            custPrograssbar.closePrograssBar();
            if (callNo.equalsIgnoreCase("1")) {
                Gson gson = new Gson();
                Delivery delivery = gson.fromJson(result.toString(), Delivery.class);
                if (delivery.getResult().equalsIgnoreCase("true")) {
                    deliverylist = delivery.getDeliverylist();
                }
            } else if (callNo.equalsIgnoreCase("4")) {

                Gson gson = new Gson();
                Times times = gson.fromJson(result.toString(), Times.class);
                if (times.getResult().equalsIgnoreCase("true")) {
                    openTime(times.getData());
                }

            }
        } catch (Exception e) {
            e.toString();
        }
    }

    public void addsubcribData(LinearLayout lnrView, ProductdataItem datum, Context context) {
        lnrView.removeAllViews();
        final int[] count = {0};

        LayoutInflater inflater = LayoutInflater.from(context);
        View view = inflater.inflate(R.layout.custome_additem, null);
        TextView txtcount = view.findViewById(R.id.txtcount);
        LinearLayout lvlAddremove = view.findViewById(R.id.lvl_addremove);
        LinearLayout lvlAddcart = view.findViewById(R.id.lvl_addcart);
        LinearLayout imgmins = view.findViewById(R.id.img_mins);
        LinearLayout imgplus = view.findViewById(R.id.img_plus);
        if (myDatabase == null) {
            myDatabase = new MyDatabase(context);
        }
        int qrt = myDatabase.getCardS(datum.getAtributid());
        if (qrt != -1) {
            count[0] = qrt;
            txtcount.setText("" + count[0]);
            lvlAddremove.setVisibility(View.VISIBLE);
            lvlAddcart.setVisibility(View.GONE);
        } else {
            lvlAddremove.setVisibility(View.GONE);
            lvlAddcart.setVisibility(View.VISIBLE);

        }
        imgmins.setOnClickListener(v -> {
            count[0] = Integer.parseInt(txtcount.getText().toString());

            count[0] = count[0] - 1;
            if (count[0] <= 0) {
                lvlAddremove.setVisibility(View.GONE);
                lvlAddcart.setVisibility(View.VISIBLE);
                txtcount.setText("0");
                item.setProductQty("0");
            } else {
                txtcount.setVisibility(View.VISIBLE);
                txtcount.setText("" + count[0]);
                datum.setProductQty(String.valueOf(count[0]));
                item.setProductQty("" + count[0]);

            }

        });

        imgplus.setOnClickListener(v -> {
            count[0] = Integer.parseInt(txtcount.getText().toString());
            count[0] = count[0] + 1;
            datum.setProductQty(String.valueOf(count[0]));

            txtcount.setText("" + count[0]);
            item.setProductQty("" + count[0]);


        });
        lvlAddcart.setOnClickListener(v -> {
            count[0] = Integer.parseInt(txtcount.getText().toString());
            count[0] = count[0] + 1;
            datum.setProductQty(String.valueOf(count[0]));

            lvlAddcart.setVisibility(View.GONE);
            lvlAddremove.setVisibility(View.VISIBLE);
            txtcount.setText("" + count[0]);
            item.setProductQty("" + count[0]);


        });
        lnrView.addView(view);

    }
}