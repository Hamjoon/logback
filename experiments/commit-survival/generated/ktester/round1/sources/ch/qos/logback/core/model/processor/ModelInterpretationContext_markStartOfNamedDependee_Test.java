package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests for {@link ModelInterpretationContext#markStartOfNamedDependee(String)}.
 *
 * The method simply records the supplied name in an internal list.
 * The public {@code isNamedDependeeStarted(String)} method is used to verify
 * that the name was recorded.
 */
@ExtendWith(MockitoExtension.class)
class ModelInterpretationContext_markStartOfNamedDependee_Test{

    /** Mocked Logback context – required by the MIC constructor. */
    @Mock
    Context mockContext;

    /** Instance under test. */
    ModelInterpretationContext mic;

    @BeforeAll
    static void setupBeforeAll() {
        // No global resources needed for this test class.
    }

    @BeforeEach
    void setupBeforeEach() {
        // The MIC constructor only needs a non‑null Context.
        mic = new ModelInterpretationContext(mockContext);
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear the reference to help GC; not strictly required.
        mic = null;
    }

    @AfterAll
    static void teardownAfterAll() {
        // No global cleanup required.
    }

    @Test
    @DisplayName("markStartOfNamedDependee records a single name")
    void shouldRecordSingleDependeeName() {
        // given
        String dependeeName = "myAppender";

        // when
        mic.markStartOfNamedDependee(dependeeName);

        // then
        assertTrue(mic.isNamedDependeeStarted(dependeeName),
                "The dependee name should be reported as started after calling markStartOfNamedDependee");
    }

    @Test
    @DisplayName("markStartOfNamedDependee records multiple distinct names")
    void shouldRecordMultipleDependeeNames() {
        // given
        String first = "firstAppender";
        String second = "secondAppender";

        // when
        mic.markStartOfNamedDependee(first);
        mic.markStartOfNamedDependee(second);

        // then
        assertAll(
                () -> assertTrue(mic.isNamedDependeeStarted(first),
                        "First name should be recorded"),
                () -> assertTrue(mic.isNamedDependeeStarted(second),
                        "Second name should be recorded")
        );
    }

    @Test
    @DisplayName("markStartOfNamedDependee is idempotent for the same name")
    void shouldAllowDuplicateNames() {
        // given
        String name = "duplicateAppender";

        // when
        mic.markStartOfNamedDependee(name);
        mic.markStartOfNamedDependee(name); // second call with same name

        // then
        // The contract of the method does not forbid duplicates, but the public
        // query should still return true.
        assertTrue(mic.isNamedDependeeStarted(name),
                "Name should still be reported as started after duplicate calls");
    }
}