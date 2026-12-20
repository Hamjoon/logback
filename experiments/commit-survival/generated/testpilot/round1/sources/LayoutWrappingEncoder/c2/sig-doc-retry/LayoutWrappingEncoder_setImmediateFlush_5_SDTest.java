package ch.qos.logback.core.encoder;

import ch.qos.logback.core.Layout;
import ch.qos.logback.core.OutputStreamAppender;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

/**
 * Tests for {@link LayoutWrappingEncoder#setImmediateFlush(boolean)}.
 *
 * The original test used methods that are not part of the public API of
 * {@link LayoutWrappingEncoder} in the version of Logback used for the
 * kata (e.g. {@code isImmediateFlush()} and {@code setAppender(...)}).
 * This fixed version accesses the required state via reflection and
 * injects a mock {@link OutputStreamAppender} directly into the encoder's
 * private {@code appender} field.
 */
public class LayoutWrappingEncoder_setImmediateFlush_5_SDTest {

    /**
     * Helper to read the private {@code immediateFlush} field from the
     * {@link EncoderBase} superclass.
     */
    private static boolean getImmediateFlush(LayoutWrappingEncoder<?> encoder) throws Exception {
        Field f = encoder.getClass().getSuperclass().getDeclaredField("immediateFlush");
        f.setAccessible(true);
        return (Boolean) f.get(encoder);
    }

    /**
     * Helper to inject a mock {@link OutputStreamAppender} into the
     * private {@code appender} field of the {@link EncoderBase} superclass.
     */
    private static void injectAppender(LayoutWrappingEncoder<?> encoder,
                                       OutputStreamAppender<?> appender) throws Exception {
        Field f = encoder.getClass().getSuperclass().getDeclaredField("appender");
        f.setAccessible(true);
        f.set(encoder, appender);
    }

    @Test
    public void testSetImmediateFlush() throws Exception {
        // Create the encoder and a dummy layout (required for a functional encoder)
        LayoutWrappingEncoder<String> encoder = new LayoutWrappingEncoder<>();
        @SuppressWarnings("unchecked")
        Layout<String> dummyLayout = Mockito.mock(Layout.class);
        encoder.setLayout(dummyLayout);

        // Verify the default value is true (via reflection because the getter is not public)
        assertTrue("Default immediateFlush should be true", getImmediateFlush(encoder));

        // Mock an OutputStreamAppender and inject it into the encoder
        @SuppressWarnings("unchecked")
        OutputStreamAppender<String> mockAppender = Mockito.mock(OutputStreamAppender.class);
        injectAppender(encoder, mockAppender);

        // Change the flag to false and verify both the encoder state and the appender interaction
        encoder.setImmediateFlush(false);
        assertFalse("immediateFlush should be false after setter", getImmediateFlush(encoder));
        Mockito.verify(mockAppender, Mockito.times(1)).setImmediateFlush(false);

        // Reset interactions and set the flag back to true
        Mockito.reset(mockAppender);
        encoder.setImmediateFlush(true);
        assertTrue("immediateFlush should be true after setter", getImmediateFlush(encoder));
        Mockito.verify(mockAppender, Mockito.times(1)).setImmediateFlush(true);
    }
}
