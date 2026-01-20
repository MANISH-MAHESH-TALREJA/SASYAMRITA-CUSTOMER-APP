
package net.manish.sasyamrita.model;

import android.os.Parcel;
import android.os.Parcelable;

import com.google.gson.annotations.Expose;
import com.google.gson.annotations.SerializedName;

@SuppressWarnings("unused")
public class Price implements Parcelable{

    @SerializedName("attribute_id")
    @Expose
    private String attributeId;
    @SerializedName("product_price")
    @Expose
    private String productPrice;
    @SerializedName("product_sprice")
    @Expose
    private String productSprice;
    @SerializedName("product_type")
    @Expose
    private String productType;
    @SerializedName("product_discount")
    @Expose
    private String productDiscount;
    @SerializedName("Product_Out_Stock")
    @Expose
    private String productOutStock;
    @SerializedName("sub_required")
    @Expose
    private String subRequired;

    protected Price(Parcel in) {
        attributeId = in.readString();
        productPrice = in.readString();
        productSprice = in.readString();
        productType = in.readString();
        productDiscount = in.readString();
        productOutStock = in.readString();
        subRequired = in.readString();
    }

    public static final Creator<Price> CREATOR = new Creator<Price>() {
        @Override
        public Price createFromParcel(Parcel in) {
            return new Price(in);
        }

        @Override
        public Price[] newArray(int size) {
            return new Price[size];
        }
    };

    public String getAttributeId() {
        return attributeId;
    }

    public void setAttributeId(String attributeId) {
        this.attributeId = attributeId;
    }

    public String getProductPrice() {
        return productPrice;
    }

    public void setProductPrice(String productPrice) {
        this.productPrice = productPrice;
    }

    public String getProductSprice() {
        return productSprice;
    }

    public void setProductSprice(String productSprice) {
        this.productSprice = productSprice;
    }

    public String getProductType() {
        return productType;
    }

    public void setProductType(String productType) {
        this.productType = productType;
    }

    public String getProductDiscount() {
        return productDiscount;
    }

    public void setProductDiscount(String productDiscount) {
        this.productDiscount = productDiscount;
    }

    public String getProductOutStock() {
        return productOutStock;
    }

    public void setProductOutStock(String productOutStock) {
        this.productOutStock = productOutStock;
    }

    public String getSubRequired() {
        return subRequired;
    }

    public void setSubRequired(String subRequired) {
        this.subRequired = subRequired;
    }

    @Override
    public int describeContents() {
        return 0;
    }

    @Override
    public void writeToParcel(Parcel dest, int flags) {
        dest.writeString(attributeId);
        dest.writeString(productPrice);
        dest.writeString(productSprice);
        dest.writeString(productType);
        dest.writeString(productDiscount);
        dest.writeString(productOutStock);
        dest.writeString(subRequired);
    }
}