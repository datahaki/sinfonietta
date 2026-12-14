// code by jph
package snf.api;

import java.awt.Dimension;
import java.awt.image.BufferedImage;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import javax.imageio.ImageIO;

import ch.alpine.bridge.io.ResourceLocator;
import ch.alpine.sonata.enc.ScoreIO;
import ch.alpine.sonata.enc.ly.PagesParam;
import ch.alpine.sonata.scr.Score;
import ch.alpine.tensor.ext.Cache;
import snf.par.PlayalongParam;
import snf.stc.PagesCollection;

/** Image dimensions
 * 1920 x 1048 */
public class PieceContainer {
  private static final Cache<String, PieceContainer> CACHE = Cache.of(PieceContainer::new, 4);

  /** @param tag
   * @return */
  public static PieceContainer get(String tag) {
    return CACHE.apply(tag);
  }

  // ---
  private final String tag;
  private final ResourceLocator resourceLocator;
  private final List<BufferedImage> images = new ArrayList<>();
  private final Dimension dimension = new Dimension(1920, 1048);
  private final PagesParam pagesParam;
  private final PlayalongParam playalongParam;

  private PieceContainer(String tag) {
    this.tag = tag;
    resourceLocator = new ResourceLocator(PagesCollection.pieceFolder(tag));
    Score score = ScoreIO.read(resourceLocator.resolve("score.nvm"));
    playalongParam = resourceLocator.tryLoad(new PlayalongParam(score.getStaffPartition().length()));
    pagesParam = resourceLocator.tryLoad(new PagesParam());
    int count = 1;
    while (true) {
      Optional<BufferedImage> optional = readAsImage(count);
      if (optional.isPresent()) {
        BufferedImage bufferedImage = optional.orElseThrow();
        dimension.width = bufferedImage.getWidth();
        dimension.height = bufferedImage.getHeight();
        images.add(bufferedImage);
        ++count;
      } else
        break;
    }
  }

  public Optional<BufferedImage> readAsImage(int count) {
    Path file = resourceLocator.resolve("score-page" + count + ".png");
    if (Files.isRegularFile(file)) {
      try (InputStream inputStream = Files.newInputStream(file)) {
        return Optional.of(ImageIO.read(inputStream));
      } catch (Exception exception) {
        exception.printStackTrace();
      }
    }
    return Optional.empty();
  }

  public Dimension getDimension() {
    return dimension;
  }

  public String tag() {
    return tag;
  }

  public Score score() {
    return ScoreIO.read(resourceLocator.resolve("score.nvm"));
  }

  public PlayalongParam playalongParam() {
    return playalongParam;
  }

  public BufferedImage getImage(int index) {
    return images.get(index);
  }

  public int pageCount() {
    return images.size();
  }

  public PagesParam pagesParam() {
    return pagesParam;
  }

  public void manifestPlayalongParam() {
    resourceLocator.trySave(playalongParam);
  }

  public void manifestPagesParam() {
    resourceLocator.trySave(pagesParam);
  }
}
