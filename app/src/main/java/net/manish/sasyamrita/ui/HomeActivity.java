package net.manish.sasyamrita.ui;

import static net.manish.sasyamrita.utility.SessionManager.language;
import static net.manish.sasyamrita.utility.SessionManager.layoutdirectio;
import static net.manish.sasyamrita.utility.SessionManager.login;
import static net.manish.sasyamrita.utility.SessionManager.wallet;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.RelativeLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.ActionBarDrawerToggle;
import androidx.core.view.GravityCompat;
import androidx.drawerlayout.widget.DrawerLayout;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;

import net.manish.sasyamrita.R;
import net.manish.sasyamrita.adepter.BannerAdapter;
import net.manish.sasyamrita.adepter.CategoryAdapter;
import net.manish.sasyamrita.adepter.CollectionAdapter;
import net.manish.sasyamrita.adepter.DiscountAdapter;
import net.manish.sasyamrita.adepter.FreashStockAdapter;
import net.manish.sasyamrita.model.BannerItem;
import net.manish.sasyamrita.model.CatlistItem;
import net.manish.sasyamrita.model.CollectionItem;
import net.manish.sasyamrita.model.CouponlistItem;
import net.manish.sasyamrita.model.Home;
import net.manish.sasyamrita.model.ProductdataItem;
import net.manish.sasyamrita.model.User;
import net.manish.sasyamrita.retrofit.APIClient;
import net.manish.sasyamrita.retrofit.GetResult;
import net.manish.sasyamrita.utility.CustPrograssbar;
import net.manish.sasyamrita.utility.MyDatabase;
import net.manish.sasyamrita.utility.ProductDetail;
import net.manish.sasyamrita.utility.SessionManager;
import com.google.gson.Gson;
import com.google.gson.JsonObject;

import org.json.JSONObject;

import java.util.ArrayList;

import net.manish.sasyamrita.databinding.ActivityHomeBinding;

import okhttp3.MediaType;
import okhttp3.RequestBody;
import retrofit2.Call;

public class HomeActivity extends RootActivity implements View.OnClickListener, CategoryAdapter.RecyclerTouchListener, FreashStockAdapter.RecyclerTouchListener, CollectionAdapter.RecyclerTouchListener, DiscountAdapter.RecyclerTouchListener, GetResult.MyListener, BannerAdapter.RecyclerTouchListener {

    private ActivityHomeBinding binding;

    ActionBarDrawerToggle toggle;
    SessionManager sessionManager;
    CustPrograssbar custPrograssbar;
    User user;
    MyDatabase myDatabase;
    ArrayList<CatlistItem> catlist = new ArrayList<>();
    ArrayList<ProductdataItem> productdataItems = new ArrayList<>();
    ArrayList<CollectionItem> collection = new ArrayList<>();
    ArrayList<CouponlistItem> couponlistItems = new ArrayList<>();
    public static HomeActivity homeActivity;

