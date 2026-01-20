package net.manish.sasyamrita.adepter;

import static net.manish.sasyamrita.utility.SessionManager.layoutdirectio;

import android.content.Context;
import android.content.Intent;
import android.graphics.Paint;
import android.os.Build;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.Spinner;
import android.widget.TextView;

import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import net.manish.sasyamrita.R;
import net.manish.sasyamrita.model.ProductdataItem;
import net.manish.sasyamrita.retrofit.APIClient;
import net.manish.sasyamrita.ui.CreateSubscriptionActivity;
import net.manish.sasyamrita.utility.MyDatabase;
import net.manish.sasyamrita.utility.ProductDetail;
import net.manish.sasyamrita.utility.SessionManager;

import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.List;

import net.manish.sasyamrita.databinding.ItemProductchaildBinding;

public class ProductChaildAdapter extends RecyclerView.Adapter<ProductChaildAdapter.MyViewHolder> {
    private Context mContext;
    private List<ProductdataItem> mCatlist;
    SessionManager sessionManager;
    MyDatabase myDatabase;

    public interface RecyclerTouchListener {
        public void onClickCategoryItem(String item, int position);
    }

    public class MyViewHolder extends RecyclerView.ViewHolder {
        ItemProductchaildBinding binding;

        public MyViewHolder(ItemProductchaildBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }
    }

    public ProductChaildAdapter(Context mContext, List<ProductdataItem> mCatlist) {
        this.mContext = mContext;
        this.mCatlist = mCatlist;
        sessionManager = new SessionManager(mContext);
        myDatabase = new MyDatabase(mContext);
    }

