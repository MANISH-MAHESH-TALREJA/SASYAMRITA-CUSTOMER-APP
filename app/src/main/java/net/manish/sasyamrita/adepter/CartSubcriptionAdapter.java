package net.manish.sasyamrita.adepter;

import static net.manish.sasyamrita.utility.SessionManager.coupon;
import static net.manish.sasyamrita.utility.SessionManager.layoutdirectio;

import android.content.Context;
import android.content.Intent;
import android.os.Build;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.appcompat.app.AlertDialog;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import net.manish.sasyamrita.R;
import net.manish.sasyamrita.model.ProductdataItem;
import net.manish.sasyamrita.retrofit.APIClient;
import net.manish.sasyamrita.ui.CartActivity;
import net.manish.sasyamrita.ui.CreateSubscriptionActivity;
import net.manish.sasyamrita.utility.MyDatabase;
import net.manish.sasyamrita.utility.SessionManager;

import java.text.DecimalFormat;
import java.util.List;

import net.manish.sasyamrita.databinding.ItemCartsubcriptionBinding;

public class CartSubcriptionAdapter extends RecyclerView.Adapter<CartSubcriptionAdapter.MyViewHolder> {
    private Context mContext;
    private List<ProductdataItem> mCatlist;
    MyDatabase myDatabase;
    SessionManager sessionManager;

    public interface RecyclerTouchListener {
        public void onClickCategoryItem(String item, int position);
    }

    public class MyViewHolder extends RecyclerView.ViewHolder {
        // Removed @BindView fields
        // All view fields replaced by binding
        ItemCartsubcriptionBinding binding;

        public MyViewHolder(ItemCartsubcriptionBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }
    }

    public CartSubcriptionAdapter(Context mContext, List<ProductdataItem> mCatlist) {
        this.mContext = mContext;
        this.mCatlist = mCatlist;
        myDatabase = new MyDatabase(mContext);
        sessionManager = new SessionManager(mContext);
    }

    @Override
    public MyViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        ItemCartsubcriptionBinding binding = ItemCartsubcriptionBinding.inflate(LayoutInflater.from(parent.getContext()), parent, false);
        if(sessionManager.getBooleanData(layoutdirectio)){
            binding.getRoot().setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        }
        return new MyViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(final MyViewHolder holder, int position) {
        ProductdataItem item = mCatlist.get(position);
        holder.binding.txtTitle.setText("" + item.getProductTitle());
        holder.binding.txtPrice.setText(sessionManager.getStringData(SessionManager.currency) + item.getProductSubscribeprice() + " x " + item.getProductQty());
        holder.binding.txtPack.setText("" + item.getProductVariation());
        holder.binding.txtDate.setText("Starting on " + item.getSdate());
        holder.binding.txtTime.setText("Starting time on " + item.getStime());
        Glide.with(mContext).load(APIClient.baseUrl + "/" + item.getProductImg()).into(holder.binding.imageView);
        double temp = Double.parseDouble(item.getProductSubscribeprice()) * Integer.parseInt(item.getProductQty());
        temp = temp * Integer.parseInt(item.getTdeliverydigit());
        holder.binding.txtTotalp.setText(sessionManager.getStringData(SessionManager.currency) + new DecimalFormat("##.##").format(temp));
        holder.binding.txtTdelivary.setText("" + item.getTdelivery());
        
        holder.binding.imgRemove.setOnClickListener(v -> {
            AlertDialog myDelete = new AlertDialog.Builder(mContext)
                    .setTitle(mContext.getResources().getString(R.string.delete))
                    .setMessage(mContext.getResources().getString(R.string.deletems))
                    .setIcon(R.drawable.ic_delete)
                    .setPositiveButton(mContext.getResources().getString(R.string.delete), (dialog, whichButton) -> {
                        Log.d("sdj", "" + whichButton);
                        dialog.dismiss();
                        myDatabase.deleteRDataS(item.getProductId());
                        sessionManager.setIntData(coupon, 0);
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
        
        holder.binding.txtDate.setOnClickListener(v -> {
            mContext.startActivity(new Intent(mContext, CreateSubscriptionActivity.class).putExtra("myclass", item));
        });
    }

    @Override
    public int getItemCount() {
        return mCatlist.size();
    }
}