package ch.qos.logback.core.rolling;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.rolling.helper.CompressionMode;
import ch.qos.logback.core.rolling.helper.FileNamePattern;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class FixedWindowRollingPolicy_start_1_SBTest {

    @Test
    public void testStart() throws Exception {
        // ---------- Scenario 1 : No compression ----------
        FixedWindowRollingPolicy policyNoZip = new FixedWindowRollingPolicy();

        // Mock the Logback context – the policy only stores it, no further interaction is needed.
        Context mockContext = Mockito.mock(Context.class);
        policyNoZip.setContext(mockContext);

        // Required configuration: file name pattern, active log file, min/max index.
        policyNoZip.setFileNamePattern("test-%i.log");
        policyNoZip.setMinIndex(1);
        policyNoZip.setMaxIndex(5);
        // The original API expects a String for the compression mode.
        policyNoZip.setCompressionMode("NONE");

        // The policy expects the active log file to be available via the protected 'file' field.
        // We set it directly via reflection (the public setter does not exist in this version).
        Field fileField = FixedWindowRollingPolicy.class.getDeclaredField("file");
        fileField.setAccessible(true);
        fileField.set(policyNoZip, "test.log");

        // The start() method should complete without throwing.
        policyNoZip.start();

        // Verify internal state via reflection (fields are protected in the actual class).
        Field compressorField = FixedWindowRollingPolicy.class.getDeclaredField("compressor");
        compressorField.setAccessible(true);
        Object compressor = compressorField.get(policyNoZip);
        assertNotNull("Compressor should be instantiated", compressor);

        Field zipEntryPatternField = FixedWindowRollingPolicy.class.getDeclaredField("zipEntryFileNamePattern");
        zipEntryPatternField.setAccessible(true);
        Object zipEntryPattern = zipEntryPatternField.get(policyNoZip);
        assertNull("zipEntryFileNamePattern must be null when compression mode is NONE", zipEntryPattern);

        // ---------- Scenario 2 : ZIP compression ----------
        FixedWindowRollingPolicy policyZip = new FixedWindowRollingPolicy();

        policyZip.setContext(mockContext);
        policyZip.setFileNamePattern("test-%i.log");
        policyZip.setMinIndex(1);
        policyZip.setMaxIndex(5);
        policyZip.setCompressionMode("ZIP");

        // Set the active log file for the ZIP scenario as well.
        fileField.set(policyZip, "test.log");

        policyZip.start();

        // Compressor must still be present.
        Object compressorZip = compressorField.get(policyZip);
        assertNotNull("Compressor should be instantiated for ZIP mode", compressorZip);

        // zipEntryFileNamePattern must be created for ZIP mode.
        Object zipEntryPatternZip = zipEntryPatternField.get(policyZip);
        assertNotNull("zipEntryFileNamePattern must be created when compression mode is ZIP", zipEntryPatternZip);
        assertTrue("zipEntryFileNamePattern should be a FileNamePattern",
                zipEntryPatternZip instanceof FileNamePattern);

        // Verify that the pattern inside zipEntryFileNamePattern differs from the original integer‑based pattern.
        FileNamePattern originalPattern = new FileNamePattern("test-%i.log", mockContext);
        FileNamePattern transformedPattern = (FileNamePattern) zipEntryPatternZip;
        assertNotEquals("Transformed pattern must differ from the original integer pattern",
                originalPattern.getPattern(), transformedPattern.getPattern());

        // Clean up – stop the policies to avoid side effects in other tests.
        policyNoZip.stop();
        policyZip.stop();
    }
}