    public static HomeActivity getInstance() {
        return homeActivity;
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityHomeBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        sessionManager = new SessionManager(HomeActivity.this);


        homeActivity = this;
        myDatabase = new MyDatabase(HomeActivity.this);
        setDrawerLayout();

        user = sessionManager.getUserDetails("");
        custPrograssbar = new CustPrograssbar();
        if (sessionManager.getStringData(SessionManager.cityid) == null || sessionManager.getStringData(SessionManager.cityid).equalsIgnoreCase("0")) {
            startActivity(new Intent(this, CityActivity.class));
            finish();
        }
        if (sessionManager.getBooleanData(login)) {
            findViewById(R.id.txt_username).setOnClickListener(v -> {});
            ((TextView) findViewById(R.id.txt_username)).setText("" + user.getFname());
            ((TextView) findViewById(R.id.txt_title)).setText(getString(R.string.welcom) + " " + user.getFname());
            ((TextView) findViewById(R.id.txt_login)).setText(getResources().getString(R.string.sign_out));
        } else {
            findViewById(R.id.txt_username).setOnClickListener(v -> {});
            ((TextView) findViewById(R.id.txt_username)).setText("Sasyamrita");
            ((TextView) findViewById(R.id.txt_title)).setText("Welcome Sasyamrita");
            ((TextView) findViewById(R.id.txt_login)).setText(getResources().getString(R.string.login));
        }

        StringBuilder sb = new StringBuilder(sessionManager.getStringData(SessionManager.cityname));
        sb.setCharAt(0, Character.toUpperCase(sb.charAt(0)));
        ((TextView) findViewById(R.id.txt_location)).setText("" + sb);

        ((TextView) findViewById(R.id.txt_top)).setText(""+user.getFname().charAt(0));

        LinearLayoutManager layoutManager = new LinearLayoutManager(HomeActivity.this, LinearLayoutManager.HORIZONTAL, false);
        ((RecyclerView) findViewById(R.id.my_recycler_banner)).setLayoutManager(layoutManager);


        GridLayoutManager mLayoutManager1 = new GridLayoutManager(this, 4);
        mLayoutManager1.setOrientation(LinearLayoutManager.VERTICAL);
        ((RecyclerView) findViewById(R.id.recycler_category)).setLayoutManager(mLayoutManager1);

        GridLayoutManager mLayoutManager2 = new GridLayoutManager(this, 2);
        mLayoutManager2.setOrientation(LinearLayoutManager.HORIZONTAL);
        ((RecyclerView) findViewById(R.id.recycler_fstock)).setLayoutManager(mLayoutManager2);

        GridLayoutManager mLayoutManager3 = new GridLayoutManager(this, 1);
        mLayoutManager3.setOrientation(LinearLayoutManager.HORIZONTAL);
        ((RecyclerView) findViewById(R.id.recycler_collection)).setLayoutManager(mLayoutManager3);

        GridLayoutManager mLayoutManager4 = new GridLayoutManager(this, 1);
        mLayoutManager4.setOrientation(LinearLayoutManager.HORIZONTAL);
        ((RecyclerView) findViewById(R.id.recycler_discount)).setLayoutManager(mLayoutManager4);
        getHome();
        ((TextView) findViewById(R.id.txt_cattotal)).setText("" + new MyDatabase(HomeActivity.this).getCData().size());

        ((SwipeRefreshLayout) findViewById(R.id.swipe_refresh_layout)).setOnRefreshListener(() -> {
            getHome();
            if (((SwipeRefreshLayout) findViewById(R.id.swipe_refresh_layout)).isRefreshing()) {
                ((SwipeRefreshLayout) findViewById(R.id.swipe_refresh_layout)).setRefreshing(false);
            }
        });

        // Set click listeners for views that don't have android:onClick
        findViewById(R.id.img_menu).setOnClickListener(this);
        findViewById(R.id.txt_viewllc).setOnClickListener(this);
        findViewById(R.id.txt_viewllf).setOnClickListener(this);
        findViewById(R.id.txt_viewllcollect).setOnClickListener(this);
        findViewById(R.id.txt_viewllDiccount).setOnClickListener(this);
        findViewById(R.id.rl_noti).setOnClickListener(this);
        findViewById(R.id.rl_cart).setOnClickListener(this);
        findViewById(R.id.lvl_search).setOnClickListener(this);
        findViewById(R.id.txt_location).setOnClickListener(this);

    }

    public void setCountitem(String count) {
        ((TextView) findViewById(R.id.txt_cattotal)).setText(count);
    }

    private void getHome() {
        custPrograssbar.prograssCreate(HomeActivity.this);
        JSONObject jsonObject = new JSONObject();
        try {

            jsonObject.put("uid", user.getId());
            jsonObject.put("cityid", sessionManager.getStringData(SessionManager.cityid));

        } catch (Exception e) {
            e.printStackTrace();
        }
        RequestBody bodyRequest = RequestBody.create(MediaType.parse("application/json"), jsonObject.toString());
        Call<JsonObject> call = APIClient.getInterface().getHome(bodyRequest);
        GetResult getResult = new GetResult();
        getResult.setMyListener(this);
        getResult.callForLogin(call, "1");

    }

    ArrayList<CatlistItem> catlistItems = new ArrayList<>();

