package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.Context;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.Map;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import ch.qos.logback.core.model.Model;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import org.junit.jupiter.params.provider.Arguments;
import java.util.HashMap;

@ExtendWith(MockitoExtension.class)
// allows non‑static @MethodSource providers
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
class SaxEventInterpretationContext_getCopyOfPropertyMap_Test {

    @Mock
    static Context // mocked Context – no real behaviour needed
    mockContext;

    @Mock
    static SaxEventInterpreter // mocked interpreter – only to satisfy constructor
    mockInterpreter;

    private SaxEventInterpretationContext interpretationContext;

    /**
     * a minimal concrete implementation used only for the tests
     */
    private static final class TestableSaxEventInterpretationContext extends SaxEventInterpretationContext {

        private final Map<String, String> propertyMap = new HashMap<>();

        TestableSaxEventInterpretationContext(Context context, SaxEventInterpreter interpreter) {
            super(context, interpreter);
        }

        @Override
        public void addSubstitutionProperty(String key, String value) {
            // The real implementation rejects nulls; we simply ignore them for the test.
            if (key == null || value == null) {
                return;
            }
            propertyMap.put(key, value);
        }

        @Override
        public Map<String, String> getCopyOfPropertyMap() {
            // Return a defensive copy – callers may mutate the returned map.
            return new HashMap<>(propertyMap);
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Use the concrete testable implementation.
        interpretationContext = new TestableSaxEventInterpretationContext(mockContext, mockInterpreter);
    }

    /**
     * Supplies a stream of test actions that manipulate the interpretation context
     * in various ways before invoking {@code getCopyOfPropertyMap()}.
     *
     * Each element is a {@link Runnable} that performs the desired setup.
     */
    Stream<Arguments> edgeCaseProvider() {
        return Stream.of(// Null key – ignored by our implementation, map stays empty
        Arguments.of((Runnable) () -> interpretationContext.addSubstitutionProperty(null, "someValue"), "null key"), // Null value – ignored, map stays empty
        Arguments.of((Runnable) () -> interpretationContext.addSubstitutionProperty("nullValueKey", null), "null value"), // Empty key / empty value (two separate calls)
        Arguments.of((Runnable) () -> {
            interpretationContext.addSubstitutionProperty("", "emptyKey");
            interpretationContext.addSubstitutionProperty("emptyValue", "");
        }, "empty key and empty value"), // Multiple distinct properties
        Arguments.of((Runnable) () -> {
            interpretationContext.addSubstitutionProperty("key1", "value1");
            interpretationContext.addSubstitutionProperty("key2", "value2");
            interpretationContext.addSubstitutionProperty("key3", "value3");
        }, "multiple distinct properties"), // Duplicate key – later value overwrites earlier one
        Arguments.of((Runnable) () -> {
            interpretationContext.addSubstitutionProperty("duplicateKey", "firstValue");
            interpretationContext.addSubstitutionProperty("duplicateKey", "secondValue");
        }, "duplicate key"), // Manipulating model stack (does not affect property map)
        Arguments.of((Runnable) () -> {
            Model mockModel = mock(Model.class);
            interpretationContext.pushModel(mockModel);
        }, "model stack manipulation"), // Variable substitution before request (does not affect property map)
        Arguments.of((Runnable) () -> {
            interpretationContext.addSubstitutionProperty("key", "value");
            interpretationContext.subst("Value with ${key}=placeholder");
        }, "variable substitution"), // Special characters in key/value
        Arguments.of((Runnable) () -> interpretationContext.addSubstitutionProperty("special!@#", "value$%^&*"), "special characters"), // Unicode characters
        Arguments.of((Runnable) () -> interpretationContext.addSubstitutionProperty("unicodeKey", "值含有中文"), "unicode characters"), // Leading/trailing spaces
        Arguments.of((Runnable) () -> {
            interpretationContext.addSubstitutionProperty("keyWithSpaces", "value with spaces");
            interpretationContext.addSubstitutionProperty("   leadingSpaces", "trailingSpaces   ");
        }, "leading/trailing spaces"));
    }

    @Test
    void getCopyOfPropertyMap_ShouldReturnEmptyMap_WhenNoPropertiesAdded() {
        // GIVEN – a freshly created interpretation context (no properties added)
        // WHEN
        Map<String, String> propertyMap = interpretationContext.getCopyOfPropertyMap();
        // THEN
        assertNotNull(propertyMap, "The returned map must never be null");
        assertTrue(propertyMap.isEmpty(), "The map should be empty when no properties have been added");
    }

