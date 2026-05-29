package com.example.doodledraw;

import android.content.ContentValues;
import android.graphics.Bitmap;
import android.graphics.Color;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Environment;
import android.provider.MediaStore;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.SeekBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.io.OutputStream;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class MainActivity extends AppCompatActivity {

    private DrawingCanvas drawingCanvas;
    private LinearLayout placeholderLayout;
    private SeekBar seekBrushSize;
    private TextView txtBrushValue;

    private ImageButton btnUndo, btnRedo, btnSave, btnEraser;
    private Button btnClearCanvas;

    private View colorBlack, colorRed, colorOrange, colorYellow, colorGreen,
            colorCyan, colorPurple, colorPink, colorWhite, colorGray;

    // Only this is needed from brush preview
    private View brushPreviewDot;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        initViews();
        setupBrushSize();
        setupButtons();
        setupColors();
        setupPlaceholder();

        // Default selected color = BLACK
        selectColor(colorBlack, "#151427");
    }

    private void initViews() {
        drawingCanvas = findViewById(R.id.drawingView);
        placeholderLayout = findViewById(R.id.placeholderLayout);
        seekBrushSize = findViewById(R.id.seekBrushSize);
        txtBrushValue = findViewById(R.id.tvBrushSize);

        btnUndo = findViewById(R.id.btnUndo);
        btnRedo = findViewById(R.id.btnRedo);
        btnSave = findViewById(R.id.btnSave);
        btnEraser = findViewById(R.id.btnEraser);
        btnClearCanvas = findViewById(R.id.btnClear);

        colorBlack = findViewById(R.id.colorBlack);
        colorRed = findViewById(R.id.colorRed);
        colorOrange = findViewById(R.id.colorOrange);
        colorYellow = findViewById(R.id.colorYellow);
        colorGreen = findViewById(R.id.colorGreen);
        colorCyan = findViewById(R.id.colorCyan);
        colorPurple = findViewById(R.id.colorPurple);
        colorPink = findViewById(R.id.colorPink);
        colorWhite = findViewById(R.id.colorWhite);
        colorGray = findViewById(R.id.colorGray);

        brushPreviewDot = findViewById(R.id.brushPreviewDot);
    }

    private void setupBrushSize() {
        seekBrushSize.setMax(25);
        seekBrushSize.setProgress(8);
        drawingCanvas.setBrushSize(8f);
        txtBrushValue.setText("8");

        // Initial brush preview dot size
        updateBrushPreview(8);

        seekBrushSize.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                int size = Math.max(progress, 1); // minimum 1
                drawingCanvas.setBrushSize(size);
                txtBrushValue.setText(String.valueOf(size));
                updateBrushPreview(size);
            }

            @Override
            public void onStartTrackingTouch(SeekBar seekBar) {}

            @Override
            public void onStopTrackingTouch(SeekBar seekBar) {}
        });
    }

    private void setupButtons() {
        btnUndo.setOnClickListener(v -> drawingCanvas.undo());

        btnRedo.setOnClickListener(v -> drawingCanvas.redo());

        btnEraser.setOnClickListener(v -> {
            drawingCanvas.useEraser();

            // Remove color selection highlight when eraser is selected
            clearAllColorSelections();

            // Make brush preview dot white for eraser
            if (brushPreviewDot != null && brushPreviewDot.getBackground() != null) {
                brushPreviewDot.getBackground().setTint(Color.WHITE);
            }

            Toast.makeText(MainActivity.this, "Eraser selected", Toast.LENGTH_SHORT).show();
        });

        btnClearCanvas.setOnClickListener(v -> {
            drawingCanvas.clearCanvas();
            placeholderLayout.setVisibility(View.VISIBLE);
            Toast.makeText(MainActivity.this, "Canvas cleared", Toast.LENGTH_SHORT).show();
        });

        btnSave.setOnClickListener(v -> saveDrawingToGallery());
    }

    private void setupColors() {
        colorBlack.setOnClickListener(v -> selectColor(colorBlack, "#151427"));
        colorRed.setOnClickListener(v -> selectColor(colorRed, "#E94862"));
        colorOrange.setOnClickListener(v -> selectColor(colorOrange, "#FF7B14"));
        colorYellow.setOnClickListener(v -> selectColor(colorYellow, "#F7CF16"));
        colorGreen.setOnClickListener(v -> selectColor(colorGreen, "#4ED57A"));
        colorCyan.setOnClickListener(v -> selectColor(colorCyan, "#31C3DC"));
        colorPurple.setOnClickListener(v -> selectColor(colorPurple, "#7B84F0"));
        colorPink.setOnClickListener(v -> selectColor(colorPink, "#E76AB6"));
        colorWhite.setOnClickListener(v -> selectColor(colorWhite, "#F4F1EC"));
        colorGray.setOnClickListener(v -> selectColor(colorGray, "#8090A8"));
    }

    private void selectColor(View selectedView, String colorHex) {
        int selectedColor = Color.parseColor(colorHex);

        drawingCanvas.setColor(selectedColor);
        selectColorView(selectedView);

        // Update brush preview dot color while keeping circular shape
        if (brushPreviewDot != null && brushPreviewDot.getBackground() != null) {
            brushPreviewDot.getBackground().setTint(selectedColor);
        }
    }

    private void selectColorView(View selectedView) {
        clearAllColorSelections();
        selectedView.setSelected(true);
    }

    private void clearAllColorSelections() {
        colorBlack.setSelected(false);
        colorRed.setSelected(false);
        colorOrange.setSelected(false);
        colorYellow.setSelected(false);
        colorGreen.setSelected(false);
        colorCyan.setSelected(false);
        colorPurple.setSelected(false);
        colorPink.setSelected(false);
        colorWhite.setSelected(false);
        colorGray.setSelected(false);
    }

    private void updateBrushPreview(int size) {
        if (brushPreviewDot == null) return;

        // Keep dot inside 44dp preview circle nicely
        int previewDp = Math.max(6, Math.min(size + 4, 28));

        ViewGroup.LayoutParams params = brushPreviewDot.getLayoutParams();
        params.width = dpToPx(previewDp);
        params.height = dpToPx(previewDp);
        brushPreviewDot.setLayoutParams(params);
    }

    private int dpToPx(int dp) {
        return Math.round(dp * getResources().getDisplayMetrics().density);
    }

    private void setupPlaceholder() {
        drawingCanvas.setOnDrawListener(() -> placeholderLayout.setVisibility(View.GONE));
    }

    private void saveDrawingToGallery() {
        if (!drawingCanvas.hasDrawing()) {
            Toast.makeText(this, "Draw something first!", Toast.LENGTH_SHORT).show();
            return;
        }

        Bitmap bitmap = drawingCanvas.exportToBitmap();

        String fileName = "DoodleDraw_" +
                new SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(new Date()) +
                ".png";

        ContentValues values = new ContentValues();
        values.put(MediaStore.Images.Media.DISPLAY_NAME, fileName);
        values.put(MediaStore.Images.Media.MIME_TYPE, "image/png");

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            values.put(MediaStore.Images.Media.RELATIVE_PATH, Environment.DIRECTORY_PICTURES + "/DoodleDraw");
            values.put(MediaStore.Images.Media.IS_PENDING, 1);
        }

        Uri uri = null;

        try {
            uri = getContentResolver().insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values);

            if (uri != null) {
                OutputStream outputStream = getContentResolver().openOutputStream(uri);
                bitmap.compress(Bitmap.CompressFormat.PNG, 100, outputStream);

                if (outputStream != null) {
                    outputStream.flush();
                    outputStream.close();
                }

                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                    values.clear();
                    values.put(MediaStore.Images.Media.IS_PENDING, 0);
                    getContentResolver().update(uri, values, null, null);
                }

                Toast.makeText(this, "Saved to Gallery", Toast.LENGTH_LONG).show();
            } else {
                Toast.makeText(this, "Failed to save image", Toast.LENGTH_SHORT).show();
            }

        } catch (Exception e) {
            e.printStackTrace();
            Toast.makeText(this, "Error saving image", Toast.LENGTH_SHORT).show();
        }
    }
}