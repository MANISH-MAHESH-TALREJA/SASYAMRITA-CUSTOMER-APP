package net.manish.sasyamrita.adepter;

import static net.manish.sasyamrita.utility.SessionManager.layoutdirectio;

import android.content.Context;
import android.os.Build;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import net.manish.sasyamrita.R;
import net.manish.sasyamrita.model.ProductdataItem;
import net.manish.sasyamrita.retrofit.APIClient;
import net.manish.sasyamrita.utility.SessionManager;

import java.util.ArrayList;

public class FreashStockAdapter extends RecyclerView.Adapter<FreashStockAdapter.MyViewHolder> {
    private Context mContext;
    private ArrayList<ProductdataItem> mCatlist;
    private RecyclerTouchListener listener;
    private String typeview;
    SessionManager sessionManager;
    public interface RecyclerTouchListener {
        public void onClickFreashStockItem(ProductdataItem item, int position);
    }

    public class MyViewHolder extends RecyclerView.ViewHolder {
        public TextView title;
        public ImageView thumbnail;
        public LinearLayout lvlclick;

        public MyViewHolder(View view) {
            super(view);
            title = (TextView) view.findViewById(R.id.txt_title);
            thumbnail = view.findViewById(R.id.imageView);
            lvlclick = view.findViewById(R.id.lvl_itemclick);

        }
    }

    public FreashStockAdapter(Context mContext, ArrayList<ProductdataItem> mCatlist, final RecyclerTouchListener listener, String viewtype) {
        this.mContext = mContext;
        this.mCatlist = mCatlist;
        this.listener = listener;
        this.typeview = viewtype;
        sessionManager =new SessionManager(mContext);
    }

    @Override
    public MyViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        View itemView;
        if (typeview.equalsIgnoreCase("viewall")) {
            itemView = LayoutInflater.from(parent.getContext())
                    .inflate(R.layout.item_freshstock, parent, false);
        } else {
            itemView = LayoutInflater.from(parent.getContext())
                    .inflate(R.layout.item_freshstock, parent, false);
        }
        if(sessionManager.getBooleanData(layoutdirectio)){
            
                itemView.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        }

        return new MyViewHolder(itemView);
    }

    @Override
    public void onBindViewHolder(final MyViewHolder holder, int position) {

        ProductdataItem category = mCatlist.get(position);
        holder.title.setText(category.getProductTitle()+ "");
        Glide.with(mContext).load(APIClient.baseUrl + "/" + category.getProductImg()).thumbnail(Glide.with(mContext).load(R.drawable.ezgifresize)).into(holder.thumbnail);
        holder.lvlclick.setOnClickListener(v -> listener.onClickFreashStockItem(category, position));
    }

    @Override
    public int getItemCount() {
        return mCatlist.size();

    }
}