package ch.qos.logback.core.encoder;

import ch.qos.logback.core.spi.ContextAwareBase;
import ch.qos.logback.core.spi.ContextAware;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.StatusManager;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.spi.LifeCycle;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class EncoderBaseTest {

    /**
     * Minimal concrete implementation of {@link EncoderBase} so that we can
     * instantiate it and test the lifecycle behaviour defined in the abstract
     * base class.
     */
    private static class DummyStringEncoder extends EncoderBase<String> implements Encoder<String> {

        @Override
        public byte[] headerBytes() {
            return "HEADER".getBytes();
        }

        @Override
        public byte[] encode(String event) {
            // Simple encoding: just return the UTF‑8 bytes of the string
            return event == null ? new byte[0] : event.getBytes();
        }

        @Override
        public byte[] footerBytes() {
            return "FOOTER".getBytes();
        }
    }

    /**
     * Verify the initial state of a freshly constructed encoder – it must be
     * stopped (i.e. {@code isStarted()} returns {@code false}).
     */
    @Test
    public void initialStateIsStopped() {
        DummyStringEncoder encoder = new DummyStringEncoder();
        assertFalse("Encoder should not be started after construction", encoder.isStarted());
    }

    /**
     * After invoking {@code start()}, the encoder must report that it is
     * started. Re‑invoking {@code start()} must not change the state.
     */
    @Test
    public void startTransitionsToStarted() {
        DummyStringEncoder encoder = new DummyStringEncoder();

        encoder.start();
        assertTrue("Encoder should be started after first start()", encoder.isStarted());

        // calling start() again must keep the state true
        encoder.start();
        assertTrue("Encoder should stay started after a second start()", encoder.isStarted());
    }

    /**
     * After invoking {@code stop()}, the encoder must report that it is not
     * started. Calling {@code stop()} on an already stopped encoder must keep
     * the state false.
     */
    @Test
    public void stopTransitionsToStopped() {
        DummyStringEncoder encoder = new DummyStringEncoder();

        // stop without a prior start – should remain false
        encoder.stop();
        assertFalse("Encoder should stay stopped when stop() is called before start()", encoder.isStarted());

        // start then stop
        encoder.start();
        assertTrue("Encoder should be started after start()", encoder.isStarted());

        encoder.stop();
        assertFalse("Encoder should be stopped after stop()", encoder.isStarted());

        // second stop should keep it stopped
        encoder.stop();
        assertFalse("Encoder should remain stopped after a second stop()", encoder.isStarted());
    }

    /**
     * A full lifecycle sequence (start → stop → start) must leave the encoder
     * in the started state at the end.
     */
    @Test
    public void startStopStartSequence() {
        DummyStringEncoder encoder = new DummyStringEncoder();

        encoder.start();
        assertTrue(encoder.isStarted());

        encoder.stop();
        assertFalse(encoder.isStarted());

        encoder.start();
        assertTrue(encoder.isStarted());
    }

    /**
     * Ensure that the concrete implementation of the {@link Encoder} contract
     * works as expected – this does not test {@link EncoderBase} itself but
     * guarantees that the dummy class used in the other tests behaves
     * consistently.
     */
    @Test
    public void encodeAndHeaderFooterBytesWork() {
        DummyStringEncoder encoder = new DummyStringEncoder();

        // header
        assertArrayEquals("HEADER".getBytes(), encoder.headerBytes());

        // footer
        assertArrayEquals("FOOTER".getBytes(), encoder.footerBytes());

        // encode a regular string
        String message = "TestMessage";
        assertArrayEquals(message.getBytes(), encoder.encode(message));

        // encode a null event – contract defined to return empty array
        assertArrayEquals(new byte[0], encoder.encode(null));
    }

    /**
     * Verify that the {@code EncoderBase} class does not expose the {@code started}
     * flag directly – it should be encapsulated. Reflection is used only to
     * confirm the field exists and is of type {@code boolean}.
     */
    @Test
    public void startedFieldIsPrivateBoolean() throws NoSuchFieldException {
        java.lang.reflect.Field field = EncoderBase.class.getDeclaredField("started");
        assertThat(field.getName(), is("started"));
        assertThat(field.getType(), is(boolean.class));
        assertTrue("Field should be private", java.lang.reflect.Modifier.isPrivate(field.getModifiers()));
    }
}
