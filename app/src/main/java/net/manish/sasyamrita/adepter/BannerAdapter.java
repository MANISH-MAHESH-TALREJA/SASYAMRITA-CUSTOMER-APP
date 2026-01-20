package net.manish.sasyamrita.adepter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import net.manish.sasyamrita.R;
import net.manish.sasyamrita.model.BannerItem;
import net.manish.sasyamrita.retrofit.APIClient;
import net.manish.sasyamrita.databinding.AdapterBannerItemBinding;

import java.util.List;

public class BannerAdapter extends RecyclerView.Adapter<BannerAdapter.BannerHolder> {
    private Context context;
    private List<BannerItem> mBanner;
    private RecyclerTouchListener listener;

    public BannerAdapter(Context context, List<BannerItem> mBanner,RecyclerTouchListener listener) {
        this.context = context;
        this.mBanner = mBanner;
        this.listener = listener;
    }
    public interface RecyclerTouchListener {
        public void onClickBannerItem(BannerItem item, int position);
    }

    @NonNull
    @Override
    public BannerHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        AdapterBannerItemBinding binding = AdapterBannerItemBinding.inflate(LayoutInflater.from(context), parent, false);
        return new BannerHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull BannerHolder holder, int position) {
        Glide.with(context).load(APIClient.baseUrl + "/" + mBanner.get(position).getImg()).thumbnail(Glide.with(context).load(R.drawable.ezgifresize)).centerCrop().into(holder.binding.imgBanner);
        holder.binding.imgBanner.setOnClickListener(v -> {
            if(!mBanner.get(position).getCatId().equalsIgnoreCase("0")){
                listener.onClickBannerItem(mBanner.get(position),position);
            }
        });
    }

    @Override
    public int getItemCount() {
        return mBanner.size();
    }

    public class BannerHolder extends RecyclerView.ViewHolder {
        AdapterBannerItemBinding binding;

        public BannerHolder(@NonNull AdapterBannerItemBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }
    }
}