package ch.qos.logback.core.property;

import ch.qos.logback.core.property.FileExistsPropertyDefiner;
import org.junit.Test;
import org.mockito.Mockito;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

import static org.junit.Assert.*;

public class FileExistsPropertyDefiner_getPropertyValue_3_SBTest {

    @Test
    public void testGetPropertyValue() throws Exception {
        // 1. Null / empty path should log an error and return null
        FileExistsPropertyDefiner nullDefiner = Mockito.spy(new FileExistsPropertyDefiner());
        // path is null by default
        String nullResult = nullDefiner.getPropertyValue();
        assertNull(nullResult);
        Mockito.verify(nullDefiner).addError("The \"path\" property must be set.");

        // 2. Existing file should return "true"
        Path existingFile = Files.createTempFile("logback-test", ".tmp");
        existingFile.toFile().deleteOnExit();

        FileExistsPropertyDefiner existsDefiner = new FileExistsPropertyDefiner();
        existsDefiner.setPath(existingFile.toAbsolutePath().toString());
        String existsResult = existsDefiner.getPropertyValue();
        assertEquals("true", existsResult);

        // 3. Non‑existing file should return "false"
        Path nonExistingFile = Paths.get(existingFile.toAbsolutePath().toString() + "_does_not_exist");
        FileExistsPropertyDefiner notExistsDefiner = new FileExistsPropertyDefiner();
        notExistsDefiner.setPath(nonExistingFile.toString());
        String notExistsResult = notExistsDefiner.getPropertyValue();
        assertEquals("false", notExistsResult);
    }
}
