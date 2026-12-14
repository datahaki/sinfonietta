// code by jph
package snf;

import java.awt.Font;

import javax.swing.UIManager;

import ch.alpine.bridge.ref.FieldsEditorParam;
import ch.alpine.bridge.ref.util.ObjectProperties;
import ch.alpine.bridge.swing.CheckBoxIcon;
import ch.alpine.bridge.swing.UIManagerInt;

enum StaticHelper {
  ;
  public static void setup() {
    ObjectProperties.PRINT_FAIL_LOAD.set(true);
    ObjectProperties.PRINT_FAIL_SAVE.set(true);
    // --
    UIManager.put(UIManagerInt.ScrollBar_width.key(), FieldsEditorParam.GLOBAL.componentMinSize);
    FieldsEditorParam.GLOBAL.textFieldFont = new Font(Font.DIALOG, Font.PLAIN, 28);
    FieldsEditorParam.GLOBAL.textFieldFont_override = true;
    FieldsEditorParam.GLOBAL.componentMinSize_override = true;
    FieldsEditorParam.GLOBAL.componentMinSize = 50;
    FieldsEditorParam.GLOBAL.checkBoxParam.override = false;
    FieldsEditorParam.GLOBAL.checkBoxParam.icon = CheckBoxIcon.METRO;
    FieldsEditorParam.GLOBAL.checkBoxParam.size = 36;
  }
}
