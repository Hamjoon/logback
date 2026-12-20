package ch.qos.logback.core.property;

import ch.qos.logback.core.PropertyDefinerBase;
import ch.qos.logback.core.util.OptionHelper;
import ch.qos.logback.core.spi.ContextAwareBase;
import ch.qos.logback.core.spi.PropertyDefiner;
import ch.qos.logback.core.spi.ContextAware;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.StatusManager;
import ch.qos.logback.core.status.Status;
import org.junit.Test;
import org.junit.Before;
import org.junit.After;

import java.io.File;
import java.io.IOException;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class FileExistsPropertyDefinerTest {

    private FileExistsPropertyDefiner definer;

    @Before
    public void setUp() {
        definer = new FileExistsPropertyDefiner();
    }

    @After
    public void tearDown() {
        definer = null;
    }

    /**
     * Simple stub implementation of {@link Context} that provides a no‑op
     * {@link StatusManager}. This is sufficient for the {@code addError}
     * calls inside {@link PropertyDefinerBase}; we do not need to inspect the
     * generated {@link Status} objects for the purpose of these tests.
     */
    private static class SimpleContext implements Context {
        private final SimpleStatusManager statusManager = new SimpleStatusManager();

        @Override
        public String getName() { return "SimpleContext"; }

        @Override
        public void setName(String name) { /* no‑op */ }

        @Override
        public StatusManager getStatusManager() {
            return statusManager;
        }

        @Override
        public void addStatus(Status status) { statusManager.add(status); }

        @Override
        public void addInfo(String msg) { /* no‑op */ }

        @Override
        public void addInfo(String msg, Throwable ex) { /* no‑op */ }

        @Override
        public void addWarn(String msg) { /* no‑op */ }

        @Override
        public void addWarn(String msg, Throwable ex) { /* no‑op */ }

        @Override
        public void addError(String msg) { /* no‑op */ }

        @Override
        public void addError(String msg, Throwable ex) { /* no‑op */ }

        @Override
        public void reset() { /* no‑op */ }
    }

    /**
     * Very small {@link StatusManager} implementation that merely records
     * statuses in a list. It is used only to prove that a {@code Status}
     * object can be added without throwing an exception.
     */
    private static class SimpleStatusManager implements StatusManager {
        @Override public void add(Status status) { /* no‑op */ }
        @Override public void addAll(StatusManager sm) { /* no‑op */ }
        @Override public void addInfo(String msg) { /* no‑op */ }
        @Override public void addInfo(String msg, Throwable ex) { /* no‑op */ }
        @Override public void addWarn(String msg) { /* no‑op */ }
        @Override public void addWarn(String msg, Throwable ex) { /* no‑op */ }
        @Override public void addError(String msg) { /* no‑op */ }
        @Override public void addError(String msg, Throwable ex) { /* no‑op */ }
        @Override public int getCount() { return 0; }
        @Override public int getCountForLevel(int level) { return 0; }
        @Override public void reset() { /* no‑op */ }
        @Override public void setContext(Context context) { /* no‑op */ }
        @Override public Context getContext() { return null; }
    }

    @Test
    public void testSetAndGetPath() {
        String testPath = "/some/fake/path";
        definer.setPath(testPath);
        assertEquals("Path set via setPath should be returned by getPath", testPath, definer.getPath());
    }

    @Test
    public void testGetPropertyValueWhenPathIsNull() {
        // No path set -> should log an error and return null
        definer.setContext(new SimpleContext()); // ensure a context is present (not strictly required)
        assertNull("getPropertyValue should return null when path is not set", definer.getPropertyValue());
    }

    @Test
    public void testGetPropertyValueWhenPathIsEmpty() {
        definer.setPath("");
        definer.setContext(new SimpleContext());
        assertNull("getPropertyValue should return null when path is empty", definer.getPropertyValue());
    }

    @Test
    public void testGetPropertyValueFileExists() throws IOException {
        // Create a temporary file that definitely exists
        File tempFile = File.createTempFile("FileExistsPropertyDefinerTest", ".tmp");
        tempFile.deleteOnExit();

        definer.setPath(tempFile.getAbsolutePath());
        String result = definer.getPropertyValue();

        assertNotNull("Result must not be null when file exists", result);
        assertEquals("When the file exists the property value must be \"true\"", "true", result);
    }

    @Test
    public void testGetPropertyValueFileDoesNotExist() throws IOException {
        // Create a temporary file and delete it so the path points to a non‑existent file
        File tempFile = File.createTempFile("FileExistsPropertyDefinerTest", ".tmp");
        String path = tempFile.getAbsolutePath();
        assertTrue("Temp file should exist initially", tempFile.exists());

        // Delete the file to make the path invalid
        assertTrue("Temp file should be deletable", tempFile.delete());

        definer.setPath(path);
        String result = definer.getPropertyValue();

        assertNotNull("Result must not be null when file does not exist", result);
        assertEquals("When the file does not exist the property value must be \"false\"", "false", result);
    }

    @Test
    public void testBooleanAsStrConsistency() throws IOException {
        // Verify that the static helper from PropertyDefinerBase produces the same strings
        File tempFile = File.createTempFile("FileExistsPropertyDefinerTest", ".tmp");
        tempFile.deleteOnExit();

        definer.setPath(tempFile.getAbsolutePath());
        String actual = definer.getPropertyValue();

        // Use reflection to invoke the protected static method booleanAsStr
        try {
            java.lang.reflect.Method m = PropertyDefinerBase.class.getDeclaredMethod("booleanAsStr", boolean.class);
            m.setAccessible(true);
            String expectedTrue = (String) m.invoke(null, true);
            String expectedFalse = (String) m.invoke(null, false);

            assertThat("booleanAsStr(true) should be \"true\"", expectedTrue, is("true"));
            assertThat("booleanAsStr(false) should be \"false\"", expectedFalse, is("false"));
            assertEquals("Returned value must match booleanAsStr(true)", expectedTrue, actual);
        } catch (Exception e) {
            fail("Reflection on PropertyDefinerBase.booleanAsStr failed: " + e);
        }
    }
}
