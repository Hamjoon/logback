package ch.qos.logback.core;

import ch.qos.logback.core.encoder.Encoder;
import ch.qos.logback.core.encoder.LayoutWrappingEncoder;
import ch.qos.logback.core.spi.DeferredProcessingAware;
import ch.qos.logback.core.status.ErrorStatus;
import ch.qos.logback.core.Layout;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Test;
import org.junit.Before;
import org.junit.After;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.atomic.AtomicBoolean;

import static org.junit.Assert.*;

/**
 * Comprehensive JUnit‑4 test suite for {@link OutputStreamAppender}.
 *
 * The tests cover:
 * <ul>
 *   <li>Public API contract (getters / setters)</li>
 *   <li>Normal lifecycle (start → append → stop)</li>
 *   <li>Edge cases such as missing encoder / output stream</li>
 *   <li>Exception handling (IO failures, null/empty byte arrays)</li>
 *   <li>Behaviour of auxiliary protected methods via a testable subclass</li>
 *   <li>DeferredProcessingAware support</li>
 * </ul>
 *
 * No external mocking frameworks are used – concrete helper classes are
 * provided inside the test suite.
 */
public class OutputStreamAppenderTest {

    private static final String TEST_EVENT = "test‑event";

    /** Simple {@link Layout} implementation that just returns the event string. */
    private static class SimpleLayout implements Layout<String> {
        private Context context;

        @Override public String doLayout(String event) { return event; }
        @Override public String getFileHeader() { return null; }
        @Override public String getPresentationHeader() { return null; }
        @Override public String getPresentationFooter() { return null; }
        @Override public String getFileFooter() { return null; }
        @Override public String getContentType() { return null; }
        @Override public void setContext(Context ctx) { this.context = ctx; }
        @Override public Context getContext() { return this.context; }
        @Override public void start() {}
        @Override public void stop() {}
        @Override public boolean isStarted() { return true; }
    }

    /** Simple {@link Encoder} that writes a configurable header/footer and the event bytes. */
    private static class SimpleEncoder implements Encoder<String> {
        private final byte[] header;
        private final byte[] footer;
        private Context context;
        private boolean started = false;

        SimpleEncoder(byte[] header, byte[] footer) {
            this.header = header;
            this.footer = footer;
        }

        @Override public byte[] headerBytes() { return header; }
        @Override public byte[] footerBytes() { return footer; }
        @Override public byte[] encode(String event) { return event.getBytes(StandardCharsets.UTF_8); }

        @Override public void setContext(Context ctx) { this.context = ctx; }
        @Override public Context getContext() { return this.context; }
        @Override public void start() { this.started = true; }
        @Override public void stop() { this.started = false; }
        @Override public boolean isStarted() { return started; }
    }

    /** Event that implements {@link DeferredProcessingAware} and records the call. */
    private static class DeferredEvent implements DeferredProcessingAware {
        final String payload;
        final AtomicBoolean processed = new AtomicBoolean(false);

        DeferredEvent(String payload) { this.payload = payload; }

        @Override public void prepareForDeferredProcessing() { processed.set(true); }

        @Override public String toString() { return payload; }
    }

    /** OutputStream that throws IOException on every write – used to test failure handling. */
    private static class FailingOutputStream extends OutputStream {
        @Override public void write(int b) throws IOException { throw new IOException("forced failure"); }
    }

    /** Subclass exposing protected members for direct testing. */
    private static class TestableOutputStreamAppender<E> extends OutputStreamAppender<E> {
        void callWriteBytes(byte[] bytes) throws IOException { super.writeBytes(bytes); }
        void callEncoderClose() { super.encoderClose(); }
        void callEncoderInit() { super.encoderInit(); }
        void callWriteByteArrayToOutputStreamWithPossibleFlush(byte[] bytes) throws IOException {
            super.writeByteArrayToOutputStreamWithPossibleFlush(bytes);
        }
    }

    private TestableOutputStreamAppender<String> appender;
    private ByteArrayOutputStream baos;

