package net.manish.sasyamrita.ui;

import static net.manish.sasyamrita.utility.SessionManager.contact;

import android.os.Build;
import android.os.Bundle;
import android.text.Html;
import android.view.View;
import android.widget.TextView;

import net.manish.sasyamrita.R;
import net.manish.sasyamrita.utility.SessionManager;

import net.manish.sasyamrita.databinding.ActivitySupportBinding;

public class SupportActivity extends RootActivity {
    private ActivitySupportBinding binding;
    SessionManager sessionManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivitySupportBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        sessionManager = new SessionManager(this);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
            binding.txtData.setText(Html.fromHtml(sessionManager.getStringData(contact), Html.FROM_HTML_MODE_COMPACT));
        } else {
            binding.txtData.setText(Html.fromHtml(sessionManager.getStringData(contact)));
        }

        binding.imgBack.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });
    }
}