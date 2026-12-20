package ch.qos.logback.core;

import ch.qos.logback.core.UnsynchronizedAppenderBase;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.WarnStatus;
import org.junit.Test;
import org.mockito.Mockito;
import static org.junit.Assert.*;

public class UnsynchronizedAppenderBase_start_4_STest {

    @Test
    public void testStart() {
        // ----- arrange -------------------------------------------------------
        // Mock Logback Context and its StatusManager
        ch.qos.logback.core.Context mockContext = Mockito.mock(ch.qos.logback.core.Context.class);
        ch.qos.logback.core.status.StatusManager mockStatusManager = Mockito.mock(ch.qos.logback.core.status.StatusManager.class);
        Mockito.when(mockContext.getStatusManager()).thenReturn(mockStatusManager);

        // Concrete UnsynchronizedAppenderBase implementation (String events)
        UnsynchronizedAppenderBase<String> appender = new UnsynchronizedAppenderBase<String>() {
            @Override
            protected void append(String eventObject) {
                // no‑op for test
            }
        };
        appender.setContext(mockContext);

        // ----- act & assert (first start) ------------------------------------
        appender.start();

        // after first start the appender must be marked as started
        assertTrue("Appender should be started after first start()", appender.isStarted());

        // no warning should have been added on the first start
        Mockito.verify(mockStatusManager, Mockito.never()).add(Mockito.any(WarnStatus.class));

        // ----- act & assert (second start) -----------------------------------
        appender.start(); // second invocation – current Logback versions do NOT emit a warning

        // Verify that no additional warning was added on the second start
        // (the status manager should still have had zero interactions)
        Mockito.verify(mockStatusManager, Mockito.never()).add(Mockito.any(Status.class));

        // The started flag must remain true
        assertTrue("Appender should remain started after second start()", appender.isStarted());
    }
}
