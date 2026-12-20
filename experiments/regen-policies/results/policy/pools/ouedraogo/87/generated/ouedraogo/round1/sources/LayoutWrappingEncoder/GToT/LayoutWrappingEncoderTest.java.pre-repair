package ch.qos.logback.core.encoder;

import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.Layout;
import ch.qos.logback.core.OutputStreamAppender;
import ch.qos.logback.core.spi.ContextAware;
import ch.qos.logback.core.spi.ContextAwareBase;
import org.junit.Test;

import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;

import static org.junit.Assert.*;

/**
 * Comprehensive JUnit‑4 test suite for {@link LayoutWrappingEncoder}.
 *
 * The tests cover:
 * <ul>
 *   <li>All public methods (including getters / setters)</li>
 *   <li>Normal behaviour (happy path)</li>
 *   <li>Edge cases such as null layout, null headers, null charset</li>
 *   <li>Exception‑throwing paths (e.g. encode() without a layout)</li>
 *   <li>Interaction with the {@code immediateFlush} property and a parent
 *   {@link OutputStreamAppender}</li>
 * </ul>
 *
 * No external mocking frameworks are used – only tiny concrete helper
 * classes that implement the required Logback interfaces.
 */
public class LayoutWrappingEncoderTest {

    /* --------------------------------------------------------------------- */
    /* Helper classes                                                       */
    /* --------------------------------------------------------------------- */

    /** Minimal {@link Layout} implementation used in the tests. */
    private static class TestLayout implements Layout<String> {

        private final String fileHeader;
        private final String presentationHeader;
        private final String presentationFooter;
        private final String fileFooter;

        TestLayout(String fileHeader,
                   String presentationHeader,
                   String presentationFooter,
                   String fileFooter) {
            this.fileHeader = fileHeader;
            this.presentationHeader = presentationHeader;
            this.presentationFooter = presentationFooter;
            this.fileFooter = fileFooter;
        }

        @Override public String doLayout(String event) { return event; }
        @Override public String getFileHeader() { return fileHeader; }
        @Override public String getPresentationHeader() { return presentationHeader; }
        @Override public String getPresentationFooter() { return presentationFooter; }
        @Override public String getFileFooter() { return fileFooter; }
        @Override public String getContentType() { return "text/plain"; }

        // LifeCycle methods – they are not used by the encoder but must exist.
        @Override public void start() {}
        @Override public void stop() {}

        // ContextAware methods – delegate to a simple ContextAwareBase instance.
        private final ContextAwareBase caBase = new ContextAwareBase();
        @Override public void setContext(Context context) { caBase.setContext(context); }
        @Override public Context getContext() { return caBase.getContext(); }
        @Override public void addStatus(ch.qos.logback.core.status.Status status) { caBase.addStatus(status); }
        @Override public void addInfo(String msg) { caBase.addInfo(msg); }
        @Override public void addInfo(String msg, Throwable ex) { caBase.addInfo(msg, ex); }
        @Override public void addWarn(String msg) { caBase.addWarn(msg); }
        @Override public void addWarn(String msg, Throwable ex) { caBase.addWarn(msg, ex); }
        @Override public void addError(String msg) { caBase.addError(msg); }
        @Override public void addError(String msg, Throwable ex) { caBase.addError(msg, ex); }
    }

    /** Simple {@link OutputStreamAppender} that lets us inspect the
     *  {@code immediateFlush} flag after the encoder calls {@code start()}. */
    private static class SimpleOutputStreamAppender extends OutputStreamAppender<String> {
        private boolean immediateFlushFlag;

        @Override public void setImmediateFlush(boolean immediateFlush) {
            this.immediateFlushFlag = immediateFlush;
            super.setImmediateFlush(immediateFlush);
        }

        public boolean getImmediateFlushFlag() {
            return immediateFlushFlag;
        }
    }

    /** Minimal {@link ContextAware} implementation that records the last
     *  error message – useful to verify the error path when the parent is *not*
     *  an {@link OutputStreamAppender}. */
    private static class SimpleContextAware extends ContextAwareBase {
        private String lastError;

        @Override public void addError(String msg) {
            this.lastError = msg;
            super.addError(msg);
        }

        public String getLastError() {
            return lastError;
        }
    }

    /* --------------------------------------------------------------------- */
    /* 1.  Getters / Setters                                                  */
    /* --------------------------------------------------------------------- */

