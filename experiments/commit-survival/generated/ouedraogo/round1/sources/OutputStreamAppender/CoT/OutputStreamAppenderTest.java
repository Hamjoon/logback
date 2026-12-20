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
import static org.junit.Assert.*;
import java.io.IOException;
import java.io.OutputStream;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Comprehensive JUnit‑4 tests for {@link OutputStreamAppender}.
 *
 * The tests are organised as follows:
 *
 * 1. **Public API extraction** – a comment block listing every public method
 *    together with its full signature.
 *
 * 2. **Basic functionality tests** – one test per public method that verifies the
 *    normal (happy‑path) behaviour.
 *
 * 3. **Edge‑case / exception tests** – tests that provoke error conditions
 *    (null arguments, IO failures, encoder failures, etc.) and assert that the
 *    appender reacts according to its contract (e.g. becomes non‑started,
 *    does not write, etc.).
 *
 * 4. **Utility classes** – lightweight concrete implementations of
 *    {@link Encoder}, {@link Layout} and {@link OutputStream} used by the tests.
 *
 * No external mocking frameworks are used; all collaborators are real objects
 * constructed in the test code, as required by the task description.
 */
public class OutputStreamAppenderTest {

    /*** --------------------------------------------------------------
     *  1. PUBLIC METHODS OF OutputStreamAppender (including inherited
     *  signatures that are declared in this class)
     *  --------------------------------------------------------------
     *
     *  public OutputStream getOutputStream()
     *  public void start()
     *  public void setLayout(Layout<E> layout)
     *  protected void append(E eventObject)
     *  public void stop()
     *  protected void closeOutputStream()
     *  void encoderClose()
     *  public void setOutputStream(OutputStream outputStream)
     *  void encoderInit()
     *  protected void writeOut(E event) throws IOException
     *  private void writeBytes(byte[] byteArray) throws IOException
     *  protected final void writeByteArrayToOutputStreamWithPossibleFlush(byte[] byteArray) throws IOException
     *  protected void subAppend(E event)
     *  public Encoder<E> getEncoder()
     *  public void setEncoder(Encoder<E> encoder)
     *  public boolean isImmediateFlush()
     *  public void setImmediateFlush(boolean immediateFlush)
     * -------------------------------------------------------------- ***/

    private OutputStreamAppender<String> appender;
    private TestOutputStream testStream;
    private SimpleEncoder encoder;

    @Before
    public void setUp() {
        appender = new OutputStreamAppender<>();
        testStream = new TestOutputStream();
        encoder = new SimpleEncoder();
        appender.setEncoder(encoder);
        appender.setOutputStream(testStream);
    }

    /*** --------------------------------------------------------------
     *  2. BASIC FUNCTIONALITY TESTS
     * -------------------------------------------------------------- ***/

    @Test
    public void testGetOutputStream() {
        assertSame("getOutputStream should return the stream set via setOutputStream",
                testStream, appender.getOutputStream());
    }

    @Test
    public void testStartWhenEncoderAndStreamAreSet() {
        appender.start();
        assertTrue("Appender should be started when encoder and outputStream are present", appender.isStarted());
    }

    @Test
    public void testStartFailsWhenEncoderMissing() {
        OutputStreamAppender<String> a = new OutputStreamAppender<>();
        a.setOutputStream(testStream);
        a.start();
        assertFalse("Appender must not start when encoder is null", a.isStarted());
    }

    @Test
    public void testStartFailsWhenOutputStreamMissing() {
        OutputStreamAppender<String> a = new OutputStreamAppender<>();
        a.setEncoder(encoder);
        a.start();
        assertFalse("Appender must not start when outputStream is null", a.isStarted());
    }

    @Test
    public void testSetLayoutCreatesWrappingEncoder() {
        SimpleLayout layout = new SimpleLayout();
        appender.setLayout(layout);
        assertTrue("Encoder should be an instance of LayoutWrappingEncoder after setLayout",
                appender.getEncoder() instanceof LayoutWrappingEncoder);
        LayoutWrappingEncoder<?> lwe = (LayoutWrappingEncoder<?>) appender.getEncoder();
        assertSame("The LayoutWrappingEncoder must wrap the layout supplied to setLayout",
                layout, lwe.getLayout());
    }