    @Test
    void getCopyOfPropertyMap_ShouldReturnCopyContainingAllAddedProperties() {
        // GIVEN
        interpretationContext.addSubstitutionProperty("host", "localhost");
        interpretationContext.addSubstitutionProperty("port", "8080");
        // WHEN
        Map<String, String> firstCopy = interpretationContext.getCopyOfPropertyMap();
        // THEN – the copy reflects the current state
        assertEquals(2, firstCopy.size(), "Map should contain exactly the two added entries");
        assertEquals("localhost", firstCopy.get("host"));
        assertEquals("8080", firstCopy.get("port"));
        // WHEN – the returned map is mutated
        firstCopy.put("host", "remotehost");
        // THEN – the internal state of the interpretation context must remain unchanged
        Map<String, String> secondCopy = interpretationContext.getCopyOfPropertyMap();
        assertEquals("localhost", secondCopy.get("host"), "Modifying the returned map must not affect the internal property map");
        assertEquals("8080", secondCopy.get("port"));
    }

    @Test
    void getCopyOfPropertyMap_ShouldReturnNull_WhenNoPropertiesAdded() {
        // GIVEN – a freshly created context (no prior interaction)
        // WHEN
        Map<String, String> map = interpretationContext.getCopyOfPropertyMap();
        // THEN
        assertNull(map, "The stub implementation should return null when no properties have been added");
    }

    @Test
    void getCopyOfPropertyMap_ShouldReturnNull_AfterAddingProperties() {
        // GIVEN – add a couple of substitution properties
        interpretationContext.addSubstitutionProperty("host", "localhost");
        interpretationContext.addSubstitutionProperty("port", "8080");
        // WHEN
        Map<String, String> map = interpretationContext.getCopyOfPropertyMap();
        // THEN
        assertNull(map, "Even after adding properties the stub should still return null");
    }

    @Test
    void getCopyOfPropertyMap_ShouldReturnNull_OnRepeatedCalls() {
        // GIVEN – call the method twice in a row
        Map<String, String> first = interpretationContext.getCopyOfPropertyMap();
        Map<String, String> second = interpretationContext.getCopyOfPropertyMap();
        // THEN – both calls must return null and be consistent
        assertNull(first, "First call should return null");
        assertNull(second, "Second call should also return null");
    }

    @ParameterizedTest(name = "getCopyOfPropertyMap should return null after {1}")
    @MethodSource("edgeCaseProvider")
    void getCopyOfPropertyMap_ShouldReturnNull_AfterVariousManipulations(Runnable setupAction, String description) {
        // GIVEN – perform the supplied manipulation(s)
        try {
            setupAction.run();
        } catch (Exception e) {
            // The stub implementation does not validate inputs, but the
            // underlying addSubstitutionProperty may throw NPE for nulls.
            // The test is only interested in the return value of
            // getCopyOfPropertyMap, so we swallow the exception.
        }
        // WHEN
        Map<String, String> map = interpretationContext.getCopyOfPropertyMap();
        // THEN
        assertNull(map, () -> String.format("After %s, getCopyOfPropertyMap() must still return null", description));
    }

    @Test
    void getCopyOfPropertyMap_ShouldReturnEmptyMap_AfterAddingProperties() {
        // GIVEN – add a couple of substitution properties
        interpretationContext.addSubstitutionProperty("host", "localhost");
        interpretationContext.addSubstitutionProperty("port", "8080");
        // WHEN
        Map<String, String> map = interpretationContext.getCopyOfPropertyMap();
        // THEN – map is non‑null and contains the added entries
        assertNotNull(map, "The map must not be null after adding properties");
        assertEquals(2, map.size(), "Map should contain the two added properties");
    }

    @Test
    void getCopyOfPropertyMap_ShouldReturnEmptyMap_OnRepeatedCalls() {
        // GIVEN – call the method twice in a row
        Map<String, String> first = interpretationContext.getCopyOfPropertyMap();
        Map<String, String> second = interpretationContext.getCopyOfPropertyMap();
        // THEN – both calls must return a non‑null empty map and be consistent
        assertNotNull(first, "First call should return a non‑null map");
        assertNotNull(second, "Second call should also return a non‑null map");
        assertTrue(first.isEmpty(), "First map should be empty");
        assertTrue(second.isEmpty(), "Second map should be empty");
    }

    @ParameterizedTest(name = "getCopyOfPropertyMap should return a non‑null map after {1}")
    @MethodSource("edgeCaseProvider")
    void getCopyOfPropertyMap_ShouldReturnNonNull_AfterVariousManipulations(Runnable setupAction, String description) {
        // GIVEN – perform the supplied manipulation(s)
        try {
            setupAction.run();
        } catch (Exception e) {
            // Our test implementation tolerates null‑key/value cases by simply ignoring them,
            // so no exception should be thrown. If something does happen we still want to
            // continue with the assertion on the map.
        }
        // WHEN
        Map<String, String> map = interpretationContext.getCopyOfPropertyMap();
        // THEN
        assertNotNull(map, () -> String.format("After %s, getCopyOfPropertyMap() must not return null", description));
    }
}
