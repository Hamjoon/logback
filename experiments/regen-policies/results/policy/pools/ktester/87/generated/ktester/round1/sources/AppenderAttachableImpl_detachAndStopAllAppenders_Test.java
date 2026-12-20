package ch.qos.logback.core.spi;

import ch.qos.logback.core.Appender;
import ch.qos.logback.core.helpers.NOPAppender;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.InOrder;
import org.mockito.Mock;
import java.util.Iterator;
import java.util.stream.Stream;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AppenderAttachableImpl_detachAndStopAllAppenders_Test {

    /**
     * Instance under test
     */
    private AppenderAttachableImpl<TestEvent> aai;

    /**
     * Simple event class used by the NOPAppender
     */
    private static class TestEvent {
        // no fields required for the tests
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
     * Verify that {@code detachAndStopAllAppenders()} stops every attached appender
     * and removes them from the internal list.
     */
    @Test
    void testDetachAndStopAllAppenders_WithAppenders() {
        // given: two started NOP appenders, one with a name
        NOPAppender<TestEvent> appender1 = new NOPAppender<>();
        // starts the appender
        appender1.start();
        NOPAppender<TestEvent> appender2 = new NOPAppender<>();
        appender2.setName("named");
        appender2.start();
        aai.addAppender(appender1);
        aai.addAppender(appender2);
        // sanity checks before the call
        assertTrue(appender1.isStarted(), "Appender1 should be started before detach");
        assertTrue(appender2.isStarted(), "Appender2 should be started before detach");
        assertNotNull(aai.getAppender("named"), "Appender2 should be reachable by name before detach");
        // when
        aai.detachAndStopAllAppenders();
        // then
        // both appenders must have been stopped
        assertFalse(appender1.isStarted(), "Appender1 should be stopped after detach");
        assertFalse(appender2.isStarted(), "Appender2 should be stopped after detach");
        // the internal list must be cleared – getAppender should return null for any name
        assertNull(aai.getAppender("named"), "Appender2 should have been removed");
        assertNull(aai.getAppender(null), "No appender should be present");
    }

    /**
     * Verify that calling {@code detachAndStopAllAppenders()} on an empty
     * {@link AppenderAttachableImpl} does not throw and leaves the instance
     * in a consistent state.
     */
    @Test
    void testDetachAndStopAllAppenders_NoAppenders() {
        // given: a freshly created AppenderAttachableImpl with no appenders attached
        // when: the method is invoked
        assertDoesNotThrow(() -> aai.detachAndStopAllAppenders(), "Method should not throw when there are no appenders");
        // then: the internal list remains empty
        assertNull(aai.getAppender("anyName"), "No appender should be present after call");
    }

    /**
     * Normal operation – multiple appenders.
     *
     * <p>Two mock {@link Appender}s are attached. After invoking
     * {@code detachAndStopAllAppenders()} each mock must receive exactly one
     * {@code stop()} call and the internal list must be empty.</p>
     */
    @Test
    void testDetachAndStopAllAppenders_MultipleAppenders_Mocks() {
        // given
        @SuppressWarnings("unchecked")
        Appender<TestEvent> mock1 = mock(Appender.class);
        @SuppressWarnings("unchecked")
        Appender<TestEvent> mock2 = mock(Appender.class);
        aai.addAppender(mock1);
        aai.addAppender(mock2);
        // when
        aai.detachAndStopAllAppenders();
        // then
        verify(mock1, times(1)).stop();
        verify(mock2, times(1)).stop();
        // iterator should be empty
        Iterator<Appender<TestEvent>> it = aai.iteratorForAppenders();
        assertFalse(it.hasNext(), "Appender list should be empty after detach");
    }

    /**
     * Normal operation – single appender.
     *
     * <p>One mock {@link Appender} is attached. After the call the mock must be
     * stopped once and the list cleared.</p>
     */
    @Test
    void testDetachAndStopAllAppenders_SingleAppender_Mock() {
        // given
        @SuppressWarnings("unchecked")
        Appender<TestEvent> mock = mock(Appender.class);
        aai.addAppender(mock);
        // when
        aai.detachAndStopAllAppenders();
        // then
        verify(mock, times(1)).stop();
        assertFalse(aai.iteratorForAppenders().hasNext(), "List should be empty after detach");
    }

    /**
     * Edge case – empty appender list.
     *
     * <p>No appenders are attached. The method must complete without
     * interacting with any appender and leave the list empty.</p>
     */
    @Test
    void testDetachAndStopAllAppenders_NoAppenders_NoInteractions() {
        // given: nothing attached
        // when / then
        assertDoesNotThrow(() -> aai.detachAndStopAllAppenders(), "Method should not throw on empty list");
        // verify that the iterator is still empty
        assertFalse(aai.iteratorForAppenders().hasNext(), "List should remain empty");
    }

    /**
     * Exception handling – an appender throws {@link RuntimeException} during {@code stop()}.
     *
     * <p>The exception must propagate and the internal list must NOT be cleared.
     * The second appender must not be stopped because the loop aborts on the first exception.</p>
     */
    @Test
    void testDetachAndStopAllAppenders_AppenderThrowsRuntimeException() {
        // given
        @SuppressWarnings("unchecked")
        Appender<TestEvent> throwingAppender = mock(Appender.class);
        @SuppressWarnings("unchecked")
        Appender<TestEvent> secondAppender = mock(Appender.class);
        doThrow(new RuntimeException("boom")).when(throwingAppender).stop();
        aai.addAppender(throwingAppender);
        aai.addAppender(secondAppender);
        // when / then
        RuntimeException ex = assertThrows(RuntimeException.class, () -> aai.detachAndStopAllAppenders(), "RuntimeException should be propagated");
        assertEquals("boom", ex.getMessage());
        // then: first appender's stop was attempted (and threw)
        verify(throwingAppender, times(1)).stop();
        // second appender must NOT have been stopped because the loop stopped early
        verify(secondAppender, never()).stop();
        // internal list must still contain the second appender
        Iterator<Appender<TestEvent>> it = aai.iteratorForAppenders();
        assertTrue(it.hasNext(), "List should still contain the remaining appender");
        assertEquals(secondAppender, it.next(), "Remaining appender should be the second one");
        assertFalse(it.hasNext(), "Only one appender should remain");
    }

    /**
     * Idempotence – calling the method twice.
     *
     * <p>The first call stops all attached appenders and clears the list.
     * The second call must not invoke {@code stop()} again and must leave the list empty.</p>
     */
    @Test
    void testDetachAndStopAllAppenders_IdempotentCalls() {
        // given
        @SuppressWarnings("unchecked")
        Appender<TestEvent> mock1 = mock(Appender.class);
        @SuppressWarnings("unchecked")
        Appender<TestEvent> mock2 = mock(Appender.class);
        aai.addAppender(mock1);
        aai.addAppender(mock2);
        // when – first call
        aai.detachAndStopAllAppenders();
        // then – first call effects
        verify(mock1, times(1)).stop();
        verify(mock2, times(1)).stop();
        assertFalse(aai.iteratorForAppenders().hasNext(), "List should be empty after first call");
        // when – second call
        aai.detachAndStopAllAppenders();
        // then – no additional stop() invocations
        verifyNoMoreInteractions(mock1, mock2);
        assertFalse(aai.iteratorForAppenders().hasNext(), "List should remain empty after second call");
    }

    /**
     * Exception handling – an appender throws an {@link AssertionError} during {@code stop()}.
     *
     * <p>The {@code AssertionError} must propagate and the internal list must stay unchanged.</p>
     */
    @Test
    void testDetachAndStopAllAppenders_AppenderThrowsError() {
        // given
        @SuppressWarnings("unchecked")
        Appender<TestEvent> errorAppender = mock(Appender.class);
        @SuppressWarnings("unchecked")
        Appender<TestEvent> secondAppender = mock(Appender.class);
        doThrow(new AssertionError("assertion failed")).when(errorAppender).stop();
        aai.addAppender(errorAppender);
        aai.addAppender(secondAppender);
        // when / then
        AssertionError err = assertThrows(AssertionError.class, () -> aai.detachAndStopAllAppenders(), "AssertionError should be propagated");
        assertEquals("assertion failed", err.getMessage());
        // verify stop was attempted on the first appender
        verify(errorAppender, times(1)).stop();
        // second appender must not have been stopped
        verify(secondAppender, never()).stop();
        // internal list must still contain the second appender
        Iterator<Appender<TestEvent>> it = aai.iteratorForAppenders();
        assertTrue(it.hasNext(), "List should still contain the remaining appender after error");
        assertEquals(secondAppender, it.next(), "Remaining appender should be the second one");
        assertFalse(it.hasNext(), "Only one appender should remain");
    }
}