    @Test
    public void testImmediateFlushTrueFlushesOnEachWrite() throws Exception {
        appender.setImmediateFlush(true);
        appender.start();
        appender.doAppend("msg");
        assertEquals("Flush count must be 1 when immediateFlush is true", 1, testStream.getFlushCount());
    }

    @Test
    public void testImmediateFlushFalseDoesNotFlushOnEachWrite() throws Exception {
        appender.setImmediateFlush(false);
        appender.start();
        appender.doAppend("msg");
        assertEquals("Flush count must be 0 when immediateFlush is false", 0, testStream.getFlushCount());
    }

    @Test
    public void testWriteOutUsesEncoder() throws Exception {
        appender.start();
        appender.doAppend("hello");
        assertArrayEquals("Encoded bytes must be written to the stream",
                "hello".getBytes(), testStream.getWrittenBytes());
    }

    @Test
    public void testEncoderHeaderWrittenOnSetOutputStream() {
        // Header bytes are produced by SimpleEncoder.headerBytes()
        assertArrayEquals("Header must be written when outputStream is set",
                SimpleEncoder.HEADER, testStream.getWrittenBytes());
    }

    @Test
    public void testEncoderFooterWrittenOnStop() {
        appender.start();
        appender.stop(); // triggers closeOutputStream which calls encoderClose()
        byte[] all = testStream.getAllBytes();
        // first header, then message (none), then footer
        assertArrayEquals("Header + Footer must be present after stop",
                concat(SimpleEncoder.HEADER, SimpleEncoder.FOOTER), all);
    }

    @Test
    public void testStopClosesUnderlyingStream() {
        appender.start();
        appender.stop();
        assertTrue("Underlying stream must be closed after stop", testStream.isClosed());
    }

    @Test
    public void testSubAppendHandlesDeferredProcessingAware() {
        DeferredEvent event = new DeferredEvent("deferred");
        appender.start();
        appender.doAppend(event);
        assertTrue("prepareForDeferredProcessing must have been called", event.isPrepared());
        assertArrayEquals("Encoded bytes must be written", "deferred".getBytes(), testStream.getWrittenBytes());
    }

    /*** --------------------------------------------------------------
     *  3. EDGE‑CASE / EXCEPTION TESTS
     * -------------------------------------------------------------- ***/

    @Test
    public void testSetOutputStreamClosesPreviousStream() {
        TestOutputStream first = new TestOutputStream();
        appender.setOutputStream(first);
        // now set a second stream – the first one should be closed
        appender.setOutputStream(testStream);
        assertTrue("First stream must be closed when a new one is set", first.isClosed());
    }

    @Test
    public void testEncoderHeaderIOExceptionMakesAppenderNotStarted() {
        SimpleEncoder badEncoder = new SimpleEncoder() {
            @Override
            public byte[] headerBytes() throws IOException {
                throw new IOException("simulated header failure");
            }
        };
        appender.setEncoder(badEncoder);
        appender.setOutputStream(testStream);
        assertFalse("Appender must become not‑started when encoder header throws IOException",
                appender.isStarted());
    }

    @Test
    public void testEncoderFooterIOExceptionMakesAppenderNotStarted() throws Exception {
        SimpleEncoder badEncoder = new SimpleEncoder() {
            @Override
            public byte[] footerBytes() throws IOException {
                throw new IOException("simulated footer failure");
            }
        };
        appender.setEncoder(badEncoder);
        appender.start();
        appender.stop(); // triggers footer write
        assertFalse("Appender must become not‑started when encoder footer throws IOException",
                appender.isStarted());
    }

    @Test
    public void testWriteBytesIgnoresNullOrEmptyArray() throws Exception {
        appender.start();
        // invoke the private writeBytes via the protected writeOut with an empty payload
        encoder = new SimpleEncoder() {
            @Override
            public byte[] encode(String event) {
                return new byte[0]; // empty array
            }
        };
        appender.setEncoder(encoder);
        appender.doAppend("any");
        // only header (from earlier setOutputStream) should be present
        assertArrayEquals("Only header should have been written", SimpleEncoder.HEADER, testStream.getAllBytes());
    }

    @Test
    public void testSubAppendIOExceptionStopsAppender() {
        // OutputStream that throws on write
        TestOutputStream failing = new TestOutputStream() {
            @Override
            public void write(byte[] b) throws IOException {
                throw new IOException("forced write failure");
            }
        };
        appender.setOutputStream(failing);
        appender.start();
        appender.doAppend("msg");
        assertFalse("Appender must stop after an IOException during write", appender.isStarted());
    }