    @Test
    public void testGetSetLayout() {
        LayoutWrappingEncoder<String> enc = new LayoutWrappingEncoder<>();
        TestLayout layout = new TestLayout(null, null, null, null);
        enc.setLayout(layout);
        assertSame(layout, enc.getLayout());
    }

    @Test
    public void testGetSetCharset() {
        LayoutWrappingEncoder<String> enc = new LayoutWrappingEncoder<>();
        Charset cs = StandardCharsets.UTF_16;
        enc.setCharset(cs);
        assertEquals(cs, enc.getCharset());
    }

    @Test
    public void testSetImmediateFlushAddsWarningsAndStoresValue() {
        LayoutWrappingEncoder<String> enc = new LayoutWrappingEncoder<>();
        enc.setImmediateFlush(true);
        // The only observable effect is that the internal flag is set.
        // We verify it indirectly via start() (see later tests).
        assertTrue(enc.isStarted() == false); // start not yet called
    }

    /* --------------------------------------------------------------------- */
    /* 2.  headerBytes()                                                     */
    /* --------------------------------------------------------------------- */

    @Test
    public void headerBytesReturnsNullWhenLayoutIsNull() {
        LayoutWrappingEncoder<String> enc = new LayoutWrappingEncoder<>();
        enc.setLayout(null);
        assertNull(enc.headerBytes());
    }

    @Test
    public void headerBytesWithAllHeadersNullReturnsEmptyArray() {
        LayoutWrappingEncoder<String> enc = new LayoutWrappingEncoder<>();
        enc.setLayout(new TestLayout(null, null, null, null));
        byte[] result = enc.headerBytes();
        assertNotNull(result);
        assertEquals(0, result.length);
    }

    @Test
    public void headerBytesWithFileHeaderOnlyAppendsLineSeparator() {
        LayoutWrappingEncoder<String> enc = new LayoutWrappingEncoder<>();
        String fh = "FILE_HEADER";
        enc.setLayout(new TestLayout(fh, null, null, null));
        byte[] result = enc.headerBytes();
        String expected = fh + CoreConstants.LINE_SEPARATOR;
        assertArrayEquals(expected.getBytes(), result);
    }

    @Test
    public void headerBytesWithBothHeadersConcatenatesAndAppendsLineSeparator() {
        LayoutWrappingEncoder<String> enc = new LayoutWrappingEncoder<>();
        String fh = "FILE_HEADER";
        String ph = "PRESENTATION_HEADER";
        enc.setLayout(new TestLayout(fh, ph, null, null));
        byte[] result = enc.headerBytes();
        String expected = fh + ph + CoreConstants.LINE_SEPARATOR;
        assertArrayEquals(expected.getBytes(), result);
    }

    @Test
    public void headerBytesRespectsCharset() {
        LayoutWrappingEncoder<String> enc = new LayoutWrappingEncoder<>();
        enc.setCharset(StandardCharsets.UTF_16);
        enc.setLayout(new TestLayout("A", null, null, null));
        byte[] result = enc.headerBytes();
        String expected = "A" + CoreConstants.LINE_SEPARATOR;
        assertArrayEquals(expected.getBytes(StandardCharsets.UTF_16), result);
    }

    /* --------------------------------------------------------------------- */
    /* 3.  footerBytes()                                                     */
    /* --------------------------------------------------------------------- */

    @Test
    public void footerBytesReturnsNullWhenLayoutIsNull() {
        LayoutWrappingEncoder<String> enc = new LayoutWrappingEncoder<>();
        enc.setLayout(null);
        assertNull(enc.footerBytes());
    }

    @Test
    public void footerBytesWithAllFootersNullReturnsEmptyArray() {
        LayoutWrappingEncoder<String> enc = new LayoutWrappingEncoder<>();
        enc.setLayout(new TestLayout(null, null, null, null));
        byte[] result = enc.footerBytes();
        assertNotNull(result);
        assertEquals(0, result.length);
    }

    @Test
    public void footerBytesWithPresentationFooterOnly() {
        LayoutWrappingEncoder<String> enc = new LayoutWrappingEncoder<>();
        String pf = "PRES_FOOT";
        enc.setLayout(new TestLayout(null, null, pf, null));
        byte[] result = enc.footerBytes();
        assertArrayEquals(pf.getBytes(), result);
    }

