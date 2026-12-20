package ch.qos.logback.core.pattern;

import ch.qos.logback.core.Layout;
import ch.qos.logback.core.encoder.LayoutWrappingEncoder;
import org.junit.Test;

import static org.junit.Assert.*;

public class PatternLayoutEncoderBaseTest {

    /**
     * Verify the default state of a freshly created encoder.
     */
    @Test
    public void testDefaults() {
        PatternLayoutEncoderBase<Object> encoder = new PatternLayoutEncoderBase<>();
        assertNull("Pattern should be null by default", encoder.getPattern());
        assertFalse("outputPatternAsHeader should be false by default", encoder.isOutputPatternAsHeader());
        assertFalse("outputPatternAsPresentationHeader should mirror outputPatternAsHeader", encoder.isOutputPatternAsPresentationHeader());
    }

    /**
     * Setting and getting the pattern string.
     */
    @Test
    public void testPatternGetterSetter() {
        PatternLayoutEncoderBase<Object> encoder = new PatternLayoutEncoderBase<>();

        encoder.setPattern("%d{HH:mm:ss.SSS} [%thread] %-5level %logger - %msg%n");
        assertEquals("%d{HH:mm:ss.SSS} [%thread] %-5level %logger - %msg%n", encoder.getPattern());

        // also verify that setting to null works
        encoder.setPattern(null);
        assertNull(encoder.getPattern());

        // and an empty string
        encoder.setPattern("");
        assertEquals("", encoder.getPattern());
    }

    /**
     * Verify the boolean flag for outputPatternAsHeader works as expected.
     */
    @Test
    public void testOutputPatternAsHeaderFlag() {
        PatternLayoutEncoderBase<Object> encoder = new PatternLayoutEncoderBase<>();

        encoder.setOutputPatternAsHeader(true);
        assertTrue(encoder.isOutputPatternAsHeader());
        // the presentation‑header view mirrors the same field
        assertTrue(encoder.isOutputPatternAsPresentationHeader());

        encoder.setOutputPatternAsHeader(false);
        assertFalse(encoder.isOutputPatternAsHeader());
        assertFalse(encoder.isOutputPatternAsPresentationHeader());
    }

    /**
     * The deprecated setter should set the same internal field.
     * The method also logs a warning, but we only verify the state change here.
     */
    @Test
    public void testDeprecatedPresentationHeaderSetter() {
        PatternLayoutEncoderBase<Object> encoder = new PatternLayoutEncoderBase<>();

        // set true via the deprecated method
        encoder.setOutputPatternAsPresentationHeader(true);
        assertTrue("Deprecated setter must enable the flag", encoder.isOutputPatternAsHeader());
        assertTrue(encoder.isOutputPatternAsPresentationHeader());

        // set false via the deprecated method
        encoder.setOutputPatternAsPresentationHeader(false);
        assertFalse("Deprecated setter must disable the flag", encoder.isOutputPatternAsHeader());
        assertFalse(encoder.isOutputPatternAsPresentationHeader());
    }

    /**
     * The overridden {@code setLayout} method must throw an
     * {@link UnsupportedOperationException} with a message that contains the
     * concrete class name.
     */
    @Test
    public void testSetLayoutThrows() {
        PatternLayoutEncoderBase<Object> encoder = new PatternLayoutEncoderBase<>();

        Layout<Object> dummyLayout = new Layout<Object>() {
            @Override public String doLayout(Object event) { return null; }
            @Override public String getFileHeader() { return null; }
            @Override public String getPresentationHeader() { return null; }
            @Override public String getPresentationFooter() { return null; }
            @Override public String getFileFooter() { return null; }
            @Override public String getContentType() { return null; }
            @Override public void start() {}
            @Override public void stop() {}
            @Override public boolean isStarted() { return false; }
            @Override public void setContext(ch.qos.logback.core.Context context) {}
            @Override public ch.qos.logback.core.Context getContext() { return null; }
            @Override public void addStatus(ch.qos.logback.core.status.Status status) {}
            @Override public void addInfo(String msg) {}
            @Override public void addInfo(String msg, Throwable ex) {}
            @Override public void addWarn(String msg) {}
            @Override public void addWarn(String msg, Throwable ex) {}
            @Override public void addError(String msg) {}
            @Override public void addError(String msg, Throwable ex) {}
        };

        try {
            encoder.setLayout(dummyLayout);
            fail("Expected UnsupportedOperationException when calling setLayout");
        } catch (UnsupportedOperationException uoe) {
            String expectedFragment = "one cannot set the layout of " + PatternLayoutEncoderBase.class.getName();
            assertTrue("Exception message should contain the class name",
                    uoe.getMessage().contains(expectedFragment));
        }

        // also verify that passing null yields the same exception type/message
        try {
            encoder.setLayout(null);
            fail("Expected UnsupportedOperationException when calling setLayout with null");
        } catch (UnsupportedOperationException uoe) {
            String expectedFragment = "one cannot set the layout of " + PatternLayoutEncoderBase.class.getName();
            assertTrue(uoe.getMessage().contains(expectedFragment));
        }
    }
}
