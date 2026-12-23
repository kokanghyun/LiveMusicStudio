package com.livemusicstudio;
public final class NoteEvent {
 public final int midi;
 public final double onsetSeconds,offsetSeconds,confidence;
 public NoteEvent(int midi,double onset,double offset,double confidence){
 if(midi<0||midi>127||!Double.isFinite(onset)||!Double.isFinite(offset)||onset<0||offset<=onset||(!Double.isNaN(confidence)&&(!Double.isFinite(confidence)||confidence<0||confidence>1)))throw new IllegalArgumentException("Invalid note");
 this.midi=midi;this.onsetSeconds=onset;this.offsetSeconds=offset;this.confidence=confidence;
 }
 public boolean activeAt(double seconds){return seconds>=onsetSeconds&&seconds<offsetSeconds;}
}
