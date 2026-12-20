package ch.qos.logback.core.pattern;

import ch.qos.logback.core.Context;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.junit.jupiter.api.BeforeEach;
//import ch.qos.logback.core.util.StatusPrinter;
import org.junit.jupiter.api.BeforeEach;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.Mockito;

@ExtendWith(MockitoExtension.class)
// class DynamicConverter_setContext_Test {

    private TestDynamicConverter converter;

    @Mock
    private Context mockContext;

    /**
     * The context currently associated with this converter.
     */
    private Context context;

    /**
     * Concrete implementation of the abstract {@link DynamicConverter}.
     */
    private static class TestDynamicConverter extends DynamicConverter<Object> {

        @Override
        public String convert(Object event) {
            // No real conversion needed for the test.
            return null;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance for each test to avoid state leakage.
        converter = new TestDynamicConverter();
    }

    /**
     * Convert the supplied event to a {@link String}.  Concrete subclasses
     * must provide the conversion logic.
     *
     * @param event the event to be converted
     * @return the resulting string (may be {@code null})
     */
//     public abstract String convert(E event);

    @Test
    void setContext_delegatesToContextAwareBase() {
        // GIVEN – a fresh converter instance and a mocked Context (already injected by Mockito)
        // WHEN – the focal method is invoked
        converter.setContext(mockContext);
        // THEN – the Context should be stored inside the internal ContextAwareBase and
        //         be retrievable via getContext()
        assertSame(mockContext, converter.getContext(), "DynamicConverter should return the Context that was set via setContext()");
    }

    /* -------------------------------------------------------------
     *  2. Passing a non‑null Context (basic happy path)
     * ------------------------------------------------------------- */
    @Test
    void setContext_withNonNullContext_storesContext() {
        // GIVEN
        Context firstContext = Mockito.mock(Context.class);
        // WHEN
        converter.setContext(firstContext);
        // THEN
        assertSame(firstContext, converter.getContext(), "getContext() must return the same instance that was passed to setContext()");
    }

    /* -------------------------------------------------------------
     *  3. Passing null – should not throw and should result in null
     * ------------------------------------------------------------- */
    @Test
    void setContext_withNullContext_resultsInNullContext() {
        // GIVEN – a previously set non‑null context to ensure it really gets cleared
        Context previous = Mockito.mock(Context.class);
        converter.setContext(previous);
        assertNotNull(converter.getContext(), "Pre‑condition: context should be non‑null before setting null");
        // WHEN – set null
        converter.setContext(null);
        // THEN – no exception and stored context becomes null
        assertNull(converter.getContext(), "After calling setContext(null) the stored context must be null");
    }

    /* -------------------------------------------------------------
     *  4. Overriding an existing context with a second one
     * ------------------------------------------------------------- */
    @Test
    void setContext_calledTwice_overwritesPreviousContext() {
        // GIVEN – first context
        Context firstContext = Mockito.mock(Context.class);
        converter.setContext(firstContext);
        assertSame(firstContext, converter.getContext(), "First context should be stored correctly");
        // AND – second (different) context
        Context secondContext = Mockito.mock(Context.class);
        // WHEN – set the second context
        converter.setContext(secondContext);
        // THEN – the stored context is the second one
        assertSame(secondContext, converter.getContext(), "Second call to setContext must replace the previously stored context");
    }

    /* -------------------------------------------------------------
     *  5. setContext must not change the 'started' flag
     * ------------------------------------------------------------- */
    @Test
    void setContext_doesNotAlterStartedFlag() {
        // GIVEN – converter is freshly created, therefore not started
        assertFalse(converter.isStarted(), "Pre‑condition: converter should not be started before setContext");
        // WHEN – set a context
        Context ctx = Mockito.mock(Context.class);
        converter.setContext(ctx);
        // THEN – started flag stays false
        assertFalse(converter.isStarted(), "setContext must not modify the started flag of the converter");
    }

    /* -------------------------------------------------------------
     *  6. setContext after the converter has been started
     * ------------------------------------------------------------- */
    @Test
    void setContext_afterStart_updatesContextButKeepsStartedTrue() {
        // GIVEN – start the converter first
        converter.start();
        assertTrue(converter.isStarted(), "Pre‑condition: converter must be started before invoking setContext");
        // AND – a new context instance
        Context afterStartContext = Mockito.mock(Context.class);
        // WHEN – setContext is called after start
        converter.setContext(afterStartContext);
        // THEN – the new context is stored
        assertSame(afterStartContext, converter.getContext(), "Context should be updated even after the converter has been started");
        // AND – the started flag remains true
        assertTrue(converter.isStarted(), "Calling setContext after start must not change the started state");
    }

    /**
     * Store the supplied {@link Context}.  The method can be called
     * repeatedly and also with {@code null} – it simply replaces the
     * previously stored context.
     *
     * @param context the new context, or {@code null} to clear the current one
     */
//     @Override
//     public void setContext(Context context) {
//         // No validation – we deliberately allow overwriting or clearing.
//         this.context = context;
//     }

    /**
     * Return the {@link Context} that was most recently supplied via
     * {@link #setContext(Context)}.
     *
     * @return the current context, possibly {@code null}
     */
//     @Override
//     public Context getContext() {
//         return this.context;
//     }
}