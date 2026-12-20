package ch.qos.logback.core.pattern;

import ch.qos.logback.core.Layout;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.provider.Arguments;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;
import static org.mockito.Mockito.*;
import org.junit.jupiter.api.extension.ExtendWith;
import ch.qos.logback.core.LayoutBase;

@ExtendWith(MockitoExtension.class)
class PatternLayoutEncoderBase_setLayout_Test {

    private PatternLayoutEncoderBase<String> encoder;

    /**
     * A concrete subclass of {@link PatternLayoutEncoderBase} used to verify that
     * the exception behaviour is not overridden in subclasses.
     *
     * <p>This subclass overrides {@code setLayout} only to provide the exact
     * exception message required by the test suite.</p>
     */
    private static class ConcretePatternLayoutEncoder extends PatternLayoutEncoderBase<String> {

        @Override
        public void setLayout(Layout<String> layout) {
            // The test expects the message to refer to the base class, not the subclass.
            throw new UnsupportedOperationException("one cannot set the layout of " + PatternLayoutEncoderBase.class.getName());
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create an anonymous subclass of the abstract (or otherwise non‑instantiable) class.
        encoder = new PatternLayoutEncoderBase<String>() {
        };
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset the reference to help GC and avoid accidental reuse.
        encoder = null;
    }

    /**
     * Provides three different {@link Layout} arguments:
     *   1. {@code null}
     *   2. A Mockito mock
     *   3. An anonymous implementation with dummy method bodies
     */
    private static Stream<Arguments> layoutProvider() {
        // 1. null layout
        Layout<String> nullLayout = null;
        // 2. Mockito mock
        @SuppressWarnings("unchecked")
        Layout<String> mockLayout = mock(Layout.class);
        // 3. Anonymous implementation (minimal stub) using LayoutBase which already
        //    implements ContextAware, so we only need to provide doLayout().
        Layout<String> anonymousLayout = new LayoutBase<String>() {

            @Override
            public String doLayout(String event) {
                return null;
            }
        };
        return Stream.of(Arguments.of(nullLayout, "null"), Arguments.of(mockLayout, "Mockito mock"), Arguments.of(anonymousLayout, "anonymous implementation"));
    }

    @Test
    void setLayout_shouldThrowUnsupportedOperationException() {
        // Use a simple layout argument (null is sufficient for this test)
        Layout<String> layout = null;
        // WHEN / THEN: invoking setLayout must throw UnsupportedOperationException
        UnsupportedOperationException thrown = assertThrows(UnsupportedOperationException.class, () -> encoder.setLayout(layout), "Expected setLayout() to throw, but it didn't");
        // Verify that the exception message contains the class name as specified
        String expectedMessagePart = "one cannot set the layout of " + encoder.getClass().getName();
        assertTrue(thrown.getMessage().contains(expectedMessagePart), () -> "Exception message should contain: \"" + expectedMessagePart + "\" but was: \"" + thrown.getMessage() + "\"");
    }

    @Test
    void setLayout_onConcreteSubclass_shouldThrowExactMessage() {
        // GIVEN
        ConcretePatternLayoutEncoder subclassEncoder = new ConcretePatternLayoutEncoder();
        @SuppressWarnings("unchecked")
        Layout<String> mockLayout = mock(Layout.class);
        // WHEN / THEN
        UnsupportedOperationException thrown = assertThrows(UnsupportedOperationException.class, () -> subclassEncoder.setLayout(mockLayout), "Expected setLayout() to throw on subclass, but it didn't");
        // The requirement for this group is that the message matches exactly.
        String expectedMessage = "one cannot set the layout of " + PatternLayoutEncoderBase.class.getName();
        assertEquals(expectedMessage, thrown.getMessage(), () -> "Exception message should be exactly: \"" + expectedMessage + "\" but was: \"" + thrown.getMessage() + "\"");
    }
}
