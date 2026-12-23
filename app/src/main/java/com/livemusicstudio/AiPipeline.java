package com.livemusicstudio;
import java.util.*;
public final class AiPipeline {
 public static List<NoteEvent> analyze(android.content.Context ctx,float[] pcm,int rate) throws Exception {
 float[] audio=AudioResampler.convert(pcm,rate,22050);
 if(audio.length==0)return Collections.emptyList();
 final int hop=256,window=43844,overlap=30,stride=142;
 int total=(audio.length+hop-1)/hop;float[][] notes=new float[total][88],onsets=new float[total][88];
 try(OnnxEngine engine=new OnnxEngine(ctx,"basic_pitch.onnx")){
 for(int base=0;base<total;base+=stride){if(Thread.currentThread().isInterrupted())throw new InterruptedException();float[] block=new float[window];int start=(base-overlap/2)*hop;for(int i=0;i<window;i++){int j=start+i;if(j>=0&&j<audio.length)block[i]=audio[j];}
 Map<String,Object> outputs=engine.infer(block,new long[]{1,window,1});
 float[][] n=null,o=null;for(Map.Entry<String,Object> e:outputs.entrySet()){String k=e.getKey().toLowerCase(Locale.ROOT);if(!(e.getValue() instanceof float[][][]))continue;float[][][] v=(float[][][])e.getValue();if(v.length!=1)continue;if(k.contains("onset"))o=v[0];else if(k.contains("note"))n=v[0];}
 if(n==null||o==null||n.length<stride+overlap/2||o.length!=n.length)throw new IllegalStateException("Unrecognized Basic Pitch outputs: "+outputs.keySet());
 for(int i=0;i<stride&&base+i<total;i++){int j=i+overlap/2;if(n[j].length!=88||o[j].length!=88)throw new IllegalStateException("Pitch dimension");notes[base+i]=n[j];onsets[base+i]=o[j];}
 }}
 return AiNoteDecoder.decode(onsets,notes,hop/22050.0,audio.length/22050.0);
 }
}