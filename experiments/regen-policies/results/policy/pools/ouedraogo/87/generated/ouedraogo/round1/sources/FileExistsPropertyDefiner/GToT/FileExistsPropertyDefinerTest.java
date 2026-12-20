package ch.qos.logback.core.property;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.StatusManager;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.mockito.ArgumentCaptor;

import java.io.File;
import java.io.IOException;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class FileExistsPropertyDefinerTest {

    private FileExistsPropertyDefiner definer;
    private Context mockContext;
    private StatusManager mockStatusManager;

    @Before
    public void setUp() {
        // Create the object under test
        definer = new FileExistsPropertyDefiner();

        // Mock Context and StatusManager to capture error messages (if any)
        mockContext = mock(Context.class);
        mockStatusManager = mock(StatusManager.class);
        when(mockContext.getStatusManager()).thenReturn(mockStatusManager);

        // Attach the mocked context to the definer (inherited from ContextAwareBase)
        definer.setContext(mockContext);
    }

    @After
    public void tearDown() {
        definer = null;
        mockContext = null;
        mockStatusManager = null;
    }

    /**
     * Verify that the getter and setter for the {@code path} property work as expected.
     */
    @Test
    public void testSetAndGetPath() {
        String testPath = "/some/fake/path";
        definer.setPath(testPath);
        assertEquals("Getter should return the value set by the setter", testPath, definer.getPath());
    }

    /**
     * When the supplied path points to an existing file, {@code getPropertyValue}
     * must return the string "true".
     */
    @Test
    public void testGetPropertyValueWhenFileExists() throws IOException {
        // Create a temporary file that will definitely exist
        File tempFile = File.createTempFile("FileExistsPropertyDefinerTest", ".tmp");
        tempFile.deleteOnExit();

        definer.setPath(tempFile.getAbsolutePath());

        String result = definer.getPropertyValue();
        assertEquals("Existing file should yield \"true\"", "true", result);
    }

    /**
     * When the supplied path points to a non‑existing file, {@code getPropertyValue}
     * must return the string "false".
     */
    @Test
    public void testGetPropertyValueWhenFileDoesNotExist() {
        // Choose a path that is highly unlikely to exist
        String nonExistingPath = System.getProperty("java.io.tmpdir") + File.separator + "definitelyNotExistingFile_"
                + System.nanoTime();

        definer.setPath(nonExistingPath);
        String result = definer.getPropertyValue();
        assertEquals("Non‑existing file should yield \"false\"", "false", result);
    }

    /**
     * If the {@code path} property is {@code null}, {@code getPropertyValue}
     * must log an error and return {@code null}.
     */
    @Test
    public void testGetPropertyValueWhenPathIsNull() {
        definer.setPath(null);
        String result = definer.getPropertyValue();
        assertNull("Null path should result in null return value", result);

        // Verify that an error status was added
        verifyErrorLogged("The \"path\" property must be set.");
    }

    /**
     * If the {@code path} property is an empty string, {@code getPropertyValue}
     * must log an error and return {@code null}.
     */
    @Test
    public void testGetPropertyValueWhenPathIsEmpty() {
        definer.setPath("");
        String result = definer.getPropertyValue();
        assertNull("Empty path should result in null return value", result);
        verifyErrorLogged("The \"path\" property must be set.");
    }

    /**
     * If the {@code path} property consists only of whitespace characters,
     * {@code getPropertyValue} must log an error and return {@code null}.
     */
    @Test
    public void testGetPropertyValueWhenPathIsAllSpaces() {
        definer.setPath("   \t  \n");
        String result = definer.getPropertyValue();
        assertNull("All‑space path should result in null return value", result);
        verifyErrorLogged("The \"path\" property must be set.");
    }

    /**
     * Helper that verifies an error message was sent to the StatusManager.
     *
     * @param expectedMessage the exact message we expect to be logged
     */
    private void verifyErrorLogged(String expectedMessage) {
        // Capture the Status objects added to the StatusManager
        ArgumentCaptor<ch.qos.logback.core.status.Status> captor =
                ArgumentCaptor.forClass(ch.qos.logback.core.status.Status.class);
        verify(mockStatusManager, atLeastOnce()).add(captor.capture());

        boolean found = captor.getAllValues().stream()
                .anyMatch(status -> status.getMessage().equals(expectedMessage));
        assertTrue("Expected error message not found: " + expectedMessage, found);
    }
}
