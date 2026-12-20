package ch.qos.logback.core.util;

import ch.qos.logback.core.status.StatusManager;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.invoke.MethodHandles;
import java.lang.invoke.VarHandle;

/**
 * Tests that {@link StatusPrinter#print(StatusManager)} correctly delegates to the
 * singleton instance's {@code print(StatusManager,int)} method.
 */
public class StatusPrinter_print_7_SBTest {

    @Test
    public void testPrint() throws Throwable {
        // Arrange: create a mock StatusManager
        StatusManager mockManager = Mockito.mock(StatusManager.class);

        // Obtain a VarHandle for the private static final SINGLETON field
        VarHandle singletonHandle = MethodHandles.privateLookupIn(StatusPrinter.class, MethodHandles.lookup())
                .findStaticVarHandle(StatusPrinter.class, "SINGLETON", StatusPrinter.class);

        // Keep a reference to the original singleton so we can restore it later
        Object originalSingleton = singletonHandle.get();

        // Create a spy of a fresh StatusPrinter instance
        StatusPrinter spyPrinter = Mockito.spy(new StatusPrinter());

        // Replace the singleton with our spy
        singletonHandle.set(spyPrinter);

        try {
            // Act: invoke the static print method
            StatusPrinter.print(mockManager);

            // Assert: verify that the spy's instance method was called with depth 0
            Mockito.verify(spyPrinter, Mockito.times(1)).print(mockManager, 0);
        } finally {
            // Restore the original singleton to avoid side‑effects on other tests
            singletonHandle.set(originalSingleton);
        }
    }
}
