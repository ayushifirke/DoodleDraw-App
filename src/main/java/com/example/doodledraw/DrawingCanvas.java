package com.example.doodledraw;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Path;
import android.util.AttributeSet;
import android.view.MotionEvent;
import android.view.View;

import java.util.ArrayList;
import java.util.Stack;

public class DrawingCanvas extends View {

    private Paint drawPaint;
    private Paint canvasPaint;
    private int currentColor = Color.parseColor("#E94862");
    private float brushSize = 8f;

    private ArrayList<Stroke> paths = new ArrayList<>();
    private Stack<Stroke> undonePaths = new Stack<>();
    private Path currentPath;
    private Stroke currentStroke;

    private OnDrawListener onDrawListener;

    public DrawingCanvas(Context context, AttributeSet attrs) {
        super(context, attrs);
        setupDrawing();
    }

    private void setupDrawing() {
        drawPaint = new Paint();
        drawPaint.setAntiAlias(true);
        drawPaint.setDither(true);
        drawPaint.setStyle(Paint.Style.STROKE);
        drawPaint.setStrokeJoin(Paint.Join.ROUND);
        drawPaint.setStrokeCap(Paint.Cap.ROUND);
        drawPaint.setStrokeWidth(brushSize);
        drawPaint.setColor(currentColor);

        canvasPaint = new Paint(Paint.DITHER_FLAG);
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);

        for (Stroke stroke : paths) {
            drawPaint.setColor(stroke.color);
            drawPaint.setStrokeWidth(stroke.brushSize);
            canvas.drawPath(stroke.path, drawPaint);
        }

        if (currentStroke != null) {
            drawPaint.setColor(currentStroke.color);
            drawPaint.setStrokeWidth(currentStroke.brushSize);
            canvas.drawPath(currentStroke.path, drawPaint);
        }
    }

    @Override
    public boolean onTouchEvent(MotionEvent event) {
        float touchX = event.getX();
        float touchY = event.getY();

        switch (event.getAction()) {
            case MotionEvent.ACTION_DOWN:
                currentPath = new Path();
                currentPath.moveTo(touchX, touchY);

                currentStroke = new Stroke(new Path(currentPath), currentColor, brushSize);
                undonePaths.clear();

                if (onDrawListener != null) {
                    onDrawListener.onUserStartedDrawing();
                }

                invalidate();
                return true;

            case MotionEvent.ACTION_MOVE:
                if (currentPath != null) {
                    currentPath.lineTo(touchX, touchY);
                    currentStroke.path = new Path(currentPath);
                }
                break;

            case MotionEvent.ACTION_UP:
                if (currentPath != null) {
                    currentPath.lineTo(touchX, touchY);
                    currentStroke.path = new Path(currentPath);
                    paths.add(currentStroke);
                    currentPath = null;
                    currentStroke = null;
                }
                break;

            default:
                return false;
        }

        invalidate();
        return true;
    }

    public void setBrushSize(float newSize) {
        brushSize = newSize;
    }

    public void setColor(int color) {
        currentColor = color;
    }

    public void useEraser() {
        currentColor = Color.WHITE;
    }

    public void clearCanvas() {
        paths.clear();
        undonePaths.clear();
        currentPath = null;
        currentStroke = null;
        invalidate();
    }

    public void undo() {
        if (!paths.isEmpty()) {
            undonePaths.push(paths.remove(paths.size() - 1));
            invalidate();
        }
    }

    public void redo() {
        if (!undonePaths.isEmpty()) {
            paths.add(undonePaths.pop());
            invalidate();
        }
    }

    public boolean hasDrawing() {
        return !paths.isEmpty();
    }

    public Bitmap exportToBitmap() {
        Bitmap bitmap = Bitmap.createBitmap(getWidth(), getHeight(), Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(bitmap);

        // white background
        canvas.drawColor(Color.WHITE);

        for (Stroke stroke : paths) {
            drawPaint.setColor(stroke.color);
            drawPaint.setStrokeWidth(stroke.brushSize);
            canvas.drawPath(stroke.path, drawPaint);
        }

        return bitmap;
    }

    public void setOnDrawListener(OnDrawListener listener) {
        this.onDrawListener = listener;
    }

    public interface OnDrawListener {
        void onUserStartedDrawing();
    }

    private static class Stroke {
        Path path;
        int color;
        float brushSize;

        Stroke(Path path, int color, float brushSize) {
            this.path = path;
            this.color = color;
            this.brushSize = brushSize;
        }
    }
}