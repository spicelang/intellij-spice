// This is a generated file. Not intended for manual editing.
package com.spicelang.intellij.spice.psi.impl;

import org.jetbrains.annotations.*;
import com.intellij.lang.ASTNode;
import com.intellij.psi.PsiElementVisitor;
import com.intellij.extapi.psi.ASTWrapperPsiElement;
import com.spicelang.intellij.spice.psi.*;

public class SpiceParamTypeImpl extends ASTWrapperPsiElement implements SpiceParamType {

  public SpiceParamTypeImpl(@NotNull ASTNode node) {
    super(node);
  }

  public void accept(@NotNull SpiceVisitor visitor) {
    visitor.visitParamType(this);
  }

  @Override
  public void accept(@NotNull PsiElementVisitor visitor) {
    if (visitor instanceof SpiceVisitor) accept((SpiceVisitor)visitor);
    else super.accept(visitor);
  }

  @Override
  @NotNull
  public SpiceDataType getDataType() {
    return findNotNullChildByClass(SpiceDataType.class);
  }

  @Override
  @Nullable
  public SpiceTernaryExpr getTernaryExpr() {
    return findChildByClass(SpiceTernaryExpr.class);
  }

}
