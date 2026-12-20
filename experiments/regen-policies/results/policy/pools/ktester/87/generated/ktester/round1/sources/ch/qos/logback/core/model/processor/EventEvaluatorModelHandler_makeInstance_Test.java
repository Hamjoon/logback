package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.lang.reflect.Field;
import java.util.stream.Stream;
import ch.qos.logback.core.spi.ConfigurationEvent;
import java.util.Collections;
import java.util.Map;
import ch.qos.logback.core.ContextBase;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.provider.Arguments;

@ExtendWith(MockitoExtension.class)
class EventEvaluatorModelHandler_makeInstance_Test {

    @Mock
    Context mockContext;

    @Mock
    ModelInterpretationContext mockMic;

    /**
     * Very small stub that mimics the real {@code Context} contract enough
     * for the purpose of these tests. It only stores a name so that we can
     * compare it later via reflection.
     */
//     private static class MockContext implements Context {

        private final String name;

        MockContext(String name) {
            this.name = name;
        }

        @Override
        public String getName() {
            return name;
        }

        @Override
        public void setName(String name) {
            // no‑op for the stub
        }

//         @Override
//         public void start() {
//         }

//         @Override
//         public void stop() {
//         }

//         @Override
//         public boolean isStarted() {
//             return false;
//         }

//         @Override
//         public void register(Object o) {
//         }

//         @Override
//         public void deregister(Object o) {
//         }

        @Override
        public void putObject(String key, Object value) {
        }

        @Override
        public Object getObject(String key) {
            return null;
        }

        @Override
        public String getProperty(String key) {
            return null;
        }

        @Override
        public void putProperty(String key, String val) {
        }

        @Override
        public Map<String, String> getCopyOfPropertyMap() {
            return Collections.emptyMap();
        }

//         @Override
//         public Map<String, String> getPropertyMap() {
//             return Collections.emptyMap();
//         }

//         @Override
//         public void addInstanceListener(Object listener) {
//         }

//         @Override
//         public void removeInstanceListener(Object listener) {
//         }

        @Override
        public void fireConfigurationEvent(ConfigurationEvent event) {
            // no‑op for the stub
        }
    }

    /**
     * Minimal stub for {@code ModelInterpretationContext}. The factory method
     * does not use it, so an empty implementation is sufficient.
     */
