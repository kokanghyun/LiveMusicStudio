package com.livemusicstudio;
import java.util.*;
public final class PolyPitch {
 public static int[] detect(float[] samples,int rate){
  int n=1;while(n<samples.length*2)n<<=1;
  double[] re=new double[n],im=new double[n];double mean=0,energy=0;
  for(float x:samples)mean+=x;mean/=samples.length;
  for(int i=0;i<samples.length;i++){double x=samples[i]-mean;energy+=x*x;re[i]=x*(.5-.5*Math.cos(2*Math.PI*i/Math.max(1,samples.length-1)));}
  if(energy/samples.length<.000015)return new int[0];
  for(int i=1,j=0;i<n;i++){int bit=n>>1;for(; (j&bit)!=0;bit>>=1)j^=bit;j^=bit;if(i<j){double t=re[i];re[i]=re[j];re[j]=t;}}
  for(int len=2;len<=n;len<<=1){double angle=-2*Math.PI/len;for(int i=0;i<n;i+=len)for(int j=0;j<len/2;j++){double c=Math.cos(angle*j),s=Math.sin(angle*j);int a=i+j,b=a+len/2;double x=re[b]*c-im[b]*s,y=re[b]*s+im[b]*c;re[b]=re[a]-x;im[b]=im[a]-y;re[a]+=x;im[a]+=y;}}
  double[] mag=new double[n/2];double max=0;for(int i=1;i<mag.length;i++){mag[i]=Math.hypot(re[i],im[i]);max=Math.max(max,mag[i]);}
  TreeMap<Integer,Double> peaks=new TreeMap<>();
  for(int k=2;k<mag.length-1;k++){double f=k*(double)rate/n;if(f<65||f>2100||mag[k]<max*.12||mag[k]<=mag[k-1]||mag[k]<=mag[k+1])continue;double a=mag[k-1],b=mag[k],c=mag[k+1];double offset=.5*(a-c)/(a-2*b+c);f=(k+offset)*rate/n;int m=(int)Math.round(69+12*Math.log(f/440)/Math.log(2));if(m>=36&&m<=96)peaks.merge(m,b,Math::max);}
  ArrayList<Integer> chosen=new ArrayList<>();
  for(int m:peaks.keySet()){boolean harmonic=false;for(int low:chosen){double ratio=Math.pow(2,(m-low)/12.0);long h=Math.round(ratio);if(h>=2&&h<=6&&Math.abs(ratio-h)/h<.025&&peaks.get(m)<peaks.get(low)*.8){harmonic=true;break;}}if(!harmonic)chosen.add(m);}
  chosen.sort((a,b)->Double.compare(peaks.get(b),peaks.get(a)));if(chosen.size()>6)chosen.subList(6,chosen.size()).clear();return chosen.stream().sorted().mapToInt(Integer::intValue).toArray();
 }
}