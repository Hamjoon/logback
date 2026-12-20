package ch.qos.logback.core;

import ch.qos.logback.core.encoder.Encoder;
import ch.qos.logback.core.encoder.LayoutWrappingEncoder;
import org.junit.Test;
import org.mockito.Mockito;

import java.io.ByteArrayOutputStream;
import java.io.OutputStream;

import static org.junit.Assert.*;

public class OutputStreamAppender_setLayout_3_STest {

    @Test
    public void testSetLayout() {
        // Create a concrete OutputStreamAppender instance (the class is abstract)
        OutputStreamAppender<Object> appender = new OutputStreamAppender<Object>() {
            @Override
            protected OutputStream getOutputStream() {
                // a dummy output stream – we never actually write in this test
                return new ByteArrayOutputStream();
            }
        };

        // --------------------------------------------------------------------
        // 1. Set a non‑null layout and verify that the layout and the encoder
        //    are correctly wired.
        // --------------------------------------------------------------------
        @SuppressWarnings("unchecked")
        Layout<Object> layout = Mockito.mock(Layout.class);
        appender.setLayout(layout);

        // the layout should be stored inside the appender
        assertSame("Layout should be stored in the appender", layout, appender.getLayout());

        // the encoder should be a LayoutWrappingEncoder that wraps the same layout
        Encoder<Object> encoder = appender.getEncoder();
        assertNotNull("Encoder must not be null after setting a layout", encoder);
        assertTrue("Encoder should be a LayoutWrappingEncoder", encoder instanceof LayoutWrappingEncoder);
        LayoutWrappingEncoder<Object> lwe = (LayoutWrappingEncoder<Object>) encoder;
        assertSame("LayoutWrappingEncoder must wrap the layout supplied to setLayout", layout, lwe.getLayout());

        // --------------------------------------------------------------------
        // 2. Set a null layout and verify that both layout and encoder are cleared.
        // --------------------------------------------------------------------
        appender.setLayout(null);
        assertNull("Layout should be cleared when setLayout(null) is called", appender.getLayout());
        assertNull("Encoder should be cleared when setLayout(null) is called", appender.getEncoder());
    }
}
