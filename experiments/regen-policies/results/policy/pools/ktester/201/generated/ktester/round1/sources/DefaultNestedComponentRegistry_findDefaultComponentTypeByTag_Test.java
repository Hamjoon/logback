package ch.qos.logback.core.joran.spi;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class DefaultNestedComponentRegistry_findDefaultComponentTypeByTag_Test {

    private DefaultNestedComponentRegistry registry;

    @BeforeEach
    void setupBeforeEach() {
        // Fresh instance for each test to avoid cross‑test contamination.
        registry = new DefaultNestedComponentRegistry();
    }

    @Test
    void shouldReturnCanonicalNameWhenTagIsPresent() {
        // GIVEN: a tag that is associated with a concrete class
        String tag = "string";
        // Use java.lang.String as a concrete class that is guaranteed to exist.
        registry.tagToClassMap.put(tag, String.class);
        // WHEN: we look up the tag
        String result = registry.findDefaultComponentTypeByTag(tag);
        // THEN: we obtain the canonical name of the class
        assertEquals(String.class.getCanonicalName(), result);
    }

    @Test
    void shouldReturnNullWhenTagIsAbsent() {
        // GIVEN: the registry does not contain the queried tag
        String missingTag = "nonexistent";
        // WHEN: we look up the missing tag
        String result = registry.findDefaultComponentTypeByTag(missingTag);
        // THEN: the result should be null
        assertNull(result);
    }

    @Test
    void testFindDefaultComponentTypeByTag_NullInternalMap() {
        // GIVEN: the internal map is deliberately set to null (simulating a corrupted state)
        registry.tagToClassMap = null;
        // WHEN / THEN: invoking the method should throw a NullPointerException
        assertThrows(NullPointerException.class, () -> registry.findDefaultComponentTypeByTag("anyTag"), "Expected NullPointerException when tagToClassMap is null");
    }
}
