package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.Context;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.Map;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

@ExtendWith(MockitoExtension.class)
class SaxEventInterpretationContext_getCopyOfPropertyMap_Test {

    @Mock
    Context mockContext;

    @Mock
    SaxEventInterpreter mockInterpreter;

    private SaxEventInterpretationContext interpretationContext;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance for each test.
        interpretationContext = new SaxEventInterpretationContext(mockContext, mockInterpreter);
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
