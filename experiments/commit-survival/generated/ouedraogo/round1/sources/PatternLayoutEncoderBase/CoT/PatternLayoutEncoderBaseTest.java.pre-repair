package ch.qos.logback.core.pattern;

import ch.qos.logback.core.Layout;
import ch.qos.logback.core.encoder.LayoutWrappingEncoder;
import org.junit.Test;
import static org.junit.Assert.*;

/**
 * Unit tests for {@link PatternLayoutEncoderBase}.
 *
 * The tests cover:
 * <ul>
 *   <li>Getter / setter for {@code pattern}</li>
 *   <li>Getter / setter for {@code outputPatternAsHeader}</li>
 *   <li>Deprecated {@code setOutputPatternAsPresentationHeader} behaviour</li>
 *   <li>Behaviour of {@code isOutputPatternAsPresentationHeader}</li>
 *   <li>Ensuring {@code setLayout} throws {@link UnsupportedOperationException}</li>
 *   <li>Edge‑case handling such as {@code null} and empty pattern strings</li>
 * </ul>
 *
 * The class under test is generic; the tests use {@code String} as the concrete type
 * because the generic type does not affect the behaviour of the methods being tested.
 */
public class PatternLayoutEncoderBaseTest {

    /**
     * Helper method to create a fresh instance of the class under test.
     */
    private PatternLayoutEncoderBase<String> createEncoder() {
        return new PatternLayoutEncoderBase<>();
    }

    // -----------------------------------------------------------------------
    //  Public method signatures of PatternLayoutEncoderBase
    // -----------------------------------------------------------------------
    // public String getPattern()
    // public void setPattern(String pattern)
    // public boolean isOutputPatternAsHeader()
    // public void setOutputPatternAsHeader(boolean outputPatternAsHeader)
    // public boolean isOutputPatternAsPresentationHeader()
    // public void setOutputPatternAsPresentationHeader(boolean outputPatternAsHeader)
    // public void setLayout(Layout<E> layout)   // overridden, throws UnsupportedOperationException

    // -----------------------------------------------------------------------
    //  Basic functionality tests
    // -----------------------------------------------------------------------

    @Test
    public void testPatternGetterSetter_initiallyNull() {
        PatternLayoutEncoderBase<String> encoder = createEncoder();
        assertNull("Pattern should be null before it is set", encoder.getPattern());
    }

    @Test
    public void testPatternGetterSetter_setAndGet() {
        PatternLayoutEncoderBase<String> encoder = createEncoder();
        String testPattern = "%d %-5level [%thread] %logger{0}: %msg%n";

        encoder.setPattern(testPattern);
        assertEquals("Pattern getter should return the value set via setter", testPattern, encoder.getPattern());
    }

    @Test
    public void testPatternGetterSetter_setNull() {
        PatternLayoutEncoderBase<String> encoder = createEncoder();
        encoder.setPattern(null);
        assertNull("Pattern should be null after setting null", encoder.getPattern());
    }

    @Test
    public void testPatternGetterSetter_setEmptyString() {
        PatternLayoutEncoderBase<String> encoder = createEncoder();
        encoder.setPattern("");
        assertEquals("Pattern getter should return empty string when set to empty", "", encoder.getPattern());
    }

    @Test
    public void testOutputPatternAsHeader_defaultValue() {
        PatternLayoutEncoderBase<String> encoder = createEncoder();
        assertFalse("outputPatternAsHeader should be false by default", encoder.isOutputPatternAsHeader());
    }

    @Test
    public void testSetOutputPatternAsHeader_true() {
        PatternLayoutEncoderBase<String> encoder = createEncoder();
        encoder.setOutputPatternAsHeader(true);
        assertTrue("outputPatternAsHeader should be true after setting true", encoder.isOutputPatternAsHeader());
    }

    @Test
    public void testSetOutputPatternAsHeader_false() {
        PatternLayoutEncoderBase<String> encoder = createEncoder();
        // first set to true, then back to false
        encoder.setOutputPatternAsHeader(true);
        encoder.setOutputPatternAsHeader(false);
        assertFalse("outputPatternAsHeader should be false after setting false", encoder.isOutputPatternAsHeader());
    }

    @Test
    public void testIsOutputPatternAsPresentationHeader_reflectsHeaderFlag() {
        PatternLayoutEncoderBase<String> encoder = createEncoder();

        // default false
        assertFalse("Presentation header flag should mirror outputPatternAsHeader (default false)",
                encoder.isOutputPatternAsPresentationHeader());

        // change via the non‑deprecated setter
        encoder.setOutputPatternAsHeader(true);
        assertTrue("Presentation header flag should mirror outputPatternAsHeader after setting true",
                encoder.isOutputPatternAsPresentationHeader());

        // change via deprecated setter
        encoder.setOutputPatternAsPresentationHeader(false);
        assertFalse("Presentation header flag should mirror outputPatternAsHeader after deprecated setter",
                encoder.isOutputPatternAsPresentationHeader());
    }

    @Test
    public void testSetOutputPatternAsPresentationHeader_deprecatedBehaviour() {
        PatternLayoutEncoderBase<String> encoder = createEncoder();

        // Use the deprecated method to set the flag to true
        encoder.setOutputPatternAsPresentationHeader(true);
        assertTrue("Deprecated setter should set outputPatternAsHeader to true", encoder.isOutputPatternAsHeader());

        // Use the deprecated method to set the flag to false
        encoder.setOutputPatternAsPresentationHeader(false);
        assertFalse("Deprecated setter should set outputPatternAsHeader to false", encoder.isOutputPatternAsHeader());
    }

    // -----------------------------------------------------------------------
    //  Edge‑case / exception tests
    // -----------------------------------------------------------------------

    @Test(expected = UnsupportedOperationException.class)
    public void testSetLayout_throwsUnsupportedOperationException() {
        PatternLayoutEncoderBase<String> encoder = createEncoder();

        // Minimal Layout implementation required only to satisfy the method signature.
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

        // This call must throw UnsupportedOperationException according to the implementation.
        encoder.setLayout(dummyLayout);
    }

    // -----------------------------------------------------------------------
    //  Additional sanity checks
    // -----------------------------------------------------------------------

    @Test
    public void testMultiplePatternUpdates() {
        PatternLayoutEncoderBase<String> encoder = createEncoder();

        encoder.setPattern("first");
        assertEquals("first", encoder.getPattern());

        encoder.setPattern("second");
        assertEquals("second", encoder.getPattern());

        encoder.setPattern(null);
        assertNull(encoder.getPattern());
    }

    @Test
    public void testToggleOutputPatternAsHeaderMultipleTimes() {
        PatternLayoutEncoderBase<String> encoder = createEncoder();

        // toggle a few times and verify the state each time
        encoder.setOutputPatternAsHeader(true);
        assertTrue(encoder.isOutputPatternAsHeader());

        encoder.setOutputPatternAsHeader(false);
        assertFalse(encoder.isOutputPatternAsHeader());

        encoder.setOutputPatternAsHeader(true);
        assertTrue(encoder.isOutputPatternAsHeader());

        encoder.setOutputPatternAsHeader(true); // idempotent
        assertTrue(encoder.isOutputPatternAsHeader());
    }
}
