package ch.qos.logback.core;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

@ExtendWith(MockitoExtension.class)
class LayoutBase_stop_Test {

    /**
     * Helper method that creates a fresh {@link LayoutBase} instance with a dummy
     * {@code doLayout} implementation.
     */
    private LayoutBase<Object> createLayoutInstance() {
        return new LayoutBase<Object>() {

            @Override
            public String doLayout(Object event) {
                // The body is irrelevant for the stop() tests.
                return null;
            }
        };
    }

    /**
     * Sets the protected {@code started} field via reflection.
     */
    private void setStartedFlag(LayoutBase<?> layout, boolean value) throws Exception {
        Field startedField = LayoutBase.class.getDeclaredField("started");
        startedField.setAccessible(true);
        startedField.set(layout, value);
    }

    /**
     * Sets an arbitrary String field via reflection (used for the “other fields”
     * test).
     */
    private void setStringField(LayoutBase<?> layout, String fieldName, String value) throws Exception {
        Field field = LayoutBase.class.getDeclaredField(fieldName);
        field.setAccessible(true);
        field.set(layout, value);
    }

    /**
     * Retrieves the value of a String field via reflection (used for the “other fields”
     * test).
     */
    private String getStringField(LayoutBase<?> layout, String fieldName) throws Exception {
        Field field = LayoutBase.class.getDeclaredField(fieldName);
        field.setAccessible(true);
        return (String) field.get(layout);
    }

    @Test
    void stopShouldResetStartedFlag() throws Exception {
        // GIVEN: a LayoutBase instance whose 'started' flag is true
        LayoutBase<Object> layout = new LayoutBase<Object>() {

            // Layout<E> requires a concrete implementation of the layout method.
            // For this test the method body is irrelevant.
            @Override
            public String doLayout(Object event) {
                return null;
            }
        };
        // Use reflection to set the protected 'started' field to true.
        Field startedField = LayoutBase.class.getDeclaredField("started");
        startedField.setAccessible(true);
        startedField.set(layout, true);
        // Verify the pre‑condition.
        assertTrue(layout.isStarted(), "Pre‑condition failed: layout should be started");
        // WHEN: stop() is invoked
        layout.stop();
        // THEN: the 'started' flag must be false
        assertFalse(layout.isStarted(), "stop() should set started to false");
    }

    /**
     * Verify that calling {@code stop()} when the layout is already stopped does
     * not change the flag (it stays {@code false}).
     */
    @Test
    void stopWhenAlreadyStoppedShouldRemainFalse() throws Exception {
        // GIVEN: a LayoutBase instance whose 'started' flag is false
        LayoutBase<Object> layout = createLayoutInstance();
        setStartedFlag(layout, false);
        assertFalse(layout.isStarted(), "Pre‑condition failed: layout should not be started");
        // WHEN: stop() is invoked
        layout.stop();
        // THEN: the flag is still false
        assertFalse(layout.isStarted(), "stop() on an already stopped layout should keep started false");
    }

    /**
     * Parameterized test that checks the contract for both possible initial
     * values of the {@code started} flag. After {@code stop()} the flag must
     * always be {@code false}.
     */
    @ParameterizedTest
    @ValueSource(booleans = { true, false })
    void stopAlwaysResultsInStartedFalse(boolean initialStarted) throws Exception {
        // GIVEN
        LayoutBase<Object> layout = createLayoutInstance();
        setStartedFlag(layout, initialStarted);
        assertEquals(initialStarted, layout.isStarted(), "Pre‑condition failed: started flag should match the supplied initial value");
        // WHEN
        layout.stop();
        // THEN
        assertFalse(layout.isStarted(), "Regardless of initial state, stop() must set started to false");
    }

    /**
     * Ensure that {@code stop()} does not unintentionally modify other mutable
     * fields of {@link LayoutBase}. The test sets each String field to a known
     * value, calls {@code stop()}, and then verifies the values are unchanged.
     */
    @Test
    void stopDoesNotAlterOtherFields() throws Exception {
        // GIVEN: a layout with custom values for all mutable String fields
        LayoutBase<Object> layout = createLayoutInstance();
        setStringField(layout, "fileHeader", "HEADER");
        setStringField(layout, "fileFooter", "FOOTER");
        setStringField(layout, "presentationHeader", "PRES_HEADER");
        setStringField(layout, "presentationFooter", "PRES_FOOTER");
        // Also set started to true to exercise the normal stop path
        setStartedFlag(layout, true);
        assertTrue(layout.isStarted(), "Pre‑condition: layout should be started");
        // WHEN
        layout.stop();
        // THEN: started is false and all other fields retain their values
        assertFalse(layout.isStarted(), "stop() should set started to false");
        assertEquals("HEADER", getStringField(layout, "fileHeader"));
        assertEquals("FOOTER", getStringField(layout, "fileFooter"));
        assertEquals("PRES_HEADER", getStringField(layout, "presentationHeader"));
        assertEquals("PRES_FOOTER", getStringField(layout, "presentationFooter"));
    }
}
