package ch.qos.logback.core.net;

import ch.qos.logback.core.Layout;
import ch.qos.logback.core.pattern.PatternLayoutBase;
import org.junit.jupiter.api.*;
import org.mockito.Mock;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;
import static org.junit.jupiter.params.provider.Arguments.arguments;
import org.junit.jupiter.api.extension.ExtendWith;
import ch.qos.logback.core.helpers.CyclicBuffer;

@ExtendWith(MockitoExtension.class)
class SMTPAppenderBase_getLayout_Test {

    private TestSMTPAppender appender;

    /**
     * Concrete subclass used only for testing the protected / abstract members.
     */
    private static class TestSMTPAppender extends SMTPAppenderBase<Object> {

        @Override
        protected boolean eventMarksEndOfLife(Object eventObject) {
            return false;
        }

        @Override
        protected void fillBuffer(CyclicBuffer<Object> cb, StringBuffer sbuf) {
            // no‑op for test
        }

        @Override
        protected PatternLayoutBase<Object> makeNewToPatternLayout(String toPattern) {
            // not needed for these tests
            return null;
        }

        @Override
        protected Layout<Object> makeSubjectLayout(String subjectStr) {
            // not needed for these tests
            return null;
        }

        @Override
        protected void subAppend(CyclicBuffer<Object> cb, Object eventObject) {
            // no‑op for test
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        appender = new TestSMTPAppender();
    }

    @AfterEach
    void teardownAfterEach() {
        // Ensure the appender is stopped after each test to avoid side‑effects.
        appender.stop();
    }

    /**
     * Supplies arguments for {@link #getLayout_variousAssignments}.
     *
     * <p>Each {@link Arguments} tuple contains:
     * <ol>
     *   <li>human‑readable description</li>
     *   <li>first layout to set (may be {@code null})</li>
     *   <li>second layout to set (may be {@code null})</li>
     *   <li>the layout instance that {@code getLayout()} should finally return</li>
     * </ol>
     */
    private static Stream<Arguments> layoutAssignmentProvider() {
        Layout<Object> mockLayout1 = org.mockito.Mockito.mock(Layout.class);
        Layout<Object> mockLayout2 = org.mockito.Mockito.mock(Layout.class);
        return Stream.of(// Change from one layout to another
        arguments("Change layout from mockLayout1 to mockLayout2", mockLayout1, mockLayout2, mockLayout2), // Explicitly set layout to null (after a non‑null assignment)
        arguments("Set layout to null after having set mockLayout1", mockLayout1, null, null), // Idempotent setLayout with the same instance
        arguments("Idempotent setLayout with the same mockLayout1 instance", mockLayout1, mockLayout1, mockLayout1));
    }

    @Test
    void getLayout_returnsNullWhenNotSet() {
        // Given: a freshly created appender with no layout configured
        // When: getLayout() is invoked
        Layout<Object> result = appender.getLayout();
        // Then: the result should be null
        assertNull(result, "Layout should be null when not configured");
    }

    @Test
    void getLayout_returnsLayoutSetViaSetter(@Mock Layout<Object> mockLayout) {
        // Given: a mock Layout instance
        appender.setLayout(mockLayout);
        // When: getLayout() is called
        Layout<Object> result = appender.getLayout();
        // Then: the same instance that was set should be returned
        assertSame(mockLayout, result, "getLayout() should return the Layout instance set via setLayout()");
    }

    /**
     * Parameterized test that covers:
     * <ul>
     *   <li>changing layout from one instance to another</li>
     *   <li>explicitly setting layout to {@code null}</li>
     *   <li>idempotent assignment (same instance twice)</li>
     * </ul>
     */
    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("layoutAssignmentProvider")
    void getLayout_variousAssignments(String description, Layout<Object> firstLayout, Layout<Object> secondLayout, Layout<Object> expected) {
        // First assignment (if not null)
        if (firstLayout != null) {
            appender.setLayout(firstLayout);
        }
        // Second assignment (may be null or same as first)
        appender.setLayout(secondLayout);
        // Verify that getLayout() reflects the most recent (expected) assignment
        Layout<Object> actual = appender.getLayout();
        assertSame(expected, actual, () -> "After assignments, expected layout to be " + expected + " but got " + actual);
    }
}