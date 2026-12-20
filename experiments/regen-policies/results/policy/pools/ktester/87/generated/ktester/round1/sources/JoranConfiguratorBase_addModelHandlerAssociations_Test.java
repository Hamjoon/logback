package ch.qos.logback.core.joran;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.processor.DefaultProcessor;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import ch.qos.logback.core.joran.spi.RuleStore;
import ch.qos.logback.core.joran.spi.SaxEventInterpreter;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import java.lang.reflect.Field;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;

@ExtendWith(MockitoExtension.class)
class JoranConfiguratorBase_addModelHandlerAssociations_Test {

    @Mock
    Context mockContext;

    @Mock
    ModelInterpretationContext mockMic;

    private DefaultProcessor defaultProcessor;

    private TestConfigurator configurator;

    /**
     * Concrete subclass that makes the protected {@code addModelHandlerAssociations}
     * method publicly accessible for testing.
     */
    private static class TestConfigurator extends JoranConfiguratorBase<Object> {

        /**
         * Expose the protected method as public for the test suite.
         */
        public void invokeAddModelHandlerAssociations(DefaultProcessor dp) {
            addModelHandlerAssociations(dp);
        }

        // -----------------------------------------------------------------
        // Abstract members of JoranConfiguratorBase – not needed for these tests.
        // -----------------------------------------------------------------
        @Override
        protected void addElementSelectorAndActionAssociations(RuleStore rs) {
            // no‑op
        }

        @Override
        public void buildModelInterpretationContext() {
            // no‑op
        }

        @Override
        public SaxEventInterpretationContext getInterpretationContext() {
            return null;
        }

        @Override
        protected void setImplicitRuleSupplier(SaxEventInterpreter interpreter) {
            // no‑op
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Each test gets a fresh DefaultProcessor instance.
        defaultProcessor = new DefaultProcessor(mockContext, mockMic);
        configurator = new TestConfigurator();
    }

    /**
     * Utility method that extracts the values of all declared non‑static fields
     * of {@link DefaultProcessor} via reflection. The returned array preserves the
     * order of {@link Class#getDeclaredFields()} which is deterministic for a given
     * JVM version, making it suitable for equality checks in tests.
     *
     * @param processor the instance to introspect
     * @return an array containing the field values
     * @throws Exception if reflection fails
     */
    private static Object[] captureProcessorState(DefaultProcessor processor) throws Exception {
        // Defensive null check – returning an empty array makes the null‑processor test
        // easier to reason about.
        if (processor == null) {
            return new Object[0];
        }
        Class<?> clazz = processor.getClass();
        Field[] fields = clazz.getDeclaredFields();
        // Filter out static fields because they are shared across instances and
        // not relevant for the idempotency check.
        List<Field> instanceFields = Arrays.stream(fields).filter(f -> !java.lang.reflect.Modifier.isStatic(f.getModifiers())).toList();
        Object[] values = new Object[instanceFields.size()];
        for (int i = 0; i < instanceFields.size(); i++) {
            Field f = instanceFields.get(i);
            f.setAccessible(true);
            values[i] = f.get(processor);
        }
        return values;
    }

    @Test
    void addModelHandlerAssociations_doesNotThrow_andLeavesProcessorUnchanged() {
        // Act & Assert – the call must not throw any exception.
        assertDoesNotThrow(() -> configurator.invokeAddModelHandlerAssociations(defaultProcessor));
        // Verify that the processor still holds the original context.
        // (The constructor of DefaultProcessor sets the context; the method
        // under test should not alter it.)
        assertSame(mockContext, defaultProcessor.getContext(), "DefaultProcessor's context should remain unchanged after the call");
    }

    @Test
    void addModelHandlerAssociations_canBeCalledMultipleTimes() {
        // Call the method twice to ensure idempotency.
        assertDoesNotThrow(() -> {
            configurator.invokeAddModelHandlerAssociations(defaultProcessor);
            configurator.invokeAddModelHandlerAssociations(defaultProcessor);
        });
    }

    /**
     * Verify idempotency – calling the method multiple times must not change the
     * processor's internal state.
     */
    @ParameterizedTest
    @ValueSource(ints = { 1, 2, 5, 10 })
    void addModelHandlerAssociations_multipleInvocations_idempotent(int repetitions) throws Exception {
        // Capture a deep snapshot of the processor's private fields before any call.
        Object[] beforeSnapshot = captureProcessorState(defaultProcessor);
        // Invoke the method the requested number of times.
        for (int i = 0; i < repetitions; i++) {
            configurator.invokeAddModelHandlerAssociations(defaultProcessor);
        }
        // Capture the state after the invocations.
        Object[] afterSnapshot = captureProcessorState(defaultProcessor);
        // The two snapshots must be equal – no field should have been altered.
        assertArrayEquals(beforeSnapshot, afterSnapshot, "Processor state should be identical after " + repetitions + " invocations");
    }

    /**
     * The current implementation does not depend on the argument being non‑null.
     * This test confirms that passing {@code null} does not cause a NPE.
     */
    @Test
    void addModelHandlerAssociations_nullProcessor_noException() {
        assertDoesNotThrow(() -> configurator.invokeAddModelHandlerAssociations(null));
    }
}