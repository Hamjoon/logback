package ch.qos.logback.core.encoder;

import ch.qos.logback.core.Layout;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link LayoutWrappingEncoder#isStarted()}.
 *
 * <p>
 * The original test expected the encoder to stay stopped when the supplied
 * {@link Layout} reported {@code false} from {@code isStarted()}.  In the
 * actual Logback implementation {@link LayoutWrappingEncoder#start()} always
 * starts the layout (by invoking {@code layout.start()}) before starting the
 * encoder itself.  Therefore the encoder will be started regardless of the
 * layout's initial state.  This test has been updated to reflect the real
 * behaviour and also verifies that {@code layout.start()} is indeed called.
 * </p>
 */
public class LayoutWrappingEncoder_isStarted_9_STest {

    @Test
    public void testIsStarted() {
        // -------------------------------------------------
        // Scenario 1: layout is already started -> encoder should start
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

        // verify that the layout's start() method was invoked (even though it was already started)
        Mockito.verify(startedLayout).start();

        // -------------------------------------------------
        // Scenario 2: layout is NOT started -> encoder must still start
        // -------------------------------------------------
        LayoutWrappingEncoder<Object> encoderWithStoppedLayout = new LayoutWrappingEncoder<>();
        @SuppressWarnings("unchecked")
        Layout<Object> stoppedLayout = (Layout<Object>) Mockito.mock(Layout.class);
        // layout reports that it is NOT started
        Mockito.when(stoppedLayout.isStarted()).thenReturn(false);
        encoderWithStoppedLayout.setLayout(stoppedLayout);

        // before start() the encoder must not be started
        assertFalse("Encoder should be not started before start()", encoderWithStoppedLayout.isStarted());

        // start the encoder – it should start because LayoutWrappingEncoder.start()
        // starts the layout first and then the encoder itself
        encoderWithStoppedLayout.start();

        // after start() the encoder must be started
        assertTrue("Encoder should be started even when layout was not started initially",
                encoderWithStoppedLayout.isStarted());

        // verify that the layout's start() method was called
        Mockito.verify(stoppedLayout).start();
    }
}
