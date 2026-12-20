package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Proxy;
import java.util.Collections;
import java.util.stream.Stream;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class ModelInterpretationContext_setConfiguratorHint_Test {

    @Mock
    private Context // mock Context required by the constructor
    mockContext;

    // instance under test
    private ModelInterpretationContext mic;

    /**
     * Simple POJO used to verify that custom objects are stored by reference.
     */
    static class CustomHint {

        private final String name;

        CustomHint(String name) {
            this.name = name;
        }

        @Override
        public String toString() {
            return "CustomHint{name='" + name + "'}";
        }

        @Override
        public boolean equals(Object o) {
            if (this == o)
                return true;
            if (!(o instanceof CustomHint))
                return false;
            CustomHint that = (CustomHint) o;
            return name.equals(that.name);
        }

        @Override
        public int hashCode() {
            return name.hashCode();
        }
    }

    /* --------------------------------------------------------------
     *  Utility holder for parameterized test arguments
     * -------------------------------------------------------------- */
    private static class ArgumentsHolder {

        final Object hint;

        final java.util.function.Consumer<ModelInterpretationContext> preAction;

        final java.util.function.BiConsumer<Object, Object> assertion;

        final String description;

        ArgumentsHolder(Object hint, java.util.function.Consumer<ModelInterpretationContext> preAction, java.util.function.BiConsumer<Object, Object> assertion, String description) {
            this.hint = hint;
            this.preAction = preAction;
            this.assertion = assertion;
            this.description = description;
        }

        /**
         * Returns the expected value for the assertion – usually the same as {@link #hint}.
         */
        Object expectedHint() {
            // For the overwrite case the expected value is the second hint (the one passed to setConfiguratorHint).
            return hint;
        }

        @Override
        public String toString() {
            return description;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Initialise Mockito annotations and create a fresh MIC for each test.
        MockitoAnnotations.openMocks(this);
        mic = new ModelInterpretationContext(mockContext);
    }

    @AfterEach
    void teardownAfterEach() {
        // Help GC and make sure no test leaks state.
        mic = null;
    }

    /**
     * Supplies arguments for the {@code setConfiguratorHint} parameterized test.
     *
     * Each {@link ArgumentsHolder} contains:
     * <ul>
     *   <li>the hint object to set (may be {@code null})</li>
     *   <li>a {@code java.util.function.Consumer<ModelInterpretationContext>} that can perform
     *       additional actions after the hint is set (e.g., mutating a mutable object).</li>
     *   <li>a {@code java.util.function.BiConsumer<Object, Object>} that performs the assertion
     *       on the expected vs. actual hint.</li>
     *   <li>a description used for the test name.</li>
     * </ul>
     */
    private static Stream<ArgumentsHolder> setConfiguratorHintProvider() {
        return Stream.of(// String hint
        new ArgumentsHolder("initialHint", // no extra action
        ctx -> {
        }, (expected, actual) -> assertEquals(expected, actual), "Assign a non‑null String hint and verify that getConfiguratorHint() returns the same String."), // null hint
        new ArgumentsHolder(null, ctx -> {
        }, (expected, actual) -> assertNull(actual), "Assign null as the hint and verify that getConfiguratorHint() returns null."), // Integer hint
        new ArgumentsHolder(12345, ctx -> {
        }, (expected, actual) -> assertEquals(expected, actual), "Assign an Integer hint and verify that the stored hint is the same Integer instance."), // Overwrite with a second CustomHint
        new ArgumentsHolder(new CustomHint("second"), // first set
        ctx -> ctx.setConfiguratorHint(new CustomHint("first")), (expected, actual) -> assertEquals(expected, actual), "Overwrite an existing hint with a new object and verify that the later value replaces the earlier one."), // Generic Object reference
        new ArgumentsHolder(new Object(), ctx -> {
        }, (expected, actual) -> assertSame(expected, actual), "Pass a generic Object instance and ensure that getConfiguratorHint() returns the exact same reference."));
    }

    @Test
    void setConfiguratorHint_shouldStoreProvidedObject() {
        // GIVEN
        Object hint = new Object();
        // WHEN
        mic.setConfiguratorHint(hint);
        // THEN
        assertSame(hint, mic.getConfiguratorHint(), "The configurator hint returned by getConfiguratorHint() should be the same instance passed to setConfiguratorHint()");
    }

    @Test
    void constructorWithHint_shouldExposeInitialHint() {
        // NOTE: This test assumes that a constructor accepting (Context, Object) exists.
        // If such a constructor does not exist in the production code, this test will need
        // to be adapted accordingly.
        Object initialHint = "initialHint";
        ModelInterpretationContext micWithHint = new ModelInterpretationContext(mockContext, initialHint);
        assertSame(initialHint, micWithHint.getConfiguratorHint(), "The hint supplied via the constructor must be returned by getConfiguratorHint()");
    }

    @Test
    void setConfiguratorHint_shouldOverridePreviousHint() {
        // GIVEN
        Object firstHint = "first";
        Object secondHint = "second";
        mic.setConfiguratorHint(firstHint);
        assertSame(firstHint, mic.getConfiguratorHint(), "Pre‑condition: first hint must be stored correctly");
        // WHEN
        mic.setConfiguratorHint(secondHint);
        // THEN
        assertSame(secondHint, mic.getConfiguratorHint(), "A later call to setConfiguratorHint should replace the previous value");
    }

    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("setConfiguratorHintProvider")
    void setConfiguratorHint_parameterized(ArgumentsHolder holder) {
        // If the holder defines a pre‑action (e.g., setting a first hint), execute it.
        holder.preAction.accept(mic);
        // Set the hint under test.
        mic.setConfiguratorHint(holder.hint);
        // Retrieve and assert according to the holder's assertion logic.
        Object actual = mic.getConfiguratorHint();
        holder.assertion.accept(holder.expectedHint(), actual);
    }

    @Test
    void setConfiguratorHint_sameReferenceMultipleTimes() {
        // GIVEN
        CustomHint hint = new CustomHint("alpha");
        mic.setConfiguratorHint(hint);
        // WHEN: set the same instance again
        mic.setConfiguratorHint(hint);
        // THEN
        assertSame(hint, mic.getConfiguratorHint(), "Setting the same hint instance again must keep the exact same reference.");
    }

    @Test
    void setConfiguratorHint_mutableObjectReference() {
        // GIVEN
        StringBuilder sb = new StringBuilder("start");
        mic.setConfiguratorHint(sb);
        // Mutate after setting
        sb.append("X");
        // WHEN
        Object stored = mic.getConfiguratorHint();
        // THEN
        assertTrue(stored instanceof StringBuilder, "Stored hint should still be a StringBuilder");
        assertEquals("startX", stored.toString(), "The stored hint must reflect the mutation, proving that the reference (not a copy) is kept.");
    }

    @Test
    void setConfiguratorHint_arrayReference() {
        // GIVEN
        int[] array = new int[] { 1, 2, 3 };
        mic.setConfiguratorHint(array);
        // WHEN
        Object stored = mic.getConfiguratorHint();
        // THEN
        assertSame(array, stored, "The int[] array must be stored and returned by exact reference.");
    }

    @Test
    void setConfiguratorHint_proxyObject() {
        // GIVEN: a simple Serializable proxy
        Object proxy = Proxy.newProxyInstance(ModelInterpretationContext.class.getClassLoader(), new Class[] { java.io.Serializable.class }, (p, m, args) -> null);
        mic.setConfiguratorHint(proxy);
        // WHEN
        Object stored = mic.getConfiguratorHint();
        // THEN
        assertSame(proxy, stored, "The dynamic proxy instance must be stored and returned by the same reference.");
    }

    @Test
    void setConfiguratorHint_overwriteWithNull() {
        // GIVEN
        mic.setConfiguratorHint("temporaryHint");
        // WHEN: overwrite with null
        mic.setConfiguratorHint(null);
        // THEN
        assertNull(mic.getConfiguratorHint(), "A null assignment should clear any previously stored hint.");
    }

    @Test
    void setConfiguratorHint_classObject() {
        // GIVEN
        Class<?> clazz = String.class;
        mic.setConfiguratorHint(clazz);
        // WHEN
        Object stored = mic.getConfiguratorHint();
        // THEN
        assertSame(clazz, stored, "Class objects must be stored and returned by the exact same reference.");
    }

    @Test
    void setConfiguratorHint_noExceptionForAnyObject() {
        // GIVEN
        Object hint = Collections.emptyList();
        // THEN: no exception should be thrown
        assertDoesNotThrow(() -> mic.setConfiguratorHint(hint), "setConfiguratorHint must accept any object type without throwing an exception.");
        // AND the hint is stored correctly
        assertSame(hint, mic.getConfiguratorHint(), "The stored hint should be the same instance that was supplied.");
    }
}