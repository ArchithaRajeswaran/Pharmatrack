package com.example.deepbluefrontend;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Path;
import android.util.AttributeSet;
import android.widget.RelativeLayout;

public class CurvedTopView extends RelativeLayout {

    private Path path = new Path();

    public CurvedTopView(Context context, AttributeSet attrs) {
        super(context, attrs);
        setWillNotDraw(false);
    }

    @Override
    protected void onSizeChanged(int w, int h, int oldw, int oldh) {
        path.reset();
        path.lineTo(0, h - 120);
        path.quadTo(w / 2f, h, w, h - 120);
        path.lineTo(w, 0);
        path.close();
    }

    @Override
    protected void onDraw(Canvas canvas) {
        canvas.clipPath(path);
        super.onDraw(canvas);
    }
}
