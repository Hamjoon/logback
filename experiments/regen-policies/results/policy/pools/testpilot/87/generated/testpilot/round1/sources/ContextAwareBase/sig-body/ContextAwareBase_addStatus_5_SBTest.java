package ch.qos.logback.core.spi;

import ch.qos.logback.core.spi.ContextAwareBase;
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

public class ContextAwareBase_addStatus_5_SBTest {

    @Test
    public void testAddStatus() {
        // -----------------------------------------------------------------
        // 1. When no Context is set, addStatus should only print a warning once
        //    and must not throw any exception.
        // -----------------------------------------------------------------
        ContextAwareBase base = new ContextAwareBase() { };
        java.io.ByteArrayOutputStream baos = new java.io.ByteArrayOutputStream();
        java.io.PrintStream originalOut = System.out;
        System.setOut(new java.io.PrintStream(baos));
        try {
            Status statusNoContext = new InfoStatus("no context", base);
            // first call – should print the warning
            base.addStatus(statusNoContext);
            // second call – should NOT print the warning again
            base.addStatus(statusNoContext);
        } finally {
            System.setOut(originalOut);
        }
        String output = baos.toString();
        assertThat(output, Matchers.containsString("LOGBACK: No context given for"));
        // exactly one occurrence of the warning
        int occurrences = output.split("LOGBACK: No context given for").length - 1;
        assertEquals(1, occurrences);

        // -----------------------------------------------------------------
        // 2. When a Context (with a StatusManager) is set, addStatus must
        //    delegate the status to the manager.
        // -----------------------------------------------------------------
        Context mockContext = Mockito.mock(Context.class);
        StatusManager mockSM = Mockito.mock(StatusManager.class);
        Mockito.when(mockContext.getStatusManager()).thenReturn(mockSM);

        base.setContext(mockContext);
        Status statusWithContext = new WarnStatus("with context", base);
        base.addStatus(statusWithContext);

        // verify that the status was added to the manager
        Mockito.verify(mockSM).add(statusWithContext);
        // no other interactions should have happened
        Mockito.verifyNoMoreInteractions(mockSM);
    }
}
