package website.livingRoom.soliCatering.utile;


import android.content.Context;
import android.content.res.Resources;
import android.graphics.Color;
import android.view.View;
import android.widget.ImageView;

import java.util.Locale;

import androidx.cardview.widget.CardView;
import androidx.constraintlayout.utils.widget.MockView;
import androidx.navigation.Navigation;

import com.squareup.picasso.Callback;

import website.livingRoom.soliCatering.BuildConfig;
import website.livingRoom.soliCatering.R;


public abstract class Helper {

    //RETURN ID RESOURCE FROM CONTEXT


    public static void fixWidth(MockView mockView){
        //FIX WIDTH OF CARD TO WIDTH OF SCREEN
        int width = getResources().getDisplayMetrics().widthPixels;
        mockView.setMinimumWidth(width);
    }

    public static void blockItem(int colorId, boolean clickable, View itemView, CardView cardView){
        //MAKE ITEM GRIS AND POINT GREEN
        itemView.setClickable(clickable);
        cardView.setCardBackgroundColor(getColor(colorId));
    }

    public static int getColor(int colorId) {
        return getResources().getColor(colorId);
    }

    /*PRICE WITH TWO DECIMALS AND THE CURRENCY: "30.00 CHF" (IT WAS "30.0 CHF")*/
    public static String formatPrix(float prix) {
        return String.format(Locale.ROOT, "%.2f %s", prix, getString(R.string.text_devise));
    }

    public static String getString(int idStringResource){
        return getResources().getString(idStringResource);
    }

    public static void bindPicassoImage( String  imageName, ImageView imageView) {
        //A RECYCLED VIEW MAY STILL WAIT FOR THE PICTURE OF ANOTHER ITEM
        AppPicasso.getInstance().cancelRequest(imageView);

        //NO IMAGE SERVER CONFIGURED (soli.imageBaseUrl IN local.properties) OR NO PICTURE NAME:
        //SHOW THE PLACEHOLDER AT ONCE INSTEAD OF WAITING FOR A NETWORK TIMEOUT
        if (BuildConfig.IMAGE_BASE_URL.isEmpty() || imageName == null || imageName.trim().isEmpty()) {
            showImagePlaceholder(imageView);
            return;
        }

        showImagePlaceholder(imageView);
        AppPicasso.getInstance().load(BuildConfig.IMAGE_BASE_URL + imageName).noPlaceholder().into(imageView, new Callback() {
            @Override
            public void onSuccess() {
                //REAL PICTURE: FILL THE VIEW
                imageView.setScaleType(ImageView.ScaleType.CENTER_CROP);
                imageView.setBackgroundColor(Color.TRANSPARENT);
            }

            @Override
            public void onError(Exception e) {
                //SERVER NOT REACHABLE OR PICTURE MISSING: KEEP THE PLACEHOLDER
                showImagePlaceholder(imageView);
            }
        });
    }

    //PLACEHOLDER: THE APP LOGO (xxxhdpi COPY, SO IT STAYS SMALL), NOT CROPPED, ON A LIGHT BACKGROUND
    private static void showImagePlaceholder(ImageView imageView) {
        imageView.setScaleType(ImageView.ScaleType.CENTER_INSIDE);
        imageView.setBackgroundColor(getColor(R.color.grey_100));
        imageView.setImageResource(R.drawable.placeholder_logo);
    }


    public static Context getContext() {
        return SoliCateringApplication.getContext();
    }
    public static Resources getResources(){
        return SoliCateringApplication.getResource();
    }

    public static void naviguer(int actionId) {
        Navigation.findNavController( SoliCateringApplication.getActivity(),R.id.nav_host_fragment_activity_main).navigate(actionId);
    }

}
