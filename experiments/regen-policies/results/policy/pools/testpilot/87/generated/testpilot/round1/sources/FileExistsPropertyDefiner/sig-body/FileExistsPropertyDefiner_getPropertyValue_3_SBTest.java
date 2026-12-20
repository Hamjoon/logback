package ch.qos.logback.core.property;

import ch.qos.logback.core.property.FileExistsPropertyDefiner;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

import java.io.File;
import java.io.IOException;

/**
 * Tests for {@link FileExistsPropertyDefiner#getPropertyValue()}.
 * The single test method covers the three logical branches:
 * <ul>
 *   <li>path not set → error added and null returned</li>
 *   <li>path points to an existing file → "true" returned</li>
 *   <li>path points to a non‑existing file → "false" returned</li>
 * </ul>
 */
public class FileExistsPropertyDefiner_getPropertyValue_3_SBTest {

    @Test
    public void testGetPropertyValue() throws IOException {
        // -----------------------------------------------------------------
        // 1. path not set (null) → error and null result
        // -----------------------------------------------------------------
        FileExistsPropertyDefiner definer = spy(new FileExistsPropertyDefiner());
        definer.setPath(null);
        assertNull("When path is null the property value must be null", definer.getPropertyValue());
        verify(definer).addError("The \"path\" property must be set.");

        // -----------------------------------------------------------------
        // 2. path points to an existing file → "true"
        // -----------------------------------------------------------------
        File existing = File.createTempFile("logback-test", ".tmp");
        existing.deleteOnExit(); // ensure cleanup
        definer.setPath(existing.getAbsolutePath());
        // reset interactions so that the previous verify does not interfere
        clearInvocations(definer);
        assertEquals("true", definer.getPropertyValue());

        // -----------------------------------------------------------------
        // 3. path points to a non‑existing file → "false"
        // -----------------------------------------------------------------
        String nonExistingPath = existing.getAbsolutePath() + ".doesNotExist";
        definer.setPath(nonExistingPath);
        clearInvocations(definer);
        assertEquals("false", definer.getPropertyValue());
    }
}
