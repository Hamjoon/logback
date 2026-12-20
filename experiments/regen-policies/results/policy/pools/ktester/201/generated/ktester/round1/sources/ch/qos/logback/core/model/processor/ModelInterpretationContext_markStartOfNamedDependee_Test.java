package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.ContextBase;
import org.junit.jupiter.api.*;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class ModelInterpretationContext_markStartOfNamedDependee_Test {

    private ModelInterpretationContext mic;

    @BeforeEach
    void setupBeforeEach() {
        // ContextBase is a concrete implementation of the Context interface
        ContextBase context = new ContextBase();
        mic = new ModelInterpretationContext(context);
    }

    @AfterEach
    void teardownAfterEach() {
        // Nothing to clean up per‑test
        mic = null;
    }

    private static Stream<String> provideSimpleNames() {
        return Stream.of("firstDependee", null);
    }

    @Test
    void markStartOfNamedDependee_addsNameToStartedDependees() {
        // given
        String dependeeName = "myAppender";
        // when
        mic.markStartOfNamedDependee(dependeeName);
        // then
        // package‑private access is allowed within the same package
        List<String> started = mic.startedDependees;
        assertNotNull(started, "startedDependees list should not be null");
        assertEquals(1, started.size(), "Exactly one dependee should have been recorded");
        assertEquals(dependeeName, started.get(0), "Recorded dependee name should match the argument");
        assertTrue(mic.isNamedDependeeStarted(dependeeName), "isNamedDependeeStarted should return true for the recorded name");
    }

    @Test
    void markStartOfNamedDependee_multipleCalls_accumulateNames() {
        // given
        String first = "firstAppender";
        String second = "secondAppender";
        // when
        mic.markStartOfNamedDependee(first);
        mic.markStartOfNamedDependee(second);
        // duplicate on purpose
        mic.markStartOfNamedDependee(first);
        // then
        List<String> started = mic.startedDependees;
        assertNotNull(started);
        assertEquals(3, started.size(), "All three calls should be recorded, even duplicates");
        assertEquals(first, started.get(0));
        assertEquals(second, started.get(1));
        assertEquals(first, started.get(2));
        // verify the helper method reflects the state correctly
        assertTrue(mic.isNamedDependeeStarted(first));
        assertTrue(mic.isNamedDependeeStarted(second));
    }

    /**
     * Parameterized test covering the simple cases from the JSON spec:
     * <ul>
     *   <li>normal, non‑null name</li>
     *   <li>null name (method should accept it without throwing)</li>
     * </ul>
     */
    @ParameterizedTest(name = "{index}: name={0}")
    @MethodSource("provideSimpleNames")
    void markStartOfNamedDependee_recordsName(String name) {
        // when
        mic.markStartOfNamedDependee(name);
        // then
        // package‑private access is allowed
        List<String> started = mic.startedDependees;
        assertNotNull(started, "startedDependees list should never be null");
        assertEquals(1, started.size(), "Exactly one entry should be recorded for a single invocation");
        assertEquals(name, started.get(0), "The recorded name must match the argument (including null)");
        assertTrue(mic.isNamedDependeeStarted(name), "isNamedDependeeStarted should return true for the recorded name");
    }

    /**
     * Test that duplicate names are stored multiple times and that the helper
     * method still reports the name as started.
     */
    @Test
    void markStartOfNamedDependee_allowsDuplicates() {
        // given
        String duplicate = "duplicateDependee";
        // when
        mic.markStartOfNamedDependee(duplicate);
        mic.markStartOfNamedDependee(duplicate);
        // then
        List<String> started = mic.startedDependees;
        assertNotNull(started);
        assertEquals(2, started.size(), "Both calls should be recorded, resulting in two entries");
        assertEquals(duplicate, started.get(0));
        assertEquals(duplicate, started.get(1));
        // The helper should still return true
        assertTrue(mic.isNamedDependeeStarted(duplicate), "isNamedDependeeStarted must be true for a name that appears multiple times");
    }

    /**
     * Test a realistic usage scenario where several distinct names are added,
     * including a duplicate, and verify that insertion order is preserved.
     */
    @Test
    void markStartOfNamedDependee_preservesInsertionOrderAcrossCalls() {
        // given – a sequence that mirrors the JSON “multiple distinct names” case
        String first = "firstDependee";
        String duplicate = "duplicateDependee";
        String second = "secondDependee";
        // when – invoke the method in the exact order described in the spec
        mic.markStartOfNamedDependee(first);
        mic.markStartOfNamedDependee(duplicate);
        // intentional duplicate
        mic.markStartOfNamedDependee(duplicate);
        mic.markStartOfNamedDependee(second);
        // then – validate the internal list order
        List<String> started = mic.startedDependees;
        assertNotNull(started);
        assertEquals(4, started.size(), "Four entries should be present after four invocations");
        assertEquals(first, started.get(0));
        assertEquals(duplicate, started.get(1));
        assertEquals(duplicate, started.get(2));
        assertEquals(second, started.get(3));
        // Helper method must report true for each distinct name
        assertTrue(mic.isNamedDependeeStarted(first));
        assertTrue(mic.isNamedDependeeStarted(duplicate));
        assertTrue(mic.isNamedDependeeStarted(second));
    }
}