package com.livemusicstudio;
import java.util.*;
public final class NoteDecoder {
 public static List<NoteEvent> decode(List<int[]> frames,double hop){
 if(!Double.isFinite(hop)||hop<=0)throw new IllegalArgumentException("hop");
 Map<Integer,Integer> active=new HashMap<>();List<NoteEvent> events=new ArrayList<>();
 for(int i=0;i<=frames.size();i++){Set<Integer> now=new HashSet<>();if(i<frames.size())for(int m:frames.get(i))if(m>=0&&m<=127)now.add(m);
 Iterator<Map.Entry<Integer,Integer>> it=active.entrySet().iterator();while(it.hasNext()){Map.Entry<Integer,Integer> e=it.next();if(!now.contains(e.getKey())){events.add(new NoteEvent(e.getKey(),e.getValue()*hop,i*hop,Double.NaN));it.remove();}}
 for(int m:now)if(!active.containsKey(m))active.put(m,i);}
 events.sort(Comparator.comparingDouble((NoteEvent n)->n.onsetSeconds).thenComparingInt(n->n.midi));return events;
 }
}
