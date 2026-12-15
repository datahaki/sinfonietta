// code by jph
package snf.stc;

import java.awt.Color;
import java.util.Optional;

import javax.sound.midi.MidiDevice;
import javax.sound.midi.ShortMessage;

import ch.alpine.bridge.midi.MidiDevices;
import ch.alpine.bridge.midi.put.DirectMidiPut;
import ch.alpine.bridge.midi.put.MidiPut;
import ch.alpine.bridge.midi.put.MidiPutPredicate;
import ch.alpine.bridge.ref.ann.FieldClip;
import ch.alpine.bridge.ref.ann.FieldSelectionArray;
import ch.alpine.bridge.ref.ann.FieldSlider;
import ch.alpine.bridge.ref.ann.ReflectionMarker;
import ch.alpine.bridge.swing.LookAndFeels;
import ch.alpine.bridge.util.Fuse;
import ch.alpine.sonata.utl.MidiDevSelection;
import ch.alpine.tensor.Scalar;
import ch.alpine.tensor.img.ImageResize;
import ch.alpine.tensor.qty.Quantity;

@ReflectionMarker
public class ConfigParam implements Runnable {
  @FieldSelectionArray({ "LIGHT", "DARK" })
  public LookAndFeels lookAndFeels = LookAndFeels.DARK;
  public final MidiDevSelection midiPutSelection = new MidiDevSelection(true);
  public transient Fuse testMidiPlay = Fuse.init();
  @FieldSlider(showValue = true)
  @FieldClip(min = "0", max = "127")
  public Integer metronomeVelocity = 32;
  public Boolean undecorated = true;
  public Color labelBackground = new Color(255, 255, 0, 64);
  public Color pageShadow = new Color(0, 0, 0, 192);
  public ImageResize imageResize = ImageResize.DEGREE_1;
  public Scalar repaint_period = Quantity.of(200, "ms");
  // ---
  public Boolean debugPrint = true;

  @Override
  public void run() {
    if (testMidiPlay.getAndClear()) {
      Optional<MidiDevice> optional = MidiDevices.fromName(MidiPutPredicate.INSTANCE, midiPutSelection.name);
      if (optional.isPresent()) {
        MidiDevice midiDevice = optional.orElseThrow();
        new Thread(() -> {
          try (MidiPut midiPut = DirectMidiPut.of(midiDevice)) {
            midiPut.sendMessage(new ShortMessage(ShortMessage.NOTE_ON, 0, 64, 80), -1);
            Thread.sleep(800);
            midiPut.sendMessage(new ShortMessage(ShortMessage.NOTE_OFF, 0, 64, 0), -1);
          } catch (Exception exception) {
            exception.printStackTrace();
          }
        }).start();
      }
    }
  }
}
