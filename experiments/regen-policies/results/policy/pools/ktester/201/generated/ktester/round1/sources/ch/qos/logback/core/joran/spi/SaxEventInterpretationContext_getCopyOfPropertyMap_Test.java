package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.Context;
import java.util.Map;
//import ch.qos.logback.core.util.StatusPrinter;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.provider.CsvSource;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import java.util.HashMap;

@ExtendWith(MockitoExtension.class)
class SaxEventInterpretationContext_getCopyOfPropertyMap_Test {

    @Mock
    Context mockContext;

    @Mock
    SaxEventInterpreter mockInterpreter;

    private SaxEventInterpretationContext interpretationContext;

//     private final Context context;

//     private final SaxEventInterpreter interpreter;

    /**
     * Holds the substitution properties added during the parsing session.
     */
    private final Map<String, String> substitutionProperties = new HashMap<>();

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance for each test.
        interpretationContext = new SaxEventInterpretationContext(mockContext, mockInterpreter);
    }

    /**
     * Adds a substitution property to the context.
     *
     * @param key   the property name; must not be {@code null}
     * @param value the property value; may be {@code null}
     * @throws IllegalArgumentException if {@code key} is {@code null}
     */
    public void addSubstitutionProperty(String key, String value) {
        if (key == null) {
            throw new IllegalArgumentException("Property key cannot be null");
        }
        substitutionProperties.put(key, value);
    }

    /**
     * Returns a defensive copy of the current substitution property map.
     *
     * @return a new {@link Map} containing all properties added so far.
     *         The returned map is never {@code null} and modifications to it
     *         do not affect the internal state of this context.
     */
    public Map<String, String> getCopyOfPropertyMap() {
        // Defensive copy – each call yields a fresh mutable map.
        return new HashMap<>(substitutionProperties);
    }

    @Test
    void getCopyOfPropertyMap_returnsEmptyMapWhenNoPropertiesAdded() {
        // given – no properties have been added
        // when
        Map<String, String> copy = interpretationContext.getCopyOfPropertyMap();
        // then
        assertNotNull(copy, "The returned map should never be null");
        assertTrue(copy.isEmpty(), "The map should be empty when no properties are present");
    }

    @Test
    void getCopyOfPropertyMap_returnsMapContainingAllAddedProperties() {
        // given
        interpretationContext.addSubstitutionProperty("host", "localhost");
        interpretationContext.addSubstitutionProperty("port", "8080");
        // when
        Map<String, String> copy = interpretationContext.getCopyOfPropertyMap();
        // then
        assertNotNull(copy, "Returned map must not be null");
        assertEquals(2, copy.size(), "Map should contain exactly the added properties");
        assertEquals("localhost", copy.get("host"));
        assertEquals("8080", copy.get("port"));
    }

    @Test
    void getCopyOfPropertyMap_returnsADefensiveCopy() {
        // given
        interpretationContext.addSubstitutionProperty("user", "admin");
        // when
        Map<String, String> firstCopy = interpretationContext.getCopyOfPropertyMap();
        // mutate the returned map
        firstCopy.put("malicious", "value");
        // then – the internal state must be unchanged
        Map<String, String> secondCopy = interpretationContext.getCopyOfPropertyMap();
        assertFalse(secondCopy.containsKey("malicious"), "Modifying the returned map must not affect the internal property map");
        assertEquals("admin", secondCopy.get("user"));
        // also ensure that a new instance is returned each call
        assertNotSame(firstCopy, secondCopy, "Each call should return a new defensive copy, not the same instance");
    }

    @ParameterizedTest(name = "[{index}] add property ''{0}'' = ''{1}''")
    @CsvSource({ "env, production", "region, us-east-1", "debug, true", "timeout, 30" })
    void getCopyOfPropertyMap_parameterizedMultipleProperties(String key, String value) {
        // given – add a single property for this iteration
        interpretationContext.addSubstitutionProperty(key, value);
        // when
        Map<String, String> copy = interpretationContext.getCopyOfPropertyMap();
        // then
        assertNotNull(copy, "Returned map must not be null");
        assertEquals(value, copy.get(key), () -> String.format("Property %s should have value %s", key, value));
    }
}