    @Override
    public void callback(JsonObject result, String callNo) {
        try {
            custPrograssbar.closePrograssBar();
            if (callNo.equalsIgnoreCase("1")) {
                Gson gson = new Gson();
                Home home = gson.fromJson(result.toString(), Home.class);
                if (home.getResult().equalsIgnoreCase("true")) {
                    catlist = home.getResultData().getCatlist();
                    productdataItems = home.getResultData().getFStock();
                    collection = home.getResultData().getCollection();
                    couponlistItems = home.getResultData().getCouponlist();
                    ((RecyclerView) findViewById(R.id.my_recycler_banner)).setAdapter(new BannerAdapter(HomeActivity.this, home.getResultData().getBanner(), this));
                    catlistItems = home.getResultData().getCatlist();
                    ((RecyclerView) findViewById(R.id.recycler_category)).setAdapter(new CategoryAdapter(HomeActivity.this, home.getResultData().getCatlist(), this, "fhsk"));
                    ((RecyclerView) findViewById(R.id.recycler_fstock)).setAdapter(new FreashStockAdapter(HomeActivity.this, home.getResultData().getFStock(), this, "fhsk"));
                    ((RecyclerView) findViewById(R.id.recycler_collection)).setAdapter(new CollectionAdapter(HomeActivity.this, home.getResultData().getCollection(), this, "fhsk"));
                    ((RecyclerView) findViewById(R.id.recycler_discount)).setAdapter(new DiscountAdapter(HomeActivity.this, home.getResultData().getCouponlist(), this, "fhsk"));

                    sessionManager.setStringData(SessionManager.currency, home.getResultData().getMainData().getCurrency());
                    sessionManager.setStringData(SessionManager.policy, home.getResultData().getMainData().getPolicy());
                    sessionManager.setStringData(SessionManager.about, home.getResultData().getMainData().getAbout());
                    sessionManager.setStringData(SessionManager.contact, home.getResultData().getMainData().getContact());
                    sessionManager.setStringData(SessionManager.terms, home.getResultData().getMainData().getTerms());
                    sessionManager.setStringData(SessionManager.productlimit, home.getResultData().getMainData().getPLimit());
                    sessionManager.setIntData(wallet, Integer.parseInt(home.getResultData().getWallet()));

                    sessionManager.setStringData(language, home.getResultData().getMainData().getDirection());

                    if (home.getResultData().getMainData().getDirection().equalsIgnoreCase("ar")) {
                        sessionManager.setBooleanData(layoutdirectio, true);
                    } else {
                        sessionManager.setBooleanData(layoutdirectio, false);
                    }
                }


            }
        } catch (Exception e) {
            e.toString();
        }
    }

    public void setDrawerLayout() {
        toggle = new ActionBarDrawerToggle(HomeActivity.this, binding.drawerLayout, R.string.nav_app_bar_open_drawer_description, R.string.navigation_drawer_close);
        binding.drawerLayout.addDrawerListener(toggle);
        toggle.syncState();


    }


    public void onClick(View view) {
        int id = view.getId();
        if (id == R.id.img_menu) {
            binding.drawerLayout.openDrawer(GravityCompat.START);
        } else if (id == R.id.txt_viewllc) {
            startActivity(new Intent(HomeActivity.this, CategoryActivity.class).putParcelableArrayListExtra("mylist", catlist));
        } else if (id == R.id.txt_viewllf) {
            startActivity(new Intent(HomeActivity.this, FreshStockActivity.class)
                    .putParcelableArrayListExtra("mylist", productdataItems));
        } else if (id == R.id.txt_viewllcollect) {
            startActivity(new Intent(HomeActivity.this, CollectonActivity.class)
                    .putParcelableArrayListExtra("mylist", collection));
        } else if (id == R.id.txt_viewllDiccount) {
            startActivity(new Intent(HomeActivity.this, DiscountActivity.class)
                    .putParcelableArrayListExtra("mylist", couponlistItems));
        } else if (id == R.id.rl_noti) {
            startActivity(new Intent(HomeActivity.this, NotificationActivity.class));
        } else if (id == R.id.rl_cart) {
            if (myDatabase.getAllData() != 0) {
                if (sessionManager.getBooleanData(login)) {
                    startActivity(new Intent(HomeActivity.this, CartActivity.class));
                } else {
                    startActivity(new Intent(HomeActivity.this, LoginActivity.class));
                }
            } else {
                Toast.makeText(this, getString(R.string.oopscart), Toast.LENGTH_LONG).show();
            }
        } else if (id == R.id.lvl_search) {
            startActivity(new Intent(HomeActivity.this, SearchActivity.class));
        } else if (id == R.id.txt_location) {
            startActivity(new Intent(HomeActivity.this, CityActivity.class));
        }
    }