    /*** --------------------------------------------------------------
     *  4. UTILITY CLASSES USED IN TESTS
     * -------------------------------------------------------------- ***/

    /** Simple Encoder that returns deterministic header/footer and encodes the
     *  string event as UTF‑8 bytes. */
    static class SimpleEncoder implements Encoder<String> {
        static final byte[] HEADER = "HEADER".getBytes();
        static final byte[] FOOTER = "FOOTER".getBytes();

        @Override public byte[] headerBytes() { return HEADER; }
        @Override public byte[] footerBytes() { return FOOTER; }
        @Override public byte[] encode(String event) { return event.getBytes(); }

        // LifeCycle methods – no‑op for the test
        @Override public void start() {}
        @Override public void stop() {}
        @Override public boolean isStarted() { return true; }

        // ContextAware – no‑op for the test
        @Override public void setContext(Context context) {}
        @Override public Context getContext() { return null; }
        @Override public void addStatus(Status status) {}
        @Override public void addInfo(String msg) {}
        @Override public void addInfo(String msg, Throwable ex) {}
        @Override public void addWarn(String msg) {}
        @Override public void addWarn(String msg, Throwable ex) {}
        @Override public void addError(String msg) {}
        @Override public void addError(String msg, Throwable ex) {}
    }

    /** Simple Layout – used only for setLayout test. */
    static class SimpleLayout implements Layout<String> {
        @Override public String doLayout(String event) { return event; }
        @Override public String getFileHeader() { return null; }
        @Override public String getPresentationHeader() { return null; }
        @Override public String getPresentationFooter() { return null; }
        @Override public String getFileFooter() { return null; }
        @Override public String getContentType() { return null; }

        // LifeCycle – no‑op
        @Override public void start() {}
        @Override public void stop() {}
        @Override public boolean isStarted() { return true; }

        // ContextAware – no‑op
        @Override public void setContext(Context context) {}
        @Override public Context getContext() { return null; }
        @Override public void addStatus(Status status) {}
        @Override public void addInfo(String msg) {}
        @Override public void addInfo(String msg, Throwable ex) {}
        @Override public void addWarn(String msg) {}
        @Override public void addWarn(String msg, Throwable ex) {}
        @Override public void addError(String msg) {}
        @Override public void addError(String msg, Throwable ex) {}
    }

    /** OutputStream that records written bytes, flush calls and can be forced to
     *  throw an IOException. */
    static class TestOutputStream extends OutputStream {
        private final java.io.ByteArrayOutputStream baos = new java.io.ByteArrayOutputStream();
        private boolean closed = false;
        private final AtomicInteger flushCount = new AtomicInteger(0);
        private boolean failOnWrite = false;

        @Override public void write(int b) throws IOException {
            if (failOnWrite) throw new IOException("forced failure");
            baos.write(b);
        }

        @Override public void write(byte[] b) throws IOException {
            if (failOnWrite) throw new IOException("forced failure");
            baos.write(b);
        }

        @Override public void flush() throws IOException {
            flushCount.incrementAndGet();
        }

        @Override public void close() throws IOException {
            closed = true;
        }

        byte[] getWrittenBytes() {
            return baos.toByteArray();
        }

        byte[] getAllBytes() {
            return baos.toByteArray();
        }

        int getFlushCount() {
            return flushCount.get();
        }

        boolean isClosed() {
            return closed;
        }

        void setFailOnWrite(boolean value) {
            this.failOnWrite = value;
        }
    }

    /** Event that implements DeferredProcessingAware to verify that the appender
     *  calls prepareForDeferredProcessing(). */
    static class DeferredEvent implements DeferredProcessingAware {
        private final String payload;
        private final AtomicBoolean prepared = new AtomicBoolean(false);

        DeferredEvent(String payload) {
            this.payload = payload;
        }

        @Override public void prepareForDeferredProcessing() {
            prepared.set(true);
        }

        boolean isPrepared() {
            return prepared.get();
        }

        @Override public String toString() {
            return payload;
        }
    }

    /** Helper to concatenate two byte arrays */
    private static byte[] concat(byte[] a, byte[] b) {
        byte[] c = new byte[a.length + b.length];
        System.arraycopy(a, 0, c, 0, a.length);
        System.arraycopy(b, 0, c, a.length, b.length);
        return c;
    }
}
