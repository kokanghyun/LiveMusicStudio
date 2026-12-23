package com.livemusicstudio;
import java.util.*;
public final class ScoreQuantizer {
 public static final int TICKS_PER_BEAT=4, TICKS_PER_BAR=16;
 public static final class Segment {
  public final int midi,start,duration; public final boolean tieIn,tieOut;
  Segment(int m,int s,int d,boolean a,boolean b){midi=m;start=s;duration=d;tieIn=a;tieOut=b;}
  public int bar(){return start/TICKS_PER_BAR;}
 }
 public static List<Segment> quantize(List<NoteEvent> notes,double bpm){
  if(!Double.isFinite(bpm)||bpm<30||bpm>300)throw new IllegalArgumentException("Invalid tempo");
  double scale=bpm*TICKS_PER_BEAT/60.0;
  List<Segment> out=new ArrayList<>();
  for(NoteEvent n:notes){
   if(n.midi<21||n.midi>108)continue;
   int a=(int)Math.round(n.onsetSeconds*scale),b=Math.max(a+1,(int)Math.round(n.offsetSeconds*scale));
   int p=a;
   while(p<b){
    int limit=Math.min(b,(p/TICKS_PER_BAR+1)*TICKS_PER_BAR);
    int remain=limit-p;
    int d=remain>=16&&p%16==0?16:remain>=8&&p%8==0?8:remain>=4&&p%4==0?4:remain>=2&&p%2==0?2:1;
    out.add(new Segment(n.midi,p,d,p>a,p+d<b));p+=d;
   }
  }
  out.sort(Comparator.comparingInt((Segment s)->s.start).thenComparingInt(s->s.midi));
  return out;
 }
 public static int tickAt(double seconds,double bpm){return Math.max(0,(int)Math.floor(seconds*bpm*TICKS_PER_BEAT/60.0));}
}
