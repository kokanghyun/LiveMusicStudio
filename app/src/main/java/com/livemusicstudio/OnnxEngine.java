package com.livemusicstudio;
import ai.onnxruntime.*;
import java.nio.FloatBuffer;
import java.util.*;
import java.io.*;
public final class OnnxEngine implements AutoCloseable {
 private final OrtEnvironment env=OrtEnvironment.getEnvironment();
 private final OrtSession session;
 public OnnxEngine(android.content.Context context,String asset) throws Exception {
 byte[] bytes;try(InputStream in=context.getAssets().open(asset);ByteArrayOutputStream out=new ByteArrayOutputStream()){byte[] b=new byte[8192];int n;while((n=in.read(b))!=-1)out.write(b,0,n);bytes=out.toByteArray();}
 try(OrtSession.SessionOptions opts=new OrtSession.SessionOptions()){opts.setIntraOpNumThreads(2);session=env.createSession(bytes,opts);}
 }
 public Map<String,NodeInfo> inputs() throws OrtException{return session.getInputInfo();}
 public Map<String,NodeInfo> outputs() throws OrtException{return session.getOutputInfo();}
 public Map<String,Object> infer(float[] pcm,long[] shape) throws OrtException {
 if(session.getInputNames().size()!=1)throw new IllegalArgumentException("Expected one audio input");
 long size=1;for(long d:shape){if(d<=0)throw new IllegalArgumentException("Invalid shape");size=Math.multiplyExact(size,d);}if(size!=pcm.length)throw new IllegalArgumentException("Shape mismatch");
 String name=session.getInputNames().iterator().next();
 Map<String,Object> result=new LinkedHashMap<>();
 try(OnnxTensor tensor=OnnxTensor.createTensor(env,FloatBuffer.wrap(pcm),shape);OrtSession.Result output=session.run(Collections.singletonMap(name,tensor))){for(Map.Entry<String,OnnxValue> e:output)result.put(e.getKey(),e.getValue().getValue());}
 return result;
 }
 public void close() throws OrtException{session.close();}
}