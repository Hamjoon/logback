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
        // Preserve the original System.out
        PrintStream originalOut = System.out;
        ByteArrayOutputStream capturedOut = new ByteArrayOutputStream();
        System.setOut(new PrintStream(capturedOut));

        try {
            // -----------------------------------------------------------------
            // 1. No context – the method should print a warning only the first time
            // -----------------------------------------------------------------
            // ContextAwareImpl requires a Context and an origin object; both can be null for this test
            ContextAwareImpl cai = new ContextAwareImpl(null, null);
            Status firstStatus = new InfoStatus("first status", null);
            cai.addStatus(firstStatus);

            String outAfterFirstCall = capturedOut.toString();
            assertThat(outAfterFirstCall,
                    Matchers.containsString("LOGBACK: No context given for"));

            // Second call with the same null‑context instance must not print again
            capturedOut.reset();
            Status secondStatus = new InfoStatus("second status", null);
            cai.addStatus(secondStatus);
            assertEquals("No additional warning should be printed on the second call",
                    "", capturedOut.toString());

            // -----------------------------------------------------------------
            // 2. With a proper context – the status must be delegated to the
            //    StatusManager returned by the context
            // -----------------------------------------------------------------
            // Mock Context and StatusManager
            Context mockContext = Mockito.mock(Context.class);
            StatusManager mockStatusManager = Mockito.mock(StatusManager.class);
            Mockito.when(mockContext.getStatusManager()).thenReturn(mockStatusManager);

            // Inject the mock context
            cai.setContext(mockContext);

            // Add a status and verify delegation
            Status thirdStatus = new WarnStatus("third status", null);
            cai.addStatus(thirdStatus);
            Mockito.verify(mockStatusManager, Mockito.times(1)).add(thirdStatus);

        } finally {
            // Restore the original System.out regardless of test outcome
            System.setOut(originalOut);
        }
    }
}
