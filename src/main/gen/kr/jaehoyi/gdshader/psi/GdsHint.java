// This is a generated file. Not intended for manual editing.
package kr.jaehoyi.gdshader.psi;

import java.util.List;
import org.jetbrains.annotations.*;
import com.intellij.psi.PsiElement;

public interface GdsHint extends PsiElement {

  @Nullable
  GdsEnumHint getEnumHint();

  @Nullable
  GdsInstanceIndexHint getInstanceIndexHint();

  @Nullable
  GdsMacroInvocation getMacroInvocation();

  @Nullable
  GdsRangeHint getRangeHint();

  @Nullable
  GdsSimpleHint getSimpleHint();

}
