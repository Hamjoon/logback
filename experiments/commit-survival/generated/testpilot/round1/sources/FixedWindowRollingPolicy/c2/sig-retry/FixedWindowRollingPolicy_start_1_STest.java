package ch.qos.logback.core.rolling;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.rolling.helper.CompressionMode;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

/**
 * Tests the {@link FixedWindowRollingPolicy#start()} method.
 * The test verifies that a correctly configured policy starts successfully,
 * that the compression mode is detected correctly (no compression in this case),
 * and that the internal {@code RenameUtil} is initialized.
 */
public class FixedWindowRollingPolicy_start_1_STest {

    @Test
    public void testStart() throws Exception {
        // Arrange: create a policy and configure it with a minimal, valid setup.
        FixedWindowRollingPolicy policy = new FixedWindowRollingPolicy();

        // Mock a Context – the policy only needs a non‑null context for start().
        Context mockContext = Mockito.mock(Context.class);
        policy.setContext(mockContext);

        // A file name pattern that contains the required integer token (%i) and no compression suffix.
        policy.setFileNamePattern("logs/app.%i.log");
        // The maximum index that the rolling policy may use.
        policy.setMaxIndex(3);

        // Act: invoke start().
        policy.start();

        // Assert: the policy should have started successfully.
        assertTrue("FixedWindowRollingPolicy should start with a valid configuration", policy.isStarted());

        // The compression mode should be NONE because the pattern does not request compression.
        assertEquals("Compression mode should be NONE for a pattern without compression suffix",
                CompressionMode.NONE, policy.getCompressionMode());

        // The RenameUtil should be non‑null after a successful start.
        Field renameUtilField = FixedWindowRollingPolicy.class.getDeclaredField("renameUtil");
        renameUtilField.setAccessible(true);
        Object renameUtil = renameUtilField.get(policy);
        assertNotNull("RenameUtil must be initialized after start()", renameUtil);

        // The file name pattern object should also be initialized.
        assertNotNull("FileNamePattern must be initialized after start()", policy.getFileNamePattern());
    }
}
