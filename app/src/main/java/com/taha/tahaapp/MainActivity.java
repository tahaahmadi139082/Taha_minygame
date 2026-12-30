package com.taha.tahaapp;

import android.app.Activity;
import android.os.Bundle;
import android.view.View;
import android.view.MotionEvent;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.RectF;
import android.os.Handler;
import android.os.Looper;
import java.util.ArrayList;
import java.util.Random;

public class MainActivity extends Activity {
    @Override public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        getWindow().getDecorView().setSystemUiVisibility(
            View.SYSTEM_UI_FLAG_FULLSCREEN | View.SYSTEM_UI_FLAG_HIDE_NAVIGATION |
            View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY);
        setContentView(new GameView());
    }

    class GameView extends View {
        Paint p = new Paint(3);
        Handler handler = new Handler(Looper.getMainLooper());
        Random random = new Random();
        ArrayList<Star> stars = new ArrayList<>();
        int score = 0, seconds = 30;
        boolean playing = false, finished = false;
        long lastSpawn = 0;
        float w, h;

        class Star {
            float x, y, r, speed;
            Star(float x, float y, float r, float speed) {
                this.x=x; this.y=y; this.r=r; this.speed=speed;
            }
        }

        Runnable ticker = new Runnable() {
            @Override public void run() {
                if (playing) {
                    seconds--;
                    if (seconds <= 0) {
                        seconds = 0; playing = false; finished = true;
                    } else handler.postDelayed(this, 1000);
                    invalidate();
                }
            }
        };

        GameView() { super(MainActivity.this); setLayerType(View.LAYER_TYPE_SOFTWARE, null); }

        void startGame() {
            score=0; seconds=30; stars.clear(); playing=true; finished=false;
            lastSpawn=0; handler.removeCallbacks(ticker); handler.postDelayed(ticker,1000);
            invalidate();
        }

        @Override protected void onDraw(Canvas c) {
            super.onDraw(c);
            w=getWidth(); h=getHeight();
            c.drawColor(Color.rgb(7,12,32));
            // soft decorative circles
            p.setColor(Color.rgb(14,32,70)); p.setStyle(Paint.Style.FILL);
            c.drawCircle(w*.12f,h*.18f,w*.30f,p);
            c.drawCircle(w*.92f,h*.76f,w*.36f,p);

            p.setTypeface(Typeface.create("sans-serif", Typeface.BOLD));
            p.setTextAlign(Paint.Align.CENTER);
            p.setColor(Color.WHITE); p.setTextSize(34);
            c.drawText("TAHA APP",w/2,75,p);
            p.setColor(Color.rgb(70,220,255)); p.setTextSize(17);
            c.drawText("STAR TAP",w/2,108,p);

            if (playing) {
                p.setTextAlign(Paint.Align.LEFT); p.setTextSize(22); p.setColor(Color.WHITE);
                c.drawText("امتیاز: "+score,28,155,p);
                p.setTextAlign(Paint.Align.RIGHT);
                c.drawText("زمان: "+seconds, w-28,155,p);

                long now=System.currentTimeMillis();
                if (now-lastSpawn>650) {
                    stars.add(new Star(35+random.nextFloat()*(w-70),-20,18+random.nextFloat()*8,4+random.nextFloat()*4));
                    lastSpawn=now;
                }
                p.setTextAlign(Paint.Align.CENTER);
                for (int i=stars.size()-1;i>=0;i--) {
                    Star s=stars.get(i); s.y+=s.speed;
                    p.setColor(Color.rgb(65,220,255)); p.setShadowLayer(18,0,0,Color.CYAN);
                    drawStar(c,s.x,s.y,s.r,p); p.clearShadowLayer();
                    if (s.y>h+40) stars.remove(i);
                }
                p.setColor(Color.rgb(170,190,220)); p.setTextSize(15);
                c.drawText("ستاره‌ها را لمس کن!",w/2,h-38,p);
                postInvalidateDelayed(30);
            } else {
                p.setTextAlign(Paint.Align.CENTER);
                if (!finished) {
                    p.setColor(Color.WHITE); p.setTextSize(25);
                    c.drawText("آماده‌ای؟",w/2,h*.39f,p);
                    p.setColor(Color.rgb(185,205,230)); p.setTextSize(17);
                    c.drawText("در ۳۰ ثانیه ستاره‌ها را لمس کن",w/2,h*.45f,p);
                    drawButton(c,"شروع بازی",h*.55f);
                } else {
                    p.setColor(Color.WHITE); p.setTextSize(27);
                    c.drawText("بازی تمام شد!",w/2,h*.39f,p);
                    p.setColor(Color.rgb(70,220,255)); p.setTextSize(24);
                    c.drawText("امتیاز نهایی: "+score,w/2,h*.46f,p);
                    drawButton(c,"دوباره بازی کن",h*.56f);
                }
                p.setColor(Color.rgb(140,160,190)); p.setTextSize(13);
                c.drawText("ساخته‌شده توسط طاها احمدی",w/2,h-35,p);
            }
        }

        void drawButton(Canvas c,String label,float cy) {
            p.setStyle(Paint.Style.FILL); p.setColor(Color.rgb(0,170,220));
            RectF r=new RectF(w*.22f,cy-30,w*.78f,cy+30);
            c.drawRoundRect(r,28,28,p);
            p.setColor(Color.WHITE); p.setTextSize(20); p.setTypeface(Typeface.DEFAULT_BOLD);
            c.drawText(label,w/2,cy+7,p);
        }

        void drawStar(Canvas c,float x,float y,float radius,Paint paint) {
            android.graphics.Path path=new android.graphics.Path();
            for(int i=0;i<10;i++){
                double a=Math.PI/5*i-Math.PI/2;
                float rr=(i%2==0)?radius:radius*.43f;
                float px=x+(float)Math.cos(a)*rr, py=y+(float)Math.sin(a)*rr;
                if(i==0) path.moveTo(px,py); else path.lineTo(px,py);
            }
            path.close(); c.drawPath(path,paint);
        }

        @Override public boolean onTouchEvent(MotionEvent e) {
            if(e.getAction()==MotionEvent.ACTION_DOWN) {
                float x=e.getX(), y=e.getY();
                if(!playing) {
                    if(y>h*.48f && y<h*.65f) startGame();
                } else {
                    for(int i=stars.size()-1;i>=0;i--){
                        Star s=stars.get(i);
                        float dx=x-s.x,dy=y-s.y;
                        if(dx*dx+dy*dy<(s.r+24)*(s.r+24)){ stars.remove(i); score++; break; }
                    }
                }
                invalidate(); return true;
            }
            return true;
        }
    }
}
