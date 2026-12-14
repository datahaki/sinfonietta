// code by jph
package snf.gui;

import java.awt.image.BufferedImage;

import ch.alpine.bridge.fig.Show;
import ch.alpine.bridge.fig.ShowManipulate;
import ch.alpine.bridge.fig.plt.ImagePlot;
import snf.api.PieceContainer;
import snf.par.PieceParam;
import snf.stc.LocalStatic;

class PageShow extends ShowManipulate {
  @Override
  protected Show getShow() {
    Show show = new Show();
    PieceParam pieceParam = LocalStatic.resourceLocator().tryLoad(new PieceParam());
    PieceContainer pieceContainer = PieceContainer.get(pieceParam.piece);
    BufferedImage bufferedImage = pieceContainer.readAsImage(1).orElseThrow();
    show.add(ImagePlot.of(bufferedImage));
    return show;
  }

  static void main() {
    new PageShow().runStandalone();
  }
}
