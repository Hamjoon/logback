package ch.qos.logback.core.spi;

import ch.qos.logback.core.Appender;
import ch.qos.logback.core.helpers.NOPAppender;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.Iterator;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import java.util.stream.Stream;
import static org.junit.jupiter.params.provider.Arguments.arguments;

@ExtendWith(MockitoExtension.class)
class AppenderAttachableImpl_detachAppender_2_Test {

    /**
     * The class under test – a fresh instance for each test method.
     */
    private AppenderAttachableImpl<TestEvent> aai;

    /**
     * Simple event type used by the {@link NOPAppender}.
     */
    private static class TestEvent {
        // No fields needed – the NOPAppender ignores the event.
    }

    @BeforeEach
    void setupBeforeEach() {
        aai = new AppenderAttachableImpl<>();
    }

    @AfterEach
    void teardownAfterEach() {
        // Explicitly drop the reference – helps the GC in large test suites.
        aai = null;
    }

    /**
     * Creates a {@link NOPAppender} with the given name (may be {@code null}).
     */
    private NOPAppender<TestEvent> createAppender(String name) {
        NOPAppender<TestEvent> appender = new NOPAppender<>();
        appender.setName(name);
        appender.start();
        return appender;
    }

    /**
     * Verify that detaching an existing appender by its name succeeds and
     * the appender is no longer present in the attachable.
     */
    @Test
    void shouldDetachExistingAppenderByName() {
        // given
        NOPAppender<TestEvent> appender = new NOPAppender<>();
        appender.setName("myAppender");
        appender.start();
        aai.addAppender(appender);
        // when
        boolean result = aai.detachAppender("myAppender");
        // then
        assertTrue(result, "detachAppender should return true for an existing name");
        assertNull(aai.getAppender("myAppender"), "Appender should have been removed");
    }

    /**
     * Detaching a name that is not attached must return {@code false}
     * and must not affect the existing collection.
     */
    @Test
    void shouldReturnFalseWhenNameNotAttached() {
        // given
        NOPAppender<TestEvent> appender = new NOPAppender<>();
        appender.setName("present");
        appender.start();
        aai.addAppender(appender);
        // when
        boolean result = aai.detachAppender("absent");
        // then
        assertFalse(result, "detachAppender should return false when name is not present");
        assertNotNull(aai.getAppender("present"), "Existing appender must remain attached");
    }

    /**
     * Passing {@code null} as the name must be handled gracefully – the method
     * should return {@code false} and leave the internal list unchanged.
     */
    @Test
    void shouldReturnFalseWhenNameIsNull() {
        // given
        NOPAppender<TestEvent> appender = new NOPAppender<>();
        appender.setName("any");
        appender.start();
        aai.addAppender(appender);
        // when
        // disambiguated
        boolean result = aai.detachAppender((String) null);
        // then
        assertFalse(result, "detachAppender should return false for null name");
        assertNotNull(aai.getAppender("any"), "Appender list must stay unchanged");
    }

    /**
     * Detaching the same name twice – the first call succeeds, the second call
     * returns {@code false} because the appender has already been removed.
     */
    @Test
    void shouldHandleRepeatedDetachCallsGracefully() {
        // given
        NOPAppender<TestEvent> appender = new NOPAppender<>();
        appender.setName("repeat");
        appender.start();
        aai.addAppender(appender);
        // first detach – should succeed
        boolean first = aai.detachAppender("repeat");
        // second detach – should fail
        boolean second = aai.detachAppender("repeat");
        // then
        assertTrue(first, "First detach should succeed");
        assertFalse(second, "Second detach should fail because appender is already gone");
        assertNull(aai.getAppender("repeat"), "Appender must no longer be present");
    }

    /**
     * Ensure that detaching one of several attached appenders does not affect the others.
     */
    @Test
    void shouldDetachOnlyTargetAppenderWhenMultiplePresent() {
        // given
        NOPAppender<TestEvent> first = new NOPAppender<>();
        first.setName("first");
        first.start();
        NOPAppender<TestEvent> second = new NOPAppender<>();
        second.setName("second");
        second.start();
        aai.addAppender(first);
        aai.addAppender(second);
        // when
        boolean detached = aai.detachAppender("first");
        // then
        assertTrue(detached, "Detach should succeed for existing name");
        assertNull(aai.getAppender("first"), "First appender must be removed");
        assertNotNull(aai.getAppender("second"), "Second appender must remain attached");
        // also verify iterator reflects the current state
        Iterator<Appender<TestEvent>> iter = aai.iteratorForAppenders();
        assertTrue(iter.hasNext(), "Iterator should have at least one element");
        Appender<TestEvent> remaining = iter.next();
        assertEquals("second", remaining.getName(), "Remaining appender should be the one not detached");
        assertFalse(iter.hasNext(), "Only one appender should remain");
    }

