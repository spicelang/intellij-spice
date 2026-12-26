/*
 * Copyright (c) 2022-2026 ChilliBits. All rights reserved.
 */

package com.spicelang.intellij.spice;

import com.intellij.openapi.util.TextRange;
import com.intellij.psi.PsiComment;
import com.intellij.psi.PsiElement;
import com.intellij.psi.util.PsiTreeUtil;
import com.intellij.spellchecker.inspections.PlainTextSplitter;
import com.intellij.spellchecker.tokenizer.SpellcheckingStrategy;
import com.intellij.spellchecker.tokenizer.TokenConsumer;
import com.intellij.spellchecker.tokenizer.Tokenizer;
import com.spicelang.intellij.spice.psi.SpiceImportDef;
import com.spicelang.intellij.spice.psi.SpiceTypes;
import org.jetbrains.annotations.NotNull;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Checks the spelling of comments and string literals.
 */
public class SpiceSpellcheckingStrategy extends SpellcheckingStrategy {

    private static final Pattern ESCAPE_SEQUENCE = Pattern.compile("\\\\(x[0-9a-fA-F]{2}|u[0-9a-fA-F]{4}|.)");

    private static final Tokenizer<PsiElement> STRING_TOKENIZER = new Tokenizer<>() {
        @Override
        public void tokenize(@NotNull PsiElement element, @NotNull TokenConsumer consumer) {
            // Check the parts between the escape sequences. Otherwise, "\nfoo" would contain the word "nfoo"
            String text = element.getText();
            Matcher escape = ESCAPE_SEQUENCE.matcher(text);
            int start = 0;
            while (escape.find()) {
                consume(element, consumer, text, start, escape.start());
                start = escape.end();
            }
            consume(element, consumer, text, start, text.length());
        }

        private void consume(PsiElement element, TokenConsumer consumer, String text, int start, int end) {
            if (start < end) {
                consumer.consumeToken(element, text, false, 0, new TextRange(start, end), PlainTextSplitter.getInstance());
            }
        }
    };

    @NotNull
    @Override
    public Tokenizer<?> getTokenizer(PsiElement element) {
        if (element instanceof PsiComment) {
            return super.getTokenizer(element);
        }
        if (element.getNode() != null && element.getNode().getElementType() == SpiceTypes.STRING_LIT) {
            // Import paths consist of file names, not of words
            return PsiTreeUtil.getParentOfType(element, SpiceImportDef.class) == null ? STRING_TOKENIZER : EMPTY_TOKENIZER;
        }
        return EMPTY_TOKENIZER;
    }
}
