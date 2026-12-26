/*
 * Copyright (c) 2022-2026 ChilliBits. All rights reserved.
 */

package com.spicelang.intellij.spice;

import com.intellij.codeInsight.editorActions.SimpleTokenSetQuoteHandler;
import com.intellij.openapi.editor.highlighter.HighlighterIterator;
import com.intellij.psi.TokenType;
import com.spicelang.intellij.spice.psi.SpiceTypes;

/**
 * Inserts the closing quote of string and char literals and types over it.
 */
public class SpiceQuoteHandler extends SimpleTokenSetQuoteHandler {

    public SpiceQuoteHandler() {
        // A quote without a partner is a bad character
        super(SpiceTypes.STRING_LIT, SpiceTypes.CHAR_LIT, TokenType.BAD_CHARACTER);
    }

    @Override
    public boolean isClosingQuote(HighlighterIterator iterator, int offset) {
        return iterator.getTokenType() != TokenType.BAD_CHARACTER
                && iterator.getEnd() - iterator.getStart() > 1
                && super.isClosingQuote(iterator, offset);
    }
}