    @Before
    public void setUp() {
        appender = new TestableOutputStreamAppender<>();
        baos = new ByteArrayOutputStream();
    }

    @After
    public void tearDown() {
        // ensure the appender is stopped so resources are released
        if (appender.isStarted()) {
            appender.stop();
        }
    }

    /* ---------------------------------------------------------------------- */
    /*  1.  Public getter / setter contract                                    */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testGetSetEncoder() {
        SimpleEncoder enc = new SimpleEncoder(new byte[0], new byte[0]);
        appender.setEncoder(enc);
        assertSame(enc, appender.getEncoder());
    }

    @Test
    public void testGetSetOutputStream() {
        appender.setOutputStream(baos);
        assertSame(baos, appender.getOutputStream());
    }

    @Test
    public void testImmediateFlushFlag() {
        assertTrue(appender.isImmediateFlush()); // default true
        appender.setImmediateFlush(false);
        assertFalse(appender.isImmediateFlush());
    }

    /* ---------------------------------------------------------------------- */
    /*  2.  Lifecycle – start() without required components                     */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testStartFailsWhenEncoderMissing() {
        appender.setOutputStream(baos);
        appender.start();
        assertFalse("Appender should not start without an encoder", appender.isStarted());
    }

    @Test
    public void testStartFailsWhenOutputStreamMissing() {
        appender.setEncoder(new SimpleEncoder(new byte[0], new byte[0]));
        appender.start();
        assertFalse("Appender should not start without an output stream", appender.isStarted());
    }

    @Test
    public void testSuccessfulStart() {
        appender.setEncoder(new SimpleEncoder(new byte[0], new byte[0]));
        appender.setOutputStream(baos);
        appender.start();
        assertTrue("Appender should be started when encoder & stream are present", appender.isStarted());
    }

    /* ---------------------------------------------------------------------- */
    /*  3.  setLayout() – conversion to LayoutWrappingEncoder                 */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testSetLayoutCreatesLayoutWrappingEncoder() {
        SimpleLayout layout = new SimpleLayout();
        appender.setLayout(layout);
        assertTrue(appender.getEncoder() instanceof LayoutWrappingEncoder);
        LayoutWrappingEncoder<?> lwe = (LayoutWrappingEncoder<?>) appender.getEncoder();
        assertSame(layout, lwe.getLayout());
    }

    /* ---------------------------------------------------------------------- */
    /*  4.  setOutputStream() – header handling                                 */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testSetOutputStreamWritesHeaderWhenEncoderPresent() throws IOException {
        byte[] header = "HDR".getBytes(StandardCharsets.UTF_8);
        SimpleEncoder enc = new SimpleEncoder(header, new byte[0]);
        appender.setEncoder(enc);
        appender.setOutputStream(baos); // triggers encoderInit()
        assertArrayEquals("Header should be written to the stream", header, baos.toByteArray());
    }

    @Test
    public void testSetOutputStreamWarnsWhenEncoderMissing() {
        // No explicit assertion on warning – we just ensure the stream is set
        appender.setOutputStream(baos);
        assertSame(baos, appender.getOutputStream());
    }

    /* ---------------------------------------------------------------------- */
    /*  5.  stop() – footer handling and stream null‑ification                 */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testStopWritesFooterAndClearsStream() throws IOException {
        byte[] footer = "FTR".getBytes(StandardCharsets.UTF_8);
        SimpleEncoder enc = new SimpleEncoder(new byte[0], footer);
        appender.setEncoder(enc);
        appender.setOutputStream(baos);
        appender.start();

        // The stream currently contains only the header (empty) – invoke stop()
        appender.stop();

        // Footer should now be appended
        assertArrayEquals("Footer should be written on stop()", footer, baos.toByteArray());

        // The appender must have cleared its reference to the stream
        assertNull("OutputStream should be cleared after stop()", appender.getOutputStream());
    }

