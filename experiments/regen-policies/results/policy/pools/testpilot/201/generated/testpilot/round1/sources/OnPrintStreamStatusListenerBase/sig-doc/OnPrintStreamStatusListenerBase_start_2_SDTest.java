package ch.qos.logback.core.status;

import ch.qos.logback.core.spi.Context;
import ch.qos.logback.core.spi.StatusManager;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.OnPrintStreamStatusListenerBase;
import org.junit.Test;
import org.mockito.Mockito;

import java.io.PrintStream;
import java.lang.reflect.Field;
import java.util.Arrays;
import java.util.List;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class OnPrintStreamStatusListenerBase_start_2_SDTest {

    /**
     * Verify that {@link OnPrintStreamStatusListenerBase#start()} registers the listener
     * with the {@link StatusManager} and prints only the statuses whose timestamp is
     * older than the configured {@code retrospectiveThreshold}.
     */
    @Test
    public void testStart() throws Exception {
        // ----- Mocks ---------------------------------------------------------
        Context mockContext = mock(Context.class);
        StatusManager mockStatusManager = mock(StatusManager.class);
        PrintStream mockPrintStream = mock(PrintStream.class);
        Status oldStatus = mock(Status.class);
        Status newStatus = mock(Status.class);

        // ----- Stubbing -------------------------------------------------------
        when(mockContext.getStatusManager()).thenReturn(mockStatusManager);
        when(oldStatus.getDate()).thenReturn(500L);   // older than threshold
        when(newStatus.getDate()).thenReturn(1500L); // newer than threshold
        when(oldStatus.getMessage()).thenReturn("old message");
        when(newStatus.getMessage()).thenReturn("new message");

        List<Status> statusList = Arrays.asList(oldStatus, newStatus);
        when(mockStatusManager.getCopyOfStatusList()).thenReturn(statusList);

        // ----- Concrete listener ---------------------------------------------
        class TestListener extends OnPrintStreamStatusListenerBase {
            private final PrintStream ps;
            TestListener(PrintStream ps) { this.ps = ps; }
            @Override protected PrintStream getPrintStream() { return ps; }
        }

        TestListener listener = new TestListener(mockPrintStream);
        listener.setContext(mockContext);

        // set retrospectiveThreshold = 1000 (oldStatus should be printed)
        try {
            // Prefer the public setter if it exists
            listener.getClass()
                    .getMethod("setRetrospectiveThreshold", long.class)
                    .invoke(listener, 1000L);
        } catch (NoSuchMethodException e) {
            // fallback to reflection on the private field
            Field f = OnPrintStreamStatusListenerBase.class
                    .getDeclaredField("retrospectiveThreshold");
            f.setAccessible(true);
            f.setLong(listener, 1000L);
        }

        // ----- Exercise -------------------------------------------------------
        listener.start();

        // ----- Verify ---------------------------------------------------------
        // 1. Listener must be added to the StatusManager
        verify(mockStatusManager, times(1)).add(listener);

        // 2. Only the old status should be printed (newer one is ignored)
        //    The concrete implementation uses StatusPrinter which ultimately calls
        //    PrintStream.println(String). We verify that at least one call containing
        //    the old message occurs and that the new message never appears.
        verify(mockPrintStream, atLeastOnce()).println(argThat(s -> s.contains("old message")));
        verify(mockPrintStream, never()).println(argThat(s -> s.contains("new message")));
    }
}
