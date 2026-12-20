package ch.qos.logback.core.pattern;

import ch.qos.logback.core.Layout;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link PatternLayoutEncoderBase#setLayout(Layout)}.
 */
public class PatternLayoutEncoderBase_setLayout_7_SBTest {

    /**
     * A minimal concrete subclass of {@link PatternLayoutEncoderBase} so that we can
     * instantiate it and invoke {@code setLayout}. The {@code start} and {@code stop}
     * methods are no‑ops because they are abstract in the superclass.
     */
    private static class DummyEncoder extends PatternLayoutEncoderBase<Object> {
        @Override
        public void start() {
            // no‑op
        }

        @Override
        public void stop() {
            // no‑op
        }
    }

    @Test
    public void testSetLayout() {
        DummyEncoder encoder = new DummyEncoder();
        @SuppressWarnings("unchecked")
        Layout<Object> mockLayout = Mockito.mock(Layout.class);

        try {
            encoder.setLayout(mockLayout);
            fail("Expected UnsupportedOperationException to be thrown");
        } catch (UnsupportedOperationException e) {
            String expectedMessage = "one cannot set the layout of " + encoder.getClass().getName();
            assertEquals("Exception message should match", expectedMessage, e.getMessage());
        }
    }
}
