package ch.qos.logback.core.pattern;

import ch.qos.logback.core.Layout;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class PatternLayoutEncoderBase_setLayout_Test {

    /**
     * Parameter provider for the {@link #setLayout_alwaysThrowsUnsupportedOperationException}
     * test. Supplies a {@code null} layout and a mocked non‑null layout.
     */
    private static Stream<Layout<?>> layoutProvider() {
        @SuppressWarnings("unchecked")
        Layout<String> mockLayout = mock(Layout.class);
        return Stream.of(null, mockLayout);
    }

    @Test
    void setLayout_shouldThrowUnsupportedOperationException() {
        // GIVEN: an instance of the class under test and a mock Layout
        PatternLayoutEncoderBase<String> encoder = new PatternLayoutEncoderBase<>() {
        };
        @SuppressWarnings("unchecked")
        Layout<String> mockLayout = mock(Layout.class);
        // WHEN / THEN: invoking setLayout throws the expected exception with the correct message
        UnsupportedOperationException thrown = assertThrows(UnsupportedOperationException.class, () -> encoder.setLayout(mockLayout), "Expected setLayout() to throw, but it didn't");
        String expectedMessagePart = "one cannot set the layout of " + encoder.getClass().getName();
        assertTrue(thrown.getMessage().contains(expectedMessagePart), () -> "Exception message should contain: \"" + expectedMessagePart + "\" but was: \"" + thrown.getMessage() + "\"");
    }

    /**
     * Verifies that {@code setLayout} always throws {@link UnsupportedOperationException}
     * with a message containing the fully‑qualified class name, irrespective of the
     * argument (null or non‑null).
     *
     * @param layout the layout argument supplied to {@code setLayout}
     */
//     @ParameterizedTest
//     @MethodSource("layoutProvider")
//     void setLayout_alwaysThrowsUnsupportedOperationException(Layout<?> layout) {
//         // GIVEN: an anonymous concrete instance of the abstract base class
//         PatternLayoutEncoderBase<String> encoder = new PatternLayoutEncoderBase<>() {
//         };
//         // WHEN / THEN: invoking setLayout throws the expected exception with the correct message
//         UnsupportedOperationException thrown = assertThrows(UnsupportedOperationException.class, () -> encoder.setLayout(layout), "Expected setLayout() to throw, but it didn't");
//         String expectedMessagePart = "one cannot set the layout of " + encoder.getClass().getName();
//         assertTrue(thrown.getMessage().contains(expectedMessagePart), () -> "Exception message should contain: \"" + expectedMessagePart + "\" but was: \"" + thrown.getMessage() + "\"");
//     }

    /**
     * Ensures that the supplied {@link Layout} is **not** interacted with at all.
     * Even if the layout would throw an exception when any of its methods are called,
     * {@code setLayout} must fail fast and never delegate to it.
     */
    @Test
    void setLayout_noInteractionWithLayout() {
        // GIVEN: a mock Layout that would throw if any method is invoked
        @SuppressWarnings("unchecked")
        Layout<String> hostileMock = mock(Layout.class);
        // No stubbing is required – we only verify that no interaction occurs.
        PatternLayoutEncoderBase<String> encoder = new PatternLayoutEncoderBase<>() {
        };
        // WHEN / THEN: setLayout throws UnsupportedOperationException
        UnsupportedOperationException thrown = assertThrows(UnsupportedOperationException.class, () -> encoder.setLayout(hostileMock), "Expected setLayout() to throw, but it didn't");
        String expectedMessagePart = "one cannot set the layout of " + encoder.getClass().getName();
        assertTrue(thrown.getMessage().contains(expectedMessagePart), () -> "Exception message should contain: \"" + expectedMessagePart + "\" but was: \"" + thrown.getMessage() + "\"");
        // AND: no interaction with the mock Layout occurred
        verifyNoInteractions(hostileMock);
    }
}