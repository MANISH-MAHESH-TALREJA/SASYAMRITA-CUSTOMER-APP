package net.manish.sasyamrita.adepter;

import static net.manish.sasyamrita.utility.SessionManager.coupon;
import static net.manish.sasyamrita.utility.SessionManager.layoutdirectio;

import android.content.Context;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.appcompat.app.AlertDialog;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import net.manish.sasyamrita.R;
import net.manish.sasyamrita.databinding.ItemCartregularBinding;
import net.manish.sasyamrita.model.ProductdataItem;
import net.manish.sasyamrita.retrofit.APIClient;
import net.manish.sasyamrita.ui.CartActivity;
import net.manish.sasyamrita.utility.MyDatabase;
import net.manish.sasyamrita.utility.SessionManager;

import java.text.DecimalFormat;
import java.util.List;

public class CartRegulerAdapter extends RecyclerView.Adapter<CartRegulerAdapter.MyViewHolder> {
    private Context mContext;
    private List<ProductdataItem> mCatlist;
    SessionManager sessionManager;
    MyDatabase myDatabase;

    public interface RecyclerTouchListener {
        public void onClickCategoryItem(String item, int position);
    }

    public class MyViewHolder extends RecyclerView.ViewHolder {
        ItemCartregularBinding binding;

        public MyViewHolder(ItemCartregularBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }
    }

    public CartRegulerAdapter(Context mContext, List<ProductdataItem> mCatlist) {
        this.mContext = mContext;
        this.mCatlist = mCatlist;
        sessionManager = new SessionManager(mContext);
        myDatabase = new MyDatabase(mContext);
    }

    @Override
    public MyViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        ItemCartregularBinding binding = ItemCartregularBinding.inflate(LayoutInflater.from(parent.getContext()), parent, false);
        if(sessionManager.getBooleanData(layoutdirectio)){
            binding.getRoot().setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        }
        return new MyViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(final MyViewHolder holder, int position) {
        ProductdataItem item = mCatlist.get(position);
        holder.binding.txtTitle.setText("" + item.getProductTitle());
        holder.binding.txtPack.setText("" + item.getProductVariation());
        Glide.with(mContext).load(APIClient.baseUrl + "/" + item.getProductImg()).into(holder.binding.imageView);

        if (Double.parseDouble(item.getProductDiscount()) != 0) {
            Double price = Double.parseDouble(item.getProductRegularprice()) * Double.parseDouble(item.getProductDiscount()) / 100;
            price = Double.parseDouble(item.getProductRegularprice()) - price;
            holder.binding.txtPrice.setText(sessionManager.getStringData(SessionManager.currency) + new DecimalFormat("##.##").format(price));
            holder.binding.txtPriced.setText(sessionManager.getStringData(SessionManager.currency) + item.getProductRegularprice());
            holder.binding.txtPriced.setVisibility(View.VISIBLE);
        } else {
            holder.binding.txtPrice.setText(sessionManager.getStringData(SessionManager.currency) + item.getProductRegularprice());
            holder.binding.txtPriced.setVisibility(View.GONE);
        }

        addCardData(holder.binding.lvlCart, item, mContext);

        holder.binding.imgRemove.setOnClickListener(v -> {
            AlertDialog myDelete = new AlertDialog.Builder(mContext)
                    .setTitle(mContext.getResources().getString(R.string.delete))
                    .setMessage(mContext.getResources().getString(R.string.deletems))
                    .setIcon(R.drawable.ic_delete)
                    .setPositiveButton(R.string.delete, (dialog, whichButton) -> {
                        Log.d("sdj", "" + whichButton);
                        dialog.dismiss();
                        myDatabase.deleteRData(item.getAtributid());
                        mCatlist.remove(item);
                        notifyDataSetChanged();
                        CartActivity.getInstance().updatecard();
                    })
                    .setNegativeButton(mContext.getResources().getString(R.string.cancel), (dialog, which) -> {
                        Log.d("sdj", "" + which);
                        dialog.dismiss();
                    })
                    .create();
            myDelete.show();
        });
        holder.binding.lvlItemclick.setOnClickListener(v -> {
        });
    }

    @Override
    public int getItemCount() {
        return mCatlist.size();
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
            sessionManager.setIntData(coupon, 0);
            count[0] = count[0] - 1;
            if (count[0] <= 0) {
                myDatabase.deleteRData(datum.getAtributid());
                mCatlist.remove(datum);
                notifyDataSetChanged();
                CartActivity.getInstance().updatecard();
            } else {
                txtcount.setVisibility(View.VISIBLE);
                txtcount.setText("" + count[0]);
                datum.setProductQty(String.valueOf(count[0]));
                myDatabase.insertData(datum);
            }
            CartActivity.getInstance().updatecard();
        });

        imgPlus.setOnClickListener(v -> {
            count[0] = Integer.parseInt(txtcount.getText().toString());
            count[0] = count[0] + 1;
            datum.setProductQty(String.valueOf(count[0]));
            if (myDatabase.insertData(datum)) {
                txtcount.setText("" + count[0]);
                CartActivity.getInstance().updatecard();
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
                CartActivity.getInstance().updatecard();
            }
        });
        lnrView.addView(view);
    }
}