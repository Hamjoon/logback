package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.PropertyModel;
import org.junit.Test;
import org.mockito.Mockito;

import java.io.File;
import java.io.IOException;

import static org.junit.Assert.*;

public class PropertyModelHandler_checkFileAttributeSanity_5_STest {

    @Test
    public void testCheckFileAttributeSanity() throws IOException {
        // -----------------------------------------------------------------
        // Prepare a handler with a mocked Context (the handler does not use
        // the context for the sanity check, but it expects one to be set).
        // -----------------------------------------------------------------
        PropertyModelHandler handler = new PropertyModelHandler();
        handler.setContext(Mockito.mock(Context.class));

        // -----------------------------------------------------------------
        // 1) No file attribute – the method should consider this sane.
        // -----------------------------------------------------------------
        PropertyModel noFile = new PropertyModel();
        assertTrue("When no file attribute is set the sanity check must succeed",
                handler.checkFileAttributeSanity(noFile));

        // -----------------------------------------------------------------
        // 2) Existing temporary file – the method should return true.
        // -----------------------------------------------------------------
        File temp = File.createTempFile("logback-test", ".tmp");
        temp.deleteOnExit(); // clean up after the test
        PropertyModel existingFile = new PropertyModel();
        existingFile.setFile(temp.getAbsolutePath());
        assertTrue("Existing file should be considered sane",
                handler.checkFileAttributeSanity(existingFile));

        // -----------------------------------------------------------------
        // 3) Non‑existent file – the method should return false.
        // -----------------------------------------------------------------
        PropertyModel missingFile = new PropertyModel();
        // Use a filename that is extremely unlikely to exist.
        missingFile.setFile("nonexistent_file_12345_abcdef.tmp");
        assertFalse("Missing file must be reported as not sane",
                handler.checkFileAttributeSanity(missingFile));
    }
}
