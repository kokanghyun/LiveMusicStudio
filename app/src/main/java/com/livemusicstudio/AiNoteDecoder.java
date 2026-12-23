package com.livemusicstudio;
import java.util.*;
public final class AiNoteDecoder {
 public static List<NoteEvent> decode(float[][] onset,float[][] frame,double step,double duration){
 if(onset.length!=frame.length||!Double.isFinite(step)||step<=0||!Double.isFinite(duration)||duration<=0)throw new IllegalArgumentException("Invalid time grid");
 for(int t=0;t<frame.length;t++){if(frame[t].length!=88||onset[t].length!=88)throw new IllegalArgumentException("Expected 88 pitches");for(int p=0;p<88;p++)if(!Float.isFinite(frame[t][p])||!Float.isFinite(onset[t][p]))throw new IllegalArgumentException("Nonfinite output");}
 List<NoteEvent> result=new ArrayList<>();
 for(int p=0;p<88;p++){int start=-1,last=-1;double sum=0;int count=0;
 for(int t=0;t<=frame.length;t++){boolean hit=t<frame.length&&frame[t][p]>=.3f;boolean attack=t<frame.length&&onset[t][p]>=.5f&&(t==0||onset[t-1][p]<.5f);
 if(start>=0&&(attack&&t-start>=3||t-last>2||t==frame.length)){double a=start*step,b=Math.min(duration,(last+1)*step);if(last-start+1>=3&&b>a)result.add(new NoteEvent(p+21,a,b,Math.max(0,Math.min(1,sum/Math.max(1,count)))));start=-1;last=-1;sum=0;count=0;}
 if(t==frame.length)break;
 if(start<0&&(attack||hit)){start=t;last=t;}
 if(start>=0&&hit){last=t;sum+=frame[t][p];count++;}
 }}
 result.sort(Comparator.comparingDouble((NoteEvent n)->n.onsetSeconds).thenComparingInt(n->n.midi));return result;
 }
}