//     private static class MockModelInterpretationContext extends ModelInterpretationContext {
        // No additional behaviour required for the tests.
    }

    /**
     * Very small stub that mimics the real {@code Context} contract enough
     * for the purpose of these tests. It simply extends {@link ContextBase}
     * and sets a name in the constructor.
     */
    private static class SimpleContext extends ContextBase {

        SimpleContext(String name) {
            setName(name);
        }
    }

    /**
     * Provides the combinations of arguments that are expected to succeed.
     * Each {@code Arguments} object contains:
     * <ul>
     *   <li>the Context instance (may be null for the “null ic” case)</li>
     *   <li>the ModelInterpretationContext instance (may be null)</li>
     *   <li>a description used for display in the test name</li>
     * </ul>
     */
    private static Stream<org.junit.jupiter.params.provider.Arguments> successfulCases() {
        Context ctx1 = new SimpleContext("app");
        ModelInterpretationContext mic1 = new ModelInterpretationContext(ctx1);
        Context ctx2 = new SimpleContext("test");
        // second case: non‑null Context, null ModelInterpretationContext
        return Stream.of(Arguments.of(ctx1, mic1, "both non‑null"), Arguments.of(ctx2, null, "null ModelInterpretationContext"));
    }

    /**
     * Verify that the static factory method returns a non‑null instance of the
     * expected concrete class when supplied with valid arguments.
     */
    @Test
    void makeInstance_returnsEventEvaluatorModelHandler() {
        ModelHandlerBase result = EventEvaluatorModelHandler.makeInstance(mockContext, mockMic);
        assertNotNull(result, "makeInstance should not return null");
        assertTrue(result instanceof EventEvaluatorModelHandler, "Returned instance should be of type EventEvaluatorModelHandler");
    }

    /**
     * Verify that passing a {@code null} Context does not cause an unexpected
     * exception from the factory method itself. The constructor of
     * {@code EventEvaluatorModelHandler} forwards the context to its superclass,
     * which may accept {@code null}. The test simply ensures the method call
     * completes and returns an object of the expected type.
     */
    @Test
    void makeInstance_withNullContext_returnsInstance() {
        Context nullContext = null;
        ModelHandlerBase result = EventEvaluatorModelHandler.makeInstance(nullContext, mockMic);
        assertNotNull(result, "makeInstance should handle null Context and not return null");
        assertTrue(result instanceof EventEvaluatorModelHandler, "Returned instance should still be of type EventEvaluatorModelHandler");
    }

    /**
     * Verify that passing a {@code null} ModelInterpretationContext does not
     * cause an unexpected exception from the factory method. The method does not
     * use the second argument directly, so it should behave like the normal case.
     */
    @Test
    void makeInstance_withNullModelInterpretationContext_returnsInstance() {
        ModelInterpretationContext nullMic = null;
        ModelHandlerBase result = EventEvaluatorModelHandler.makeInstance(mockContext, nullMic);
        assertNotNull(result, "makeInstance should handle null ModelInterpretationContext and not return null");
        assertTrue(result instanceof EventEvaluatorModelHandler, "Returned instance should still be of type EventEvaluatorModelHandler");
    }

    /**
     * Verify that passing a {@code null} Context leads to a {@link NullPointerException}.
     * According to the contract of {@code ModelHandlerBase}, a null Context is not
     * acceptable.
     */
    @Test
    void makeInstance_withNullContext_throwsNullPointerException() {
        Context nullContext = null;
        assertThrows(NullPointerException.class, () -> EventEvaluatorModelHandler.makeInstance(nullContext, mockMic), "makeInstance should throw NullPointerException when Context is null");
    }

    /**
     * Verify that both arguments being {@code null} still results in a
     * {@link NullPointerException} because the Context is mandatory.
     */
    @Test
    void makeInstance_bothNull_throwsNullPointerException() {
        Context nullContext = null;
        ModelInterpretationContext nullMic = null;
        assertThrows(NullPointerException.class, () -> EventEvaluatorModelHandler.makeInstance(nullContext, nullMic), "makeInstance should throw NullPointerException when Context is null even if ic is also null");
    }

    /**
     * Verify that two successive calls with the same (non‑null) arguments produce
     * two distinct handler instances – the factory does not cache results.
     */
    @Test
    void makeInstance_twoSuccessiveCalls_returnDistinctInstances() {
        Context ctx = new SimpleContext("first");
        ModelHandlerBase first = EventEvaluatorModelHandler.makeInstance(ctx, mockMic);
        ModelHandlerBase second = EventEvaluatorModelHandler.makeInstance(ctx, mockMic);
        assertNotNull(first);
        assertNotNull(second);
        assertTrue(first instanceof EventEvaluatorModelHandler);
        assertTrue(second instanceof EventEvaluatorModelHandler);
        assertNotSame(first, second, "Each call should return a new instance");
    }

    /**
     * Parameterised test that checks the successful creation of a handler
     * and validates that the internal {@code context} field (declared in the
     * superclass) is set to the supplied Context instance.
     *
     * <p>Reflection is used because the field is not part of the public API.</p>
     */
    @ParameterizedTest(name = "makeInstance with {2}")
    @MethodSource("successfulCases")
    void makeInstance_successfulCreatesHandler(Object contextObj, Object icObj, String description) {
        Context ctx = (Context) contextObj;
        ModelInterpretationContext ic = (ModelInterpretationContext) icObj;
        ModelHandlerBase result = EventEvaluatorModelHandler.makeInstance(ctx, ic);
        assertNotNull(result, "Result must not be null");
        assertTrue(result instanceof EventEvaluatorModelHandler, "Result must be an EventEvaluatorModelHandler");
        try {
            Field contextField = result.getClass().getSuperclass().getDeclaredField("context");
            contextField.setAccessible(true);
            Object storedContext = contextField.get(result);
            assertSame(ctx, storedContext, "The handler should store the exact Context instance supplied to the factory");
        } catch (NoSuchFieldException e) {
            fail("The superclass does not contain a field named 'context'; test cannot verify internal state", e);
        } catch (IllegalAccessException e) {
            fail("Unable to access the 'context' field via reflection", e);
        }
    }
}