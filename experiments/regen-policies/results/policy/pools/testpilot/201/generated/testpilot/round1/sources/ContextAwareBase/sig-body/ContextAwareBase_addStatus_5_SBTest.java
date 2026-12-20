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
        // Create a concrete instance of the abstract ContextAwareBase
        ContextAwareBase base = new ContextAwareBase() {};

        // -----------------------------------------------------------------
        // 1. Verify behavior when no context is set (warning printed only once)
        // -----------------------------------------------------------------
        // Capture System.out
        PrintStream originalOut = System.out;
        ByteArrayOutputStream outContent = new ByteArrayOutputStream();
        System.setOut(new PrintStream(outContent));

        // First call – should print the warning
        Status firstStatus = new InfoStatus("first without context", base);
        base.addStatus(firstStatus);
        String outputAfterFirst = outContent.toString();
        assertThat(outputAfterFirst, Matchers.containsString("LOGBACK: No context given for"));

        // Reset the buffer for the second call
        outContent.reset();

        // Second call – warning must NOT be printed again
        Status secondStatus = new WarnStatus("second without context", base);
        base.addStatus(secondStatus);
        String outputAfterSecond = outContent.toString();
        assertEquals("No additional warning should be printed when context is still null", "", outputAfterSecond);

        // Restore original System.out
        System.setOut(originalOut);

        // -----------------------------------------------------------------
        // 2. Verify that when a context with a StatusManager is present,
        //    the status is delegated to the manager.
        // -----------------------------------------------------------------
        // Mock Context and StatusManager
        Context mockContext = Mockito.mock(Context.class);
        StatusManager mockStatusManager = Mockito.mock(StatusManager.class);
        Mockito.when(mockContext.getStatusManager()).thenReturn(mockStatusManager);

        // Inject the mock context
        base.setContext(mockContext);

        // Create a status and invoke addStatus
        Status statusWithContext = new ErrorStatus("error with context", base);
        base.addStatus(statusWithContext);

        // Verify that the status manager received the status exactly once
        Mockito.verify(mockStatusManager, Mockito.times(1)).add(statusWithContext);
    }
}
