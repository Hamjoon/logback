package ch.qos.logback.core.util;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;

/**
 * Tests that {@link StatusPrinter#print(StatusManager)} correctly delegates to the
 * singleton instance's {@code print(StatusManager,int)} method.
 */
public class StatusPrinter_print_7_SBTest {

    @Test
    public void testPrint() throws Exception {
        // Arrange: create a mock StatusManager
        StatusManager mockManager = Mockito.mock(StatusManager.class);

        // Obtain the private static final SINGLETON field from StatusPrinter
        Field singletonField = StatusPrinter.class.getDeclaredField("SINGLETON");
        singletonField.setAccessible(true);

        // Keep a reference to the original singleton so we can restore it later
        Object originalSingleton = singletonField.get(null);

        // Create a spy of a fresh StatusPrinter instance
        StatusPrinter spyPrinter = Mockito.spy(new StatusPrinter());

        // Remove the 'final' modifier from the field (required for Java 9+)
        Field modifiersField = Field.class.getDeclaredField("modifiers");
        modifiersField.setAccessible(true);
        modifiersField.setInt(singletonField, singletonField.getModifiers() & ~Modifier.FINAL);

        // Replace the singleton with our spy
        singletonField.set(null, spyPrinter);

        try {
            // Act: invoke the static print method
            StatusPrinter.print(mockManager);

            // Assert: verify that the spy's instance method was called with depth 0
            Mockito.verify(spyPrinter, Mockito.times(1)).print(mockManager, 0);
        } finally {
            // Restore the original singleton to avoid side‑effects on other tests
            singletonField.set(null, originalSingleton);
        }
    }
}
