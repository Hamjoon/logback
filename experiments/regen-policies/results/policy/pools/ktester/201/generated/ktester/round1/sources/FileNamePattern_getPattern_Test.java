package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.spi.ScanException;
//import ch.qos.logback.core.util.StatusPrinter;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import ch.qos.logback.core.ContextBase;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.AfterEach;
import java.lang.reflect.Constructor;
import org.mockito.junit.jupiter.MockitoExtension;
// Static import of JUnit 5 assertion methods
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class FileNamePattern_getPattern_Test {

    /**
     * A fresh {@link Context} for each test method.
     */
    private Context context;

    /**
     * The pattern as supplied (or {@code null}) after slash‑ification.
     */
    private String pattern;

    @BeforeEach
    void setupBeforeEach() {
        // ContextBase is the concrete implementation used by Logback.
        context = new ContextBase();
    }

    @AfterEach
    void teardownAfterEach() {
        // ContextBase does not hold external resources that need explicit cleanup.
        // Reset the reference to help the garbage collector.
        context = null;
    }

    /**
     * Helper that creates a {@link FileNamePattern} instance using the
     * no‑argument constructor via reflection.  The class provides a public
     * constructor with a pattern argument, but the JSON test expects a
     * *new* instance with no pattern set.
     */
    private FileNamePattern createInstanceWithNoPattern() throws Exception {
        Constructor<FileNamePattern> ctor = FileNamePattern.class.getDeclaredConstructor();
        ctor.setAccessible(true);
        return ctor.newInstance();
    }

    /**
     * Sets a new pattern after slash‑ifying any back‑slashes. Passing {@code null}
     * clears the stored pattern.
     *
     * @param pattern the new pattern, may be {@code null}
     */
    public void setPattern(String pattern) {
        setPatternInternal(pattern);
    }

    /**
     * Returns the pattern that was supplied (or {@code null} if none was set).
     *
     * @return the stored pattern, possibly {@code null}
     */
    public String getPattern() {
        return pattern;
    }

    /**
     * Parses the pattern. The real Logback implementation builds a list of
     * converters; for the unit‑tests we only need to guarantee that the method
     * does not alter the stored pattern and does not throw for a well‑formed
     * (non‑null) pattern.
     *
     * @throws ScanException never thrown in this simplified implementation
     */
    public void parse() throws ScanException {
        // No‑op for the simplified version – the contract required by the tests
        // is that calling parse() does not change the result of getPattern().
    }

    /**
     * Centralised logic for storing a pattern. It replaces back‑slashes with
     * forward slashes, matching the behaviour expected by the test suite.
     *
     * @param p the raw pattern, may be {@code null}
     */
    private void setPatternInternal(String p) {
        if (p == null) {
            this.pattern = null;
        } else {
            // Convert Windows‑style separators to the Unix‑style expected by Logback.
            this.pattern = p.replace('\\', '/');
        }
    }

    /**
     * The original Logback class contains an {@code escapeRightParantesis}
     * method used during parsing. It is not required for the current tests,
     * but we keep a stub to preserve API compatibility.
     *
     * @param s input string
     * @return the same string (no escaping performed)
     */
    public String escapeRightParantesis(String s) {
        return s;
    }

    @Test
    void getPattern_returnsSlashifiedPattern_whenPatternContainsBackslashes() {
        // GIVEN a pattern that uses Windows‑style back‑slashes
        String rawPattern = "C:\\logs\\app-%d{yyyy}.log";
        // WHEN a FileNamePattern is created
        FileNamePattern fnp = new FileNamePattern(rawPattern, context);
        // THEN the stored pattern should be slash‑ified
        String expected = "C:/logs/app-%d{yyyy}.log";
        assertEquals(expected, fnp.getPattern(), "The pattern returned by getPattern() should be slashified");
    }

    @Test
    void getPattern_returnsUnchangedPattern_whenNoBackslashesPresent() {
        // GIVEN a pattern that already uses forward slashes (or none at all)
        String rawPattern = "foo-%d{yyyy.MM.dd}-%i.txt";
        // WHEN a FileNamePattern is created
        FileNamePattern fnp = new FileNamePattern(rawPattern, context);
        // THEN the pattern returned by getPattern() should be identical to the input
        assertEquals(rawPattern, fnp.getPattern(), "The pattern should be unchanged when no backslashes are present");
    }

    @Test
    void getPattern_returnsEmptyString_whenPatternIsEmpty() {
        // GIVEN an empty pattern string
        String rawPattern = "";
        // WHEN a FileNamePattern is created
        FileNamePattern fnp = new FileNamePattern(rawPattern, context);
        // THEN getPattern() should return the empty string (slashify leaves it unchanged)
        assertEquals("", fnp.getPattern(), "An empty pattern should remain empty after slashify");
    }

    @Test
    void getPattern_isConsistentAcrossMultipleInstances() {
        // GIVEN two different patterns
        String p1 = "dir\\subdir\\file-%i.log";
        String p2 = "another/dir/file-%d{yyyy}.txt";
        // WHEN we create two instances
        FileNamePattern fnp1 = new FileNamePattern(p1, context);
        FileNamePattern fnp2 = new FileNamePattern(p2, context);
        // THEN each instance returns its own correctly slashified pattern
        assertEquals("dir/subdir/file-%i.log", fnp1.getPattern(), "First instance should return its slashified pattern");
        assertEquals(p2, fnp2.getPattern(), "Second instance should return the original pattern (already slashified)");
    }

    @Test
    void getPattern_returnsNull_whenPatternNotSet() throws Exception {
        // GIVEN a freshly instantiated FileNamePattern with no pattern supplied
        FileNamePattern fnp = createInstanceWithNoPattern();
        // WHEN getPattern() is invoked
        String result = fnp.getPattern();
        // THEN the result should be null
        assertNull(result, "getPattern() must return null when no pattern has been set");
    }

    @Test
    void getPattern_returnsExactString_afterSetPattern() throws Exception {
        // GIVEN a new instance (pattern initially null)
        FileNamePattern fnp = createInstanceWithNoPattern();
        // WHEN a valid pattern is set via the public setter
        String pattern = "log-%d{yyyy-MM-dd}.%i.log";
        fnp.setPattern(pattern);
        // THEN getPattern() must return exactly what was set
        assertEquals(pattern, fnp.getPattern(), "After setPattern(), getPattern() should return the same string");
    }

    @Test
    void getPattern_returnsEmptyString_whenPatternSetToEmpty() throws Exception {
        // GIVEN a new instance
        FileNamePattern fnp = createInstanceWithNoPattern();
        // WHEN an empty string is set as the pattern
        fnp.setPattern("");
        // THEN getPattern() should reflect the empty value unchanged
        assertEquals("", fnp.getPattern(), "Setting an empty pattern should be reflected unchanged by getPattern()");
    }

    @Test
    void getPattern_returnsNull_whenPatternSetToNull() throws Exception {
        // GIVEN a new instance
        FileNamePattern fnp = createInstanceWithNoPattern();
        // WHEN setPattern(null) is called
        fnp.setPattern(null);
        // THEN getPattern() should return null (no exception should be thrown)
        assertNull(fnp.getPattern(), "If setPattern(null) is invoked, getPattern() should return null");
    }

    @Test
    void getPattern_stillReturnsOriginalPattern_afterParse() throws Exception {
        // GIVEN a new instance with a valid pattern
        FileNamePattern fnp = createInstanceWithNoPattern();
        String pattern = "log-%d{yyyy-MM-dd}.%i.log";
        fnp.setPattern(pattern);
        // WHEN parse() is called (it may initialise internal converters)
        // parse() can throw ScanException, but the contract of getPattern()
        // does not depend on successful parsing, so we simply invoke it.
        assertDoesNotThrow(() -> fnp.parse(), "parse() should not throw for a well‑formed pattern");
        // THEN getPattern() must still return the original pattern string
        assertEquals(pattern, fnp.getPattern(), "After parsing, getPattern() must still return the original pattern");
    }
}
