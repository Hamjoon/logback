package ch.qos.logback.core.boolex;

import ch.qos.logback.core.boolex.EvaluationException;
import ch.qos.logback.core.spi.ContextAwareBase;
import org.junit.Test;
import static org.junit.Assert.*;

public class MatcherTest {

    /** --------------------------------------------------------------------
     *  List of public methods (including inherited ones) in Matcher
     *  --------------------------------------------------------------------
     *  String getRegex()
     *  void setRegex(String regex)
     *  void start()
     *  void stop()
     *  boolean isStarted()
     *  boolean matches(String input) throws EvaluationException
     *  boolean isCanonEq()
     *  void setCanonEq(boolean canonEq)
     *  boolean isCaseSensitive()
     *  void setCaseSensitive(boolean caseSensitive)
     *  boolean isUnicodeCase()
     *  void setUnicodeCase(boolean unicodeCase)
     *  String getName()
     *  void setName(String name)
     *  --------------------------------------------------------------------
     */

    /** --------------------------- Basic getter / setter tests --------------------------- */

    @Test
    public void testSetAndGetRegex() {
        Matcher matcher = new Matcher();
        matcher.setRegex("abc.*");
        assertEquals("abc.*", matcher.getRegex());
    }

    @Test
    public void testSetAndGetName() {
        Matcher matcher = new Matcher();
        matcher.setName("myMatcher");
        assertEquals("myMatcher", matcher.getName());
    }

    @Test
    public void testCaseSensitiveFlag() {
        Matcher matcher = new Matcher();
        assertTrue(matcher.isCaseSensitive()); // default true
        matcher.setCaseSensitive(false);
        assertFalse(matcher.isCaseSensitive());
    }

    @Test
    public void testCanonEqFlag() {
        Matcher matcher = new Matcher();
        assertFalse(matcher.isCanonEq()); // default false
        matcher.setCanonEq(true);
        assertTrue(matcher.isCanonEq());
    }

    @Test
    public void testUnicodeCaseFlag() {
        Matcher matcher = new Matcher();
        assertFalse(matcher.isUnicodeCase()); // default false
        matcher.setUnicodeCase(true);
        assertTrue(matcher.isUnicodeCase());
    }

    /** --------------------------- Lifecycle tests --------------------------- */

    @Test
    public void testStartWithoutNameShouldNotStart() {
        Matcher matcher = new Matcher();
        matcher.setRegex(".*");
        // name is not set -> start must fail
        matcher.start();
        assertFalse("Matcher should not be started when name is missing", matcher.isStarted());
    }

    @Test
    public void testStartWithValidRegexAndName() {
        Matcher matcher = new Matcher();
        matcher.setName("validMatcher");
        matcher.setRegex("hello");
        matcher.start();
        assertTrue("Matcher should be started with valid name and regex", matcher.isStarted());
    }

    @Test
    public void testStopResetsStartedFlag() {
        Matcher matcher = new Matcher();
        matcher.setName("stopTest");
        matcher.setRegex(".*");
        matcher.start();
        assertTrue(matcher.isStarted());
        matcher.stop();
        assertFalse(matcher.isStarted());
    }

    @Test
    public void testStartWithInvalidRegexShouldNotStart() {
        Matcher matcher = new Matcher();
        matcher.setName("badRegex");
        matcher.setRegex("[unclosed"); // invalid regex
        matcher.start();
        assertFalse("Matcher should not be started when regex is invalid", matcher.isStarted());
    }

    /** --------------------------- matches() basic functionality --------------------------- */

    @Test
    public void testMatchesTrueWhenPatternFound() throws EvaluationException {
        Matcher matcher = new Matcher();
        matcher.setName("simpleMatch");
        matcher.setRegex("world");
        matcher.start();
        assertTrue(matcher.matches("hello world!"));
    }

    @Test
    public void testMatchesFalseWhenPatternNotFound() throws EvaluationException {
        Matcher matcher = new Matcher();
        matcher.setName("noMatch");
        matcher.setRegex("absent");
        matcher.start();
        assertFalse(matcher.matches("this string does not contain the word"));
    }

    /** --------------------------- Exception handling tests --------------------------- */

    @Test
    public void testMatchesThrowsEvaluationExceptionWhenNotStarted() {
        Matcher matcher = new Matcher();
        matcher.setRegex("anything");
        // intentionally do NOT call start()
        try {
            matcher.matches("any input");
            fail("Expected EvaluationException because matcher was not started");
        } catch (EvaluationException e) {
            assertEquals("Matcher [anything] not started", e.getMessage());
        }
    }

    @Test
    public void testMatchesWithNullInputThrowsNullPointerException() throws EvaluationException {
        Matcher matcher = new Matcher();
        matcher.setName("nullInput");
        matcher.setRegex(".*");
        matcher.start();
        try {
            matcher.matches(null);
            fail("Expected NullPointerException when input is null");
        } catch (NullPointerException npe) {
            // expected – java.util.regex.Matcher throws NPE for null input
        }
    }

    /** --------------------------- Flag‑specific behaviour tests --------------------------- */

    @Test
    public void testCaseInsensitiveMatch() throws EvaluationException {
        Matcher matcher = new Matcher();
        matcher.setName("caseInsensitive");
        matcher.setRegex("AbC");
        matcher.setCaseSensitive(false); // enable CASE_INSENSITIVE
        matcher.setRegex("AbC");
        matcher.start();
        assertTrue("Should match regardless of case", matcher.matches("aBcDeF"));
    }

    @Test
    public void testCaseSensitiveDefaultBehaviour() throws EvaluationException {
        Matcher matcher = new Matcher();
        matcher.setName("caseSensitive");
        matcher.setRegex("AbC");
        // default caseSensitive = true
        matcher.start();
        assertFalse("Default case‑sensitive should not match different case", matcher.matches("abc"));
        assertTrue(matcher.matches("AbC"));
    }

    @Test
    public void testUnicodeCaseFlagDoesNotBreakMatching() throws EvaluationException {
        Matcher matcher = new Matcher();
        matcher.setName("unicodeCase");
        matcher.setRegex("ß"); // German sharp s
        matcher.setCaseSensitive(false); // CASE_INSENSITIVE required for UNICODE_CASE to have effect
        matcher.setUnicodeCase(true);
        matcher.start();
        // In Unicode case‑insensitive mode, "ß" should match "SS" (Java's Unicode handling)
        assertTrue(matcher.matches("SS"));
    }

    @Test
    public void testCanonEqFlagDoesNotAffectSimpleMatch() throws EvaluationException {
        Matcher matcher = new Matcher();
        matcher.setName("canonEqTest");
        matcher.setRegex("e\\u0301"); // 'e' + combining acute accent
        matcher.setCanonEq(true);
        matcher.start();
        // The string with precomposed character should match when canonEq is true
        assertTrue(matcher.matches("\u00e9")); // precomposed 'é'
    }
}
