package ch.qos.logback.core.encoder;

import ch.qos.logback.core.Layout;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Tests for {@link LayoutWrappingEncoder#setImmediateFlush(boolean)}.
 */
public class LayoutWrappingEncoder_setImmediateFlush_5_SBTest {

    /**
     * A concrete subclass that records warnings and exposes the {@code immediateFlush}
     * flag for verification.
     */
    private static class TestEncoder<E> extends LayoutWrappingEncoder<E> {
        private final List<String> warnings = new ArrayList<>();

        @Override
        public void addWarn(String msg) {
            warnings.add(msg);
        }

        /** Returns the warnings that were recorded via {@code addWarn}. */
        List<String> getWarnings() {
            return warnings;
        }

        /** Exposes the protected {@code immediateFlush} flag. */
        boolean isImmediateFlush() {
            return immediateFlush;
        }

        // The abstract methods of {@link LayoutWrappingEncoder} are already implemented,
        // but a layout is required for the encoder to be usable. For this test we can
        // provide a dummy layout that never gets used.
        @Override
        public void setLayout(Layout<E> layout) {
            super.setLayout(layout);
        }
    }

    @Test
    public void testSetImmediateFlush() {
        // Arrange: create the test encoder with a dummy layout (not used in this test)
        TestEncoder<Object> encoder = new TestEncoder<>();
        encoder.setLayout(new Layout<Object>() {
            @Override
            public String doLayout(Object event) {
                return "";
            }

            @Override
            public String getFileHeader() {
                return null;
            }

            @Override
            public String getPresentationHeader() {
                return null;
            }

            @Override
            public String getPresentationFooter() {
                return null;
            }

            @Override
            public String getFileFooter() {
                return null;
            }
        });

        // Pre‑condition checks
        assertTrue("default immediateFlush should be true", encoder.isImmediateFlush());
        assertTrue("no warnings should be recorded initially", encoder.getWarnings().isEmpty());

        // Act: invoke the method under test
        encoder.setImmediateFlush(false);

        // Assert: the immediateFlush flag has been updated
        assertFalse("immediateFlush should be set to false", encoder.isImmediateFlush());

        // Assert: exactly two warnings have been added with the expected messages
        List<String> warnings = encoder.getWarnings();
        assertEquals("Two warnings should be recorded", 2, warnings.size());

        assertEquals(
                "First warning message mismatch",
                "As of version 1.2.0 \"immediateFlush\" property should be set within the enclosing Appender.",
                warnings.get(0));

        assertEquals(
                "Second warning message mismatch",
                "Please move \"immediateFlush\" property into the enclosing appender.",
                warnings.get(1));
    }
}
