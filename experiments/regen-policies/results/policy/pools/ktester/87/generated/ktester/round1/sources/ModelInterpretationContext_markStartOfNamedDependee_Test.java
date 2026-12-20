package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import java.lang.reflect.Field;
import java.util.Arrays;
import java.util.List;

@ExtendWith(MockitoExtension.class)
class ModelInterpretationContext_markStartOfNamedDependee_Test {

    @Mock
    Context // mock Context – no real behavior required for this test
    mockContext;

    // the class under test
    ModelInterpretationContext mic;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance for each test to avoid cross‑test contamination
        mic = new ModelInterpretationContext(mockContext);
    }

    @Test
    @DisplayName("markStartOfNamedDependee should record the given name")
    void testMarkStartOfNamedDependeeAddsName() {
        // given
        String dependeeName = "myAppender";
        // when
        mic.markStartOfNamedDependee(dependeeName);
        // then
        assertTrue(mic.isNamedDependeeStarted(dependeeName), "The dependee name should be reported as started after markStartOfNamedDependee");
    }

    @Test
    @DisplayName("multiple calls to markStartOfNamedDependee should record each name")
    void testMultipleMarkStartOfNamedDependee() {
        // given
        String first = "firstAppender";
        String second = "secondAppender";
        // when
        mic.markStartOfNamedDependee(first);
        mic.markStartOfNamedDependee(second);
        // then
        assertAll(() -> assertTrue(mic.isNamedDependeeStarted(first), "First name should be recorded as started"), () -> assertTrue(mic.isNamedDependeeStarted(second), "Second name should be recorded as started"));
    }

    @Test
    @DisplayName("isNamedDependeeStarted should return false for unknown names")
    void testIsNamedDependeeStartedForUnknownName() {
        // given
        String unknown = "unknownAppender";
        // when / then
        assertFalse(mic.isNamedDependeeStarted(unknown), "A name that was never marked should not be reported as started");
    }

    /**
     * Helper that returns the internal {@code startedDependees} list via reflection.
     */
    @SuppressWarnings("unchecked")
    private List<String> getStartedDependeesList() throws Exception {
        Field f = ModelInterpretationContext.class.getDeclaredField("startedDependees");
        f.setAccessible(true);
        return (List<String>) f.get(mic);
    }

    @Test
    @DisplayName("markStartOfNamedDependee should record a single, non‑null name")
    void testMarkStartOfNamedDependeeAddsSingleName() throws Exception {
        // given
        String dependeeName = "foo";
        // when
        mic.markStartOfNamedDependee(dependeeName);
        // then
        assertTrue(mic.isNamedDependeeStarted(dependeeName), "The dependee name should be reported as started after markStartOfNamedDependee");
        List<String> internal = getStartedDependeesList();
        assertEquals(1, internal.size(), "Exactly one entry should be stored");
        assertEquals(dependeeName, internal.get(0), "Stored name must match the supplied argument");
    }

    @Test
    @DisplayName("multiple distinct names are stored in insertion order")
    void testMarkStartOfNamedDependeeMultipleNamesOrder() throws Exception {
        // given
        String first = "foo";
        String second = "bar";
        // when
        mic.markStartOfNamedDependee(first);
        mic.markStartOfNamedDependee(second);
        // then
        assertAll(() -> assertTrue(mic.isNamedDependeeStarted(first), "First name should be recorded as started"), () -> assertTrue(mic.isNamedDependeeStarted(second), "Second name should be recorded as started"));
        List<String> internal = getStartedDependeesList();
        assertEquals(Arrays.asList(first, second), internal, "The internal list must preserve insertion order");
    }

    @Test
    @DisplayName("duplicate names are allowed and recorded each time")
    void testMarkStartOfNamedDependeeDuplicateNames() throws Exception {
        // given
        String name = "foo";
        // when
        mic.markStartOfNamedDependee(name);
        // duplicate
        mic.markStartOfNamedDependee(name);
        // then
        assertTrue(mic.isNamedDependeeStarted(name), "isNamedDependeeStarted should return true after duplicate insertions");
        List<String> internal = getStartedDependeesList();
        assertEquals(2, internal.size(), "Two entries should be present for the duplicate calls");
        assertEquals(name, internal.get(0), "First entry must be the supplied name");
        assertEquals(name, internal.get(1), "Second entry must be the same supplied name (duplicate)");
    }

    @Test
    @DisplayName("null argument is accepted and recorded")
    void testMarkStartOfNamedDependeeNullName() throws Exception {
        // given
        String nullName = null;
        // when
        mic.markStartOfNamedDependee(nullName);
        // then
        assertTrue(mic.isNamedDependeeStarted(nullName), "isNamedDependeeStarted(null) should return true after recording a null name");
        List<String> internal = getStartedDependeesList();
        assertEquals(1, internal.size(), "Exactly one entry should be stored");
        assertNull(internal.get(0), "The stored entry must be null");
    }
}
