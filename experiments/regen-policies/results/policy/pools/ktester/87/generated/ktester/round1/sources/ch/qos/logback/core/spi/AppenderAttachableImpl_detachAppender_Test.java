package ch.qos.logback.core.spi;

import ch.qos.logback.core.Appender;
import ch.qos.logback.core.helpers.NOPAppender;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.Iterator;
import java.util.stream.Stream;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class AppenderAttachableImpl_detachAppender_Test {

    /**
     * The class under test – a fresh instance for each test method.
     */
    private AppenderAttachableImpl<TestEvent> aai;

    /**
     * Simple event type used by the {@link NOPAppender}.
     */
    private static class TestEvent {
    }

    @BeforeEach
    void setupBeforeEach() {
        aai = new AppenderAttachableImpl<>();
    }

    @AfterEach
    void teardownAfterEach() {
        // Explicitly release the reference – helps the GC in long test suites.
        aai = null;
    }

    /**
     * Creates a Mockito mock of {@link Appender} that returns the supplied name.
     */
    private static Appender<TestEvent> mockAppender(String name) {
        @SuppressWarnings("unchecked")
        Appender<TestEvent> appender = mock(Appender.class);
        // Lenient stubbing prevents UnnecessaryStubbingException in tests that
        // don't need the name.
        lenient().when(appender.getName()).thenReturn(name);
        return appender;
    }

    private static Stream<Arguments> idempotentDetachProvider() {
        // According to the contract: first true, second false
        return Stream.of(Arguments.of(true, false));
    }

    private int countAppenders() {
        int count = 0;
        Iterator<Appender<TestEvent>> it = aai.iteratorForAppenders();
        while (it.hasNext()) {
            it.next();
            count++;
        }
        return count;
    }

    @Test
    void detachAppender_nullArgument_returnsFalse() {
        // GIVEN – a fresh AppenderAttachableImpl (already created in @BeforeEach)
        // WHEN
        boolean result = aai.detachAppender((Appender<TestEvent>) null);
        // THEN
        assertFalse(result, "Detaching a null appender should return false");
    }

    @Test
    void detachAppender_attachedAppender_returnsTrueAndRemovesAppender() {
        // GIVEN
        NOPAppender<TestEvent> appender = new NOPAppender<>();
        appender.setName("myAppender");
        appender.start();
        aai.addAppender(appender);
        // sanity check – the appender is indeed attached
        assertNotNull(aai.getAppender("myAppender"), "Appender should be attached before detach");
        // WHEN
        boolean result = aai.detachAppender(appender);
        // THEN
        assertTrue(result, "Detaching an attached appender should return true");
        assertNull(aai.getAppender("myAppender"), "Appender should no longer be reachable after detach");
    }

    @Test
    void detachAppender_notAttachedAppender_returnsFalse() {
        // GIVEN
        NOPAppender<TestEvent> attached = new NOPAppender<>();
        attached.setName("attached");
        attached.start();
        aai.addAppender(attached);
        NOPAppender<TestEvent> notAttached = new NOPAppender<>();
        notAttached.setName("notAttached");
        // started but never added
        notAttached.start();
        // WHEN
        boolean result = aai.detachAppender(notAttached);
        // THEN
        assertFalse(result, "Detaching an appender that was never attached should return false");
        // The originally attached appender must still be present
        assertNotNull(aai.getAppender("attached"), "Existing appender must remain after failed detach");
    }

    @Test
    void detachAppender_oneOfMultipleAppenders_onlySpecifiedIsRemoved() {
        // GIVEN
        NOPAppender<TestEvent> first = new NOPAppender<>();
        first.setName("first");
        first.start();
        NOPAppender<TestEvent> second = new NOPAppender<>();
        second.setName("second");
        second.start();
        aai.addAppender(first);
        aai.addAppender(second);
        // sanity check – both are present
        assertNotNull(aai.getAppender("first"));
        assertNotNull(aai.getAppender("second"));
        // WHEN
        boolean result = aai.detachAppender(second);
        // THEN
        assertTrue(result, "Detaching the second appender should succeed");
        assertNull(aai.getAppender("second"), "Second appender must be removed");
        assertNotNull(aai.getAppender("first"), "First appender must remain attached");
    }

    @Test
    void detachAppender_duplicateInstanceAddedTwice_behaviourIsIdempotent() {
        // GIVEN
        Appender<TestEvent> dup = mockAppender("D");
        aai.addAppender(dup);
        // second add – should be ignored (no duplicate)
        aai.addAppender(dup);
        assertEquals(1, countAppenders(), "Only one occurrence should be stored");
        // WHEN – first detach
        boolean firstResult = aai.detachAppender(dup);
        // THEN
        assertTrue(firstResult, "First detach should succeed");
        assertEquals(0, countAppenders(), "List should be empty after first detach");
        // WHEN – second detach (nothing left)
        boolean secondResult = aai.detachAppender(dup);
        // THEN
        assertFalse(secondResult, "Second detach must return false because the appender is already removed");
    }

    @Test
    void detachAppender_removeLastRemainingAppender_behaviour() {
        // GIVEN
        Appender<TestEvent> only = mockAppender("E");
        aai.addAppender(only);
        assertNotNull(aai.getAppender("E"));
        // WHEN – first detach (removes the only appender)
        boolean first = aai.detachAppender(only);
        // THEN
        assertTrue(first, "Detaching the sole appender should return true");
        assertNull(aai.getAppender("E"));
        assertFalse(aai.iteratorForAppenders().hasNext(), "Internal list must be empty");
        // WHEN – second detach (nothing left)
        boolean second = aai.detachAppender(only);
        // THEN
        assertFalse(second, "Subsequent detach on an empty list must return false");
    }

    @Test
    void detachAppender_differentInstanceSameName_returnsFalse() {
        // GIVEN
        Appender<TestEvent> original = mockAppender("F");
        aai.addAppender(original);
        // Create a *different* mock that reports the same name
        Appender<TestEvent> different = mockAppender("F");
        // WHEN
        boolean result = aai.detachAppender(different);
        // THEN
        assertFalse(result, "Detach should rely on object identity, not just name");
        assertNotNull(aai.getAppender("F"), "Original appender must still be attached");
    }

    @Test
    void detachAppender_removeFirstElementInMultiAppenderList() {
        // GIVEN
        Appender<TestEvent> g1 = mockAppender("G1");
        Appender<TestEvent> g2 = mockAppender("G2");
        Appender<TestEvent> g3 = mockAppender("G3");
        aai.addAppender(g1);
        aai.addAppender(g2);
        aai.addAppender(g3);
        assertAll(() -> assertNotNull(aai.getAppender("G1")), () -> assertNotNull(aai.getAppender("G2")), () -> assertNotNull(aai.getAppender("G3")));
        // WHEN
        boolean result = aai.detachAppender(g1);
        // THEN
        assertTrue(result, "Detaching the first appender should succeed");
        assertNull(aai.getAppender("G1"));
        assertNotNull(aai.getAppender("G2"));
        assertNotNull(aai.getAppender("G3"));
    }

    @Test
    void detachAppender_removeLastElementInMultiAppenderList() {
        // GIVEN
        Appender<TestEvent> h1 = mockAppender("H1");
        Appender<TestEvent> h2 = mockAppender("H2");
        Appender<TestEvent> h3 = mockAppender("H3");
        aai.addAppender(h1);
        aai.addAppender(h2);
        aai.addAppender(h3);
        assertAll(() -> assertNotNull(aai.getAppender("H1")), () -> assertNotNull(aai.getAppender("H2")), () -> assertNotNull(aai.getAppender("H3")));
        // WHEN
        boolean result = aai.detachAppender(h3);
        // THEN
        assertTrue(result, "Detaching the last appender should succeed");
        assertNull(aai.getAppender("H3"));
        assertNotNull(aai.getAppender("H1"));
        assertNotNull(aai.getAppender("H2"));
    }

    @ParameterizedTest(name = "{index} – firstDetach={0}, secondDetach={1}")
    @MethodSource("idempotentDetachProvider")
    void detachAppender_idempotentDetachAfterRemoval(boolean firstDetachResult, boolean secondDetachResult) {
        // GIVEN
        Appender<TestEvent> i = mockAppender("I");
        aai.addAppender(i);
        assertNotNull(aai.getAppender("I"));
        // WHEN – first call
        boolean first = aai.detachAppender(i);
        // THEN
        assertEquals(firstDetachResult, first, "First detach result mismatch");
        // WHEN – second call
        boolean second = aai.detachAppender(i);
        // THEN
        assertEquals(secondDetachResult, second, "Second detach result mismatch");
    }
}
