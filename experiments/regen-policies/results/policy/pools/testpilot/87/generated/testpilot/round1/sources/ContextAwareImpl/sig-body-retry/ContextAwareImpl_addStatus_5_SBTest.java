package ch.qos.logback.core.spi;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.ErrorStatus;
import ch.qos.logback.core.status.InfoStatus;
import ch.qos.logback.core.status.StatusManager;
import ch.qos.logback.core.status.WarnStatus;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;

public class ContextAwareImpl_addStatus_5_SBTest {

    @Test
    public void testAddStatus() {
        // Preserve original System.out
        PrintStream originalOut = System.out;
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        System.setOut(new PrintStream(baos));

        try {
            // -----------------------------------------------------------------
            // 1. No context: warning should be printed only on the first call
            // -----------------------------------------------------------------
            // ContextAwareImpl requires a Context and an origin object.
            // Pass null for the context and a dummy origin.
            ContextAwareImpl impl = new ContextAwareImpl(null, new Object());

            // first call – should emit warning
            impl.addStatus(new InfoStatus("first", impl));
            String afterFirst = baos.toString();
            assertThat(afterFirst, Matchers.containsString(
                    "LOGBACK: No context given for " + impl));

            // second call – no additional warning
            impl.addStatus(new ErrorStatus("second", impl));
            String afterSecond = baos.toString();
            assertEquals("Warning should be printed only once", afterFirst, afterSecond);

            // -----------------------------------------------------------------
            // 2. With a proper Context and StatusManager: status should be added
            // -----------------------------------------------------------------
            // reset captured output
            baos.reset();

            // mock Context and StatusManager
            Context mockContext = Mockito.mock(Context.class);
            StatusManager mockSM = Mockito.mock(StatusManager.class);
            Mockito.when(mockContext.getStatusManager()).thenReturn(mockSM);

            // inject the mock context
            impl.setContext(mockContext);

            // create a status and add it
            WarnStatus warnStatus = new WarnStatus("warn", impl);
            impl.addStatus(warnStatus);

            // verify that the status manager received the status
            Mockito.verify(mockSM, Mockito.times(1)).add(warnStatus);

            // no warning should have been printed now
            String afterContextCall = baos.toString();
            assertTrue("No warning should be printed when context is present",
                    afterContextCall.isEmpty());

        } finally {
            // Restore original System.out regardless of test outcome
            System.setOut(originalOut);
        }
    }
}
