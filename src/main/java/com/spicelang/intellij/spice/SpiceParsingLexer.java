/*
 * Copyright (c) 2022-2026 ChilliBits. All rights reserved.
 */

package com.spicelang.intellij.spice;

import com.intellij.lexer.DelegateLexer;
import com.intellij.psi.tree.IElementType;
import com.intellij.psi.tree.TokenSet;
import com.spicelang.intellij.spice.psi.SpiceTypes;
import org.jetbrains.annotations.Nullable;

/**
 * Lexer of the parser. The names of the builtin functions are no keywords of Spice, so they can also name variables. The syntax
 * highlighter tells them apart, the parser must not.
 */
final class SpiceParsingLexer extends DelegateLexer {

    private static final TokenSet BUILTINS = TokenSet.create(SpiceTypes.PRINTF, SpiceTypes.SIZEOF, SpiceTypes.ALIGNOF,
            SpiceTypes.TYPEID, SpiceTypes.LEN, SpiceTypes.PANIC, SpiceTypes.SYSCALL);

    SpiceParsingLexer() {
        super(new SpiceLexerAdapter());
    }

    @Nullable
    @Override
    public IElementType getTokenType() {
        IElementType type = super.getTokenType();
        return BUILTINS.contains(type) ? SpiceTypes.IDENTIFIER : type;
    }
}
