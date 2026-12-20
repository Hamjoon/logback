package ch.qos.logback.core.property;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.property.FileExistsPropertyDefiner;
import org.junit.Test;
import org.mockito.Mockito;

import java.io.File;

import static org.junit.Assert.assertEquals;

public class FileExistsPropertyDefiner_setPath_2_SDTest {

    @Test
    public void testSetPath() throws Exception {
        // ----- arrange -----
        // create a temporary file that definitely exists
        File existingFile = File.createTempFile("logback-test-", ".tmp");
        existingFile.deleteOnExit();

        // a path that does NOT exist
        String nonExistingPath = existingFile.getParent() + File.separator + "logback-nonexistent-" + System.nanoTime() + ".tmp";

        // mock a Logback Context (required by PropertyDefinerBase)
        Context mockContext = Mockito.mock(Context.class);
        // the mock does not need to do anything special for this test

        // ----- act & assert for existing file -----
        FileExistsPropertyDefiner definer = new FileExistsPropertyDefiner();
        definer.setContext(mockContext);
        definer.setPath(existingFile.getAbsolutePath());

        String resultExisting = definer.getPropertyValue();
        assertEquals("true", resultExisting);

        // ----- act & assert for non‑existing file -----
        definer.setPath(nonExistingPath);
        String resultNonExisting = definer.getPropertyValue();
        assertEquals("false", resultNonExisting);
    }
}
