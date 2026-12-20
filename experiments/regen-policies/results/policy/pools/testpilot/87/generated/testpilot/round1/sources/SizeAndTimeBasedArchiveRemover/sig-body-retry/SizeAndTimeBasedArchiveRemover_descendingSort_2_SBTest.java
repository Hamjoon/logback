package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.rolling.FileNamePattern;
import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.TemporaryFolder;

import java.io.File;
import java.io.IOException;
import java.time.Instant;
import java.util.Arrays;

import static org.junit.Assert.*;

public class SizeAndTimeBasedArchiveRemover_descendingSort_2_SBTest {

    @Rule
    public TemporaryFolder folder = new TemporaryFolder();

    /**
     * Minimal concrete subclass that supplies the regex needed for the test.
     * It also provides a constructor that satisfies the superclass requirements.
     */
    private static class TestRemover extends SizeAndTimeBasedArchiveRemover {

        /** construct with dummy arguments – they are not used by {@code descendingSort} */
        public TestRemover() {
            // a dummy FileNamePattern (the pattern itself is irrelevant for the test)
            super(new FileNamePattern("log-%i.txt", new ContextBase()), null);
        }

        // The parent class expects a stem regex that contains a capturing group for the index.
        // For the test we simply ignore the instant and return a regex that matches
        // file names like "log-<index>.txt".
        @Override
        protected String createStemRegex(Instant instant) {
            // group 1 captures the numeric index
            return "log-(\\d+)\\.txt";
        }

        // The abstract methods of the parent class are not used by descendingSort,
        // so we provide dummy implementations.
        @Override
        protected String getCurrentFileNamePattern() {
            return null;
        }

        @Override
        protected boolean isFileNamePatternSupported() {
            return true;
        }

        @Override
        protected void deleteFile(File file) {
            // no‑op for the test
        }
    }

    @Test
    public void testDescendingSort() throws IOException {
        // create files with various indices and one without an index
        File f1 = folder.newFile("log-1.txt");
        File f2 = folder.newFile("log-3.txt");
        File f3 = folder.newFile("log.txt");      // no index
        File f4 = folder.newFile("log-2.txt");

        File[] files = new File[]{f1, f2, f3, f4};

        // shuffle the array to ensure the sorter really reorders it
        Arrays.sort(files, (a, b) -> a.getName().compareTo(b.getName()));

        TestRemover remover = new TestRemover();

        // invoke the protected method via reflection
        try {
            java.lang.reflect.Method m = SizeAndTimeBasedArchiveRemover.class
                    .getDeclaredMethod("descendingSort", File[].class, Instant.class);
            m.setAccessible(true);
            m.invoke(remover, files, Instant.now());
        } catch (Exception e) {
            fail("Reflection invocation failed: " + e);
        }

        // Expected order: highest index first, then lower indices, finally the file without index
        String[] expectedOrder = {"log-3.txt", "log-2.txt", "log-1.txt", "log.txt"};
        for (int i = 0; i < expectedOrder.length; i++) {
            assertEquals("File at position " + i + " is not in expected order",
                    expectedOrder[i], files[i].getName());
        }
    }
}