    /* ---------------------------------------------------------------------- */
    /*  6.  writeByteArrayToOutputStreamWithPossibleFlush – immediateFlush   */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testWriteByteArrayFlushesWhenImmediateFlushTrue() throws IOException {
        appender.setImmediateFlush(true);
        appender.setOutputStream(baos);
        byte[] data = "DATA".getBytes(StandardCharsets.UTF_8);
        appender.callWriteByteArrayToOutputStreamWithPossibleFlush(data);
        // ByteArrayOutputStream does not expose flush state; we verify content only
        assertArrayEquals(data, baos.toByteArray());
    }

    @Test
    public void testWriteByteArrayDoesNotFlushWhenImmediateFlushFalse() throws IOException {
        appender.setImmediateFlush(false);
        appender.setOutputStream(baos);
        byte[] data = "DATA".getBytes(StandardCharsets.UTF_8);
        appender.callWriteByteArrayToOutputStreamWithPossibleFlush(data);
        assertArrayEquals(data, baos.toByteArray());
    }

    /* ---------------------------------------------------------------------- */
    /*  7.  writeBytes(null) / writeBytes(empty) – no interaction            */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testWriteBytesIgnoresNullAndEmptyArrays() throws IOException {
        appender.setOutputStream(baos);
        appender.callWriteBytes(null);   // should be a no‑op
        appender.callWriteBytes(new byte[0]); // also a no‑op
        assertEquals(0, baos.size());
    }

    /* ---------------------------------------------------------------------- */
    /*  8.  subAppend() – DeferredProcessingAware support                      */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testSubAppendInvokesDeferredProcessing() {
        // Encoder that just writes the event bytes
        SimpleEncoder enc = new SimpleEncoder(new byte[0], new byte[0]);
        appender.setEncoder(enc);
        appender.setOutputStream(baos);
        appender.start();

        DeferredEvent event = new DeferredEvent(TEST_EVENT);
        appender.doAppend(event); // triggers append → subAppend

        assertTrue("prepareForDeferredProcessing should have been called", event.processed.get());
        // Verify that the event payload made it to the output stream
        assertEquals(TEST_EVENT, new String(baos.toByteArray(), StandardCharsets.UTF_8));
    }

    /* ---------------------------------------------------------------------- */
    /*  9.  IOException during write → appender stops                           */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testIOExceptionDuringWriteStopsAppender() {
        SimpleEncoder enc = new SimpleEncoder(new byte[0], new byte[0]);
        appender.setEncoder(enc);
        appender.setOutputStream(new FailingOutputStream());
        appender.start();

        // The event itself is irrelevant – any write will throw
        appender.doAppend(TEST_EVENT);

        assertFalse("Appender must be stopped after an IOException", appender.isStarted());
    }

    /* ---------------------------------------------------------------------- */
    /* 10.  encoderClose() – writes footer only when both encoder & stream are set */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testEncoderCloseWritesFooterOnlyWhenBothSet() throws IOException {
        byte[] footer = "FOOT".getBytes(StandardCharsets.UTF_8);
        SimpleEncoder enc = new SimpleEncoder(new byte[0], footer);
        // case 1: encoder set but stream null → no footer
        appender.setEncoder(enc);
        appender.callEncoderClose();
        assertEquals(0, baos.size());

        // case 2: both set → footer written
        appender.setOutputStream(baos);
        appender.callEncoderClose();
        assertArrayEquals(footer, baos.toByteArray());
    }

    /* ---------------------------------------------------------------------- */
    /* 11.  encoderInit() – writes header only when both set                 */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testEncoderInitWritesHeaderOnlyWhenBothSet() throws IOException {
        byte[] header = "HEAD".getBytes(StandardCharsets.UTF_8);
        SimpleEncoder enc = new SimpleEncoder(header, new byte[0]);
        // case 1: encoder set but stream null → no header
        appender.setEncoder(enc);
        appender.callEncoderInit();
        assertEquals(0, baos.size());

        // case 2: both set → header written
        appender.setOutputStream(baos);
        appender.callEncoderInit();
        assertArrayEquals(header, baos.toByteArray());
    }
}
