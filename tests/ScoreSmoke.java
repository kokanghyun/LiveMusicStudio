import com.livemusicstudio.*;
import java.util.*;
public class ScoreSmoke {
 static void check(boolean ok,String msg){if(!ok)throw new AssertionError(msg);}
 public static void main(String[] args){
  List<NoteEvent> notes=Arrays.asList(new NoteEvent(60,0,.5,1),new NoteEvent(64,0,.5,1),new NoteEvent(48,1.75,2.5,1));
  List<ScoreQuantizer.Segment> s=ScoreQuantizer.quantize(notes,120);
  check(s.stream().anyMatch(n->n.midi==60&&n.duration==4),"quarter");
  check(s.stream().anyMatch(n->n.midi==48&&n.tieOut&&n.start+n.duration==16),"bar tie out");
  check(s.stream().anyMatch(n->n.midi==48&&n.tieIn&&n.start==16),"bar tie in");
  for(ScoreVoices.Voice v:ScoreVoices.build(s)){int cursor=0;for(ScoreVoices.Token t:v.tokens){check(t.start==cursor,"gap");check(t.duration>0&&t.start/16==(t.start+t.duration-1)/16,"bar boundary");cursor+=t.duration;}check(cursor==32,"complete bars");}
  check(ScoreVoices.build(Collections.emptyList()).size()==2,"empty staves");
  check(ScoreQuantizer.tickAt(.5,120)==4,"playback tick");
  System.out.println("Score smoke PASS");
 }
}