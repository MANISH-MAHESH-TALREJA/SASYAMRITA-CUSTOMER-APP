package net.manish.sasyamrita.ui;

import static net.manish.sasyamrita.utility.SessionManager.language;
import static net.manish.sasyamrita.utility.SessionManager.layoutdirectio;

import android.content.res.Configuration;
import android.content.res.Resources;
import android.os.Build;
import android.os.Bundle;
import android.util.DisplayMetrics;
import android.util.Log;
import android.view.View;

import androidx.appcompat.app.AppCompatActivity;

import net.manish.sasyamrita.utility.SessionManager;

import java.util.Locale;

public class RootActivity extends AppCompatActivity {

    SessionManager sessionManager;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        sessionManager=new SessionManager(this);


        if(sessionManager.getStringData(language)==null){
            sessionManager.setStringData(language,"en");
        }


        if(sessionManager.getStringData(language).equalsIgnoreCase("ar")){
            setApplicationlanguage("ar");
        }else {
            setApplicationlanguage(sessionManager.getStringData(language));

        }



    }
    public void setApplicationlanguage(String language) {
        try {
            Resources res = getResources();
            DisplayMetrics dm = res.getDisplayMetrics();
            Configuration conf = res.getConfiguration();
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.JELLY_BEAN_MR1) {
                conf.setLocale(new Locale(language)); // API 17+ only.
            } else {
                conf.locale = new Locale(language);
            }
            res.updateConfiguration(conf, dm);
        }catch (Exception e){
            Log.e("Error for RTL ","-->"+e.getMessage());
        }

    }

    @Override
    protected void onStart() {
        super.onStart();


    }

}