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
 * Tests for {@link ContextAwareImpl#addStatus(Status)}.
 */
public class ContextAwareImpl_addStatus_5_SBTest {

    @Test
    public void testAddStatus() {
        // ---------- Scenario 1: context is null ----------
        // Capture System.out to verify the warning is printed only once.
        PrintStream originalOut = System.out;
        ByteArrayOutputStream outContent = new ByteArrayOutputStream();
        System.setOut(new PrintStream(outContent));

        // ContextAwareImpl requires a Context and an origin Object.
        // Passing null for both simulates a "no context" situation.
        ContextAwareImpl noContextAware = new ContextAwareImpl(null, null);
        Status status1 = new InfoStatus("msg1", null);
        Status status2 = new WarnStatus("msg2", null);

        // First call should print the warning.
        noContextAware.addStatus(status1);
        // Second call should NOT print the warning again.
        noContextAware.addStatus(status2);

        // Restore original System.out
        System.setOut(originalOut);

        String output = outContent.toString();
        // The warning line should appear exactly once.
        int occurrences = output.split("LOGBACK: No context given for").length - 1;
        assertEquals("Warning about missing context should be printed exactly once", 1, occurrences);

        // No interaction with any StatusManager should have happened (there is none).
        // (nothing to verify here, just ensuring no exception was thrown)

        // ---------- Scenario 2: context is present ----------
        // Mock a StatusManager and Context.
        StatusManager mockStatusManager = Mockito.mock(StatusManager.class);
        Context mockContext = Mockito.mock(Context.class);
        Mockito.when(mockContext.getStatusManager()).thenReturn(mockStatusManager);

        // Create a ContextAwareImpl with the mocked context.
        // The second argument can be any object; we use a simple new Object().
        ContextAwareImpl withContextAware = new ContextAwareImpl(mockContext, new Object());

        // Create a status and add it.
        Status status3 = new ErrorStatus("error occurred", null);
        withContextAware.addStatus(status3);

        // Verify that the context's StatusManager was queried and the status was added.
        Mockito.verify(mockContext, Mockito.times(1)).getStatusManager();
        Mockito.verify(mockStatusManager, Mockito.times(1)).add(status3);
    }
}
