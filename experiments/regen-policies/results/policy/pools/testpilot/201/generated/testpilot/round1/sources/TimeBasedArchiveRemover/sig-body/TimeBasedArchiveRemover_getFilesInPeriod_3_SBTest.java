package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.pattern.Converter;
import org.junit.Test;
import org.mockito.Mockito;

import java.io.File;
import java.lang.reflect.Field;
import java.time.Instant;

import static org.junit.Assert.*;

public class TimeBasedArchiveRemover_getFilesInPeriod_3_SBTest {

    /**
     * Verifies that {@link TimeBasedArchiveRemover#getFilesInPeriod(java.time.Instant)} returns
     * an array containing the file when the resolved file exists and an empty array when it does not.
     */
    @Test
    public void testGetFilesInPeriod() throws Exception {
        // ----- arrange ---------------------------------------------------------

        // a real temporary file that definitely exists
        File existingFile = File.createTempFile("logback-test-", ".log");
        existingFile.deleteOnExit();

        // a mock Converter that will be used by TimeBasedArchiveRemover to turn an Instant
        // into a file name.  First it will return the path of the existing file,
        // later we will re‑program it to return a non‑existent file.
        @SuppressWarnings("unchecked")
        Converter<Instant> mockConverter = Mockito.mock(Converter.class);
        Mockito.when(mockConverter.convert(Mockito.any())).thenReturn(existingFile.getAbsolutePath());

        // a concrete subclass that exposes the protected method and allows us to inject the mock
        class TestRemover extends TimeBasedArchiveRemover {
            TestRemover() {
                // inject the mock converter into the private field `fileNamePattern`
                try {
                    Field f = TimeBasedArchiveRemover.class.getDeclaredField("fileNamePattern");
                    f.setAccessible(true);
                    f.set(this, mockConverter);
                } catch (ReflectiveOperationException e) {
                    throw new RuntimeException(e);
                }
            }

            // expose the protected method for the test
            File[] invokeGetFilesInPeriod(Instant instant) {
                return getFilesInPeriod(instant);
            }
        }

        TestRemover remover = new TestRemover();
        Instant now = Instant.now();

        // ----- act & assert (existing file) ------------------------------------

        File[] resultWhenExists = remover.invokeGetFilesInPeriod(now);
        assertNotNull("Result must not be null", resultWhenExists);
        assertEquals("Should return exactly one file when it exists", 1, resultWhenExists.length);
        assertEquals("Returned file should be the existing file",
                existingFile.getAbsolutePath(),
                resultWhenExists[0].getAbsolutePath());

        // ----- act & assert (non‑existing file) ---------------------------------

        // re‑program the mock to return a path that does not exist
        String nonExistingPath = existingFile.getAbsolutePath() + ".doesNotExist";
        Mockito.when(mockConverter.convert(Mockito.any())).thenReturn(nonExistingPath);

        File[] resultWhenMissing = remover.invokeGetFilesInPeriod(now);
        assertNotNull("Result must not be null", resultWhenMissing);
        assertEquals("Should return an empty array when the file does not exist", 0, resultWhenMissing.length);
    }
}
