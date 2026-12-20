package ch.qos.logback.core.spi;

import ch.qos.logback.core.Appender;
import ch.qos.logback.core.helpers.NOPAppender;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.Iterator;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class AppenderAttachableImpl_detachAppender_2_Test {

    private AppenderAttachableImpl<TestEvent> aai;

    /**
     * Simple placeholder event class used by the NOPAppender.
     */
    private static class TestEvent {
        // No fields required for these tests.
    }

    @BeforeEach
    void setupBeforeEach() {
        aai = new AppenderAttachableImpl<>();
    }

    @AfterEach
    void teardownAfterEach() {
        aai = null;
    }

    /**
     * Helper to count currently attached appenders.
     */
    private int countAppenders() {
        int count = 0;
        Iterator<Appender<TestEvent>> it = aai.iteratorForAppenders();
        while (it.hasNext()) {
            it.next();
            count++;
        }
        return count;
    }

    private static Stream<org.junit.jupiter.params.provider.Arguments> provideSimpleDetachScenarios() {
        return Stream.of(// name, expectedResult
        org.junit.jupiter.params.provider.Arguments.of(null, false), org.junit.jupiter.params.provider.Arguments.of("nonexistent", false), // empty list case
        org.junit.jupiter.params.provider.Arguments.of("any", false));
    }

    /**
     * Verify that an appender can be detached by its name and that the method
     * returns {@code true}. After detaching, the appender must no longer be
     * reachable via {@link AppenderAttachableImpl#getAppender(String)}.
     */
    @Test
    void testDetachAppenderByNameSuccess() {
        // given
        NOPAppender<TestEvent> appender = new NOPAppender<>();
        appender.setName("myAppender");
        appender.start();
        aai.addAppender(appender);
        // when
        boolean result = aai.detachAppender("myAppender");
        // then
        assertTrue(result, "detachAppender should return true for existing appender");
        assertNull(aai.getAppender("myAppender"), "Appender should have been removed");
        // The NOPAppender's stop() is invoked by detachAppender(Appender) but not by
        // detachAppender(String); we only verify removal here.
    }

    /**
     * Verify that attempting to detach an appender that is not attached returns
     * {@code false} and leaves the internal state unchanged.
     */
    @Test
    void testDetachAppenderByNameNotFound() {
        // given
        NOPAppender<TestEvent> existing = new NOPAppender<>();
        existing.setName("existing");
        existing.start();
        aai.addAppender(existing);
        // when
        boolean result = aai.detachAppender("nonExisting");
        // then
        assertFalse(result, "detachAppender should return false when name is not present");
        assertNotNull(aai.getAppender("existing"), "Existing appender must remain attached");
    }

    /**
     * Verify that passing {@code null} as the name results in {@code false}
     * without throwing an exception.
     */
    @Test
    void testDetachAppenderByNameNull() {
        // given
        NOPAppender<TestEvent> appender = new NOPAppender<>();
        appender.setName("someAppender");
        appender.start();
        aai.addAppender(appender);
        // when
        // cast to resolve overload ambiguity
        boolean result = aai.detachAppender((String) null);
        // then
        assertFalse(result, "detachAppender should return false for null name");
        assertNotNull(aai.getAppender("someAppender"), "Appender should still be present after null detach attempt");
    }

    /**
     * Two appenders share the same name. The method must remove only the first
     * matching appender and return {@code true}. The second appender with the
     * identical name must stay attached.
     */
    @Test
    void testDetachAppenderMultipleAppendersSameName() {
        // given: two appenders with identical names
        NOPAppender<TestEvent> first = new NOPAppender<>();
        first.setName("duplicate");
        first.start();
        NOPAppender<TestEvent> second = new NOPAppender<>();
        second.setName("duplicate");
        second.start();
        aai.addAppender(first);
        aai.addAppender(second);
        assertEquals(2, countAppenders(), "Pre‑condition: two appenders must be attached");
        // when
        boolean result = aai.detachAppender("duplicate");
        // then
        assertTrue(result, "Method should return true after removing the first matching appender");
        assertEquals(1, countAppenders(), "Exactly one appender should remain after removal");
        // The remaining appender still has the same name, so getAppender must return a non‑null value.
        assertNotNull(aai.getAppender("duplicate"), "The second appender with the same name must still be present");
    }

    /**
     * Verify that name matching is case‑sensitive.
     */
    @Test
    void testDetachAppenderCaseSensitive() {
        // given: an appender with lower‑case name
        NOPAppender<TestEvent> appender = new NOPAppender<>();
        appender.setName("casesensitive");
        appender.start();
        aai.addAppender(appender);
        // when: attempt to detach using a different case
        boolean result = aai.detachAppender("CaseSensitive");
        // then
        assertFalse(result, "Case mismatch must cause detachAppender to return false");
        assertNotNull(aai.getAppender("casesensitive"), "Appender should remain attached after case‑mismatch");
    }

    /**
     * Detaching from an empty list must return {@code false} without throwing.
     */
    @Test
    void testDetachAppenderEmptyList() {
        // given: no appenders attached
        assertEquals(0, countAppenders(), "Pre‑condition: list must be empty");
        // when
        boolean result = aai.detachAppender("any");
        // then
        assertFalse(result, "Detaching from an empty list should return false");
    }

    /**
     * Detach the same name twice: first call succeeds, second call fails because
     * the appender has already been removed.
     */
    @Test
    void testDetachAppenderRemoveThenAbsent() {
        // given
        NOPAppender<TestEvent> appender = new NOPAppender<>();
        appender.setName("once");
        appender.start();
        aai.addAppender(appender);
        assertEquals(1, countAppenders(), "Pre‑condition: one appender must be attached");
        // first removal
        boolean firstResult = aai.detachAppender("once");
        assertTrue(firstResult, "First call should remove the appender and return true");
        assertEquals(0, countAppenders(), "Appender list must be empty after first removal");
        // second removal attempt
        boolean secondResult = aai.detachAppender("once");
        assertFalse(secondResult, "Second call should return false because the appender is no longer present");
    }

    /**
     * Parameterized test covering the simple scenarios where the expected
     * outcome is known without needing complex setup.
     */
    @ParameterizedTest(name = "{index} => name=''{0}'', expected={1}")
    @MethodSource("provideSimpleDetachScenarios")
    void testDetachAppenderSimpleScenarios(String name, boolean expected) {
        // Setup varies per scenario:
        // - For the "nonexistent" case we attach a different appender.
        // - For the "any" case we keep the list empty.
        // - For the null case we simply pass null.
        if ("nonexistent".equals(name)) {
            NOPAppender<TestEvent> other = new NOPAppender<>();
            other.setName("A");
            other.start();
            aai.addAppender(other);
        }
        // when
        boolean result = aai.detachAppender(name);
        // then
        assertEquals(expected, result, () -> "detachAppender('" + name + "') should return " + expected);
    }
}