    /**
     * Null name – the method must return {@code false} and must not modify the list.
     */
    @Test
    void detachAppender_nullName_returnsFalse() {
        // Arrange: add a normal appender to ensure the list is not empty.
        aai.addAppender(createAppender("any"));
        // Act
        // disambiguated
        boolean result = aai.detachAppender((String) null);
        // Assert
        assertFalse(result, "detachAppender should return false for null name");
        assertNotNull(aai.getAppender("any"), "Appender list must stay unchanged");
    }

    /**
     * Empty appender list – any name should result in {@code false}.
     */
    @Test
    void detachAppender_emptyList_returnsFalse() {
        // No appenders added.
        boolean result = aai.detachAppender("anyAppender");
        assertFalse(result, "When list is empty, detachAppender must return false");
    }

    /**
     * Name not present – list contains a different appender, method returns {@code false}.
     */
    @Test
    void detachAppender_nameNotPresent_returnsFalse() {
        aai.addAppender(createAppender("present"));
        boolean result = aai.detachAppender("missingAppender");
        assertFalse(result, "detachAppender should return false when name is absent");
        assertNotNull(aai.getAppender("present"), "Existing appender must remain attached");
    }

    /**
     * Remove existing appender – single attached appender with matching name.
     */
    @Test
    void detachAppender_removeExisting_returnsTrue() {
        aai.addAppender(createAppender("targetAppender"));
        boolean result = aai.detachAppender("targetAppender");
        assertTrue(result, "detachAppender should return true when it removes an appender");
        assertNull(aai.getAppender("targetAppender"), "Appender should be removed");
    }

    /**
     * Multiple appenders, first match removal – verifies that only the first matching
     * appender is removed.
     */
    @Test
    void detachAppender_multipleWithDuplicateNames_removesFirstMatch() {
        // three appenders: ["commonName", "other", "commonName"]
        aai.addAppender(createAppender("commonName"));
        aai.addAppender(createAppender("other"));
        aai.addAppender(createAppender("commonName"));
        boolean result = aai.detachAppender("commonName");
        assertTrue(result, "First matching appender should be removed");
        // after removal we expect two appenders left: "other" and the second "commonName"
        assertNotNull(aai.getAppender("other"), "Appender 'other' must stay");
        assertNotNull(aai.getAppender("commonName"), "Second 'commonName' must stay");
        // verify iterator order reflects removal of the first element
        Iterator<Appender<TestEvent>> it = aai.iteratorForAppenders();
        assertEquals("other", it.next().getName());
        assertEquals("commonName", it.next().getName());
        assertFalse(it.hasNext());
    }

    /**
     * Appender with a {@code null} name – supplied name does not match, method returns {@code false}.
     */
    @Test
    void detachAppender_appenderWithNullName_returnsFalse() {
        aai.addAppender(createAppender(null));
        boolean result = aai.detachAppender("someName");
        assertFalse(result, "Should return false when attached appender's name is null");
        // the appender should still be present (its name is null)
        assertNotNull(aai.getAppender(null), "Appender with null name must remain");
    }

    /**
     * Case‑sensitivity – the comparison uses {@link String#equals}, so different case fails.
     */
    @Test
    void detachAppender_caseSensitivity_returnsFalse() {
        // lower‑case
        aai.addAppender(createAppender("appender"));
        // upper‑case
        boolean result = aai.detachAppender("APPENDER");
        assertFalse(result, "Method must be case‑sensitive");
        assertNotNull(aai.getAppender("appender"), "Original appender must stay attached");
    }

    /**
     * Duplicate names removal sequence – first call removes the first duplicate,
     * second call removes the second duplicate.
     */
    @Test
    void detachAppender_duplicateNames_twoCallsBothTrue() {
        // two appenders with identical name "dup"
        aai.addAppender(createAppender("dup"));
        aai.addAppender(createAppender("dup"));
        // first removal
        boolean first = aai.detachAppender("dup");
        assertTrue(first, "First call should remove the first 'dup' appender");
        assertNotNull(aai.getAppender("dup"), "One 'dup' appender should still be present");
        // second removal
        boolean second = aai.detachAppender("dup");
        assertTrue(second, "Second call should remove the remaining 'dup' appender");
        assertNull(aai.getAppender("dup"), "No 'dup' appenders should remain");
    }
}
