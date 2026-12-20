package ch.qos.logback.core;

import ch.qos.logback.core.OutputStreamAppender;
import ch.qos.logback.core.encoder.LayoutWrappingEncoder;
import ch.qos.logback.core.Layout;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

/**
 * Tests for {@link OutputStreamAppender#setLayout(ch.qos.logback.core.Layout)}.
 */
public class OutputStreamAppender_setLayout_3_STest {

    @Test
    public void testSetLayout() {
        // Create a concrete OutputStreamAppender (the class is abstract because subAppend must be implemented)
        OutputStreamAppender<Object> appender = new OutputStreamAppender<Object>() {
            @Override
            protected void subAppend(Object eventObject) {
                // no‑op for testing
            }
        };

        // Mock a Layout instance
        @SuppressWarnings("unchecked")
        Layout<Object> mockLayout = Mockito.mock(Layout.class);

        // Invoke the method under test
        appender.setLayout(mockLayout);

        // Verify that the encoder has been replaced with a LayoutWrappingEncoder
        assertThat(appender.getEncoder(), Matchers.instanceOf(LayoutWrappingEncoder.class));

        // Verify that the LayoutWrappingEncoder wraps the supplied layout
        LayoutWrappingEncoder<Object> lwe = (LayoutWrappingEncoder<Object>) appender.getEncoder();
        assertSame("The LayoutWrappingEncoder should contain the layout passed to setLayout",
                mockLayout, lwe.getLayout());

        // Verify that the appender's own layout reference is also set (if the getter exists)
        // The OutputStreamAppender class provides a getLayout() method.
        assertSame("Appender's layout field should be set to the supplied layout",
                mockLayout, appender.getLayout());
    }
}
