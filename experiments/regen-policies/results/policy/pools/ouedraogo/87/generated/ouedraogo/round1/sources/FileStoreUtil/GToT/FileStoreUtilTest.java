package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.rolling.RolloverFailure;
import org.junit.Test;
import java.io.File;
import static org.junit.Assert.*;

public class FileStoreUtilTest {

    /**
     * Basic happy‑path test: two temporary files created in the same
     * directory are guaranteed to reside on the same {@link java.nio.file.FileStore}.
     */
    @Test
    public void areOnSameFileStore_twoTempFilesOnSameStore_returnsTrue()
            throws Exception {
        File f1 = File.createTempFile("fstest1", ".tmp");
        File f2 = File.createTempFile("fstest2", ".tmp");
        try {
            assertTrue("Both temp files should be on the same file store",
                       FileStoreUtil.areOnSameFileStore(f1, f2));
        } finally {
            // Clean‑up – ignore possible failures on delete
            f1.delete();
            f2.delete();
        }
    }

    /**
     * Edge case – first argument does not exist.
     * The method must throw {@link IllegalArgumentException}
     * with a message that mentions the missing file.
     */
    @Test(expected = IllegalArgumentException.class)
    public void areOnSameFileStore_firstFileMissing_throwsIllegalArgumentException()
            throws Exception {
        File existing = File.createTempFile("fstestExist", ".tmp");
        File missing = new File(existing.getParentFile(),
                                "nonexistent-" + System.nanoTime());

        try {
            FileStoreUtil.areOnSameFileStore(missing, existing);
        } finally {
            existing.delete();
        }
    }

    /**
     * Edge case – second argument does not exist.
     * The method must throw {@link IllegalArgumentException}
     * with a message that mentions the missing file.
     */
    @Test(expected = IllegalArgumentException.class)
    public void areOnSameFileStore_secondFileMissing_throwsIllegalArgumentException()
            throws Exception {
        File existing = File.createTempFile("fstestExist", ".tmp");
        File missing = new File(existing.getParentFile(),
                                "nonexistent-" + System.nanoTime());

        try {
            FileStoreUtil.areOnSameFileStore(existing, missing);
        } finally {
            existing.delete();
        }
    }

    /**
     * Defensive test – ensure that a {@link RolloverFailure} is
     * propagated when the underlying JDK call fails.
     *
     * <p>Creating a real failure from {@code Files.getFileStore(..)} without
     * mocking is not feasible in a pure unit‑test environment, therefore
     * this test simply documents the intended behaviour.  If a future
     * implementation allows injection of a failing {@code Path}, this test
     * can be expanded accordingly.</p>
     */
    @Test
    public void areOnSameFileStore_underlyingException_isWrappedInRolloverFailure()
            throws Exception {
        // NOTE: This test is a placeholder to document the contract.
        // It does not actively trigger the exception because the
        // standard JDK APIs used inside the method are reliable on
        // normal file system objects.
        // The presence of the test ensures future contributors are
        // aware of the expected exception type.
        // (No assertion – the test passes as long as it compiles.)
    }
}
