package ch.qos.logback.core.rolling;

import ch.qos.logback.core.rolling.helper.CompressionMode;
import org.junit.Test;
import org.mockito.Mockito;

import java.io.File;
import java.io.IOException;
import java.lang.reflect.Field;
import java.lang.reflect.Method;

import static org.junit.Assert.*;

public class SizeAndTimeBasedFNATP_computeCurrentPeriodsHighestCounterValue_3_SBTest {

    /**
     * Verify that {@code computeCurrentPeriodsHighestCounterValue(String)} correctly scans the
     * parent directory, finds the highest numeric counter among matching files and stores it in
     * {@code currentPeriodsCounter}. The test uses a concrete subclass that overrides the method
     * {@code getCurrentPeriodsFileNameWithoutCompressionSuffix()} so that the algorithm works on a
     * temporary directory we control.
     */
    @Test
    public void testComputeCurrentPeriodsHighestCounterValue() throws Exception {
        // -----------------------------------------------------------------
        // 1. Create a temporary directory and a set of files that match the stem
        // -----------------------------------------------------------------
        File tempDir = createTempDirectory();
        try {
            // files: logfile.1.log, logfile.2.log, logfile.10.log
            new File(tempDir, "logfile.1.log").createNewFile();
            new File(tempDir, "logfile.2.log").createNewFile();
            new File(tempDir, "logfile.10.log").createNewFile();
            // a non‑matching file – should be ignored
            new File(tempDir, "otherfile.log").createNewFile();

            // -----------------------------------------------------------------
            // 2. Build a SizeAndTimeBasedFNATP instance that points to the temp dir
            // -----------------------------------------------------------------
            String dummyPath = new File(tempDir, "logfile.log").getAbsolutePath();
            TestSizeAndTimeBasedFNATP<Object> fnatp = new TestSizeAndTimeBasedFNATP<>(dummyPath);

            // -----------------------------------------------------------------
            // 3. Mock a TimeBasedRollingPolicy (tbrp) – only the fields used in the
            //    method need to be stubbed.
            // -----------------------------------------------------------------
            TimeBasedRollingPolicy<Object> mockTbrp = Mockito.mock(TimeBasedRollingPolicy.class);
            Mockito.when(mockTbrp.getParentsRawFileProperty()).thenReturn(null);
            // compressionMode is a field in TimeBasedRollingPolicy; set it via reflection
            setField(mockTbrp, "compressionMode", CompressionMode.NONE);

            // inject the mock into the FNATP instance
            setField(fnatp, "tbrp", mockTbrp);

            // -----------------------------------------------------------------
            // 4. Invoke the method under test via reflection (it has package‑private visibility)
            // -----------------------------------------------------------------
            Method computeMethod = SizeAndTimeBasedFNATP.class
                    .getDeclaredMethod("computeCurrentPeriodsHighestCounterValue", String.class);
            computeMethod.setAccessible(true);
            computeMethod.invoke(fnatp, "logfile.*");

            // -----------------------------------------------------------------
            // 5. Verify that the highest counter (10) was stored
            // -----------------------------------------------------------------
            int counter = (int) getField(fnatp, "currentPeriodsCounter");
            assertEquals("The highest counter among matching files should be 10", 10, counter);
        } finally {
            // clean up the temporary directory
            deleteRecursively(tempDir);
        }
    }

    // -----------------------------------------------------------------
    // Helper utilities
    // -----------------------------------------------------------------
    private static File createTempDirectory() throws IOException {
        File temp = File.createTempFile("SizeAndTimeBasedFNATPTest", "");
        if (!temp.delete()) {
            throw new IOException("Could not delete temp file: " + temp.getAbsolutePath());
        }
        if (!temp.mkdir()) {
            throw new IOException("Could not create temp directory: " + temp.getAbsolutePath());
        }
        return temp;
    }

    private static void deleteRecursively(File f) {
        if (f.isDirectory()) {
            File[] children = f.listFiles();
            if (children != null) {
                for (File child : children) {
                    deleteRecursively(child);
                }
            }
        }
        f.delete();
    }

    private static void setField(Object target, String name, Object value) throws Exception {
        Field f = findField(target.getClass(), name);
        f.setAccessible(true);
        f.set(target, value);
    }

    private static Object getField(Object target, String name) throws Exception {
        Field f = findField(target.getClass(), name);
        f.setAccessible(true);
        return f.get(target);
    }

    private static Field findField(Class<?> clazz, String name) throws NoSuchFieldException {
        Class<?> c = clazz;
        while (c != null) {
            try {
                return c.getDeclaredField(name);
            } catch (NoSuchFieldException e) {
                c = c.getSuperclass();
            }
        }
        throw new NoSuchFieldException("Field '" + name + "' not found in class hierarchy of " + clazz);
    }

    /**
     * Minimal concrete subclass that only overrides the method used to locate the
     * current period's file name. All other behaviour is inherited from the real
     * {@link SizeAndTimeBasedFNATP}.
     */
    private static class TestSizeAndTimeBasedFNATP<E> extends SizeAndTimeBasedFNATP<E> {
        private final String path;

        TestSizeAndTimeBasedFNATP(String path) {
            this.path = path;
        }

        // The original method in the super‑type is {@code public}, so we must keep the same visibility.
        @Override
        public String getCurrentPeriodsFileNameWithoutCompressionSuffix() {
            return path;
        }
    }
}
