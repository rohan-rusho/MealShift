package com.ibmplus.arcnradio;

import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;
import androidx.appcompat.widget.AppCompatButton;

import android.view.View;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;
import android.content.Intent;
import android.content.ClipboardManager;
import android.content.ClipData;
import android.content.Context;
import java.text.SimpleDateFormat;
import java.text.ParseException;
import java.util.Date;
import java.util.Locale;

public class MainActivity extends AppCompatActivity {

    private EditText editTextUsual, editTextToday;
    private AppCompatButton btnCalculate, btnCopy, btnShare, btnReset;
    private CardView resultCard;
    private TextView textResult;
    private String resultText = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        editTextUsual = findViewById(R.id.editTextUsual);
        editTextToday = findViewById(R.id.editTextToday);
        btnCalculate = findViewById(R.id.btnCalculate);
        btnCopy = findViewById(R.id.btnCopy);
        btnShare = findViewById(R.id.btnShare);
        btnReset = findViewById(R.id.btnReset);
        resultCard = findViewById(R.id.resultCard);
        textResult = findViewById(R.id.textResult);

        resultCard.setVisibility(View.VISIBLE);
        textResult.setText("Result will appear here.");
        btnCopy.setVisibility(View.GONE);
        btnShare.setVisibility(View.GONE);

        btnCalculate.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                calculateMealShift();
            }
        });

        btnCopy.setOnClickListener(v -> copyResult());
        btnShare.setOnClickListener(v -> shareResult());
        btnReset.setOnClickListener(v -> resetFields());
    }

    private void calculateMealShift() {
        String usualStr = editTextUsual.getText().toString().trim();
        String todayStr = editTextToday.getText().toString().trim();

        if (usualStr.isEmpty() || todayStr.isEmpty()) {
            Toast.makeText(this, "Enter both usual and today meal times.", Toast.LENGTH_SHORT).show();
            return;
        }

        SimpleDateFormat sdf = new SimpleDateFormat("HH:mm", Locale.US);
        try {
            Date usual = sdf.parse(usualStr);
            Date today = sdf.parse(todayStr);

            if (usual == null || today == null) throw new ParseException("", 0);

            long shift = today.getTime() - usual.getTime();
            // Wrap around midnight
            if (shift > 12 * 60 * 60 * 1000) {
                shift -= 24 * 60 * 60 * 1000;
            }
            if (shift < -12 * 60 * 60 * 1000) {
                shift += 24 * 60 * 60 * 1000;
            }
            long shiftMinutes = shift / (60 * 1000);

            if (shiftMinutes == 0) {
                resultText = "No shift—meal eaten at usual time.";
            } else if (shiftMinutes > 0) {
                resultText = "Meal shift: +" + shiftMinutes + " minute" + (shiftMinutes == 1 ? "" : "s") + " (later)";
            } else {
                resultText = "Meal shift: " + shiftMinutes + " minute" + (shiftMinutes == -1 ? "" : "s") + " (earlier)";
            }
            textResult.setText(resultText);
            btnCopy.setVisibility(View.VISIBLE);
            btnShare.setVisibility(View.VISIBLE);

        } catch (ParseException e) {
            Toast.makeText(this, "Use HH:mm format (e.g., 12:30).", Toast.LENGTH_SHORT).show();
            resultText = "Invalid time format. Use HH:mm";
            textResult.setText(resultText);
            btnCopy.setVisibility(View.GONE);
            btnShare.setVisibility(View.GONE);
        }
    }

    private void copyResult() {
        if (resultText.isEmpty()) return;
        ClipboardManager clipboard = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
        ClipData clip = ClipData.newPlainText("MealShift Result", resultText);
        clipboard.setPrimaryClip(clip);
        Toast.makeText(this, "Copied!", Toast.LENGTH_SHORT).show();
    }

    private void shareResult() {
        if (resultText.isEmpty()) return;
        Intent shareIntent = new Intent(Intent.ACTION_SEND);
        shareIntent.setType("text/plain");
        shareIntent.putExtra(Intent.EXTRA_TEXT, resultText);
        startActivity(Intent.createChooser(shareIntent, "Share Result"));
    }

    private void resetFields() {
        editTextUsual.setText("");
        editTextToday.setText("");
        resultText = "";
        textResult.setText("Result will appear here.");
        btnCopy.setVisibility(View.GONE);
        btnShare.setVisibility(View.GONE);
    }
}