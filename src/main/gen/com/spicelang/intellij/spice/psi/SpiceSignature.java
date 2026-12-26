// This is a generated file. Not intended for manual editing.
package com.spicelang.intellij.spice.psi;

import java.util.List;
import org.jetbrains.annotations.*;
import com.intellij.psi.PsiElement;

public interface SpiceSignature extends PsiElement {

  @Nullable
  SpiceDataType getDataType();

  @Nullable
  SpiceParamTypeLst getParamTypeLst();

  @Nullable
  SpiceSpecifierLst getSpecifierLst();

  @Nullable
  SpiceTypeLst getTypeLst();

}
