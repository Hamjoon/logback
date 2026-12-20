package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.*;
import java.util.stream.Stream;
import org.junit.jupiter.params.provider.Arguments;

@ExtendWith(MockitoExtension.class)
class ModelInterpretationContext_setConfiguratorHint_Test {

    @Mock
    Context // mock of the required Context dependency
    mockContext;

    // instance under test
    ModelInterpretationContext mic;

    /**
     * Simple POJO used to verify that arbitrary user‑defined objects can be
     * stored as a configurator hint.
     */
    private static final class DummyHint {

        private final String name;

        DummyHint(String name) {
            this.name = name;
        }

        @Override
        public String toString() {
            return "DummyHint{" + "name='" + name + '\'' + '}';
        }

        @Override
        public boolean equals(Object o) {
            if (this == o)
                return true;
            if (!(o instanceof DummyHint))
                return false;
            DummyHint that = (DummyHint) o;
            return Objects.equals(name, that.name);
        }

        @Override
        public int hashCode() {
            return Objects.hash(name);
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance before each test using the constructor that
        // accepts a Context and an initial configurator hint (null for now).
        mic = new ModelInterpretationContext(mockContext);
    }

    @AfterEach
    void teardownAfterEach() {
        // Nothing to clean up; the instance will be garbage‑collected.
        mic = null;
    }

    /**
     * Supplies a stream of arguments where each element is a pair:
     * <ul>
     *   <li>the hint object to set</li>
     *   <li>a description used only for test readability</li>
     * </ul>
     */
    private static Stream<Arguments> singleHintProvider() {
        return Stream.of(// regular non‑null object
        Arguments.of(new Object(), "regular non‑null Object"), // null hint
        Arguments.of(null, "null hint"), // String hint
        Arguments.of("firstHint", "String hint"), // Integer wrapper
        Arguments.of(Integer.valueOf(42), "Integer wrapper"), // user‑defined DummyHint instance
        Arguments.of(new DummyHint("alpha"), "DummyHint instance"));
    }

    @Test
    void setConfiguratorHint_replacesNullHint() {
        // Given: a fresh ModelInterpretationContext with a null hint (default).
        assertNull(mic.getConfiguratorHint(), "Initial configurator hint should be null");
        // When: we set a new hint.
        Object hint = new Object();
        mic.setConfiguratorHint(hint);
        // Then: the getter should return the same instance.
        assertSame(hint, mic.getConfiguratorHint(), "Configurator hint should be the object that was set");
    }

    @Test
    void setConfiguratorHint_overwritesExistingHint() {
        // Given: a context created with a non‑null initial hint.
        Object initialHint = "initialHint";
        ModelInterpretationContext micWithHint = new ModelInterpretationContext(mockContext, initialHint);
        assertSame(initialHint, micWithHint.getConfiguratorHint(), "Constructor should store the provided initial hint");
        // When: we replace the hint with a different object.
        Object newHint = new Object();
        micWithHint.setConfiguratorHint(newHint);
        // Then: the getter reflects the new value.
        assertSame(newHint, micWithHint.getConfiguratorHint(), "Configurator hint should be updated to the new object");
    }

    @Test
    void setConfiguratorHint_allowsNullAssignment() {
        // Given: a non‑null hint is already stored.
        Object hint = "someHint";
        mic.setConfiguratorHint(hint);
        assertNotNull(mic.getConfiguratorHint());
        // When: we set the hint to null.
        mic.setConfiguratorHint(null);
        // Then: the getter returns null.
        assertNull(mic.getConfiguratorHint(), "Configurator hint should be null after setting it to null");
    }

    @ParameterizedTest(name = "[{index}] setConfiguratorHint with {1}")
    @MethodSource("singleHintProvider")
    void setConfiguratorHint_singleInput(Object hint, String description) {
        // When: set the hint (could be null)
        mic.setConfiguratorHint(hint);
        // Then: getter must return exactly the same reference (or null)
        assertSame(hint, mic.getConfiguratorHint(), () -> "Configurator hint should be the same as the supplied " + description);
    }

    @Test
    void setConfiguratorHint_overwritesWithSecondValue() {
        // First hint
        mic.setConfiguratorHint("firstHint");
        assertEquals("firstHint", mic.getConfiguratorHint());
        // Overwrite with second hint
        mic.setConfiguratorHint("secondHint");
        assertEquals("secondHint", mic.getConfiguratorHint(), "The last hint set should be the one returned");
    }

    @Test
    void setConfiguratorHint_mutableCollectionReferenceIsKept() {
        // Create a mutable list and set it as the hint
        List<String> mutableList = new ArrayList<>(Arrays.asList("a", "b"));
        mic.setConfiguratorHint(mutableList);
        // Mutate the list after it has been stored
        mutableList.add("c");
        // The stored reference should reflect the mutation
        @SuppressWarnings("unchecked")
        List<String> retrieved = (List<String>) mic.getConfiguratorHint();
        assertNotNull(retrieved, "Retrieved hint should not be null");
        assertEquals(Arrays.asList("a", "b", "c"), retrieved, "Stored list reference must reflect external mutations");
    }

    @Test
    void setConfiguratorHint_nullThenNonNull() {
        // Clear any existing hint
        mic.setConfiguratorHint(null);
        assertNull(mic.getConfiguratorHint());
        // Set a new non‑null hint
        Object newHint = new Object();
        mic.setConfiguratorHint(newHint);
        assertSame(newHint, mic.getConfiguratorHint(), "After setting a non‑null hint, getter must return that instance");
    }

    @Test
    void setConfiguratorHint_sameReferenceRepeatedly() {
        DummyHint sharedHint = new DummyHint("shared");
        // First set
        mic.setConfiguratorHint(sharedHint);
        assertSame(sharedHint, mic.getConfiguratorHint());
        // Second set with the same reference
        mic.setConfiguratorHint(sharedHint);
        assertSame(sharedHint, mic.getConfiguratorHint(), "Setting the same reference again should keep the exact same instance");
    }
}