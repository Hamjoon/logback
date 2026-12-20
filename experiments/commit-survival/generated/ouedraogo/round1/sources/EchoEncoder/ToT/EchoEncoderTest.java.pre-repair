package ch.qos.logback.core.encoder;

import ch.qos.logback.core.CoreConstants;
import org.junit.Test;
import static org.junit.Assert.*;

public class EchoEncoderTest {

    /**
     * Verify that {@link EchoEncoder#encode(Object)} returns the UTF‑8 bytes of
     * the event's {@code toString()} representation followed by the line separator.
     * The test uses a simple String event and also checks the behaviour when the
     * event is {@code null} (which should be rendered as the literal “null”).
     */
    @Test
    public void testEncodeTypicalAndNullEvent() {
        EchoEncoder<Object> encoder = new EchoEncoder<>();

        // typical non‑null event
        String event = "testMessage";
        byte[] bytes = encoder.encode(event);
        String expected = event + CoreConstants.LINE_SEPARATOR;
        assertArrayEquals(expected.getBytes(), bytes);

        // null event – String.valueOf(null) yields "null"
        bytes = encoder.encode(null);
        expected = "null" + CoreConstants.LINE_SEPARATOR;
        assertArrayEquals(expected.getBytes(), bytes);
    }

    /**
     * Verify that {@link EchoEncoder#headerBytes()} returns {@code null}
     * when no header has been set, and returns the correct byte array when a
     * header is supplied (including empty string and Unicode characters).
     */
    @Test
    public void testHeaderBytesVariousScenarios() {
        EchoEncoder<Object> encoder = new EchoEncoder<>();

        // No header set – should be null
        assertNull(encoder.headerBytes());

        // Empty header – should return a zero‑length array (not null)
        encoder.fileHeader = "";
        byte[] header = encoder.headerBytes();
        assertNotNull(header);
        assertEquals(0, header.length);
        assertArrayEquals("".getBytes(), header);

        // Non‑empty ASCII header
        encoder.fileHeader = "HEADER";
        header = encoder.headerBytes();
        assertArrayEquals("HEADER".getBytes(), header);

        // Header containing Unicode characters
        encoder.fileHeader = "ヘッダー🚀";
        header = encoder.headerBytes();
        assertArrayEquals("ヘッダー🚀".getBytes(), header);
    }

    /**
     * Verify that {@link EchoEncoder#footerBytes()} behaves analogously to
     * {@code headerBytes()} – {@code null} when unset, otherwise the correct
     * byte representation of the configured footer.
     */
    @Test
    public void testFooterBytesVariousScenarios() {
        EchoEncoder<Object> encoder = new EchoEncoder<>();

        // No footer set – should be null
        assertNull(encoder.footerBytes());

        // Empty footer – should return a zero‑length array (not null)
        encoder.fileFooter = "";
        byte[] footer = encoder.footerBytes();
        assertNotNull(footer);
        assertEquals(0, footer.length);
        assertArrayEquals("".getBytes(), footer);

        // Non‑empty ASCII footer
        encoder.fileFooter = "FOOTER";
        footer = encoder.footerBytes();
        assertArrayEquals("FOOTER".getBytes(), footer);

        // Footer containing Unicode characters
        encoder.fileFooter = "脚注🌟";
        footer = encoder.footerBytes();
        assertArrayEquals("脚注🌟".getBytes(), footer);
    }

    /**
     * Ensure that each call to {@code headerBytes()} and {@code footerBytes()}
     * returns a *new* byte array instance (i.e., callers cannot modify internal
     * state by mutating the returned array).
     */
    @Test
    public void testReturnedByteArrayIsolation() {
        EchoEncoder<Object> encoder = new EchoEncoder<>();
        encoder.fileHeader = "immutable";
        encoder.fileFooter = "alsoImmutable";

        byte[] header1 = encoder.headerBytes();
        byte[] header2 = encoder.headerBytes();
        assertNotSame(header1, header2);
        header1[0] = (byte) '~';
        // second call must still contain the original data
        assertEquals('i', header2[0]);

        byte[] footer1 = encoder.footerBytes();
        byte[] footer2 = encoder.footerBytes();
        assertNotSame(footer1, footer2);
        footer1[0] = (byte) '~';
        assertEquals('a', footer2[0]);
    }

    /**
     * Confirm that the encoder does not depend on the lifecycle methods
     * inherited from {@link EncoderBase}. Starting and stopping the encoder
     * should not affect the output of {@code encode}, {@code headerBytes} or
     * {@code footerBytes}.
     */
    @Test
    public void testLifecycleIrrelevance() {
        EchoEncoder<Object> encoder = new EchoEncoder<>();
        encoder.fileHeader = "H";
        encoder.fileFooter = "F";

        encoder.start();
        assertTrue(encoder.isStarted());

        assertArrayEquals("H".getBytes(), encoder.headerBytes());
        assertArrayEquals("F".getBytes(), encoder.footerBytes());
        assertArrayEquals(("msg" + CoreConstants.LINE_SEPARATOR).getBytes(),
                encoder.encode("msg"));

        encoder.stop();
        assertFalse(encoder.isStarted());

        // After stop the same results must still hold
        assertArrayEquals("H".getBytes(), encoder.headerBytes());
        assertArrayEquals("F".getBytes(), encoder.footerBytes());
        assertArrayEquals(("msg" + CoreConstants.LINE_SEPARATOR).getBytes(),
                encoder.encode("msg"));
    }
}
