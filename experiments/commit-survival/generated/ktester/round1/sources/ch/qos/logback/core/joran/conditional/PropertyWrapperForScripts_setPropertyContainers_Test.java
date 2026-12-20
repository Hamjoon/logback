package ch.qos.logback.core.joran.conditional;

import ch.qos.logback.core.spi.PropertyContainer;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.Collections;
import java.util.Iterator;
import java.util.stream.Stream;
import java.util.Map;
import java.util.HashMap;

@ExtendWith(MockitoExtension.class)
class PropertyWrapperForScripts_setPropertyContainers_Test {

    private PropertyWrapperForScripts wrapper;

    @Mock
    private PropertyContainer mockLocal;

    @Mock
    private PropertyContainer mockContext;

    /**
     * Minimal implementation of {@link PropertyContainer} used only for identity checks.
     * The class stores a readable {@code name} to make debugging easier, but otherwise
     * provides a very simple in‑memory property map.
     */
    private static class MockPropertyContainer implements PropertyContainer {

        private final String name;

        private final Map<String, String> map = new HashMap<>();

        MockPropertyContainer(String name) {
            this.name = name;
        }

        public String getProperty(String key) {
            return map.get(key);
        }

        public Iterator<String> getPropertyKeys() {
            return map.keySet().iterator();
        }

        public Map<String, String> getCopyOfPropertyMap() {
            return new HashMap<>(map);
        }

        public void addProperty(String key, String value) {
            map.put(key, value);
        }

        public void addProperty(String key, String value, boolean overwrite) {
            if (overwrite || !map.containsKey(key)) {
                map.put(key, value);
            }
        }

        public void removeProperty(String key) {
            map.remove(key);
        }

        @Override
        public String toString() {
            return "MockPropertyContainer{name='" + name + "'}";
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        wrapper = new PropertyWrapperForScripts();
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear the reference to help GC and avoid accidental reuse.
        wrapper = null;
    }

    /**
     * Supplies the four scenarios from the JSON definition:
     * <ol>
     *   <li>both non‑null</li>
     *   <li>both null</li>
     *   <li>non‑null local, null context</li>
     *   <li>null local, non‑null context</li>
     * </ol>
     */
    private static Stream<Arguments> provideContainersForBasicAssignment() {
        return Stream.of(Arguments.of(new MockPropertyContainer("local1"), new MockPropertyContainer("context1"), "Both parameters are non‑null"), Arguments.of(null, null, "Both parameters are null"), Arguments.of(new MockPropertyContainer("local2"), null, "Non‑null local, null context"), Arguments.of(null, new MockPropertyContainer("context2"), "Null local, non‑null context"));
    }

    @Test
    @DisplayName("setPropertyContainers should store the provided PropertyContainer instances")
    void shouldStoreProvidedContainers() {
        // GIVEN – the wrapper is freshly created (handled in @BeforeEach)
        // WHEN
        wrapper.setPropertyContainers(mockLocal, mockContext);
        // THEN – the internal fields must reference the same objects that were passed in.
        assertSame(mockLocal, wrapper.local, "The 'local' field should reference the PropertyContainer passed as the first argument");
        assertSame(mockContext, wrapper.context, "The 'context' field should reference the PropertyContainer passed as the second argument");
    }

    @Test
    @DisplayName("setPropertyContainers should accept null arguments")
    void shouldAcceptNullArguments() {
        // GIVEN – wrapper already instantiated
        // WHEN
        wrapper.setPropertyContainers(null, null);
        // THEN – both fields should be null.
        assertNull(wrapper.local, "The 'local' field should be null when null is passed as the first argument");
        assertNull(wrapper.context, "The 'context' field should be null when null is passed as the second argument");
    }

    /**
     * Parameterized test that iterates over all combinations described in the
     * JSON test case group “setPropertyContainers - basic assignment”.
     *
     * Each {@link Arguments} entry contains:
     * <ul>
     *   <li>the {@code local} container to pass (may be {@code null})</li>
     *   <li>the {@code context} container to pass (may be {@code null})</li>
     *   <li>a description used for the test name (helpful when a case fails)</li>
     * </ul>
     */
    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("provideContainersForBasicAssignment")
    @DisplayName("setPropertyContainers – basic assignment scenarios")
    void shouldAssignContainersAccordingToSpecification(PropertyContainer local, PropertyContainer context, String caseDescription) {
        // WHEN – invoke the method under test with the supplied arguments
        wrapper.setPropertyContainers(local, context);
        // THEN – the wrapper's fields must exactly match the arguments
        assertSame(local, wrapper.local, () -> "Expected 'local' field to be " + (local == null ? "null" : "the provided instance"));
        assertSame(context, wrapper.context, () -> "Expected 'context' field to be " + (context == null ? "null" : "the provided instance"));
    }
}
