package ch.qos.logback.core.status;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import java.io.PrintStream;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class OnPrintStreamStatusListenerBase_getPrefix_Test {

    @Mock
    private PrintStream // used only to satisfy the abstract contract
    mockPrintStream;

    private TestListener listener;

    /**
     * Concrete test implementation of the abstract base class.
     */
    private static class TestListener extends OnPrintStreamStatusListenerBase {

        private final PrintStream printStream;

        TestListener(PrintStream ps) {
            this.printStream = ps;
        }

        @Override
        protected PrintStream getPrintStream() {
            return printStream;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Initialise Mockito annotations (required when not using the MockitoExtension on JUnit 5,
        // but kept for clarity if additional mocks are added later).
        MockitoAnnotations.openMocks(this);
        listener = new TestListener(mockPrintStream);
    }

    @AfterEach
    void teardownAfterEach() {
        // Release references to help GC and avoid accidental reuse between tests.
        listener = null;
    }

    /**
     * The default value of {@code prefix} should be {@code null}.
     */
    @Test
    void getPrefix_returnsNullWhenNotSet() {
        // given – listener created in @BeforeEach, no prefix set
        // when
        String actual = listener.getPrefix();
        // then
        assertNull(actual, "Prefix should be null when it has not been set");
    }

    /**
     * After calling {@code setPrefix}, {@code getPrefix} must return the same value.
     */
    @Test
    void getPrefix_returnsValueAfterSet() {
        // given
        String expected = "my-prefix";
        listener.setPrefix(expected);
        // when
        String actual = listener.getPrefix();
        // then
        assertEquals(expected, actual, "Prefix returned by getPrefix() should match the value set via setPrefix()");
    }

    /**
     * Setting a null prefix should be reflected by {@code getPrefix}.
     */
    @Test
    void getPrefix_returnsNullAfterExplicitNullSet() {
        // given
        listener.setPrefix(null);
        // when
        String actual = listener.getPrefix();
        // then
        assertNull(actual, "Explicitly setting a null prefix should result in getPrefix() returning null");
    }

    /**
     * Setting the prefix to an empty string should be reflected by {@code getPrefix}.
     */
    @Test
    void getPrefix_returnsEmptyStringWhenSetToEmpty() {
        // given
        String expected = "";
        listener.setPrefix(expected);
        // when
        String actual = listener.getPrefix();
        // then
        assertEquals(expected, actual, "Empty string prefix should be returned unchanged");
    }

    /**
     * start() does not modify the prefix that is set afterwards.
     */
    @Test
    void getPrefix_afterStart_thenSetPrefix_returnsSetValue() {
        // given
        // lifecycle call before setting prefix
        listener.start();
        String expected = "StartedPrefix";
        listener.setPrefix(expected);
        // second start should be a no‑op
        listener.start();
        // when
        String actual = listener.getPrefix();
        // then
        assertEquals(expected, actual, "Calling start() before/after setting the prefix must not change the stored prefix");
    }

    /**
     * stop() does not modify the prefix that is set afterwards.
     */
    @Test
    void getPrefix_afterStop_thenSetPrefix_returnsSetValue() {
        // given
        // lifecycle call before setting prefix
        listener.stop();
        String expected = "StoppedPrefix";
        listener.setPrefix(expected);
        // second stop should be a no‑op
        listener.stop();
        // when
        String actual = listener.getPrefix();
        // then
        assertEquals(expected, actual, "Calling stop() before/after setting the prefix must not change the stored prefix");
    }

    /**
     * Multiple calls to setPrefix should keep the most recent non‑null value.
     */
    @Test
    void setPrefixMultipleTimes_lastValueWins() {
        // given
        listener.setPrefix("First");
        listener.setPrefix("Second");
        // when
        String actual = listener.getPrefix();
        // then
        assertEquals("Second", actual, "The most recent prefix should overwrite previous values");
    }

    /**
     * Setting a non‑null prefix followed by null should result in a null prefix.
     */
    @Test
    void setPrefixMultipleTimes_nullOverridesPrevious() {
        // given
        listener.setPrefix("Alpha");
        listener.setPrefix(null);
        // when
        String actual = listener.getPrefix();
        // then
        assertNull(actual, "A null prefix set after a non‑null value should clear the stored prefix");
    }

    /**
     * Setting null first and then a non‑null prefix should store the latter.
     */
    @Test
    void setPrefixMultipleTimes_nullThenNonNull_returnsNonNull() {
        // given
        listener.setPrefix(null);
        listener.setPrefix("Beta");
        // when
        String actual = listener.getPrefix();
        // then
        assertEquals("Beta", actual, "A non‑null prefix set after a null value should become the stored prefix");
    }
}
