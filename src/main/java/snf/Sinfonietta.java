// code by jph
package snf;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.event.MouseEvent;
import java.util.Objects;
import java.util.Optional;
import java.util.Timer;

import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;
import javax.swing.WindowConstants;

import ch.alpine.bridge.awt.CtrlW;
import ch.alpine.bridge.awt.LazyMouse;
import ch.alpine.bridge.awt.LazyMouseListener;
import ch.alpine.bridge.awt.WindowClosed;
import ch.alpine.bridge.io.ProcessLeaseGuard;
import ch.alpine.bridge.io.ProcessLeaseGuard.Lease;
import ch.alpine.bridge.math.SI;
import ch.alpine.bridge.ref.util.DialogFieldsEditor;
import ch.alpine.tensor.Scalar;
import ch.alpine.tensor.Scalars;
import ch.alpine.tensor.sca.Floor;
import snf.api.PieceSession;
import snf.api.Playalong;
import snf.gui.SinfoniettaComponent;
import snf.gui.SinfoniettaPiece;
import snf.gui.SinfoniettaSide;
import snf.par.PieceParam;
import snf.stc.ConfigParam;
import snf.stc.LocalStatic;
import snf.stc.TpfLocal;

public class Sinfonietta implements LazyMouseListener {
  private static final int MARGIN_TOP = 32;
  private static final int WIDTH = 1920;
  private static final int HEIGHT = 1080 - MARGIN_TOP;
  // ---
  public static final ConfigParam GLOBAL = LocalStatic.resourceLocator().tryLoad(new ConfigParam());
  private final PieceParam pieceParam = LocalStatic.resourceLocator().tryLoad(new PieceParam());
  private final JFrame jFrame = new JFrame();
  private PieceSession pieceSession = PieceSession.create(pieceParam.piece);
  private final JPanel jContentPane = new JPanel(new BorderLayout());
  private final SinfoniettaComponent sinfoniettaComponent = new SinfoniettaComponent();
  private final Timer timer = new Timer();
  boolean showList = false;
  private final SinfoniettaPiece sinfoniettaPiece = new SinfoniettaPiece(pieceParam) {
    @Override
    public void setPagesContainer(String string) {
      pieceParam.piece = string;
      pieceSession = PieceSession.create(string);
      sinfoniettaComponent.set(pieceSession);
    }
  };
  private final SinfoniettaSide sinfoniettaSide = new SinfoniettaSide();

  public Sinfonietta() {
    jFrame.setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);
    sinfoniettaComponent.set(pieceSession);
    new LazyMouse(this).attachTo(sinfoniettaComponent);
    jContentPane.add(sinfoniettaPiece.jScrollPane(), BorderLayout.NORTH);
    jContentPane.add(sinfoniettaSide, BorderLayout.WEST);
    jContentPane.add(sinfoniettaComponent, BorderLayout.CENTER);
    {
      sinfoniettaSide.jButtonMenu.addActionListener(_ -> setShowList(!showList));
      sinfoniettaSide.jButtonNavL.addActionListener(_ -> {
        stopPlay();
        pieceParam.incr(-1);
        sinfoniettaPiece.setPagesContainer(pieceParam.piece);
      });
      sinfoniettaSide.jButtonNavH.addActionListener(_ -> {
        stopPlay();
        pieceParam.incr(+1);
        sinfoniettaPiece.setPagesContainer(pieceParam.piece);
      });
      // sinfoniettaSide.jButtonConf.addActionListener(actionEvent -> configDialog());
      sinfoniettaSide.jButtonPlay.addActionListener(_ -> togglePlay());
      sinfoniettaSide.jButtonExit.addActionListener(_ -> jFrame.dispose());
      sinfoniettaSide.jButtonPrev.addActionListener(_ -> {
        if (pieceSession.decrPage())
          sinfoniettaComponent.repaint();
      });
      sinfoniettaSide.jButtonNext.addActionListener(_ -> {
        if (pieceSession.incrPage())
          sinfoniettaComponent.repaint();
      });
    }
    jFrame.setContentPane(jContentPane);
    setShowList(false);
    jFrame.setSize(new Dimension(WIDTH, HEIGHT));
  }

  private void setShowList(boolean show) {
    showList = show;
    sinfoniettaPiece.jScrollPane().setVisible(show);
    jContentPane.validate();
  }

  private Playalong playalong = null;

  public void togglePlay() {
    if (Objects.isNull(playalong) || //
        !TpfLocal.INSTANCE.getMidiPut().isRunning())
      try {
        setShowList(false);
        stopPlay();
        // ---
        playalong = new Playalong(pieceSession) {
          @Override
          public void setPage(Scalar _page) {
            Scalar page = Floor.FUNCTION.apply(_page);
            Scalar ratio = _page.subtract(page);
            if (pieceSession.setPage(Scalars.intValueExact(page), ratio))
              sinfoniettaComponent.repaint();
          }

          @Override
          public void stopped() {
            // TODO SNF not clear what caused stop
            // if (pagesContainer.setPage(0, RealScalar.ZERO))
            // sinfoniettaComponent.repaint();
            sinfoniettaSide.setVisible(true);
            playalong = null;
          }
        };
        long period = SI.MILLISECONDS.longValue(GLOBAL.repaint_period);
        timer.schedule(playalong.timerTask, 0, period);
      } catch (Exception exception) {
        exception.printStackTrace();
      }
    else
      stopPlay();
    // ---
    sinfoniettaSide.setVisible(Objects.isNull(playalong));
    jContentPane.validate();
  }

  private void stopPlay() {
    if (Objects.nonNull(playalong)) {
      playalong.stop();
      playalong = null;
      sinfoniettaComponent.repaint();
    }
  }

  @Override
  public void lazyClicked(MouseEvent mouseEvent) {
    setShowList(false);
    if (TpfLocal.INSTANCE.getMidiPut().isRunning()) {
      sinfoniettaSide.setVisible(!sinfoniettaSide.isVisible());
    } else {
      sinfoniettaSide.setVisible(true);
    }
  }

  private void shutdown() {
    timer.cancel();
    stopPlay();
    TpfLocal.INSTANCE.shutdownMidiPut();
    LocalStatic.resourceLocator().trySave(pieceParam);
  }

  static void main() {
    ProcessLeaseGuard processLeaseGuard = new ProcessLeaseGuard(Sinfonietta.class.getName());
    Optional<Lease> optional = processLeaseGuard.tryAcquire();
    if (optional.isPresent()) {
      Lease lease = optional.orElseThrow();
      StaticHelper.setup();
      GLOBAL.lookAndFeels.updateComponentTreeUI();
      Optional<ConfigParam> config = DialogFieldsEditor.block(null, GLOBAL, "Configuration", GLOBAL);
      if (config.isPresent()) {
        LocalStatic.resourceLocator().trySave(GLOBAL);
        GLOBAL.lookAndFeels.updateComponentTreeUI();
        Sinfonietta sinfonietta = new Sinfonietta();
        JFrame jFrame = sinfonietta.jFrame;
        jFrame.setUndecorated(GLOBAL.undecorated);
        WindowClosed.runs(jFrame, sinfonietta::shutdown);
        WindowClosed.runs(jFrame, lease::close);
        SwingUtilities.invokeLater(() -> {
          CtrlW.closes(jFrame);
          jFrame.setVisible(true);
        });
      }
    }
  }
}
