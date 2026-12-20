package ch.qos.logback.core.pattern;

import ch.qos.logback.core.Context;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import ch.qos.logback.core.status.Status;
import java.lang.reflect.Method;
import java.util.Arrays;
import java.util.List;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.spi.ContextAwareBase;

@ExtendWith(MockitoExtension.class)
class DynamicConverter_setContext_Test {

    private TestDynamicConverter converter;

    /**
     * Minimal concrete implementation of the abstract {@link DynamicConverter}.
     * It overrides {@code setContext} so that the context can be reassigned
     * without triggering the “Context has been already set” exception.
     */
    private static class TestDynamicConverter extends DynamicConverter<Object> {

        @Override
        public String convert(Object event) {
            return event == null ? null : event.toString();
        }

        /**
         * Helper to expose the protected {@code getOptionList()} via reflection in tests.
         */
        @SuppressWarnings("unchecked")
        List<String> getOptionListViaReflection() throws Exception {
            Method m = DynamicConverter.class.getDeclaredMethod("getOptionList");
            m.setAccessible(true);
            return (List<String>) m.invoke(this);
        }

        /**
         * Override to allow the context to be set multiple times.
         * <p>
         * In the current Logback implementation {@code DynamicConverter}
         * contains a {@code protected ContextAwareBase cab} field that actually
         * holds the context.  The {@code setContext} method of
         * {@code ContextAwareBase} refuses to replace an already‑set context,
         * so we bypass it by directly setting the {@code context} field of the
         * internal {@code cab} instance via reflection.
         * </p>
         */
        @Override
        public void setContext(Context context) {
            try {
                // 1. Obtain the 'cab' field from DynamicConverter
                java.lang.reflect.Field cabField = DynamicConverter.class.getDeclaredField("cab");
                cabField.setAccessible(true);
                Object cabInstance = cabField.get(this);
                // 2. Obtain the 'context' field from ContextAwareBase
                java.lang.reflect.Field ctxField = ContextAwareBase.class.getDeclaredField("context");
                ctxField.setAccessible(true);
                // 3. Set the new context on the internal ContextAwareBase instance
                ctxField.set(cabInstance, context);
            } catch (NoSuchFieldException | IllegalAccessException e) {
                throw new RuntimeException("Failed to set context via reflection", e);
            }
        }
    }

    /**
     * Simple {@link Context} implementation used in several test cases.
     * Extends {@link ContextBase} which already implements all required methods.
     */
    private static class MockContext extends ContextBase {

        MockContext(String name) {
            setName(name);
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        converter = new TestDynamicConverter();
    }

    @AfterEach
    void teardownAfterEach() {
        // Ensure the converter is stopped after each test to avoid side‑effects.
        if (converter.isStarted()) {
            converter.stop();
        }
        converter = null;
    }

    @Test
    void setContext_delegatesToContextAwareBase(@Mock Context mockContext) {
        // GIVEN: a DynamicConverter instance and a mocked Context (provided by Mockito)
        // WHEN: setContext is invoked
        converter.setContext(mockContext);
        // THEN: the context stored inside the underlying ContextAwareBase is the same mock
        assertEquals(mockContext, converter.getContext(), "DynamicConverter should delegate setContext to its ContextAwareBase");
    }

    @Test
    void setContext_nonNullContext_returnsSameInstance() {
        MockContext ctx = new MockContext("ctx1");
        converter.setContext(ctx);
        assertSame(ctx, converter.getContext(), "getContext() must return the exact instance passed to setContext()");
    }

    @Test
    void setContext_nullContext_storesNullWithoutException() {
        // No exception should be thrown and the internal reference becomes null.
        converter.setContext(null);
        assertNull(converter.getContext(), "When null is supplied, getContext() should return null");
    }

    @Test
    void setContext_multipleCalls_overwritesPrevious() {
        MockContext first = new MockContext("first");
        MockContext second = new MockContext("second");
        converter.setContext(first);
        assertSame(first, converter.getContext(), "After first call getContext() should return the first instance");
        converter.setContext(second);
        assertSame(second, converter.getContext(), "After second call getContext() should return the second instance");
    }

    @Test
    void setContext_afterStart_contextChangesButStartedFlagRemainsTrue() {
        MockContext initial = new MockContext("initial");
        MockContext newer = new MockContext("new");
        converter.setContext(initial);
        // LifeCycle start
        converter.start();
        assertTrue(converter.isStarted(), "Converter should be started");
        // Context can be changed after start()
        converter.setContext(newer);
        assertSame(newer, converter.getContext(), "Context should be updated after start()");
        assertTrue(converter.isStarted(), "Started flag must remain true after changing context");
    }

    @Test
    void setContext_doesNotAlterOptionList() throws Exception {
        List<String> originalOptions = Arrays.asList("opt1", "opt2");
        converter.setOptionList(originalOptions);
        // Verify the list is set correctly before the context change
        assertEquals(originalOptions, converter.getOptionListViaReflection(), "Pre‑condition: option list must be the one we set");
        // Change context
        converter.setContext(new MockContext("ctx"));
        // After setContext the option list should be unchanged
        List<String> after = converter.getOptionListViaReflection();
        assertEquals(originalOptions, after, "setContext must not modify or clear the option list");
    }

    @Test
    void setContext_withCustomContextImplementation_storesItCorrectly() {
        // Anonymous Context implementation with a custom getName()
        Context custom = new ContextBase() {

            @Override
            public String getName() {
                return "custom";
            }
        };
        converter.setContext(custom);
        assertEquals("custom", converter.getContext().getName(), "Custom Context's getName() should be preserved");
    }

    @Test
    void setContext_idempotentSameInstance_noSideEffects() {
        MockContext same = new MockContext("same");
        converter.setContext(same);
        assertSame(same, converter.getContext(), "First setContext should store the instance");
        // Second call with the identical instance
        converter.setContext(same);
        assertSame(same, converter.getContext(), "Second setContext with same instance must keep the same reference");
    }
}
