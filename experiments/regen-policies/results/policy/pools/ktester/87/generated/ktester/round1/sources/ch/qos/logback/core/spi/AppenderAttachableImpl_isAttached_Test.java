package ch.qos.logback.core.spi;

import ch.qos.logback.core.Appender;
import ch.qos.logback.core.helpers.NOPAppender;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import java.util.stream.Stream;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class AppenderAttachableImpl_isAttached_Test {

    /**
     * The object under test.
     */
    private AppenderAttachableImpl<TestEvent> aai;

    /**
     * Simple event type used by the generic {@code AppenderAttachableImpl}.
     */
    private static class TestEvent {
        // No state needed for the current tests
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance for every test method.
        aai = new AppenderAttachableImpl<>();
    }

    @AfterEach
    void teardownAfterEach() {
        // Release the reference – not strictly necessary but mirrors the template.
        aai = null;
    }

    /**
     * Provider for the multiple‑appender scenario.
     */
    private static Stream<Arguments> multipleAppenderProvider() {
        // will be added (second appender)
        NOPAppender<TestEvent> dummyAppender2 = new NOPAppender<>();
        // will NOT be added
        NOPAppender<TestEvent> dummyAppender4 = new NOPAppender<>();
        dummyAppender2.start();
        dummyAppender4.start();
        // The test method itself adds a1,a2,a3; we only need references for the query.
        return Stream.of(// second appender (attached)
        Arguments.of(dummyAppender2, true), // never added
        Arguments.of(dummyAppender4, false));
    }

    @Test
    @DisplayName("isAttached(null) should return false")
    void shouldReturnFalseWhenAppenderIsNull() {
        // GIVEN – a fresh AppenderAttachableImpl (already created in @BeforeEach)
        // WHEN
        boolean result = aai.isAttached(null);
        // THEN
        assertFalse(result, "Calling isAttached with a null argument must return false");
    }

    @Test
    @DisplayName("isAttached(appender) returns true after the appender is added")
    void shouldReturnTrueWhenAppenderIsAttached() {
        // GIVEN
        NOPAppender<TestEvent> appender = new NOPAppender<>();
        // start the appender – mimics real usage
        appender.start();
        // attach it to the AAI
        aai.addAppender(appender);
        // WHEN
        boolean result = aai.isAttached(appender);
        // THEN
        assertTrue(result, "Appender that was added should be reported as attached");
    }

    @Test
    @DisplayName("isAttached(appender) returns false when the appender was never added")
    void shouldReturnFalseWhenAppenderIsNotAttached() {
        // GIVEN
        NOPAppender<TestEvent> attached = new NOPAppender<>();
        attached.start();
        // one appender is attached
        aai.addAppender(attached);
        NOPAppender<TestEvent> notAttached = new NOPAppender<>();
        // this one is *not* added to aai
        notAttached.start();
        // WHEN
        boolean result = aai.isAttached(notAttached);
        // THEN
        assertFalse(result, "Appender that was not added should not be reported as attached");
    }

    @Test
    @DisplayName("isAttached works correctly after detachAndStopAllAppenders")
    void shouldReturnFalseAfterAllAppendersDetached() {
        // GIVEN
        NOPAppender<TestEvent> appender = new NOPAppender<>();
        appender.start();
        aai.addAppender(appender);
        assertTrue(aai.isAttached(appender), "Pre‑condition: appender must be attached");
        // WHEN
        aai.detachAndStopAllAppenders();
        // THEN
        assertFalse(aai.isAttached(appender), "After detachAndStopAllAppenders the appender must no longer be attached");
    }

    /**
     * Multiple appender list – verify true for an attached element and false for a missing one.
     */
    @ParameterizedTest(name = "{index} => appender={0}, expected={1}")
    @MethodSource("multipleAppenderProvider")
    @DisplayName("isAttached with multiple appenders")
    void shouldHandleMultipleAppenders(Appender<TestEvent> queryAppender, boolean expected) {
        // GIVEN – three distinct appenders are added
        NOPAppender<TestEvent> a1 = new NOPAppender<>();
        NOPAppender<TestEvent> a2 = new NOPAppender<>();
        NOPAppender<TestEvent> a3 = new NOPAppender<>();
        a1.start();
        a2.start();
        a3.start();
        aai.addAppender(a1);
        aai.addAppender(a2);
        aai.addAppender(a3);
        // If the expected result is true, make sure the queried appender is also attached.
        // This mirrors the intention of the provider where the first argument is the
        // "second appender (attached)".
        if (expected) {
            aai.addAppender(queryAppender);
        }
        // WHEN
        boolean result = aai.isAttached(queryAppender);
        // THEN
        assertEquals(expected, result, "isAttached should return " + expected + " for the supplied appender");
    }

    /**
     * Reference‑equality test – a different instance with same logical state must be false.
     */
    @Test
    @DisplayName("isAttached uses reference equality, not logical equality")
    void shouldReturnFalseWhenSameLogicalButDifferentReference() {
        // GIVEN
        NOPAppender<TestEvent> original = new NOPAppender<>();
        original.start();
        aai.addAppender(original);
        // Create a *different* instance that is logically identical (NOPAppender has no state)
        NOPAppender<TestEvent> clone = new NOPAppender<>();
        clone.start();
        // WHEN
        boolean result = aai.isAttached(clone);
        // THEN
        assertFalse(result, "Even though the two appenders are of the same type, isAttached must use '==' and therefore return false");
    }

    /**
     * Empty internal list – any non‑null appender should be reported as not attached.
     */
    @Test
    @DisplayName("isAttached returns false when internal list is empty")
    void shouldReturnFalseWhenListIsEmpty() {
        // GIVEN
        NOPAppender<TestEvent> anyAppender = new NOPAppender<>();
        anyAppender.start();
        // (no appender added)
        // WHEN
        boolean result = aai.isAttached(anyAppender);
        // THEN
        assertFalse(result, "With an empty internal list, isAttached must return false for any non‑null appender");
    }
}