    @Override
    public MyViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        ItemProductchaildBinding binding = ItemProductchaildBinding.inflate(LayoutInflater.from(parent.getContext()), parent, false);
        if (sessionManager.getBooleanData(layoutdirectio)) {
            binding.getRoot().setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        }
        return new MyViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(final MyViewHolder holder, int position) {
        ProductdataItem item = mCatlist.get(position);
        holder.binding.txtTitle.setText("" + item.getProductTitle());

        Glide.with(mContext).load(APIClient.baseUrl + "/" + item.getProductImg()).into(holder.binding.imageView);

        holder.binding.txtAddproduct.setOnClickListener(v -> new ProductDetail().bottonAddtoCard(mContext, item));
        holder.binding.txtSubscription.setOnClickListener(v ->
                mContext.startActivity(new Intent(mContext, CreateSubscriptionActivity.class)
                        .putParcelableArrayListExtra("myclassp", item.getmPrice())
                        .putExtra("myclass", item)));
        holder.binding.lvlItemclick.setOnClickListener(v -> new ProductDetail().bottonAddtoCard(mContext, item));

        if (item.getmPrice().size() <= 1) {
            holder.binding.txtAtribut.setVisibility(View.VISIBLE);
            holder.binding.lvlSpinner.setVisibility(View.GONE);
            holder.binding.txtAtribut.setText("" + item.getmPrice().get(0).getProductType());

            if (Double.parseDouble(item.getmPrice().get(0).getProductDiscount()) != 0) {
                Double price = Double.parseDouble(item.getmPrice().get(0).getProductPrice()) * Double.parseDouble(item.getmPrice().get(0).getProductDiscount()) / 100;
                price = Double.parseDouble(item.getmPrice().get(0).getProductPrice()) - price;
                holder.binding.txtPrice.setText(sessionManager.getStringData(SessionManager.currency) + price);
                holder.binding.txtPriced.setText(sessionManager.getStringData(SessionManager.currency) + item.getmPrice().get(0).getProductPrice());
                holder.binding.txtPriced.setVisibility(View.VISIBLE);
            } else {
                holder.binding.txtPrice.setText(sessionManager.getStringData(SessionManager.currency) + item.getmPrice().get(0).getProductPrice());
                holder.binding.txtPriced.setVisibility(View.GONE);
            }

            if (item.getmPrice().get(0).getSubRequired().equalsIgnoreCase("1")) {
                holder.binding.txtSubscription.setVisibility(View.VISIBLE);
                int qrts = myDatabase.getCardS(item.getmPrice().get(0).getAttributeId());
                if (qrts != -1) {
                    holder.binding.txtSubscription.setCompoundDrawablesWithIntrinsicBounds(R.drawable.ic_subscription_white_rounded_selected, 0, 0, 0);
                } else {
                    holder.binding.txtSubscription.setCompoundDrawablesWithIntrinsicBounds(R.drawable.ic_subscription_white_rounded, 0, 0, 0);
                }
            } else {
                holder.binding.txtSubscription.setVisibility(View.GONE);
            }
            int qrts1 = myDatabase.getCard(item.getmPrice().get(0).getAttributeId());
            if (qrts1 != -1) {
                holder.binding.txtAddproduct.setText(mContext.getResources().getString(R.string.added) + " " + qrts1);
            } else {
                holder.binding.txtAddproduct.setText(mContext.getResources().getString(R.string.padd));
                holder.binding.txtAddproduct.setBackgroundResource(R.drawable.rounded_sub);
            }
        } else {
            holder.binding.lvlSpinner.setVisibility(View.VISIBLE);
            holder.binding.txtAtribut.setVisibility(View.GONE);

            List<String> arrayList = new ArrayList<>();
            for (int i = 0; i < item.getmPrice().size(); i++) {
                arrayList.add(item.getmPrice().get(i).getProductType());
            }
            ArrayAdapter<String> dataAdapter = new ArrayAdapter<>(mContext, R.layout.spinner_layout, arrayList);
            dataAdapter.setDropDownViewResource(R.layout.spinner_layout);
            holder.binding.spinner.setAdapter(dataAdapter);
            holder.binding.spinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
                @Override
                public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                    if (Double.parseDouble(item.getmPrice().get(position).getProductDiscount()) > 0) {
                        double res = (Double.parseDouble(item.getmPrice().get(position).getProductPrice()) / 100.0f) * Double.parseDouble(item.getmPrice().get(position).getProductDiscount());
                        res = Double.parseDouble(item.getmPrice().get(position).getProductPrice()) - res;
                        holder.binding.txtPriced.setText(sessionManager.getStringData(SessionManager.currency) + item.getmPrice().get(position).getProductPrice());
                        holder.binding.txtPriced.setPaintFlags(holder.binding.txtPriced.getPaintFlags() | Paint.STRIKE_THRU_TEXT_FLAG);
                        holder.binding.txtPrice.setText(sessionManager.getStringData(SessionManager.currency) + new DecimalFormat("##.##").format(res));
                        holder.binding.txtPriced.setText(sessionManager.getStringData(SessionManager.currency) + item.getmPrice().get(position).getProductPrice());
                    } else {
                        holder.binding.txtPriced.setVisibility(View.GONE);
                        holder.binding.txtPrice.setText(sessionManager.getStringData(SessionManager.currency) + item.getmPrice().get(position).getProductPrice());
                    }

                    int qrts1 = myDatabase.getCard(item.getmPrice().get(position).getAttributeId());
                    if (qrts1 != -1) {
                        holder.binding.txtAddproduct.setText(mContext.getResources().getString(R.string.added) + " " + qrts1);
                    } else {
                        holder.binding.txtAddproduct.setText(mContext.getResources().getString(R.string.padd));
                        holder.binding.txtAddproduct.setBackgroundResource(R.drawable.rounded_sub);
                    }
                    if (item.getmPrice().get(position).getSubRequired().equalsIgnoreCase("1")) {
                        holder.binding.txtSubscription.setVisibility(View.VISIBLE);
                        int qrts = myDatabase.getCardS(item.getmPrice().get(position).getAttributeId());
                        if (qrts != -1) {
                            holder.binding.txtSubscription.setCompoundDrawablesWithIntrinsicBounds(R.drawable.ic_subscription_white_rounded_selected, 0, 0, 0);
                        } else {
                            holder.binding.txtSubscription.setCompoundDrawablesWithIntrinsicBounds(R.drawable.ic_subscription_white_rounded, 0, 0, 0);
                        }
                    } else {
                        holder.binding.txtSubscription.setVisibility(View.GONE);
                    }
                }
                @Override
                public void onNothingSelected(AdapterView<?> parent) {
                }
            });
        }
    }

    @Override
    public int getItemCount() {
        return mCatlist.size();
    }
}