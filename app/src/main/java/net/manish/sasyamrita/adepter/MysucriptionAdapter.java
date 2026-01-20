package net.manish.sasyamrita.adepter;

import static net.manish.sasyamrita.utility.SessionManager.layoutdirectio;

import android.content.Context;
import android.os.Build;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.recyclerview.widget.RecyclerView;

import net.manish.sasyamrita.R;
import net.manish.sasyamrita.model.OrderHistoryItem;
import net.manish.sasyamrita.utility.SessionManager;
import net.manish.sasyamrita.databinding.ItemSubOrderhistryBinding;

import java.util.List;

public class MysucriptionAdapter extends RecyclerView.Adapter<MysucriptionAdapter.MyViewHolder> {

    private List<OrderHistoryItem> mCatlist;
    private RecyclerTouchListener listener;
    SessionManager sessionManager;

    public interface RecyclerTouchListener {
        public void onClickOrderItem(OrderHistoryItem item, int position);
    }

    public class MyViewHolder extends RecyclerView.ViewHolder {
        ItemSubOrderhistryBinding binding;

        public MyViewHolder(ItemSubOrderhistryBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }
    }

    public MysucriptionAdapter(Context mContext, List<OrderHistoryItem> mCatlist, final RecyclerTouchListener listener) {
        this.mCatlist = mCatlist;
        this.listener = listener;
        sessionManager = new SessionManager(mContext);
    }

    @Override
    public MyViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        ItemSubOrderhistryBinding binding = ItemSubOrderhistryBinding.inflate(LayoutInflater.from(parent.getContext()), parent, false);
        if(sessionManager.getBooleanData(layoutdirectio)){
            binding.getRoot().setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        }
        return new MyViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(final MyViewHolder holder, int position) {
        OrderHistoryItem item = mCatlist.get(position);
        holder.binding.txtOrderid.setText(holder.binding.txtOrderid.getContext().getString(R.string.orderid) +" "+ item.getId());
        holder.binding.txtStatus.setText(item.getStatus() + "");
        holder.binding.txtDname.setText(item.getDeliveryName() + "");
        holder.binding.txtDate.setText(item.getDate() + "");
        holder.binding.txtTotal.setText(sessionManager.getStringData(SessionManager.currency) + item.getTotal());
        holder.binding.lvlItemclick.setOnClickListener(v -> listener.onClickOrderItem(item, position));
    }

    @Override
    public int getItemCount() {
        return mCatlist.size();
    }
}