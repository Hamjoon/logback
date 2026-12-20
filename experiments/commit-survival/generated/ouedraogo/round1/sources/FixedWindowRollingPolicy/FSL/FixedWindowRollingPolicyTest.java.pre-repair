package ch.qos.logback.core.rolling;

import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.rolling.helper.CompressionMode;
import ch.qos.logback.core.rolling.helper.FileNamePattern;
import ch.qos.logback.core.rolling.helper.RenameUtil;
import ch.qos.logback.core.rolling.helper.Compressor;
import ch.qos.logback.core.rolling.RolloverFailure;
import org.junit.Test;
import org.junit.Rule;
import org.junit.rules.TemporaryFolder;

import java.io.File;
import java.io.IOException;
import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class FixedWindowRollingPolicyTest {

    @Rule
    public TemporaryFolder temporaryFolder = new TemporaryFolder();

    /** Utility to set a private or package‑private field via reflection. */
    private static void setField(Object target, String fieldName, Object value) {
        try {
            Field f = target.getClass().getDeclaredField(fieldName);
            f.setAccessible(true);
            f.set(target, value);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    /** Utility to get a private or package‑private field via reflection. */
    private static Object getField(Object target, String fieldName) {
        try {
            Field f = target.getClass().getDeclaredField(fieldName);
            f.setAccessible(true);
            return f.get(target);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    /** Helper that creates a Fully initialised FixedWindowRollingPolicy for the given pattern. */
    private FixedWindowRollingPolicy createPolicy(String pattern, CompressionMode mode,
                                                  int minIdx, int maxIdx,
                                                  File activeFile) throws IOException {
        FixedWindowRollingPolicy policy = new FixedWindowRollingPolicy();

        // set a (dummy) context – the concrete implementation of Context is not required
        setField(policy, "context", (Context) null);

        // set the raw file property (parent file name) that RollingPolicyBase expects
        setField(policy, "parentRawFileProperty", activeFile.getAbsolutePath());

        // set the file name pattern string; the superclass will later turn this into a FileNamePattern
        policy.setFileNamePattern(pattern);

        // set min / max indexes
        policy.setMinIndex(minIdx);
        policy.setMaxIndex(maxIdx);

        // set compression mode (the field lives in RollingPolicyBase)
        setField(policy, "compressionMode", mode);

        // initialise the internal FileNamePattern now (normally done inside start())
        FileNamePattern fnp = new FileNamePattern(pattern, null);
        setField(policy, "fileNamePattern", fnp);

        // initialise the Zip entry pattern if needed
        if (mode == CompressionMode.ZIP) {
            // invoke the private method transformFileNamePatternFromInt2Date via reflection
            try {
                java.lang.reflect.Method m = FixedWindowRollingPolicy.class
                        .getDeclaredMethod("transformFileNamePatternFromInt2Date", String.class);
                m.setAccessible(true);
                String zipPattern = (String) m.invoke(policy, pattern);
                FileNamePattern zipFnp = new FileNamePattern(zipPattern, null);
                setField(policy, "zipEntryFileNamePattern", zipFnp);
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        }

        // initialise util and compressor (normally done in start())
        RenameUtil util = new RenameUtil();
        setField(policy, "util", util);
        Compressor compressor = new Compressor(mode);
        setField(policy, "compressor", compressor);

        return policy;
    }

    @Test(expected = IllegalStateException.class)
    public void testStartThrowsWhenFileNamePatternNotSet() throws Exception {
        FixedWindowRollingPolicy policy = new FixedWindowRollingPolicy();

        // set a dummy parent raw file property so that the later check passes
        setField(policy, "parentRawFileProperty", "dummy.log");

        // do NOT set fileNamePatternStr (the public setter is not called)
        policy.start(); // should throw because fileNamePatternStr == null
    }

    @Test(expected = IllegalStateException.class)
    public void testStartThrowsWhenParentFileNotSet() throws Exception {
        FixedWindowRollingPolicy policy = new FixedWindowRollingPolicy();

        // set a valid file name pattern
        policy.setFileNamePattern("log-%i.txt");

        // deliberately leave parentRawFileProperty null
        setField(policy, "parentRawFileProperty", null);

        policy.start(); // should throw because the parent file name is missing
    }

    @Test
    public void testStartAdjustsMaxIndexWhenSmallerThanMinIndex() throws Exception {
        FixedWindowRollingPolicy policy = new FixedWindowRollingPolicy();

        // give it a dummy pattern and a dummy parent file
        policy.setFileNamePattern("log-%i.txt");
        setField(policy, "parentRawFileProperty", "dummy.log");

        // set indexes such that max < min
        policy.setMinIndex(5);
        policy.setMaxIndex(3);

        // start – this should adjust maxIndex to equal minIndex (5)
        policy.start();

        assertEquals(5, policy.getMaxIndex());
        assertEquals(5, policy.getMinIndex());
    }

    @Test
    public void testStartReducesLargeWindowSize() throws Exception {
        FixedWindowRollingPolicy policy = new FixedWindowRollingPolicy();

        policy.setFileNamePattern("log-%i.txt");
        setField(policy, "parentRawFileProperty", "dummy.log");

        // set a window larger than the default max (20)
        policy.setMinIndex(1);
        policy.setMaxIndex(30); // > 1 + 20

        policy.start();

        // after start the maxIndex must be minIndex + MAX_WINDOW_SIZE (20)
        // The constant is private, but we know the default value.
        assertEquals(21, policy.getMaxIndex()); // 1 + 20
        assertEquals(1, policy.getMinIndex());
    }

    @Test
    public void testRolloverRenamesFiles() throws Exception {
        // ----- prepare a temporary directory with a few files -----
        File dir = temporaryFolder.newFolder("rolloverTest");
        File active = new File(dir, "active.log");
        assertTrue(active.createNewFile());

        File f1 = new File(dir, "log-1.txt");
        File f2 = new File(dir, "log-2.txt");
        File f3 = new File(dir, "log-3.txt");
        assertTrue(f1.createNewFile());
        assertTrue(f2.createNewFile());
        assertTrue(f3.createNewFile());

        // write distinct content so we can later check that files were really renamed
        java.nio.file.Files.write(f1.toPath(), "ONE".getBytes());
        java.nio.file.Files.write(f2.toPath(), "TWO".getBytes());
        java.nio.file.Files.write(f3.toPath(), "THREE".getBytes());

        String pattern = new File(dir, "log-%i.txt").getAbsolutePath();

        // ----- build the policy in a state ready for rollover -----
        FixedWindowRollingPolicy policy = createPolicy(
                pattern,
                CompressionMode.NONE,
                1,
                3,
                active);

        // sanity checks before rollover
        assertTrue(active.exists());
        assertTrue(f1.exists());
        assertTrue(f2.exists());
        assertTrue(f3.exists());

        // ----- invoke rollover -----
        policy.rollover();

        // ----- verify the expected file set after rollover -----
        // log-3.txt should have been deleted (the original) and then received the content of log-2.txt
        File after3 = new File(dir, "log-3.txt");
        File after2 = new File(dir, "log-2.txt");
        File after1 = new File(dir, "log-1.txt");
        File afterActive = new File(dir, "active.log"); // should have been renamed to log-1.txt, so it no longer exists

        assertFalse(afterActive.exists()); // original active file should be gone
        assertTrue(after1.exists());
        assertTrue(after2.exists());
        assertTrue(after3.exists());

        // Verify that the content has been shifted correctly
        assertEquals("ONE", new String(java.nio.file.Files.readAllBytes(after1.toPath())));
        assertEquals("TWO", new String(java.nio.file.Files.readAllBytes(after2.toPath())));
        assertEquals("THREE", new String(java.nio.file.Files.readAllBytes(after3.toPath())));
    }

    @Test
    public void testGetActiveFileNameReturnsParentRawFileProperty() throws Exception {
        FixedWindowRollingPolicy policy = new FixedWindowRollingPolicy();

        // set the hidden field that RollingPolicyBase uses to store the parent file name
        setField(policy, "parentRawFileProperty", "myParent.log");

        assertEquals("myParent.log", policy.getActiveFileName());
    }
}
