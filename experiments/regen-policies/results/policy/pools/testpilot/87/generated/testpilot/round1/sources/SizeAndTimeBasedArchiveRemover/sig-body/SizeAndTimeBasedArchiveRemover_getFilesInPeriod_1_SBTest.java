package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.rolling.helper.SizeAndTimeBasedArchiveRemover;
import ch.qos.logback.core.rolling.helper.FileNamePattern;
import org.junit.Test;
import org.mockito.Mockito;

import java.io.File;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Instant;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import static org.junit.Assert.*;

public class SizeAndTimeBasedArchiveRemover_getFilesInPeriod_1_SBTest {

    @Test
    public void testGetFilesInPeriod() throws Exception {
        // ----- arrange -------------------------------------------------------
        // create a temporary directory that will act as the archive folder
        Path tempDir = Files.createTempDirectory("logback-test-");
        tempDir.toFile().deleteOnExit();

        // create a single file that should be discovered by the method
        File expectedFile = new File(tempDir.toFile(), "2023-01-01-0.log");
        assertTrue("Unable to create test file", expectedFile.createNewFile());
        expectedFile.deleteOnExit();

        // mock the FileNamePattern used inside the remover
        FileNamePattern mockPattern = Mockito.mock(FileNamePattern.class);
        // the remover will call convertMultipleArguments(instant, 0) – we return the absolute path of our file
        Mockito.when(mockPattern.convertMultipleArguments(Mockito.any(Instant.class), Mockito.eq(0)))
                .thenReturn(expectedFile.getAbsolutePath());

        // create a concrete instance of the remover that overrides the two helper methods
        SizeAndTimeBasedArchiveRemover remover = new SizeAndTimeBasedArchiveRemover() {
            @Override
            protected File getParentDir(File archive) {
                // simply return the parent directory of the archive file we constructed
                return archive.getParentFile();
            }

            @Override
            protected String createStemRegex(Instant instant) {
                // a regex that matches the name of the file we created
                return ".*\\.log";
            }
        };

        // inject the mocked FileNamePattern into the remover (the field is protected)
        Field patternField = SizeAndTimeBasedArchiveRemover.class.getDeclaredField("fileNamePattern");
        patternField.setAccessible(true);
        patternField.set(remover, mockPattern);

        // ----- act -----------------------------------------------------------
        // the method under test is protected – invoke it via reflection
        Method getFilesInPeriod = SizeAndTimeBasedArchiveRemover.class
                .getDeclaredMethod("getFilesInPeriod", Instant.class);
        getFilesInPeriod.setAccessible(true);
        File[] result = (File[]) getFilesInPeriod.invoke(remover, Instant.now());

        // ----- assert ---------------------------------------------------------
        assertNotNull("Result should not be null", result);
        assertThat("Exactly one file should be returned", result, arrayWithSize(1));
        assertThat("Returned file should be the one we created",
                result[0].getAbsolutePath(), is(equalTo(expectedFile.getAbsolutePath())));
    }
}
