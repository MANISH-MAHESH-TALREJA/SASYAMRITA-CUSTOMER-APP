package net.manish.sasyamrita.utility;

import static net.manish.sasyamrita.utility.SessionManager.layoutdirectio;
import static net.manish.sasyamrita.utility.SessionManager.login;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.os.Build;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import com.bumptech.glide.Glide;
import net.manish.sasyamrita.R;
import net.manish.sasyamrita.model.ProductdataItem;
import net.manish.sasyamrita.retrofit.APIClient;
import net.manish.sasyamrita.ui.CartActivity;
import net.manish.sasyamrita.ui.CreateSubscriptionActivity;
import net.manish.sasyamrita.ui.HomeActivity;
import net.manish.sasyamrita.ui.LoginActivity;
import net.manish.sasyamrita.ui.ProductListActivity;
import com.google.android.material.bottomsheet.BottomSheetDialog;

import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.List;

public class ProductDetail {

    MyDatabase myDatabase;
    SessionManager sessionManager;
    TextView txtCount;
    TextView txtTotal;

    public void bottonAddtoCard(Context context, ProductdataItem item) {
        sessionManager = new SessionManager(context);
        myDatabase = new MyDatabase(context);

        Activity activity = (Activity) context;
        BottomSheetDialog mBottomSheetDialog = new BottomSheetDialog(context);

        View rootView = activity.getLayoutInflater().inflate(R.layout.addcard_layout, null);
        if(sessionManager.getBooleanData(layoutdirectio)){
            
                rootView.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        }
        mBottomSheetDialog.setContentView(rootView);

        ImageView imgProduct = rootView.findViewById(R.id.img_product);
        LinearLayout lvlSpinner = rootView.findViewById(R.id.lvl_spinner);
        Spinner spinner = rootView.findViewById(R.id.spinner);
        TextView txtAtribut = rootView.findViewById(R.id.txt_atribut);
        TextView txtCategory = rootView.findViewById(R.id.txt_category);
        TextView txtDiscount = rootView.findViewById(R.id.txt_discount);
        TextView txtTitle = rootView.findViewById(R.id.txt_title);

        TextView txtPrice = rootView.findViewById(R.id.txt_price);
        TextView txtPriced = rootView.findViewById(R.id.txt_priced);
        TextView txtSubscription = rootView.findViewById(R.id.txt_subscription);
        txtCount = rootView.findViewById(R.id.txt_count);
        txtTotal = rootView.findViewById(R.id.txt_total);
        TextView txtProced = rootView.findViewById(R.id.txt_proced);
        LinearLayout lvlAddcart = rootView.findViewById(R.id.lvl_addcart);



        List<String> arrayList = new ArrayList<>();
       
        ArrayAdapter<String> dataAdapter = new ArrayAdapter<>(context, R.layout.spinner_layout, arrayList);
        dataAdapter.setDropDownViewResource(R.layout.spinner_layout);
        spinner.setAdapter(dataAdapter);

        Glide.with(context).load(APIClient.baseUrl + "/" + item.getProductImg()).thumbnail(Glide.with(context).load(R.drawable.ezgifresize)).centerCrop().into(imgProduct);
        txtCategory.setText("" + item.getCatname());
        txtTitle.setText("" + item.getProductTitle());
        if (item.getmPrice().size() <= 1) {
            txtAtribut.setText(""+item.getmPrice().get(0).getProductType());
            txtAtribut.setVisibility(View.VISIBLE);
            lvlSpinner.setVisibility(View.GONE);
            
            item.setProductRegularprice(item.getmPrice().get(0).getProductPrice());
            item.setProductSubscribeprice(item.getmPrice().get(0).getProductSprice());
            item.setProductDiscount(item.getmPrice().get(0).getProductDiscount());
            item.setProductVariation(item.getmPrice().get(0).getProductType());
            item.setAtributid(item.getmPrice().get(0).getAttributeId());

            if(item.getmPrice().get(0).getSubRequired().equalsIgnoreCase("1")){
                txtSubscription.setVisibility(View.VISIBLE);
                int qrts = myDatabase.getCardS(item.getAtributid());

                if (qrts != -1) {

                    txtSubscription.setCompoundDrawablesWithIntrinsicBounds(R.drawable.ic_subscription_white_rounded_selected, 0, 0, 0);

                } else {
                    txtSubscription.setCompoundDrawablesWithIntrinsicBounds(R.drawable.ic_subscription_white_rounded, 0, 0, 0);

                }
            }else {
                txtSubscription.setVisibility(View.GONE);

            }

            addCardData(lvlAddcart, item, context);
        } else {
            txtAtribut.setVisibility(View.GONE);
            lvlSpinner.setVisibility(View.VISIBLE);
            spinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
                @Override
                public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {

                    

                    if(item.getmPrice().get(0).getSubRequired().equalsIgnoreCase("1")){
                        txtSubscription.setVisibility(View.VISIBLE);
                        int qrts = myDatabase.getCardS(item.getAtributid());

                        if (qrts != -1) {

                            txtSubscription.setCompoundDrawablesWithIntrinsicBounds(R.drawable.ic_subscription_white_rounded_selected, 0, 0, 0);

                        } else {
                            txtSubscription.setCompoundDrawablesWithIntrinsicBounds(R.drawable.ic_subscription_white_rounded, 0, 0, 0);

                        }
                    }else {
                        txtSubscription.setVisibility(View.GONE);

                    }
                   

                }

                @Override
                public void onNothingSelected(AdapterView<?> parent) {

                }
            });
        }


        txtSubscription.setOnClickListener(v -> {
            mBottomSheetDialog.cancel();
            int qrts = myDatabase.getCardS(item.getAtributid());

            if (qrts != -1) {
                context.startActivity(new Intent(context, CreateSubscriptionActivity.class)

                        .putExtra("myclass", myDatabase.getItems(item.getAtributid())));
            } else {
                context.startActivity(new Intent(context, CreateSubscriptionActivity.class).
                        putParcelableArrayListExtra("myclassp", item.getmPrice()).
                        putExtra("myclass", item));

            }

        });
        txtProced.setOnClickListener(v -> {

            if (myDatabase.getAllData() != 0) {
                mBottomSheetDialog.cancel();
                if (sessionManager.getBooleanData(login)) {
                    context.startActivity(new Intent(context, CartActivity.class));
                } else {
                    context.startActivity(new Intent(context, LoginActivity.class));
                }

            } else {
                Toast.makeText(context, "Oops ! Your cart is empty !", Toast.LENGTH_LONG).show();
            }


        });


        mBottomSheetDialog.show();


    }

    private void addCardData(LinearLayout lnrView, ProductdataItem datum, Context context) {
        lnrView.removeAllViews();
        final int[] count = {0};

        LayoutInflater inflater = LayoutInflater.from(context);
        View view = inflater.inflate(R.layout.custome_additem, null);
        TextView txtcount = view.findViewById(R.id.txtcount);
        LinearLayout lvlAddremove = view.findViewById(R.id.lvl_addremove);
        LinearLayout lvlAddcart = view.findViewById(R.id.lvl_addcart);
        LinearLayout imgMins = view.findViewById(R.id.img_mins);
        LinearLayout imgPlus = view.findViewById(R.id.img_plus);

        cardData(myDatabase.getCData());

        int qrt = myDatabase.getCard(datum.getAtributid());
        if (qrt != -1) {
            count[0] = qrt;
            txtcount.setText("" + count[0]);
            lvlAddremove.setVisibility(View.VISIBLE);
            lvlAddcart.setVisibility(View.GONE);
        } else {
            lvlAddremove.setVisibility(View.GONE);
            lvlAddcart.setVisibility(View.VISIBLE);

        }
        imgMins.setOnClickListener(v -> {

            count[0] = Integer.parseInt(txtcount.getText().toString());
            count[0] = count[0] - 1;
            if (count[0] <= 0) {
                lvlAddremove.setVisibility(View.GONE);
                lvlAddcart.setVisibility(View.VISIBLE);
                txtcount.setText("0");
                myDatabase.deleteRData(datum.getAtributid());
            } else {
                txtcount.setVisibility(View.VISIBLE);
                txtcount.setText("" + count[0]);
                datum.setProductQty(String.valueOf(count[0]));
                myDatabase.insertData(datum);
            }
            cardData(myDatabase.getCData());

        });

        imgPlus.setOnClickListener(v -> {
            count[0] = Integer.parseInt(txtcount.getText().toString());
            count[0] = count[0] + 1;
            datum.setProductQty(String.valueOf(count[0]));
            if (myDatabase.insertData(datum)) {
                txtcount.setText("" + count[0]);
                cardData(myDatabase.getCData());

            }


        });
        lvlAddcart.setOnClickListener(v -> {
            count[0] = Integer.parseInt(txtcount.getText().toString());
            count[0] = count[0] + 1;
            datum.setProductQty(String.valueOf(count[0]));
            if (myDatabase.insertData(datum)) {
                lvlAddcart.setVisibility(View.GONE);
                lvlAddremove.setVisibility(View.VISIBLE);
                txtcount.setText("" + count[0]);
                cardData(myDatabase.getCData());
            }

        });
        lnrView.addView(view);

    }

    public void cardData(List<ProductdataItem> list) {
        if (HomeActivity.getInstance() != null) {
            HomeActivity.getInstance().setCountitem("" + myDatabase.getAllData());
        }
        if (!list.isEmpty()) {
            double totle = 0.0;
            int qty = 0;
            
            txtCount.setText(txtCount.getContext().getString(R.string.itme)+" " + qty);
            txtTotal.setText(sessionManager.getStringData(SessionManager.currency) + new DecimalFormat("##.##").format(totle));
            if (ProductListActivity.getInstance() != null) {
                ProductListActivity.getInstance().notifiyChange();
            }


        } else {
            txtCount.setText("Item ");
            txtTotal.setText("");
            if (ProductListActivity.getInstance() != null) {
                ProductListActivity.getInstance().notifiyChange();
            }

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
        LinearLayout imgMins = view.findViewById(R.id.img_mins);
        LinearLayout imgPlus = view.findViewById(R.id.img_plus);
        if (myDatabase == null) {
            myDatabase = new MyDatabase(context);
        }
        int qrt = myDatabase.getCardS(datum.getProductId());
        if (qrt != -1) {
            count[0] = qrt;
            txtcount.setText("" + count[0]);
            lvlAddremove.setVisibility(View.VISIBLE);
            lvlAddcart.setVisibility(View.GONE);
        } else {
            lvlAddremove.setVisibility(View.GONE);
            lvlAddcart.setVisibility(View.VISIBLE);

        }
        imgMins.setOnClickListener(v -> {

            count[0] = Integer.parseInt(txtcount.getText().toString());

            count[0] = count[0] - 1;
            if (count[0] <= 0) {
                lvlAddremove.setVisibility(View.GONE);
                lvlAddcart.setVisibility(View.VISIBLE);
                txtcount.setText("0");
                myDatabase.deleteRDataS(datum.getProductId());
            } else {
                txtcount.setVisibility(View.VISIBLE);
                txtcount.setText("" + count[0]);
                datum.setProductQty(String.valueOf(count[0]));
                myDatabase.insertSubcription(datum);
            }


        });

        imgPlus.setOnClickListener(v -> {
            count[0] = Integer.parseInt(txtcount.getText().toString());
            count[0] = count[0] + 1;
            datum.setProductQty(String.valueOf(count[0]));
            if (myDatabase.insertSubcription(datum)) {
                txtcount.setText("" + count[0]);

            }


        });
        lvlAddcart.setOnClickListener(v -> {
            count[0] = Integer.parseInt(txtcount.getText().toString());
            count[0] = count[0] + 1;
            datum.setProductQty(String.valueOf(count[0]));
            if (myDatabase.insertSubcription(datum)) {
                lvlAddcart.setVisibility(View.GONE);
                lvlAddremove.setVisibility(View.VISIBLE);
                txtcount.setText("" + count[0]);

            }

        });
        lnrView.addView(view);

    }

    public void bottonCardClear(Context context, String s) {
        sessionManager=new SessionManager(context);
        if (myDatabase == null) {
            myDatabase = new MyDatabase(context);
        }
        BottomSheetDialog mBottomSheetDialog = new BottomSheetDialog(context);
        Activity activity = (Activity) context;
        View sheetView = activity.getLayoutInflater().inflate(R.layout.crearcard_layout, null);
        if(sessionManager.getBooleanData(layoutdirectio)){
            
                sheetView.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        }
        mBottomSheetDialog.setContentView(sheetView);

        TextView txtCrear = sheetView.findViewById(R.id.txt_crear);
        TextView txtNo = sheetView.findViewById(R.id.txt_no);
        TextView txtMsg = sheetView.findViewById(R.id.txt_msg);
        if (s.equalsIgnoreCase("sub")) {
            txtMsg.setText(R.string.yourcartsub);
        } else {
            txtMsg.setText(R.string.yourcartreg);
        }

        mBottomSheetDialog.show();

        txtCrear.setOnClickListener(v -> {
            if (s.equalsIgnoreCase("sub")) {
                myDatabase.deleteCardS();

            } else {
                myDatabase.deleteCard();

            }
            mBottomSheetDialog.cancel();


        });
        txtNo.setOnClickListener(v -> mBottomSheetDialog.cancel());
    }


}
