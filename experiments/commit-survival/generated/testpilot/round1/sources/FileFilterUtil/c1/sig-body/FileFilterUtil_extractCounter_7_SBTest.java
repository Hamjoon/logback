package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.rolling.helper.FileFilterUtil;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.io.File;
import java.io.IOException;

/**
 * Tests for {@link FileFilterUtil#extractCounter(File, String)}.
 */
public class FileFilterUtil_extractCounter_7_SBTest {

    @Test
    public void testExtractCounter() throws IOException {
        // ----- happy path ----------------------------------------------------
        // Create a temporary file with a name that matches the supplied regex.
        File tempDir = new File(System.getProperty("java.io.tmpdir"));
        File matchingFile = new File(tempDir, "mylog-42.log");
        // Ensure the file exists (it can be empty).
        assertTrue("Failed to create temporary file", matchingFile.createNewFile());

        try {
            // The regex captures the numeric part after the hyphen.
            String stemRegex = "mylog-(\\d+)\\.log";
            int counter = FileFilterUtil.extractCounter(matchingFile, stemRegex);
            assertEquals("The extracted counter should be 42", 42, counter);
        } finally {
            // Clean up the file regardless of test outcome.
            matchingFile.delete();
        }

        // ----- error path ----------------------------------------------------
        // Use a regex that does NOT match the file name to provoke an exception.
        File nonMatchingFile = new File(tempDir, "otherfile.log");
        assertTrue("Failed to create temporary file", nonMatchingFile.createNewFile());

        try {
            String badRegex = "doesnotmatch-(\\d+)\\.log";
            try {
                FileFilterUtil.extractCounter(nonMatchingFile, badRegex);
                fail("Expected IllegalStateException because the regex does not match the file name");
            } catch (IllegalStateException ise) {
                // Verify that the exception message contains both the regex and the file name.
                String msg = ise.getMessage();
                assertThat(msg, allOf(
                        containsString(badRegex),
                        containsString(nonMatchingFile.getName())
                ));
            }
        } finally {
            nonMatchingFile.delete();
        }
    }
}
