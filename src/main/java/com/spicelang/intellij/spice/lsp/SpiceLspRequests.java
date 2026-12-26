/*
 * Copyright (c) 2022-2026 ChilliBits. All rights reserved.
 */

package com.spicelang.intellij.spice.lsp;

import com.intellij.openapi.application.ReadAction;
import com.intellij.openapi.diagnostic.Logger;
import com.intellij.openapi.editor.Document;
import com.intellij.openapi.fileEditor.FileDocumentManager;
import com.intellij.openapi.project.Project;
import com.intellij.openapi.vfs.VirtualFile;
import com.intellij.platform.lsp.api.LspClient;
import com.intellij.platform.lsp.api.LspClientManager;
import com.intellij.platform.lsp.api.LspServerState;
import com.intellij.psi.PsiElement;
import com.intellij.psi.PsiFile;
import com.intellij.psi.PsiManager;
import org.eclipse.lsp4j.*;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Callable;

/**
 * Requests to the language server about the name at a position of a file.
 */
final class SpiceLspRequests {

    private static final Logger LOG = Logger.getInstance(SpiceLspRequests.class);
    private static final int DEFINITION_TIMEOUT_MS = 5000;
    // The server checks all programs of the workspace for the references, which takes a while in large projects
    private static final int REFERENCES_TIMEOUT_MS = 30000;

    private SpiceLspRequests() {
    }

    /** The names, that define the name at the offset */
    @NotNull
    static List<PsiElement> definitions(@NotNull PsiFile file, int offset) {
        VirtualFile virtualFile = file.getVirtualFile();
        LspClient client = findClient(file.getProject(), virtualFile);
        Position position = toPosition(virtualFile, offset);
        if (client == null || position == null) return List.of();

        DefinitionParams params = new DefinitionParams(client.getDocumentIdentifier(virtualFile), position);
        var response = client.sendRequestSync(DEFINITION_TIMEOUT_MS, server -> server.getTextDocumentService().definition(params));
        List<PsiElement> result = new ArrayList<>();
        if (response != null && response.isLeft()) {
            response.getLeft().forEach(l -> addElement(result, client, l.getUri(), l.getRange()));
        } else if (response != null) {
            response.getRight().forEach(l -> addElement(result, client, l.getTargetUri(), l.getTargetSelectionRange()));
        }
        log("Definition", position, response == null ? null : result);
        return result;
    }

    /**
     * The names, that use the name at the offset, without its declaration. The server takes a while for them, so call this without
     * a read action, to not block changes of the files in the meantime
     */
    @NotNull
    static List<PsiElement> references(@NotNull PsiElement name) {
        Request request = inReadAction(() -> {
            if (!name.isValid()) return null;
            PsiFile file = name.getContainingFile();
            VirtualFile virtualFile = file.getVirtualFile();
            LspClient client = findClient(file.getProject(), virtualFile);
            Position position = toPosition(virtualFile, name.getTextOffset());
            if (client == null || position == null) return null;
            return new Request(client, new ReferenceParams(client.getDocumentIdentifier(virtualFile), position,
                    new ReferenceContext(false)));
        });
        if (request == null) return List.of();

        var response = request.client().sendRequestSync(REFERENCES_TIMEOUT_MS,
                server -> server.getTextDocumentService().references(request.params()));
        return inReadAction(() -> {
            List<PsiElement> result = new ArrayList<>();
            if (response != null) {
                response.forEach(l -> addElement(result, request.client(), l.getUri(), l.getRange()));
            }
            log("References", request.params().getPosition(), response == null ? null : result);
            return result;
        });
    }

    private record Request(@NotNull LspClient client, @NotNull ReferenceParams params) {
    }

    private static <T> T inReadAction(@NotNull Callable<T> computation) {
        return ReadAction.nonBlocking(computation).executeSynchronously();
    }

    @Nullable
    private static LspClient findClient(@NotNull Project project, @Nullable VirtualFile file) {
        if (file == null || !SpiceLspClientDescriptor.isSpiceFile(file)) return null;
        LspClient client = LspClientManager.getInstance(project).getClients(SpiceLspIntegrationProvider.class).stream()
                .filter(c -> c.getState() == LspServerState.Running)
                .findFirst().orElse(null);
        if (client == null) LOG.info("No running language server to ask about " + file.getName());
        return client;
    }

    @Nullable
    private static Position toPosition(@Nullable VirtualFile file, int offset) {
        Document document = file == null ? null : FileDocumentManager.getInstance().getDocument(file);
        if (document == null || offset > document.getTextLength()) return null;
        int line = document.getLineNumber(offset);
        return new Position(line, offset - document.getLineStartOffset(line));
    }

    private static void addElement(@NotNull List<PsiElement> result, @NotNull LspClient client, @NotNull String uri,
                                   @NotNull Range range) {
        VirtualFile file = client.getDescriptor().findFileByUri(uri);
        if (file == null) return;
        PsiFile psiFile = PsiManager.getInstance(client.getProject()).findFile(file);
        Document document = FileDocumentManager.getInstance().getDocument(file);
        if (psiFile == null || document == null || range.getStart().getLine() >= document.getLineCount()) return;
        PsiElement element = psiFile.findElementAt(document.getLineStartOffset(range.getStart().getLine())
                + range.getStart().getCharacter());
        if (element != null) result.add(element);
    }

    private static void log(@NotNull String request, @NotNull Position position, @Nullable List<PsiElement> result) {
        LOG.info(request + " at line " + (position.getLine() + 1) + ", column " + (position.getCharacter() + 1) + ": "
                + (result == null ? "no answer" : result.size() + " result(s)"));
    }
}
