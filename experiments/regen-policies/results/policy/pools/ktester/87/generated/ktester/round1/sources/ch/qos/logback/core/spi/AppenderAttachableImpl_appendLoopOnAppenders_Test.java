package ch.qos.logback.core.spi;

import ch.qos.logback.core.Appender;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.mockito.stubbing.Answer;
import org.mockito.invocation.InvocationOnMock;

@ExtendWith(MockitoExtension.class)
class AppenderAttachableImpl_appendLoopOnAppenders_Test {

    private AppenderAttachableImpl<TestEvent> aai;

    private TestEvent event;

    /**
     * A simple event class used only for testing purposes.
     */
    private static class TestEvent {
        // No fields required – it merely acts as a placeholder object.
    }

    @BeforeEach
    void setupBeforeEach() {
        aai = new AppenderAttachableImpl<>();
        event = new TestEvent();
    }

    @AfterEach
    void teardownAfterEach() {
        aai = null;
        event = null;
    }

    /**
     * Verify that {@code appendLoopOnAppenders} returns the correct number of
     * append operations and that each attached appender receives the event.
     */
    @Test
    void testAppendLoopOnAppenders_WithMultipleAppenders() {
        // Arrange
        @SuppressWarnings("unchecked")
        Appender<TestEvent> appender1 = mock(Appender.class);
        @SuppressWarnings("unchecked")
        Appender<TestEvent> appender2 = mock(Appender.class);
        aai.addAppender(appender1);
        aai.addAppender(appender2);
        // Act
        int result = aai.appendLoopOnAppenders(event);
        // Assert
        assertEquals(2, result, "appendLoopOnAppenders should return the number of attached appenders");
        verify(appender1, times(1)).doAppend(event);
        verify(appender2, times(1)).doAppend(event);
    }

    /**
     * Verify that when no appenders are attached the method returns zero and
     * does not throw any exception.
     */
    @Test
    void testAppendLoopOnAppenders_WithNoAppenders() {
        // Act
        int result = aai.appendLoopOnAppenders(event);
        // Assert
        assertEquals(0, result, "appendLoopOnAppenders should return 0 when no appenders are attached");
    }

    /**
     * Verifies that {@code appendLoopOnAppenders} returns the expected number
     * of append operations for 0, 1 and 3 attached appenders.
     *
     * @param appenderCount number of appenders to attach before the call
     * @param expectedSize  the size that {@code appendLoopOnAppenders} must return
     */
    @ParameterizedTest(name = "[{index}] attached={0} → expectedSize={1}")
    @CsvSource({ // no appenders
    "0, 0", // single appender
    "1, 1", // three appenders
    "3, 3" })
    void testAppendLoopOnAppenders_VariousCounts(int appenderCount, int expectedSize) {
        // arrange – create the requested number of mock appenders
        for (int i = 0; i < appenderCount; i++) {
            @SuppressWarnings("unchecked")
            Appender<TestEvent> mockAppender = mock(Appender.class);
            aai.addAppender(mockAppender);
        }
        // act
        int result = aai.appendLoopOnAppenders(event);
        // assert
        assertEquals(expectedSize, result, "appendLoopOnAppenders should return the number of attached appenders");
    }

    /**
     * When the supplied event is {@code null}, the method must still forward the
     * {@code null} value to each attached appender and return the correct count.
     */
    @Test
    void testAppendLoopOnAppenders_NullEventIsForwarded() {
        // arrange – a single appender that simply records the received argument
        @SuppressWarnings("unchecked")
        Appender<TestEvent> appender = mock(Appender.class);
        aai.addAppender(appender);
        // act
        int result = aai.appendLoopOnAppenders(null);
        // assert
        assertEquals(1, result, "Should return 1 when a single appender is attached");
        verify(appender, times(1)).doAppend(null);
    }

    /**
     * Ensures that the underlying {@link COWArrayList} provides copy‑on‑write
     * semantics: an appender added while another appender is executing
     * {@code doAppend} must not be visited in the current loop.
     */
    @Test
    void testAppendLoopOnAppenders_DoesNotIterateNewAppenderAddedDuringLoop() {
        // arrange – two original appenders
        @SuppressWarnings("unchecked")
        Appender<TestEvent> original1 = mock(Appender.class);
        @SuppressWarnings("unchecked")
        Appender<TestEvent> original2 = mock(Appender.class);
        aai.addAppender(original1);
        aai.addAppender(original2);
        // a third appender that will be added during the first appender's call
        @SuppressWarnings("unchecked")
        Appender<TestEvent> newlyAdded = mock(Appender.class);
        // when original1.doAppend is invoked, add the new appender to the AAI
        doAnswer((Answer<Void>) (InvocationOnMock invocation) -> {
            aai.addAppender(newlyAdded);
            return null;
        }).when(original1).doAppend(event);
        // act
        int result = aai.appendLoopOnAppenders(event);
        // assert – size reflects only the two original appenders
        assertEquals(2, result, "appendLoopOnAppenders must return the count of appenders present before iteration");
        // original appenders must have been called exactly once
        verify(original1, times(1)).doAppend(event);
        verify(original2, times(1)).doAppend(event);
        // the newly added appender must NOT have been called during this loop
        verify(newlyAdded, never()).doAppend(any());
    }

    /**
     * Verifies that a {@link RuntimeException} thrown by an attached appender
     * propagates out of {@code appendLoopOnAppenders} and is not swallowed.
     */
    @Test
    void testAppendLoopOnAppenders_PropagatesRuntimeException() {
        // arrange – an appender that throws when doAppend is called
        @SuppressWarnings("unchecked")
        Appender<TestEvent> faultyAppender = mock(Appender.class);
        doThrow(new RuntimeException("boom")).when(faultyAppender).doAppend(event);
        aai.addAppender(faultyAppender);
        // act & assert
        RuntimeException ex = assertThrows(RuntimeException.class, () -> aai.appendLoopOnAppenders(event), "RuntimeException should propagate out of appendLoopOnAppenders");
        assertEquals("boom", ex.getMessage());
    }
}
