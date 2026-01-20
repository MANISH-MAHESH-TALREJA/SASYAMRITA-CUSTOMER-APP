package net.manish.sasyamrita.ui;

import static net.manish.sasyamrita.utility.SessionManager.policy;

import android.os.Build;
import android.os.Bundle;
import android.text.Html;
import android.view.View;
import android.widget.TextView;

import net.manish.sasyamrita.R;
import net.manish.sasyamrita.utility.SessionManager;
import net.manish.sasyamrita.databinding.ActivityPrivacyBinding;

public class PrivacyActivity extends RootActivity {
    private ActivityPrivacyBinding binding;
    SessionManager sessionManager;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityPrivacyBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        sessionManager = new SessionManager(this);

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
            binding.txtData.setText(Html.fromHtml(sessionManager.getStringData(policy), Html.FROM_HTML_MODE_COMPACT));
        } else {
            binding.txtData.setText(Html.fromHtml(sessionManager.getStringData(policy)));
        }

        binding.imgBack.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });
    }
}