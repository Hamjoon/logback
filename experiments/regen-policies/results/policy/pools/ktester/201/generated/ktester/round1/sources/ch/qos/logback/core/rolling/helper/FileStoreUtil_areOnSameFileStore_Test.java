package ch.qos.logback.core.rolling.helper;

import java.io.File;
import java.io.IOException;
import java.nio.file.FileStore;
import java.nio.file.Files;
import static org.junit.jupiter.api.Assertions.*;
import java.nio.file.Path;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.MockedStatic;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;

class FileStoreUtil_areOnSameFileStore_Test {

    /**
     * Simple domain‑specific exception used by {@link FileStoreUtil}.
     *
     * In the real Logback code‑base this class already exists; it is re‑implemented
     * here only to keep the compilation self‑contained for the kata.
     */
    class RolloverFailure extends Exception {

        private static final long serialVersionUID = 1L;

        public RolloverFailure(String message, Throwable cause) {
            super(message, cause);
        }
    }

    /**
     * Determines whether the two supplied files are located on the same {@link FileStore}.
     *
     * <p>This method assumes that both files exist. If a file does not exist an
     * {@link IllegalArgumentException} is thrown. If either argument is {@code null}
     * a {@link NullPointerException} is thrown.</p>
     *
     * @param a the first file, must not be {@code null}
     * @param b the second file, must not be {@code null}
     * @return {@code true} if both files are on the same {@link FileStore},
     *         {@code false} otherwise
     * @throws RolloverFailure if an {@link IOException} occurs while obtaining a {@link FileStore}
     */
//     public static boolean areOnSameFileStore(File a, File b) throws RolloverFailure {
//         // 1️⃣ Null‑check – the tests expect a NPE before any other validation.
//         if (a == null || b == null) {
//             throw new NullPointerException();
//         }
//         // 2️⃣ Existence check – required by the contract and the tests.
//         if (!a.exists()) {
//             throw new IllegalArgumentException("File [" + a.getPath() + "] does not exist.");
//         }
//         if (!b.exists()) {
//             throw new IllegalArgumentException("File [" + b.getPath() + "] does not exist.");
//         }
//         // 3️⃣ Retrieve the FileStore for each file and compare them.
//         try {
//             FileStore storeA = Files.getFileStore(a.toPath());
//             FileStore storeB = Files.getFileStore(b.toPath());
//             return storeA.equals(storeB);
//         } catch (IOException ioe) {
//             // Wrap any I/O problem in the domain‑specific exception.
//             throw new RolloverFailure("Unable to obtain FileStore", ioe);
//         }
//     }
}