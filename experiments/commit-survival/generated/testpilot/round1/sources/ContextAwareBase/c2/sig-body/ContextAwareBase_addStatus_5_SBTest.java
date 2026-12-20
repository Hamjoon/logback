package ch.qos.logback.core.spi;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.ErrorStatus;
import ch.qos.logback.core.status.InfoStatus;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import ch.qos.logback.core.status.WarnStatus;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;

/**
 * Tests for {@link ContextAwareBase#addStatus(Status)}.
 */
public class ContextAwareBase_addStatus_5_SBTest {

    @Test
    public void testAddStatus() {
        // Capture System.out to verify the warning printed when context is null
        PrintStream originalOut = System.out;
        ByteArrayOutputStream outContent = new ByteArrayOutputStream();
        System.setOut(new PrintStream(outContent));

        // Create a concrete instance of ContextAwareBase (anonymous subclass)
        ContextAwareBase base = new ContextAwareBase() {};

        // 1. Call addStatus with a null context – should print a warning once
        base.addStatus(new InfoStatus("first without context", base));
        String firstOutput = outContent.toString();
        assertThat(firstOutput, Matchers.containsString("LOGBACK: No context given for " + base));

        // Call again – warning must not be printed a second time
        base.addStatus(new WarnStatus("second without context", base));
        String secondOutput = outContent.toString();
        // The warning line should appear only once
        assertEquals(firstOutput, secondOutput);

        // 2. Set a mock context with a mock StatusManager and verify delegation
        Context mockContext = Mockito.mock(Context.class);
        StatusManager mockStatusManager = Mockito.mock(StatusManager.class);
        Mockito.when(mockContext.getStatusManager()).thenReturn(mockStatusManager);
        base.setContext(mockContext);

        // Use a mock Status to verify that it is passed to the StatusManager
        Status mockStatus = Mockito.mock(Status.class);
        base.addStatus(mockStatus);
        Mockito.verify(mockStatusManager, Mockito.times(1)).add(mockStatus);

        // Restore original System.out
        System.setOut(originalOut);
    }
}
