package ch.qos.logback.core.property;

import ch.qos.logback.core.property.FileExistsPropertyDefiner;
import ch.qos.logback.core.PropertyDefinerBase;
import ch.qos.logback.core.util.OptionHelper;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Tests for {@link FileExistsPropertyDefiner#getPropertyValue()}.
 */
public class FileExistsPropertyDefiner_getPropertyValue_3_SBDTest {

    @Test
    public void testGetPropertyValue() throws IOException {
        // 1. Null/empty path -> should add an error and return null
        FileExistsPropertyDefiner definerWithNull = Mockito.spy(new FileExistsPropertyDefiner());
        definerWithNull.setPath(null);
        assertNull("When path is null, getPropertyValue should return null", definerWithNull.getPropertyValue());
        Mockito.verify(definerWithNull).addError(Mockito.eq("The \"path\" property must be set."));

        // 2. Existing file -> should return "true"
        Path tempFile = Files.createTempFile("logback-test-", ".tmp");
        try {
            FileExistsPropertyDefiner definerExists = new FileExistsPropertyDefiner();
            definerExists.setPath(tempFile.toAbsolutePath().toString());
            String resultExists = definerExists.getPropertyValue();
            assertEquals("When file exists, getPropertyValue should return \"true\"", "true", resultExists);
        } finally {
            Files.deleteIfExists(tempFile);
        }

        // 3. Non‑existent file -> should return "false"
        Path nonExistent = Files.createTempFile("logback-test-", ".tmp");
        Files.deleteIfExists(nonExistent); // ensure it does not exist
        FileExistsPropertyDefiner definerMissing = new FileExistsPropertyDefiner();
        definerMissing.setPath(nonExistent.toAbsolutePath().toString());
        String resultMissing = definerMissing.getPropertyValue();
        assertEquals("When file does not exist, getPropertyValue should return \"false\"", "false", resultMissing);
    }
}
