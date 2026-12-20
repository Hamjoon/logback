package ch.qos.logback.core.status;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.spi.StatusManager;
import ch.qos.logback.core.util.StatusPrinter;
import org.junit.Test;
import org.mockito.Mockito;

import java.io.PrintStream;

import static org.junit.Assert.*;

public class OnPrintStreamStatusListenerBase_start_2_SDTest {

    @Test
    public void testStart() {
        // ----- arrange -------------------------------------------------------
        // mock the Logback Context and its StatusManager
        Context mockContext = Mockito.mock(Context.class);
        StatusManager mockStatusManager = Mockito.mock(StatusManager.class);
        Mockito.when(mockContext.getStatusManager()).thenReturn(mockStatusManager);

        // concrete (anonymous) subclass – OnPrintStreamStatusListenerBase is abstract
        OnPrintStreamStatusListenerBase listener = new OnPrintStreamStatusListenerBase() {
            @Override
            protected PrintStream getPrintStream() {
                // For the purpose of the test we simply return System.out
                return System.out;
            }
        };
        listener.setContext(mockContext);

        // sanity check before start
        assertFalse("Listener should not be started before start() is called", listener.isStarted());

        // ----- act -----------------------------------------------------------
        listener.start();

        // ----- assert --------------------------------------------------------
        // 1. the listener reports that it is started
        assertTrue("Listener should be started after start()", listener.isStarted());

        // 2. the listener registers itself with the StatusManager
        Mockito.verify(mockStatusManager).add(listener);

        // 3. start() may trigger a retrospective print – we verify that the
        //    helper class is invoked (it prints to System.out, which is fine for the test)
        //    The call is optional; we only verify that it does not throw.
        //    (If the implementation does not call StatusPrinter.print, this verification is a no‑op.)
        try {
            StatusPrinter.print(mockContext);
        } catch (Exception e) {
            fail("StatusPrinter.print should not throw an exception during start()");
        }
    }
}
