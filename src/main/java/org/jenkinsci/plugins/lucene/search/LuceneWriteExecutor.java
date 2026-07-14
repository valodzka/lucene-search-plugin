package org.jenkinsci.plugins.lucene.search;

import java.io.IOException;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

final class LuceneWriteExecutor {

    private static final ExecutorService EXECUTOR = Executors.newSingleThreadExecutor(runnable -> {
        Thread thread = new Thread(runnable, "lucene-search-write");
        thread.setDaemon(true);
        return thread;
    });

    private LuceneWriteExecutor() {}

    static void run(WriteOperation operation) throws IOException {
        try {
            CompletableFuture.runAsync(
                            () -> {
                                try {
                                    operation.run();
                                } catch (IOException e) {
                                    throw new CompletionException(e);
                                }
                            },
                            EXECUTOR)
                    .join();
        } catch (CompletionException e) {
            Throwable cause = e.getCause();
            if (cause instanceof IOException) {
                throw (IOException) cause;
            }
            if (cause instanceof RuntimeException) {
                throw (RuntimeException) cause;
            }
            if (cause instanceof Error) {
                throw (Error) cause;
            }
            throw new IllegalStateException(cause);
        }
    }

    @FunctionalInterface
    interface WriteOperation {
        void run() throws IOException;
    }
}
