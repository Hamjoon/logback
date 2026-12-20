package ch.qos.logback.core.encoder;

import ch.qos.logback.core.Layout;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link LayoutWrappingEncoder#isStarted()}.
 */
public class LayoutWrappingEncoder_isStarted_9_STest {

    @Test
    public void testIsStarted() {
        // -------------------------------------------------
        // Scenario 1: layout is started -> encoder should start
        // -------------------------------------------------
        LayoutWrappingEncoder<Object> encoderWithStartedLayout = new LayoutWrappingEncoder<>();
        @SuppressWarnings("unchecked")
        Layout<Object> startedLayout = (Layout<Object>) Mockito.mock(Layout.class);
        // layout reports that it is started
        Mockito.when(startedLayout.isStarted()).thenReturn(true);
        encoderWithStartedLayout.setLayout(startedLayout);

        // before start() the encoder must not be started
        assertFalse("Encoder should be not started before start()", encoderWithStartedLayout.isStarted());

        // start the encoder – it should succeed because the layout is started
        encoderWithStartedLayout.start();

        // after start() the encoder must be started
        assertTrue("Encoder should be started when layout is started", encoderWithStartedLayout.isStarted());

        // -------------------------------------------------
        // Scenario 2: layout is NOT started -> encoder must stay stopped
        // -------------------------------------------------
        LayoutWrappingEncoder<Object> encoderWithStoppedLayout = new LayoutWrappingEncoder<>();
        @SuppressWarnings("unchecked")
        Layout<Object> stoppedLayout = (Layout<Object>) Mockito.mock(Layout.class);
        // layout reports that it is NOT started
        Mockito.when(stoppedLayout.isStarted()).thenReturn(false);
        encoderWithStoppedLayout.setLayout(stoppedLayout);

        // before start() the encoder must not be started
        assertFalse("Encoder should be not started before start()", encoderWithStoppedLayout.isStarted());

        // attempt to start the encoder – it should NOT start because the layout is not started
        encoderWithStoppedLayout.start();

        // after start() the encoder must still be not started
        assertFalse("Encoder must remain not started when layout is not started", encoderWithStoppedLayout.isStarted());
    }
}
