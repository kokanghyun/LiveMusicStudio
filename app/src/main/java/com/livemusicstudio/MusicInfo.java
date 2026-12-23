package com.livemusicstudio;
import java.util.*;
public final class MusicInfo {
 public final double bpm;public final String key;
 private MusicInfo(double bpm,String key){this.bpm=bpm;this.key=key;}
 static final double[] MAJ={6.35,2.23,3.48,2.33,4.38,4.09,2.52,5.19,2.39,3.66,2.29,2.88},MIN={6.33,2.68,3.52,5.38,2.60,3.53,2.54,4.75,3.98,2.69,3.34,3.17};
 static final String[] N={"C","C#","D","D#","E","F","F#","G","G#","A","A#","B"};
 public static MusicInfo estimate(List<NoteEvent> events){
 double[] hist=new double[12];TreeSet<Double> starts=new TreeSet<>();for(NoteEvent n:events){hist[n.midi%12]+=n.offsetSeconds-n.onsetSeconds;starts.add(n.onsetSeconds);}
 String key="Unknown";double best=-2,second=-2;int distinct=0;for(double v:hist)if(v>0)distinct++;
 if(distinct>=4){for(int k=0;k<12;k++)for(int mode=0;mode<2;mode++){double[] p=mode==0?MAJ:MIN;double s=correlation(hist,p,k);if(s>best){second=best;best=s;key=N[k]+(mode==0?" major":" minor");}else second=Math.max(second,s);}if(best<.5||best-second<.03)key="Unknown";}
 double bpm=Double.NaN;if(starts.size()>=5){ArrayList<Double> t=new ArrayList<>(starts);double top=0;int selected=0;for(int b=60;b<=180;b++){double period=60.0/b,score=0;int count=0;for(int i=1;i<t.size();i++){double d=t.get(i)-t.get(i-1);if(d<.15||d>2.1)continue;double q=d/period;double error=Math.abs(q-Math.max(1,Math.round(q)));score+=Math.exp(-error*error/.025);count++;}if(count>=4&&score/count>top){top=score/count;selected=b;}}if(top>.75)bpm=selected;}
 return new MusicInfo(bpm,key);}
 static double correlation(double[] h,double[] p,int k){double a=0,b=0;for(int i=0;i<12;i++){a+=h[i]/12;b+=p[i]/12;}double xy=0,xx=0,yy=0;for(int i=0;i<12;i++){double x=h[(i+k)%12]-a,y=p[i]-b;xy+=x*y;xx+=x*x;yy+=y*y;}return xy/Math.sqrt(xx*yy+1e-12);}
}