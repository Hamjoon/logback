package ch.qos.logback.core.pattern;

import ch.qos.logback.core.Layout;
//import ch.qos.logback.core.util.StatusPrinter;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.params.provider.ValueSource;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.AfterEach;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class PatternLayoutEncoderBase_setOutputPatternAsHeader_Test {

    /**
     * A mock {@link Layout} required by {@link LayoutWrappingEncoder}.
     */
    @Mock
    private Layout<String> mockLayout;

    /**
     * Instance of the class under test.
     */
    private PatternLayoutEncoderBase<String> encoder;

    /**
     * Flag indicating whether the pattern string should be emitted as a header.
     */
    private boolean outputPatternAsHeader = false;

    @BeforeEach
    void setupBeforeEach() {
        // Create a concrete instance of the abstract base class using an anonymous subclass.
        // Override {@code setLayout} so that a test can inject a mock layout.
        encoder = new PatternLayoutEncoderBase<String>() {

            @Override
            public void setLayout(Layout<String> layout) {
                // Directly assign to the protected field defined in LayoutWrappingEncoder.
                // This bypasses the original implementation that throws an exception.
                this.layout = layout;
            }
        };
        // Inject the mocked layout required by LayoutWrappingEncoder.
        encoder.setLayout(mockLayout);
    }

    @AfterEach
    void teardownAfterEach() {
        encoder = null;
    }

    /**
     * Set the flag that determines whether the pattern string is printed as a
     * header in the output.
     *
     * @param outputPatternAsHeader the new flag value
     */
    public void setOutputPatternAsHeader(boolean outputPatternAsHeader) {
        this.outputPatternAsHeader = outputPatternAsHeader;
    }

    /**
     * Return the current value of the {@code outputPatternAsHeader} flag.
     *
     * @return {@code true} if the pattern string will be emitted as a header,
     *         {@code false} otherwise
     */
    public boolean isOutputPatternAsHeader() {
        return outputPatternAsHeader;
    }

    @Test
    void defaultOutputPatternAsHeaderIsFalse() {
        boolean actual = encoder.isOutputPatternAsHeader();
        assertFalse(actual, "outputPatternAsHeader should be false by default");
    }

    @Test
    void setOutputPatternAsHeaderTrue() {
        encoder.setOutputPatternAsHeader(true);
        assertTrue(encoder.isOutputPatternAsHeader(), "outputPatternAsHeader should be true after calling setOutputPatternAsHeader(true)");
    }

    @Test
    void setOutputPatternAsHeaderFalse() {
        // Enable first to ensure a state change.
        encoder.setOutputPatternAsHeader(true);
        assertTrue(encoder.isOutputPatternAsHeader(), "Pre‑condition failed: flag should be true before resetting to false");
        // Disable.
        encoder.setOutputPatternAsHeader(false);
        assertFalse(encoder.isOutputPatternAsHeader(), "outputPatternAsHeader should be false after calling setOutputPatternAsHeader(false)");
    }

    /**
     * Parameterized test that checks the setter/getter contract for both {@code true}
     * and {@code false} values.
     *
     * @param flag the value passed to {@link PatternLayoutEncoderBase#setOutputPatternAsHeader(boolean)}
     */
    @ParameterizedTest(name = "setOutputPatternAsHeader({0}) → isOutputPatternAsHeader() == {0}")
    @ValueSource(booleans = { true, false })
    void setOutputPatternAsHeaderReflectsGetter(boolean flag) {
        encoder.setOutputPatternAsHeader(flag);
        assertEquals(flag, encoder.isOutputPatternAsHeader(), () -> "outputPatternAsHeader should be " + flag + " after calling setOutputPatternAsHeader(" + flag + ")");
    }

    /**
     * Additional sanity check that toggling the flag works as expected:
     * first set to {@code true}, then to {@code false}.
     */
    @Test
    void toggleOutputPatternAsHeader() {
        encoder.setOutputPatternAsHeader(true);
        assertTrue(encoder.isOutputPatternAsHeader(), "Pre‑condition failed: flag should be true after first call");
        encoder.setOutputPatternAsHeader(false);
        assertFalse(encoder.isOutputPatternAsHeader(), "outputPatternAsHeader should be false after calling setOutputPatternAsHeader(false)");
    }
}