    public void ClickNavigation(View view) {
        int id = view.getId();
        if (id == R.id.subcription) {
            if (sessionManager.getBooleanData(login)) {
                startActivity(new Intent(HomeActivity.this, MySubcriptionListActivity.class));
            } else {
                startActivity(new Intent(HomeActivity.this, LoginActivity.class));
            }
            binding.drawerLayout.closeDrawers();
        } else if (id == R.id.m_wallet) {
            if (sessionManager.getBooleanData(login)) {
                startActivity(new Intent(HomeActivity.this, WalletActivity.class));
            } else {
                startActivity(new Intent(HomeActivity.this, LoginActivity.class));
            }
            binding.drawerLayout.closeDrawers();
        } else if (id == R.id.m_order) {
            if (sessionManager.getBooleanData(login)) {
                startActivity(new Intent(HomeActivity.this, MyOrderListActivity.class));
            } else {
                startActivity(new Intent(HomeActivity.this, LoginActivity.class));
            }
            binding.drawerLayout.closeDrawers();
        } else if (id == R.id.m_address) {
            if (sessionManager.getBooleanData(login)) {
                startActivity(new Intent(HomeActivity.this, AddressActivity.class));
            } else {
                startActivity(new Intent(HomeActivity.this, LoginActivity.class));
            }
            binding.drawerLayout.closeDrawers();
        } else if (id == R.id.m_refer) {
            binding.drawerLayout.closeDrawers();
            if (sessionManager.getBooleanData(login)) {
                startActivity(new Intent(HomeActivity.this, ReferlActivity.class));
            } else {
                startActivity(new Intent(HomeActivity.this, LoginActivity.class));
            }
        } else if (id == R.id.m_share) {
            binding.drawerLayout.closeDrawers();
            Intent shareIntent = new Intent(Intent.ACTION_SEND);
            shareIntent.setType("text/plain");
            shareIntent.putExtra(Intent.EXTRA_SUBJECT, getResources().getString(R.string.app_name));
            String shareMessage = "Hey! Now use our app to share with your family or friends. User will get wallet amount on your 1st successful order. Enter my referral code *" + 1234 + "* & Enjoy your shopping !!!";
            shareMessage = shareMessage + " https://play.google.com/store/apps/details?id=net.manish.sasyamrita";
            shareIntent.putExtra(Intent.EXTRA_TEXT, shareMessage);
            startActivity(Intent.createChooser(shareIntent, "choose one"));
        } else if (id == R.id.m_support) {
            binding.drawerLayout.closeDrawers();
            startActivity(new Intent(HomeActivity.this, SupportActivity.class));
        } else if (id == R.id.m_about) {
            binding.drawerLayout.closeDrawers();
            startActivity(new Intent(HomeActivity.this, AboutActivity.class));
        } else if (id == R.id.m_privacy) {
            binding.drawerLayout.closeDrawers();
            startActivity(new Intent(HomeActivity.this, PrivacyActivity.class));
        } else if (id == R.id.m_logout) {
            binding.drawerLayout.closeDrawers();
            if (sessionManager.getBooleanData(login)) {
                sessionManager.logoutUser();
                myDatabase.deleteCard();
                myDatabase.deleteCardS();
                startActivity(new Intent(HomeActivity.this, LoginActivity.class));
                finish();
            } else {
                startActivity(new Intent(HomeActivity.this, LoginActivity.class));
            }
        }
    }

    @Override
    public void onClickBannerItem(BannerItem item, int position) {
        CatlistItem cat = new CatlistItem(item.getCatImg(), item.getCatId(), item.getTitle());
        startActivity(new Intent(HomeActivity.this, ProductListActivity.class)
                .putParcelableArrayListExtra("list", catlistItems)
                .putExtra("myclass", cat));

    }

    @Override
    public void onClickCategoryItem(CatlistItem item, int position) {
        startActivity(new Intent(HomeActivity.this, ProductListActivity.class)
                .putParcelableArrayListExtra("list", catlistItems)
                .putExtra("myclass", item));

    }

    @Override
    public void onClickFreashStockItem(ProductdataItem item, int position) {
        new ProductDetail().bottonAddtoCard(this, item);

    }

    @Override
    public void onClickCollectionItem(CollectionItem item, int position) {

        startActivity(new Intent(HomeActivity.this, CollectionProductActivity.class)
                .putParcelableArrayListExtra("list", catlistItems)
                .putParcelableArrayListExtra("mylist", item.getProductdata()));

    }

    @Override
    public void onClickDiscountItem(String item, int position) {

    }

    @Override
    protected void onResume() {
        super.onResume();
        if (findViewById(R.id.txt_cattotal) != null) {
            ((TextView) findViewById(R.id.txt_cattotal)).setText("" + myDatabase.getAllData());
        }
    }


}