/*
 * Copyright (c) 2022-2026 ChilliBits. All rights reserved.
 */

package com.spicelang.intellij.spice;

import com.intellij.lang.PsiBuilder;
import com.intellij.lang.parser.GeneratedParserUtilBase;
import com.intellij.psi.tree.IElementType;
import com.intellij.psi.tree.TokenSet;
import com.spicelang.intellij.spice.psi.SpiceTypes;
import org.jetbrains.annotations.NotNull;

/**
 * Error recovery of the parser. The grammar only calls it, if nothing else matches, so it cannot change how valid code is parsed.
 * Without it, everything behind the first syntax error would be missing in the structure view.
 */
public class SpiceParserUtil extends GeneratedParserUtilBase {

    private static final String MESSAGE = "Syntax error";

    // Tokens, that start a top level declaration, if they are not indented
    private static final TokenSet DECLARATION_STARTS = TokenSet.create(SpiceTypes.PUBLIC, SpiceTypes.TYPE, SpiceTypes.IMPORT,
            SpiceTypes.EXT, SpiceTypes.F, SpiceTypes.P, SpiceTypes.CONST, SpiceTypes.INLINE, SpiceTypes.TOPLEVEL_ATTR_PREAMBLE,
            SpiceTypes.MOD_ATTR_PREAMBLE);
    // Tokens, that do not start a top level declaration, even if they are not indented
    private static final TokenSet BLOCK_PARTS = TokenSet.create(SpiceTypes.LBRACE, SpiceTypes.RBRACE, SpiceTypes.RPAREN,
            SpiceTypes.RBRACKET);

    /** Skips to the next line, that is not indented, where the next top level declaration is expected */
    public static boolean skipBrokenDeclaration(@NotNull PsiBuilder b, int level) {
        if (b.eof()) return false;
        PsiBuilder.Marker marker = b.mark();
        do {
            b.advanceLexer();
        } while (!b.eof() && (!isAtLineStart(b, false) || BLOCK_PARTS.contains(b.getTokenType())));
        marker.error(MESSAGE);
        return true;
    }

    /**
     * Skips a broken statement or member of a type: up to its semicolon, the end of its block or of its line. Stops in front of the
     * closing brace of the surrounding block and of a top level declaration, as then the closing brace is probably missing
     */
    public static boolean skipBrokenLine(@NotNull PsiBuilder b, int level) {
        if (b.eof() || b.getTokenType() == SpiceTypes.RBRACE || isDeclarationStart(b)) return false;
        PsiBuilder.Marker marker = b.mark();
        int depth = 0;
        while (true) {
            IElementType type = b.getTokenType();
            b.advanceLexer();
            if (type == SpiceTypes.LBRACE) depth++;
            else if (type == SpiceTypes.RBRACE) depth--;

            if (b.eof() || isDeclarationStart(b)) break;
            if (depth == 0 && (type == SpiceTypes.SEMICOLON || type == SpiceTypes.RBRACE
                    || b.getTokenType() == SpiceTypes.RBRACE || isAtLineStart(b, true))) break;
        }
        marker.error(MESSAGE);
        return true;
    }

    private static boolean isDeclarationStart(@NotNull PsiBuilder b) {
        return DECLARATION_STARTS.contains(b.getTokenType()) && isAtLineStart(b, false);
    }

    /** Whether the current token is the first one of its line, optionally behind an indentation */
    private static boolean isAtLineStart(@NotNull PsiBuilder b, boolean indented) {
        CharSequence text = b.getOriginalText();
        int offset = b.getCurrentOffset() - 1;
        while (indented && offset >= 0 && (text.charAt(offset) == ' ' || text.charAt(offset) == '\t')) offset--;
        return offset < 0 || text.charAt(offset) == '\n' || text.charAt(offset) == '\r';
    }
}
