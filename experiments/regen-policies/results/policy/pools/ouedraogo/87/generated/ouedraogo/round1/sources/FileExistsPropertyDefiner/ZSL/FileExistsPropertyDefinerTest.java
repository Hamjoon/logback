package ch.qos.logback.core.property;

import ch.qos.logback.core.PropertyDefinerBase;
import ch.qos.logback.core.util.OptionHelper;
import ch.qos.logback.core.spi.ContextAwareBase;
import ch.qos.logback.core.spi.PropertyDefiner;
import ch.qos.logback.core.spi.ContextAware;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.StatusManager;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.util.IncompatibleClassException;
import ch.qos.logback.core.util.DynamicClassLoadingException;
import ch.qos.logback.core.spi.PropertyContainer;
import ch.qos.logback.core.spi.ScanException;
import org.junit.Test;
import org.junit.Before;
import org.junit.After;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.io.File;
import java.io.IOException;

/**
 * Unit tests for {@link FileExistsPropertyDefiner}.
 *
 * The tests cover:
 * <ul>
 *   <li>Getter and setter for the {@code path} property.</li>
 *   <li>Behaviour when the {@code path} is null, empty or only whitespace.</li>
 *   <li>Behaviour when the file referenced by {@code path} exists.</li>
 *   <li>Behaviour when the file does not exist.</li>
 *   <li>Verification that an error is recorded via {@code addError} when the path is invalid.</li>
 * </ul>
 *
 * The test class uses a real temporary file on the file‑system to avoid any
 * mocking of {@link java.io.File}. Mockito is only used to spy on the
 * {@link FileExistsPropertyDefiner} instance so that we can verify that
 * {@code addError} is invoked with the expected message.
 */
public class FileExistsPropertyDefinerTest {

    private FileExistsPropertyDefiner definer;
    private FileExistsPropertyDefiner spyDefiner;

    @Before
    public void setUp() {
        definer = new FileExistsPropertyDefiner();
        // Spy allows us to verify calls to addError while preserving the original behaviour.
        spyDefiner = Mockito.spy(definer);
    }

    @After
    public void tearDown() {
        // No explicit tear‑down required; temporary files are cleaned up by the JVM.
    }

    /**
     * Verify that the getter returns exactly the value set by {@code setPath}.
     */
    @Test
    public void testSetAndGetPath() {
        String samplePath = "/tmp/sample.txt";
        definer.setPath(samplePath);
        assertEquals("Getter should return the value set by setter", samplePath, definer.getPath());
    }

    /**
     * When the path is {@code null}, {@code getPropertyValue} must return {@code null}
     * and record an error.
     */
    @Test
    public void testGetPropertyValueWhenPathIsNull() {
        // path is null by default – do not call setPath()
        assertNull("Property value should be null when path is not set", spyDefiner.getPropertyValue());

        // Verify that the correct error message was added.
        Mockito.verify(spyDefiner).addError("The \"path\" property must be set.");
    }

    /**
     * When the path is an empty string, the behaviour must be identical to the
     * {@code null} case.
     */
    @Test
    public void testGetPropertyValueWhenPathIsEmpty() {
        spyDefiner.setPath("");
        assertNull("Property value should be null when path is empty", spyDefiner.getPropertyValue());

        Mockito.verify(spyDefiner).addError("The \"path\" property must be set.");
    }

    /**
     * When the path consists only of whitespace characters, the behaviour must be
     * identical to the {@code null} case.
     */
    @Test
    public void testGetPropertyValueWhenPathIsWhitespace() {
        spyDefiner.setPath("   \t");
        assertNull("Property value should be null when path is only whitespace", spyDefiner.getPropertyValue());

        Mockito.verify(spyDefiner).addError("The \"path\" property must be set.");
    }

    /**
     * Verify that a true value is returned when the referenced file exists.
     */
    @Test
    public void testGetPropertyValueWhenFileExists() throws IOException {
        // Create a temporary file that will definitely exist.
        File tempFile = File.createTempFile("FileExistsPropertyDefinerTest", ".tmp");
        try {
            // Ensure the file exists (createTempFile already creates it)
            assertTrue("Temporary file must exist for this test", tempFile.exists());

            spyDefiner.setPath(tempFile.getAbsolutePath());
            String result = spyDefiner.getPropertyValue();

            assertEquals("When the file exists, getPropertyValue should return \"true\"",
                         "true", result);

            // No error should have been recorded.
            Mockito.verify(spyDefiner, Mockito.never()).addError(Mockito.anyString());
        } finally {
            // Clean up the temporary file.
            tempFile.delete();
        }
    }

    /**
     * Verify that a false value is returned when the referenced file does not exist.
     */
    @Test
    public void testGetPropertyValueWhenFileDoesNotExist() throws IOException {
        // Create a temporary file and delete it to guarantee non‑existence.
        File tempFile = File.createTempFile("FileExistsPropertyDefinerTest", ".tmp");
        assertTrue("Temp file must be created", tempFile.exists());

        // Delete the file so that the path points to a non‑existent file.
        assertTrue("Temp file should be deletable", tempFile.delete());
        assertFalse("Temp file must not exist after deletion", tempFile.exists());

        spyDefiner.setPath(tempFile.getAbsolutePath());
        String result = spyDefiner.getPropertyValue();

        assertEquals("When the file does not exist, getPropertyValue should return \"false\"",
                     "false", result);

        // No error should have been recorded.
        Mockito.verify(spyDefiner, Mockito.never()).addError(Mockito.anyString());
    }
}
