package com.example.deepbluefrontend;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Path;
import android.graphics.RectF;
import android.util.AttributeSet;
import androidx.appcompat.widget.AppCompatImageView;

public class CurveImageView extends AppCompatImageView {

    public CurveImageView(Context context) {
        super(context);
    }

    public CurveImageView(Context context, AttributeSet attrs) {
        super(context, attrs);
    }

    public CurveImageView(Context context, AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
    }

    @Override
    protected void onDraw(Canvas canvas) {
        float width = getWidth();
        float height = getHeight();

        Path path = new Path();
        path.moveTo(0, height - 80);
        path.quadTo(width / 2, height + 40, width, height - 80);
        path.lineTo(width, 0);
        path.lineTo(0, 0);
        path.close();

        canvas.clipPath(path);
        super.onDraw(canvas);
    }
}
