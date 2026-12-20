package ch.qos.logback.core.pattern;

import ch.qos.logback.core.Layout;
import ch.qos.logback.core.encoder.LayoutWrappingEncoder;
import org.junit.Test;
import static org.junit.Assert.*;

public class PatternLayoutEncoderBaseTest {

    /**
     * Helper method to create a fresh encoder instance for each test.
     */
    private PatternLayoutEncoderBase<String> createEncoder() {
        return new PatternLayoutEncoderBase<>();
    }

    /*** Tests for getPattern / setPattern ***/

    @Test
    public void testSetAndGetPattern_NormalString() {
        PatternLayoutEncoderBase<String> encoder = createEncoder();
        String pattern = "%d{HH:mm:ss.SSS} [%thread] %-5level %logger - %msg%n";
        encoder.setPattern(pattern);
        assertEquals("Pattern should be returned unchanged", pattern, encoder.getPattern());
    }

    @Test
    public void testSetAndGetPattern_EmptyString() {
        PatternLayoutEncoderBase<String> encoder = createEncoder();
        encoder.setPattern("");
        assertEquals("Empty pattern should be returned as empty string", "", encoder.getPattern());
    }

    @Test
    public void testSetAndGetPattern_Null() {
        PatternLayoutEncoderBase<String> encoder = createEncoder();
        encoder.setPattern(null);
        assertNull("Pattern should be null after setting null", encoder.getPattern());
    }

    /*** Tests for isOutputPatternAsHeader / setOutputPatternAsHeader ***/

    @Test
    public void testDefaultOutputPatternAsHeader() {
        PatternLayoutEncoderBase<String> encoder = createEncoder();
        assertFalse("Default outputPatternAsHeader should be false", encoder.isOutputPatternAsHeader());
    }

    @Test
    public void testSetOutputPatternAsHeader_True() {
        PatternLayoutEncoderBase<String> encoder = createEncoder();
        encoder.setOutputPatternAsHeader(true);
        assertTrue("outputPatternAsHeader should be true after setting true", encoder.isOutputPatternAsHeader());
    }

    @Test
    public void testSetOutputPatternAsHeader_False() {
        PatternLayoutEncoderBase<String> encoder = createEncoder();
        encoder.setOutputPatternAsHeader(true); // change first
        encoder.setOutputPatternAsHeader(false);
        assertFalse("outputPatternAsHeader should be false after setting false", encoder.isOutputPatternAsHeader());
    }

    /*** Tests for isOutputPatternAsPresentationHeader (alias) ***/

    @Test
    public void testIsOutputPatternAsPresentationHeader_ReflectsFlag() {
        PatternLayoutEncoderBase<String> encoder = createEncoder();
        encoder.setOutputPatternAsHeader(true);
        assertTrue("Presentation header flag should reflect outputPatternAsHeader true", encoder.isOutputPatternAsPresentationHeader());

        encoder.setOutputPatternAsHeader(false);
        assertFalse("Presentation header flag should reflect outputPatternAsHeader false", encoder.isOutputPatternAsPresentationHeader());
    }

    /*** Tests for deprecated setOutputPatternAsPresentationHeader ***/

    @Test
    public void testDeprecatedSetOutputPatternAsPresentationHeader_SetsFlag() {
        PatternLayoutEncoderBase<String> encoder = createEncoder();
        // call deprecated method with true
        encoder.setOutputPatternAsPresentationHeader(true);
        assertTrue("Deprecated setter should set outputPatternAsHeader to true", encoder.isOutputPatternAsHeader());

        // call deprecated method with false
        encoder.setOutputPatternAsPresentationHeader(false);
        assertFalse("Deprecated setter should set outputPatternAsHeader to false", encoder.isOutputPatternAsHeader());
    }

    /*** Tests for setLayout – should always throw UnsupportedOperationException ***/

    @Test(expected = UnsupportedOperationException.class)
    public void testSetLayout_ThrowsException() {
        PatternLayoutEncoderBase<String> encoder = createEncoder();
        Layout<String> dummyLayout = new Layout<String>() {
            @Override public String doLayout(String event) { return null; }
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
            @Override public void addStatus(Status status) {}
            @Override public void addInfo(String msg) {}
            @Override public void addInfo(String msg, Throwable ex) {}
            @Override public void addWarn(String msg) {}
            @Override public void addWarn(String msg, Throwable ex) {}
            @Override public void addError(String msg) {}
            @Override public void addError(String msg, Throwable ex) {}
        };
        encoder.setLayout(dummyLayout); // should throw
    }

    @Test
    public void testSetLayout_ThrowsExceptionWithNull() {
        PatternLayoutEncoderBase<String> encoder = createEncoder();
        try {
            encoder.setLayout(null);
            fail("Expected UnsupportedOperationException when calling setLayout with null");
        } catch (UnsupportedOperationException e) {
            // expected – verify message contains class name
            assertTrue("Exception message should contain class name",
                    e.getMessage().contains(PatternLayoutEncoderBase.class.getName()));
        }
    }
}
