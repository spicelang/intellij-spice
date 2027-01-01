/*
 * Copyright (c) 2022-2026 ChilliBits. All rights reserved.
 */

package com.spicelang.intellij.spice;

import com.intellij.util.indexing.DataIndexer;
import com.intellij.util.indexing.DefaultFileTypeSpecificInputFilter;
import com.intellij.util.indexing.FileBasedIndex;
import com.intellij.util.indexing.FileBasedIndexExtension;
import com.intellij.util.indexing.FileContent;
import com.intellij.util.indexing.ID;
import com.intellij.util.io.DataExternalizer;
import com.intellij.util.io.DataInputOutputUtil;
import com.intellij.util.io.EnumeratorStringDescriptor;
import com.intellij.util.io.KeyDescriptor;
import org.jetbrains.annotations.NotNull;

import java.io.DataInput;
import java.io.DataOutput;
import java.io.IOException;
import java.util.ArrayList;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Caches the names, that are declared in each Spice file, for go-to-symbol. The IDE keeps it up to date and stores it on disk, so
 * a file is only parsed again, after it changed.
 */
public class SpiceSymbolIndex extends FileBasedIndexExtension<String, List<SpiceSymbolIndex.Occurrence>> {

    public static final ID<String, List<Occurrence>> NAME = ID.create("spice.symbols");

    /** A declaration of a name in a file */
    public record Occurrence(int offset, @NotNull SpiceSymbolUtil.Kind kind) {
    }

    @NotNull
    @Override
    public ID<String, List<Occurrence>> getName() {
        return NAME;
    }

    // Has to be raised, whenever the grammar or the collected declarations change
    @Override
    public int getVersion() {
        return 2;
    }

    @Override
    public boolean dependsOnFileContent() {
        return true;
    }

    @NotNull
    @Override
    public FileBasedIndex.InputFilter getInputFilter() {
        return new DefaultFileTypeSpecificInputFilter(SpiceFileType.INSTANCE);
    }

    @NotNull
    @Override
    public DataIndexer<String, List<Occurrence>, FileContent> getIndexer() {
        return content -> {
            Map<String, List<Occurrence>> result = new HashMap<>();
            Deque<SpiceSymbolUtil.Declaration> pending =
                    new ArrayDeque<>(SpiceSymbolUtil.childDeclarations(content.getPsiFile()));
            while (!pending.isEmpty()) {
                SpiceSymbolUtil.Declaration declaration = pending.pop();
                pending.addAll(SpiceSymbolUtil.childDeclarations(declaration.element()));
                if (!declaration.isSearchable()) continue;
                result.computeIfAbsent(declaration.name(), name -> new ArrayList<>())
                        .add(new Occurrence(declaration.nameElement().getTextRange().getStartOffset(), declaration.kind()));
            }
            return result;
        };
    }

    @NotNull
    @Override
    public KeyDescriptor<String> getKeyDescriptor() {
        return EnumeratorStringDescriptor.INSTANCE;
    }

    @NotNull
    @Override
    public DataExternalizer<List<Occurrence>> getValueExternalizer() {
        return new DataExternalizer<>() {
            @Override
            public void save(@NotNull DataOutput out, List<Occurrence> occurrences) throws IOException {
                DataInputOutputUtil.writeSeq(out, occurrences, occurrence -> {
                    DataInputOutputUtil.writeINT(out, occurrence.offset());
                    DataInputOutputUtil.writeINT(out, occurrence.kind().ordinal());
                });
            }

            @Override
            public List<Occurrence> read(@NotNull DataInput in) throws IOException {
                return DataInputOutputUtil.readSeq(in, () -> new Occurrence(DataInputOutputUtil.readINT(in),
                        SpiceSymbolUtil.Kind.values()[DataInputOutputUtil.readINT(in)]));
            }
        };
    }
}
