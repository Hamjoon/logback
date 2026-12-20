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
        // ----- 1. Verify that a status is added when a context with a StatusManager is present -----
        // Create a concrete instance of ContextAwareBase via an anonymous subclass
        ContextAwareBase awareWithContext = new ContextAwareBase() {};

        // Mock Context and StatusManager
        Context mockContext = Mockito.mock(Context.class);
        StatusManager mockStatusManager = Mockito.mock(StatusManager.class);
        Mockito.when(mockContext.getStatusManager()).thenReturn(mockStatusManager);

        // Attach the mocked context
        awareWithContext.setContext(mockContext);

        // Create a real Status instance
        Status infoStatus = new InfoStatus("info message", awareWithContext);

        // Call addStatus – should delegate to the mocked StatusManager
        awareWithContext.addStatus(infoStatus);

        // Verify that the status manager received the status exactly once
        Mockito.verify(mockStatusManager, Mockito.times(1)).add(infoStatus);

        // ----- 2. Verify behavior when no context is set (null) -----
        // Capture System.out to inspect the warning message
        PrintStream originalOut = System.out;
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        System.setOut(new PrintStream(baos));

        try {
            // Use a *new* ContextAwareBase instance that has no context attached
            ContextAwareBase awareWithoutContext = new ContextAwareBase() {};

            // Call addStatus – should not throw and should print a warning
            awareWithoutContext.addStatus(infoStatus);
        } finally {
            // Restore original System.out regardless of test outcome
            System.setOut(originalOut);
        }

        // The warning should have been printed exactly once
        String output = baos.toString();
        assertThat(output, Matchers.containsString("LOGBACK: No context given for " + awareWithContext));

        // Ensure that no further interaction with the (now null) status manager occurred
        // Since the second aware has no context, the previously mocked status manager should not receive another call
        Mockito.verifyNoMoreInteractions(mockStatusManager);
    }
}
