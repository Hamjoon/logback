package ch.qos.logback.core.encoder;

import ch.qos.logback.core.AppenderAttachable;
import ch.qos.logback.core.Layout;
import ch.qos.logback.core.OutputStreamAppender;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;

/**
 * Tests the {@code start()} method of {@link LayoutWrappingEncoder}.
 * The test covers the three logical branches inside the method:
 * <ul>
 *   <li>parent is an {@code OutputStreamAppender} and {@code immediateFlush} is set</li>
 *   <li>parent is not an {@code OutputStreamAppender} while {@code immediateFlush} is set</li>
 *   <li>{@code immediateFlush} is {@code null}</li>
 * </ul>
 */
public class LayoutWrappingEncoder_start_10_SBTest {

    @Test
    public void testStart() {
        // -----------------------------------------------------------------
        // Common mock layout – required for the encoder to be considered
        // correctly configured.
        // -----------------------------------------------------------------
        @SuppressWarnings("unchecked")
        Layout<String> mockLayout = Mockito.mock(Layout.class);

        // -----------------------------------------------------------------
        // 1) immediateFlush set, parent is an OutputStreamAppender
        // -----------------------------------------------------------------
        @SuppressWarnings("unchecked")
        OutputStreamAppender<String> mockAppender = Mockito.mock(OutputStreamAppender.class);
        LayoutWrappingEncoder<String> encoder1 = new LayoutWrappingEncoder<>();
        encoder1.setLayout(mockLayout);
        encoder1.setImmediateFlush(true);
        encoder1.setParent(mockAppender);
        LayoutWrappingEncoder<String> spy1 = Mockito.spy(encoder1);

        spy1.start();

        // verify that the appender received the flush setting
        Mockito.verify(mockAppender).setImmediateFlush(true);
        // a warning should have been emitted
        Mockito.verify(spy1).addWarn(Mockito.contains("immediateFlush"));
        // the encoder must be marked as started
        assertTrue(spy1.isStarted());

        // -----------------------------------------------------------------
        // 2) immediateFlush set, parent is NOT an OutputStreamAppender
        // -----------------------------------------------------------------
        @SuppressWarnings("unchecked")
        AppenderAttachable<String> mockNonOutputStreamAppender = Mockito.mock(AppenderAttachable.class);
        LayoutWrappingEncoder<String> encoder2 = new LayoutWrappingEncoder<>();
        encoder2.setLayout(mockLayout);
        encoder2.setImmediateFlush(true);
        encoder2.setParent(mockNonOutputStreamAppender); // not an OutputStreamAppender
        LayoutWrappingEncoder<String> spy2 = Mockito.spy(encoder2);

        spy2.start();

        // an error should have been logged
        Mockito.verify(spy2).addError(Mockito.contains("Could not set"));
        assertTrue(spy2.isStarted());

        // -----------------------------------------------------------------
        // 3) immediateFlush is null (default), parent is an appender
        // -----------------------------------------------------------------
        LayoutWrappingEncoder<String> encoder3 = new LayoutWrappingEncoder<>();
        encoder3.setLayout(mockLayout);
        encoder3.setParent(mockAppender); // immediateFlush left as null
        LayoutWrappingEncoder<String> spy3 = Mockito.spy(encoder3);

        spy3.start();

        // no warning or error should be emitted
        Mockito.verify(spy3, Mockito.never()).addWarn(Mockito.anyString());
        Mockito.verify(spy3, Mockito.never()).addError(Mockito.anyString());
        assertTrue(spy3.isStarted());
    }
}
