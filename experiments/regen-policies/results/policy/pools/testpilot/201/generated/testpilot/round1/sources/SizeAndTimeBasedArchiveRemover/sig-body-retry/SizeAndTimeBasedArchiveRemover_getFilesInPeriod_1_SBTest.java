package ch.qos.logback.core.rolling.helper;

import org.junit.Test;
import org.junit.After;
import org.junit.Before;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import org.mockito.Mockito;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.time.Instant;

/**
 * Tests the protected {@code getFilesInPeriod(Instant)} method of
 * {@link SizeAndTimeBasedArchiveRemover}.  The test creates a temporary directory
 * with a few files that either match or do not match the stem regex that the
 * remover builds.  A concrete subclass is used to expose the protected method
 * and to inject a mocked {@code FileNamePattern} together with deterministic
 * implementations of {@code getParentDir} and {@code createStemRegex}.
 */
public class SizeAndTimeBasedArchiveRemover_getFilesInPeriod_1_SBTest {

    private File tempDir;

    @Before
    public void setUp() throws IOException {
        tempDir = Files.createTempDirectory("satr-test-").toFile();
    }

    @After
    public void tearDown() {
        // delete the temporary files / directory
        if (tempDir != null && tempDir.isDirectory()) {
            for (File f : tempDir.listFiles()) {
                f.delete();
            }
            tempDir.delete();
        }
    }

    /**
     * Concrete subclass that simply forwards the constructor to the superclass
     * and makes {@code getFilesInPeriod} public.  The other helper methods are
     * stubbed in the test via a Mockito spy.
     */
    private static class TestRemover extends SizeAndTimeBasedArchiveRemover {

        TestRemover(FileNamePattern fileNamePattern,
                    RollingCalendar rollingCalendar) {
            super(fileNamePattern, rollingCalendar);
        }

        /** expose the protected method for the test */
        public File[] callGetFilesInPeriod(Instant instant) {
            return super.getFilesInPeriod(instant);
        }
    }

    @Test
    public void testGetFilesInPeriod() throws Exception {
        // --------------------------------------------------------------------
        // Arrange – create files that should be matched and one that should not
        // --------------------------------------------------------------------
        Instant instant = Instant.parse("2023-01-01T00:00:00Z");

        // matching files
        File f0 = new File(tempDir, "log-2023-01-01-0.log");
        File f1 = new File(tempDir, "log-2023-01-01-1.log");
        assertTrue("could not create matching file 0", f0.createNewFile());
        assertTrue("could not create matching file 1", f1.createNewFile());

        // non‑matching file
        File other = new File(tempDir, "other.log");
        assertTrue("could not create non‑matching file", other.createNewFile());

        // --------------------------------------------------------------------
        // Mock the FileNamePattern – only the first argument (index 0) is used
        // --------------------------------------------------------------------
        FileNamePattern mockPattern = Mockito.mock(FileNamePattern.class);
        // The remover will call convertMultipleArguments(instant, 0) to obtain a
        // representative archive file name.  We return the absolute path of f0.
        Mockito.when(mockPattern.convertMultipleArguments(instant, 0))
               .thenReturn(f0.getAbsolutePath());

        // --------------------------------------------------------------------
        // Mock the RollingCalendar – its behaviour is irrelevant for this test
        // --------------------------------------------------------------------
        RollingCalendar mockCalendar = Mockito.mock(RollingCalendar.class);

        // --------------------------------------------------------------------
        // The stem regex that should match the two "log‑2023‑01‑01‑*.log" files
        // --------------------------------------------------------------------
        String stemRegex = "log-2023-01-01-.*\\.log";

        // --------------------------------------------------------------------
        // Create the concrete remover instance and stub the helper methods
        // --------------------------------------------------------------------
        TestRemover realRemover = new TestRemover(mockPattern, mockCalendar);
        TestRemover remover = Mockito.spy(realRemover);

        // stub getParentDir to always return the temporary directory
        Mockito.doReturn(tempDir).when(remover).getParentDir(Mockito.any());

        // stub createStemRegex to return the pre‑configured regex
        Mockito.doReturn(stemRegex).when(remover).createStemRegex(Mockito.any());

        // --------------------------------------------------------------------
        // Act – invoke the method under test
        // --------------------------------------------------------------------
        File[] result = remover.callGetFilesInPeriod(instant);

        // --------------------------------------------------------------------
        // Assert – we should receive exactly the two matching files, order not important
        // --------------------------------------------------------------------
        assertNotNull("result should not be null", result);
        assertThat("exactly two files should be returned", result.length, is(2));

        // Convert to a collection of absolute paths for easier matching
        assertThat("result should contain both matching files",
                java.util.Arrays.asList(result),
                containsInAnyOrder(f0.getAbsoluteFile(), f1.getAbsoluteFile()));
    }
}
