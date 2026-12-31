package com.example.sabbihandrun;

import android.content.Context;
import android.graphics.*;
import android.view.MotionEvent;
import android.view.View;
import android.os.Handler;
import java.util.Random;

public class GameView extends View {
    private final Paint p = new Paint(3);
    private final Handler handler = new Handler();
    private final Random random = new Random();
    private long last = 0;
    private float horseX, groundY, obstacleX, jumpY = 0, velocity = 0;
    private int count = 0, score = 0, best = 0;
    private float speed = 420;
    private boolean jumping = false, over = false, started = false;
    private String message = "اضغط للبدء";
    private final Runnable ticker = new Runnable() {
        @Override public void run() { invalidate(); handler.postDelayed(this, 16); }
    };

    public GameView(Context c) {
        super(c);
        setLayerType(View.LAYER_TYPE_SOFTWARE, null);
        handler.post(ticker);
    }

    private void paint(int color) { p.setColor(color); p.setStyle(Paint.Style.FILL); p.setStrokeWidth(3); }
    private void text(Canvas c, String s, float x, float y, int size, int color, boolean bold) {
        paint(color); p.setTypeface(bold ? Typeface.create("sans-serif", Typeface.BOLD) : Typeface.create("sans-serif", Typeface.NORMAL));
        p.setTextSize(size); p.setTextAlign(Paint.Align.CENTER); c.drawText(s,x,y,p);
    }

    @Override protected void onDraw(Canvas c) {
        super.onDraw(c);
        float w=getWidth(), h=getHeight();
        if (w==0 || h==0) return;
        groundY=h*0.78f; horseX=w*0.22f;
        long now=System.currentTimeMillis();
        if (last==0) last=now;
        float dt=Math.min(.04f,(now-last)/1000f); last=now;

        // Sky and landscape
        c.drawColor(Color.rgb(190,225,245));
        paint(Color.rgb(255,240,180)); c.drawCircle(w*.82f,h*.17f,34,p);
        paint(Color.rgb(116,185,111));
        Path hills=new Path(); hills.moveTo(0,groundY); hills.quadTo(w*.25f,h*.42f,w*.52f,groundY); hills.quadTo(w*.8f,h*.48f,w,groundY); hills.close(); c.drawPath(hills,p);
        paint(Color.rgb(83,153,76)); c.drawRect(0,groundY,w,h,p);
        paint(Color.rgb(65,120,58)); c.drawRect(0,groundY,w,groundY+8,p);

        if (started && !over) {
            obstacleX -= speed*dt;
            if (obstacleX < -55) { obstacleX=w+random.nextInt(170); score++; speed=Math.min(700,420+score*12); }
            if (jumping) { jumpY += velocity*dt; velocity += 1500*dt; if(jumpY>=0){jumpY=0;jumping=false;velocity=0;} }
            if (obstacleX < horseX+70 && obstacleX > horseX-30 && jumpY > -55) {
                over=true; message="تعثر الحصان! حاول مرة أخرى"; best=Math.max(best,score);
            }
        }

        // Obstacle
        paint(Color.rgb(115,72,38));
        c.drawRoundRect(obstacleX,groundY-48,obstacleX+28,groundY,8,8,p);
        paint(Color.rgb(156,104,54)); c.drawRect(obstacleX-8,groundY-48,obstacleX+36,groundY-38,p);

        // Cartoon horse
        drawHorse(c,horseX,groundY+jumpY);

        // HUD
        paint(Color.argb(190,255,255,255)); c.drawRoundRect(18,15,235,88,18,18,p);
        text(c,"التسبيحات: "+count,126,48,23,Color.rgb(35,65,48),true);
        text(c,"النقاط: "+score,126,76,19,Color.rgb(35,65,48),true);
        text(c,"سبّح لتقفز وتتجاوز العقبة",w*.68f,42,23,Color.rgb(35,65,48),true);

        if (!started || over) {
            paint(Color.argb(175,20,35,30)); c.drawRect(0,0,w,h,p);
            text(c,"سبّح وانطلق",w/2,h*.34f,42,Color.WHITE,true);
            text(c,message,w/2,h*.48f,25,Color.WHITE,true);
            text(c,over ? "اضغط للعب من جديد" : "اضغط على الشاشة لبدء اللعبة",w/2,h*.62f,21,Color.YELLOW,true);
        } else {
            paint(Color.argb(220,255,255,255)); c.drawRoundRect(w*.38f,h*.84f,w*.62f,h*.97f,24,24,p);
            text(c,"سَبِّحْ  ●",w*.5f,h*.925f,25,Color.rgb(30,90,55),true);
        }
    }

    private void drawHorse(Canvas c,float x,float y) {
        c.save(); c.translate(x,y);
        // legs
        paint(Color.rgb(105,62,36));
        c.drawRoundRect(-28,-24,-18,2,5,5,p); c.drawRoundRect(18,-24,28,2,5,5,p);
        // body and neck/head
        c.drawOval(-42,-68,38,-20,p);
        c.drawRoundRect(20,-83,42,-38,10,10,p);
        c.drawCircle(39,-83,17,p);
        // mane and tail
        paint(Color.rgb(55,35,25)); c.drawOval(23,-101,48,-84,p);
        Path tail=new Path(); tail.moveTo(-38,-53); tail.quadTo(-66,-72,-58,-38); c.drawPath(tail,p);
        // eye
        paint(Color.WHITE); c.drawCircle(47,-87,4,p);
        paint(Color.BLACK); c.drawCircle(48,-87,2,p);
        // saddle
        paint(Color.rgb(190,65,45)); c.drawRoundRect(-10,-70,20,-55,6,6,p);
        c.restore();
    }

    @Override public boolean onTouchEvent(MotionEvent e) {
        if(e.getAction()!=MotionEvent.ACTION_DOWN) return true;
        float w=getWidth(), h=getHeight();
        if(!started || over) {
            count=0; score=0; speed=420; obstacleX=w+180; jumpY=0; jumping=false; over=false; started=true; last=System.currentTimeMillis();
        } else {
            count++;
            if(!jumping) { jumping=true; velocity=-780; }
        }
        invalidate(); return true;
    }

    @Override protected void onDetachedFromWindow() {
        handler.removeCallbacks(ticker); super.onDetachedFromWindow();
    }
}