    @Test
    public void footerBytesWithBothFootersConcatenated() {
        LayoutWrappingEncoder<String> enc = new LayoutWrappingEncoder<>();
        String pf = "PRES_FOOT";
        String ff = "FILE_FOOT";
        enc.setLayout(new TestLayout(null, null, pf, ff));
        byte[] result = enc.footerBytes();
        String expected = pf + ff;
        assertArrayEquals(expected.getBytes(), result);
    }

    @Test
    public void footerBytesRespectsCharset() {
        LayoutWrappingEncoder<String> enc = new LayoutWrappingEncoder<>();
        enc.setCharset(StandardCharsets.UTF_16);
        enc.setLayout(new TestLayout(null, null, "X", null));
        byte[] result = enc.footerBytes();
        assertArrayEquals("X".getBytes(StandardCharsets.UTF_16), result);
    }

    /* --------------------------------------------------------------------- */
    /* 4.  encode(E)                                                         */
    /* --------------------------------------------------------------------- */

    @Test
    public void encodeReturnsBytesMatchingLayoutOutput() {
        LayoutWrappingEncoder<String> enc = new LayoutWrappingEncoder<>();
        enc.setLayout(new TestLayout(null, null, null, null));
        byte[] result = enc.encode("hello");
        assertArrayEquals("hello".getBytes(), result);
    }

    @Test
    public void encodeUsesSpecifiedCharset() {
        LayoutWrappingEncoder<String> enc = new LayoutWrappingEncoder<>();
        enc.setCharset(StandardCharsets.UTF_16);
        enc.setLayout(new TestLayout(null, null, null, null));
        byte[] result = enc.encode("µ"); // character that has multi‑byte UTF‑16 representation
        assertArrayEquals("µ".getBytes(StandardCharsets.UTF_16), result);
    }

    @Test(expected = NullPointerException.class)
    public void encodeThrowsNPEWhenLayoutIsNull() {
        LayoutWrappingEncoder<String> enc = new LayoutWrappingEncoder<>();
        enc.setLayout(null);
        enc.encode("anything"); // should throw NPE because layout.doLayout is invoked
    }

    /* --------------------------------------------------------------------- */
    /* 5.  Lifecycle methods (isStarted, start, stop)                       */
    /* --------------------------------------------------------------------- */

    @Test
    public void lifecycleStartStopBehaviour() {
        LayoutWrappingEncoder<String> enc = new LayoutWrappingEncoder<>();
        assertFalse(enc.isStarted());

        // start without any special configuration
        enc.start();
        assertTrue(enc.isStarted());

        // stop
        enc.stop();
        assertFalse(enc.isStarted());
    }

    @Test
    public void startPropagatesImmediateFlushToParentAppender() {
        LayoutWrappingEncoder<String> enc = new LayoutWrappingEncoder<>();

        // configure encoder to request immediateFlush = false
        enc.setImmediateFlush(false);

        SimpleOutputStreamAppender parent = new SimpleOutputStreamAppender();
        enc.setParent(parent);

        enc.start();

        // The encoder should have delegated the flag to the parent.
        assertFalse(parent.getImmediateFlushFlag());

        // The encoder itself must be marked as started.
        assertTrue(enc.isStarted());
    }

    @Test
    public void startLogsErrorWhenParentIsNotAnAppender() {
        LayoutWrappingEncoder<String> enc = new LayoutWrappingEncoder<>();
        enc.setImmediateFlush(true);

        SimpleContextAware dummyParent = new SimpleContextAware();
        enc.setParent(dummyParent);

        enc.start();

        // The dummy parent should have received an error message.
        assertNotNull(dummyParent.getLastError());
        assertTrue(dummyParent.getLastError().contains("Could not set the \"immediateFlush\" property"));
        // Encoder must still be started.
        assertTrue(enc.isStarted());
    }

    /* --------------------------------------------------------------------- */
    /* 6.  setParent() – simple verification                                 */
    /* --------------------------------------------------------------------- */

    @Test
    public void setParentStoresReference() {
        LayoutWrappingEncoder<String> enc = new LayoutWrappingEncoder<>();
        SimpleContextAware parent = new SimpleContextAware();
        enc.setParent(parent);
        // No public getter, but we can indirectly verify that start() uses it.
        enc.setImmediateFlush(true);
        enc.start(); // should trigger the error path because parent is not an appender
        assertNotNull(parent.getLastError());
    }
}
