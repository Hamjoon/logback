package ch.qos.logback.core.pattern;

import ch.qos.logback.core.Layout;
import ch.qos.logback.core.encoder.LayoutWrappingEncoder;
import org.junit.Test;

import static org.junit.Assert.*;

public class PatternLayoutEncoderBaseTest {

    /*** 1. Verify default state of a newly created encoder ***/
    @Test
    public void testDefaultValues() {
        PatternLayoutEncoderBase<Object> encoder = new PatternLayoutEncoderBase<>();
        // default pattern is null
        assertNull("Pattern should be null by default", encoder.getPattern());
        // default flag is false
        assertFalse("outputPatternAsHeader should be false by default", encoder.isOutputPatternAsHeader());
        // presentation header mirrors the same flag
        assertFalse("isOutputPatternAsPresentationHeader should reflect default flag", encoder.isOutputPatternAsPresentationHeader());
    }

    /*** 2. Basic getter / setter for the pattern ***/
    @Test
    public void testSetAndGetPattern() {
        PatternLayoutEncoderBase<String> encoder = new PatternLayoutEncoderBase<>();
        String expected = "%d{HH:mm:ss.SSS} %-5level %logger - %msg%n";
        encoder.setPattern(expected);
        assertEquals("Pattern getter should return the value set via setter", expected, encoder.getPattern());
    }

    /*** 3. Setting a null pattern should be handled gracefully ***/
    @Test
    public void testSetPatternNull() {
        PatternLayoutEncoderBase<String> encoder = new PatternLayoutEncoderBase<>();
        encoder.setPattern(null);
        assertNull("Pattern should be null after setting null", encoder.getPattern());
    }

    /*** 4. Toggle outputPatternAsHeader flag ***/
    @Test
    public void testSetAndIsOutputPatternAsHeader() {
        PatternLayoutEncoderBase<String> encoder = new PatternLayoutEncoderBase<>();

        encoder.setOutputPatternAsHeader(true);
        assertTrue("Flag should be true after setting true", encoder.isOutputPatternAsHeader());

        encoder.setOutputPatternAsHeader(false);
        assertFalse("Flag should be false after setting false", encoder.isOutputPatternAsHeader());
    }

    /*** 5. Presentation header flag mirrors outputPatternAsHeader ***/
    @Test
    public void testIsOutputPatternAsPresentationHeaderReflectsFlag() {
        PatternLayoutEncoderBase<String> encoder = new PatternLayoutEncoderBase<>();

        encoder.setOutputPatternAsHeader(true);
        assertTrue("Presentation header flag should be true when outputPatternAsHeader is true",
                encoder.isOutputPatternAsPresentationHeader());

        encoder.setOutputPatternAsHeader(false);
        assertFalse("Presentation header flag should be false when outputPatternAsHeader is false",
                encoder.isOutputPatternAsPresentationHeader());
    }

    /*** 6. Deprecated setter should change the same underlying flag ***/
    @Test
    public void testDeprecatedSetOutputPatternAsPresentationHeader() {
        PatternLayoutEncoderBase<String> encoder = new PatternLayoutEncoderBase<>();

        // set via deprecated method
        encoder.setOutputPatternAsPresentationHeader(true);
        assertTrue("Deprecated setter should set outputPatternAsHeader to true",
                encoder.isOutputPatternAsHeader());
        assertTrue("Deprecated setter should also affect presentation header view",
                encoder.isOutputPatternAsPresentationHeader());

        // reset via deprecated method
        encoder.setOutputPatternAsPresentationHeader(false);
        assertFalse("Deprecated setter should set outputPatternAsHeader to false",
                encoder.isOutputPatternAsHeader());
        assertFalse("Deprecated setter should also affect presentation header view",
                encoder.isOutputPatternAsPresentationHeader());
    }

    /*** 7. setLayout must always throw UnsupportedOperationException ***/
    @Test(expected = UnsupportedOperationException.class)
    public void testSetLayoutThrowsException() {
        PatternLayoutEncoderBase<String> encoder = new PatternLayoutEncoderBase<>();

        // Create a minimal Layout implementation required for the call
        Layout<String> dummyLayout = new Layout<String>() {
            @Override public String doLayout(String event) { return null; }
            @Override public String getFileHeader() { return null; }
            @Override public String getPresentationHeader() { return null; }
            @Override public String getPresentationFooter() { return null; }
            @Override public String getFileFooter() { return null; }
            @Override public String getContentType() { return null; }
            @Override public void setContext(ch.qos.logback.core.Context context) {}
            @Override public ch.qos.logback.core.Context getContext() { return null; }
            @Override public void addStatus(ch.qos.logback.core.status.Status status) {}
            @Override public void addInfo(String msg) {}
            @Override public void addInfo(String msg, Throwable ex) {}
            @Override public void addWarn(String msg) {}
            @Override public void addWarn(String msg, Throwable ex) {}
            @Override public void addError(String msg) {}
            @Override public void addError(String msg, Throwable ex) {}
            @Override public void start() {}
            @Override public void stop() {}
            @Override public boolean isStarted() { return false; }
        };

        // This call must throw
        encoder.setLayout(dummyLayout);
    }

    /*** 8. Verify exception message contains the class name ***/
    @Test
    public void testSetLayoutExceptionMessage() {
        PatternLayoutEncoderBase<String> encoder = new PatternLayoutEncoderBase<>();

        Layout<String> dummyLayout = new Layout<String>() {
            @Override public String doLayout(String event) { return null; }
            @Override public String getFileHeader() { return null; }
            @Override public String getPresentationHeader() { return null; }
            @Override public String getPresentationFooter() { return null; }
            @Override public String getFileFooter() { return null; }
            @Override public String getContentType() { return null; }
            @Override public void setContext(ch.qos.logback.core.Context context) {}
            @Override public ch.qos.logback.core.Context getContext() { return null; }
            @Override public void addStatus(ch.qos.logback.core.status.Status status) {}
            @Override public void addInfo(String msg) {}
            @Override public void addInfo(String msg, Throwable ex) {}
            @Override public void addWarn(String msg) {}
            @Override public void addWarn(String msg, Throwable ex) {}
            @Override public void addError(String msg) {}
            @Override public void addError(String msg, Throwable ex) {}
            @Override public void start() {}
            @Override public void stop() {}
            @Override public boolean isStarted() { return false; }
        };

        try {
            encoder.setLayout(dummyLayout);
            fail("Expected UnsupportedOperationException to be thrown");
        } catch (UnsupportedOperationException ex) {
            assertTrue("Exception message should contain the class name",
                    ex.getMessage().contains(PatternLayoutEncoderBase.class.getName()));
        }
    }
}
