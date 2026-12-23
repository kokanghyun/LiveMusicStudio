package com.livemusicstudio;
import java.util.*;
public final class ScoreVoices {
 public static final class Token {
  public final int start,duration,midi; public final boolean tieIn,tieOut;
  Token(int s,int d,int m,boolean a,boolean b){start=s;duration=d;midi=m;tieIn=a;tieOut=b;}
  public boolean isRest(){return midi<0;}
 }
 public static final class Voice {
  public final boolean bass; public final List<Token> tokens=new ArrayList<>();
  Voice(boolean b){bass=b;}
 }
 public static List<Voice> build(List<ScoreQuantizer.Segment> segments){
  List<Voice> out=new ArrayList<>(); int end=16;
  for(ScoreQuantizer.Segment s:segments)end=Math.max(end,((s.start+s.duration+15)/16)*16);
  for(boolean bass:new boolean[]{false,true}){
   TreeMap<Integer,List<ScoreQuantizer.Segment>> pitches=new TreeMap<>();
   for(ScoreQuantizer.Segment s:segments)if((s.midi<60)==bass)pitches.computeIfAbsent(s.midi,k->new ArrayList<>()).add(s);
   if(pitches.isEmpty()){Voice v=new Voice(bass);rests(v,0,end);out.add(v);}
   for(List<ScoreQuantizer.Segment> group:pitches.values()){
    group.sort(Comparator.comparingInt(s->s.start));
    List<Voice> lanes=new ArrayList<>();List<Integer> cursors=new ArrayList<>();
    for(ScoreQuantizer.Segment s:group){
     int lane=-1;for(int i=0;i<cursors.size();i++)if(cursors.get(i)<=s.start){lane=i;break;}
     if(lane<0){lane=lanes.size();lanes.add(new Voice(bass));cursors.add(0);}
     Voice v=lanes.get(lane);rests(v,cursors.get(lane),s.start);
     v.tokens.add(new Token(s.start,s.duration,s.midi,s.tieIn,s.tieOut));cursors.set(lane,s.start+s.duration);
    }
    for(int i=0;i<lanes.size();i++){rests(lanes.get(i),cursors.get(i),end);out.add(lanes.get(i));}
   }
  }return out;
 }
 private static void rests(Voice v,int a,int b){
  while(a<b){int remain=Math.min(b-a,16-a%16);int d=16;while(d>remain||a%d!=0)d/=2;v.tokens.add(new Token(a,d,-1,false,false));a+=d;}
 }
}
