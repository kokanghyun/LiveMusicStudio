package com.livemusicstudio;
public final class AudioResampler {
 public static float[] convert(float[] input,int from,int to){
 if(from<=0||to<=0)throw new IllegalArgumentException("rate");
 if(from==to)return input.clone();
 int n=(int)Math.round(input.length*(double)to/from);float[] out=new float[n];double cutoff=Math.min(1.0,to/(double)from)*.94;int radius=(int)Math.ceil(16/cutoff);
 for(int i=0;i<n;i++){double pos=i*(double)from/to,sum=0,weight=0;int center=(int)Math.floor(pos);for(int j=Math.max(0,center-radius);j<=Math.min(input.length-1,center+radius);j++){double d=pos-j;if(Math.abs(d)>=radius)continue;double x=Math.PI*cutoff*d;double w=cutoff*(Math.abs(x)<1e-10?1:Math.sin(x)/x)*(.5+.5*Math.cos(Math.PI*d/radius));sum+=input[j]*w;weight+=w;}out[i]=(float)(Math.abs(weight)>1e-10?sum/weight:0);}
 return out;
 }
}