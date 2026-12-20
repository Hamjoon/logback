package ch.qos.logback.core.spi;

import ch.qos.logback.core.Appender;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.lang.reflect.Field;
import java.util.stream.Stream;
import ch.qos.logback.core.util.COWArrayList;

@ExtendWith(MockitoExtension.class)
class AppenderAttachableImpl_appendLoopOnAppenders_Test {

    private AppenderAttachableImpl<TestEvent> aai;

    /**
     * Simple holder to pass multiple arguments to the parameterized test.
     */
    private static class ArgumentsHolder {

        final TestEvent event;

        final int expectedSize;

        final String description;

        ArgumentsHolder(TestEvent event, int expectedSize, String description) {
            this.event = event;
            this.expectedSize = expectedSize;
            this.description = description;
        }

        // JUnit 5's @MethodSource expects a single argument, so we return the holder itself.
        @Override
        public String toString() {
            return description;
        }
    }

    /**
     * Minimal event class used for testing.
     */
    private static class TestEvent {
        // No payload needed for the current tests
    }

    @BeforeEach
    void setupBeforeEach() {
        aai = new AppenderAttachableImpl<>();
    }

    @AfterEach
    void teardownAfterEach() {
        aai = null;
    }

    /* -------------------------------------------------------------
     *  Parameterized tests for the “no appenders” scenario
     * ------------------------------------------------------------- */
    private static Stream<ArgumentsHolder> noAppenderArguments() {
        return Stream.of(new ArgumentsHolder(null, 0, "null event should yield size 0"), new ArgumentsHolder(new TestEvent(), 0, "non‑null event should yield size 0"));
    }

    /**
     * Uses reflection to replace the internal {@code appenderList} with a
     * {@code COWArrayList} that contains a single {@code null} entry.
     */
    private void injectNullAppenderIntoList() throws Exception {
        // Obtain the private field
        Field listField = AppenderAttachableImpl.class.getDeclaredField("appenderList");
        listField.setAccessible(true);
        // Create a COWArrayList with a null element
        @SuppressWarnings("unchecked")
        COWArrayList<Appender<TestEvent>> nullList = new COWArrayList<>(new Appender[] { null });
        // Inject the crafted list into the instance under test
        listField.set(aai, nullList);
    }

//     @Test
//     void appendLoopOnAppenders_returnsZeroWhenNoAppenders() {
//         // Act
//         int size = aai.appendLoopOnAppenders(holder.event);
//         // Assert
//         assertEquals(holder.expectedSize, size, "When no appenders are attached, the method must return 0 regardless of the event");
//     }

    @Test
    void appendLoopOnAppenders_callsDoAppendOnEachAppender_andReturnsCount(@Mock Appender<TestEvent> appender1, @Mock Appender<TestEvent> appender2) {
        // Arrange
        aai.addAppender(appender1);
        aai.addAppender(appender2);
        TestEvent event = new TestEvent();
        // Act
        int size = aai.appendLoopOnAppenders(event);
        // Assert
        assertEquals(2, size, "appendLoopOnAppenders should return the number of attached appenders");
        verify(appender1, times(1)).doAppend(event);
        verify(appender2, times(1)).doAppend(event);
        verifyNoMoreInteractions(appender1, appender2);
    }

    /* -------------------------------------------------------------
     *  Edge case – internal list contains a null element
     * ------------------------------------------------------------- */
    @Test
    void appendLoopOnAppenders_throwsNPEWhenNullAppenderInList() throws Exception {
        // Arrange: force a null element into the private COWArrayList
        injectNullAppenderIntoList();
        TestEvent event = new TestEvent();
        // Act & Assert
        assertThrows(NullPointerException.class, () -> aai.appendLoopOnAppenders(event), "A null appender inside the list should cause a NullPointerException");
    }
}