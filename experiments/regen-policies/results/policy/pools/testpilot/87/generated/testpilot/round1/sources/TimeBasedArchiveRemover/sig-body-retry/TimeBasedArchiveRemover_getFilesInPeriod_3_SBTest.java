package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.rolling.helper.FileNamePattern;
import ch.qos.logback.core.rolling.helper.RollingCalendar;
import org.junit.Test;
import org.mockito.Mockito;

import java.io.File;
import java.lang.reflect.Field;
import java.time.Instant;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class TimeBasedArchiveRemover_getFilesInPeriod_3_SBTest {

    /**
     * A thin concrete subclass that makes the protected {@code getFilesInPeriod}
     * method publicly accessible for testing and also exposes the
     * {@code fileExistsAndIsFile} method so it can be stubbed with Mockito.
     */
    private static class TestableTimeBasedArchiveRemover extends TimeBasedArchiveRemover {

        public TestableTimeBasedArchiveRemover() {
            // The real constructor requires a FileNamePattern and a RollingCalendar.
            // We provide dummy instances – they will be replaced via reflection in the test.
            super(new FileNamePattern("dummy", new ContextBase()), new RollingCalendar());
        }

        /** Expose the protected method for the test. */
        public File[] callGetFilesInPeriod(Instant instant) {
            return super.getFilesInPeriod(instant);
        }

        /** Make the protected method visible to Mockito stubbing. */
        @Override
        public boolean fileExistsAndIsFile(File file) {
            return super.fileExistsAndIsFile(file);
        }
    }

    @Test
    public void testGetFilesInPeriod() throws Exception {
        // ----- arrange -------------------------------------------------------
        // 1. a temporary file that will act as the "existing" archive file
        File existingFile = File.createTempFile("logback-test-", ".log");
        existingFile.deleteOnExit();

        // 2. mock a FileNamePattern that always returns the absolute path of the temp file
        FileNamePattern mockPattern = Mockito.mock(FileNamePattern.class);
        Mockito.when(mockPattern.convert(Mockito.any(Instant.class)))
               .thenReturn(existingFile.getAbsolutePath());

        // 3. instantiate the remover and inject the mock pattern via reflection
        TestableTimeBasedArchiveRemover remover = new TestableTimeBasedArchiveRemover();
        remover.setContext(new ContextBase()); // required by the base class

        Field patternField = TimeBasedArchiveRemover.class.getDeclaredField("fileNamePattern");
        patternField.setAccessible(true);
        patternField.set(remover, mockPattern);

        // 4. spy on the remover so we can stub the protected fileExistsAndIsFile method
        TestableTimeBasedArchiveRemover spyRemover = Mockito.spy(remover);

        // ----- act & assert (file exists) ------------------------------------
        Mockito.doReturn(true)
               .when(spyRemover)
               .fileExistsAndIsFile(Mockito.any(File.class));

        File[] resultWhenExists = spyRemover.callGetFilesInPeriod(Instant.now());

        assertThat("When the file exists, array should contain exactly that file",
                resultWhenExists, arrayWithSize(1));
        assertEquals("Returned file should be the temporary file we created",
                existingFile.getAbsolutePath(),
                resultWhenExists[0].getAbsolutePath());

        // ----- act & assert (file does NOT exist) ----------------------------
        Mockito.doReturn(false)
               .when(spyRemover)
               .fileExistsAndIsFile(Mockito.any(File.class));

        File[] resultWhenMissing = spyRemover.callGetFilesInPeriod(Instant.now());

        assertThat("When the file does not exist, the returned array should be empty",
                resultWhenMissing, arrayWithSize(0));
    }
}
