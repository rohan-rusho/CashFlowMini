package com.manipathak.ManiPathak;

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
import java.text.DecimalFormat;

public class MainActivity extends AppCompatActivity {

    private EditText editTextInflow, editTextOutflow;
    private AppCompatButton btnCalculate, btnCopy, btnShare, btnReset;
    private CardView resultCard;
    private TextView textCashFlowResult;
    private String resultText = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        editTextInflow = findViewById(R.id.editTextInflow);
        editTextOutflow = findViewById(R.id.editTextOutflow);
        btnCalculate = findViewById(R.id.btnCalculateCashFlow);
        btnCopy = findViewById(R.id.btnCopyCashFlow);
        btnShare = findViewById(R.id.btnShareCashFlow);
        btnReset = findViewById(R.id.btnResetCashFlow);
        resultCard = findViewById(R.id.resultCardCashFlowMini);
        textCashFlowResult = findViewById(R.id.textCashFlowResult);

        resultCard.setVisibility(View.VISIBLE);
        textCashFlowResult.setText("Net cash flow will appear here.");
        btnCopy.setVisibility(View.GONE);
        btnShare.setVisibility(View.GONE);

        btnCalculate.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                calculateCashFlow();
            }
        });

        btnCopy.setOnClickListener(v -> copyResult());
        btnShare.setOnClickListener(v -> shareResult());
        btnReset.setOnClickListener(v -> resetFields());
    }

    private void calculateCashFlow() {
        String inflowStr = editTextInflow.getText().toString().trim();
        String outflowStr = editTextOutflow.getText().toString().trim();

        if (inflowStr.isEmpty() || outflowStr.isEmpty()) {
            Toast.makeText(this, "Enter both inflow and outflow values.", Toast.LENGTH_SHORT).show();
            return;
        }

        double inflow, outflow;
        try {
            inflow = Double.parseDouble(inflowStr.replaceAll("[^0-9.\\-]", ""));
            outflow = Double.parseDouble(outflowStr.replaceAll("[^0-9.\\-]", ""));
        } catch (Exception e) {
            Toast.makeText(this, "Enter valid numeric values.", Toast.LENGTH_SHORT).show();
            return;
        }

        double netCashFlow = inflow - outflow;
        String status;
        if (netCashFlow > 0) {
            status = "Surplus";
        } else if (netCashFlow < 0) {
            status = "Deficit";
        } else {
            status = "Balanced";
        }

        DecimalFormat df = new DecimalFormat("#.######");
        resultText = "Net Cash Flow: " + df.format(netCashFlow)
                + "\nStatus: " + status;

        textCashFlowResult.setText(resultText);
        btnCopy.setVisibility(View.VISIBLE);
        btnShare.setVisibility(View.VISIBLE);
    }

    private void copyResult() {
        if (resultText.isEmpty()) return;
        ClipboardManager clipboard = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
        ClipData clip = ClipData.newPlainText("CashFlowMini Result", resultText);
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
        editTextInflow.setText("");
        editTextOutflow.setText("");
        resultText = "";
        textCashFlowResult.setText("Net cash flow will appear here.");
        btnCopy.setVisibility(View.GONE);
        btnShare.setVisibility(View.GONE);
    }
}