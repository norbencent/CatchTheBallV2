package com.example.catchtheball;

import android.content.Context;
import android.graphics.*;
import android.util.AttributeSet;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewTreeObserver;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.Timer;
import java.util.TimerTask;

public class CatchGameView extends View {

    private Paint basketPaint = new Paint();
    private Paint textPaint = new Paint();

    private Bitmap ballBitmap;

    private float basketX, basketWidth, basketHeight;

    private List<Ball> balls = new ArrayList<>();
    private float baseBallRadius = 30;

    private int score = 0;
    private int misses = 0;
    private int level = 1;

    private boolean gameOver = false;

    private Random random = new Random();
    private boolean initialized = false;

    private float bottomPadding = 150;

    // Ball class
    private class Ball {
        float x, y, speed;
        float radius;
        float dx;

        Ball(float x, float y, float speed, float radius) {
            this.x = x;
            this.y = y;
            this.speed = speed;
            this.radius = radius;


            this.dx = (random.nextFloat() - 0.5f) * 8;
        }
    }

    public CatchGameView(Context context) {
        super(context);
        init();
    }

    public CatchGameView(Context context, AttributeSet attrs) {
        super(context, attrs);
        init();
    }

    private void init() {
        basketPaint.setColor(Color.BLUE);

        textPaint.setColor(Color.WHITE);
        textPaint.setTextSize(40);
        textPaint.setTypeface(Typeface.DEFAULT_BOLD);

        basketWidth = 150;
        basketHeight = 40;


        ballBitmap = BitmapFactory.decodeResource(getResources(), R.drawable.ball);

        ViewTreeObserver.OnGlobalLayoutListener listener =
                new ViewTreeObserver.OnGlobalLayoutListener() {
                    @Override
                    public void onGlobalLayout() {
                        if (!initialized) {
                            initialized = true;
                            resetGame();
                            startGameLoop();
                            getViewTreeObserver().removeOnGlobalLayoutListener(this);
                        }
                    }
                };

        getViewTreeObserver().addOnGlobalLayoutListener(listener);
    }

    private void resetGame() {
        basketX = getWidth() / 2f - basketWidth / 2f;

        balls.clear();
        balls.add(createBall());

        score = 0;
        misses = 0;
        level = 1;

        gameOver = false;

        invalidate();
    }

    private Ball createBall() {
        float radius = baseBallRadius + (level * 10);

        int maxX = Math.max((int)(getWidth() - 2 * radius), 1);
        float x = random.nextInt(maxX) + radius;
        float y = -radius;

        float speed = 8 + (level * 2);

        return new Ball(x, y, speed, radius);
    }

    private void startGameLoop() {
        Timer timer = new Timer();
        timer.scheduleAtFixedRate(new TimerTask() {
            @Override
            public void run() {
                if (!gameOver) {
                    update();
                    postInvalidate();
                }
            }
        }, 0, 50);
    }

    private void update() {
        float basketTop = getHeight() - basketHeight - bottomPadding;

        for (int i = 0; i < balls.size(); i++) {
            Ball ball = balls.get(i);


            ball.y += ball.speed;


            ball.x += ball.dx;

       
            if (ball.x - ball.radius < 0 || ball.x + ball.radius > getWidth()) {
                ball.dx *= -1;
            }


            if (ball.y + ball.radius >= basketTop &&
                    ball.x >= basketX &&
                    ball.x <= basketX + basketWidth) {

                score++;


                if (score % 10 == 0) {
                    level++;


                    if (balls.size() < 10) {
                        balls.add(createBall());
                    }
                }

                balls.set(i, createBall());
                continue;
            }

            // Miss
            if (ball.y + ball.radius > getHeight() - bottomPadding) {
                misses++;

                if (misses >= 3) {
                    gameOver = true;
                    return;
                }

                balls.set(i, createBall());
            }
        }
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);

        canvas.drawColor(Color.DKGRAY);

        float basketTop = getHeight() - basketHeight - bottomPadding;


        canvas.drawRect(
                basketX,
                basketTop,
                basketX + basketWidth,
                basketTop + basketHeight,
                basketPaint
        );


        for (Ball ball : balls) {
            RectF dst = new RectF(
                    ball.x - ball.radius,
                    ball.y - ball.radius,
                    ball.x + ball.radius,
                    ball.y + ball.radius
            );

            canvas.drawBitmap(ballBitmap, null, dst, null);
        }


        canvas.drawText("Score: " + score, 50, 60, textPaint);
        canvas.drawText("Misses: " + misses, 50, 120, textPaint);
        canvas.drawText("Level: " + level, 50, 180, textPaint);


        if (gameOver) {
            textPaint.setTextAlign(Paint.Align.CENTER);

            canvas.drawText("GAME OVER", getWidth() / 2f, getHeight() / 2f, textPaint);
            canvas.drawText("Tap to Restart", getWidth() / 2f, getHeight() / 2f + 60, textPaint);

            textPaint.setTextAlign(Paint.Align.LEFT);
        }
    }

    private float lastTouchX;

    @Override
    public boolean onTouchEvent(MotionEvent event) {

        if (gameOver && event.getAction() == MotionEvent.ACTION_DOWN) {
            resetGame();
            return true;
        }

        switch (event.getAction()) {

            case MotionEvent.ACTION_DOWN:
                lastTouchX = event.getX();
                return true;

            case MotionEvent.ACTION_MOVE:
                float dx = event.getX() - lastTouchX;
                basketX += dx;


                if (basketX < 0) basketX = 0;
                if (basketX + basketWidth > getWidth()) {
                    basketX = getWidth() - basketWidth;
                }

                lastTouchX = event.getX();
                invalidate();
                return true;
        }

        return true;
    }
}