package ch.qos.logback.core.boolex;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class Matcher_isCanonEq_Test {

    private Matcher matcher;

    @BeforeEach
    void setupBeforeEach() {
        // Initialise a fresh Matcher for every test.
        Context context = new ContextBase();
        matcher = new Matcher();
        matcher.setContext(context);
        matcher.setName("canonEqMatcher");
    }

    @AfterEach
    void teardownAfterEach() {
        // Explicitly drop the reference – helps GC in larger suites.
        matcher = null;
    }

    @Test
    void defaultCanonEqIsFalse() {
        // GIVEN a freshly created Matcher (set up in @BeforeEach)
        // WHEN we query the canonEq flag
        boolean result = matcher.isCanonEq();
        // THEN it should be false by default
        assertFalse(result, "canonEq should be false for a new Matcher");
    }

    @Test
    void setCanonEqToTrueReturnsTrue() {
        // GIVEN a Matcher with canonEq explicitly set to true
        matcher.setCanonEq(true);
        // WHEN we query the flag
        boolean result = matcher.isCanonEq();
        // THEN it should reflect the value we set
        assertTrue(result, "canonEq should be true after setCanonEq(true)");
    }

    @Test
    void setCanonEqToFalseAfterTrueReturnsFalse() {
        // GIVEN a Matcher that was first set to true and then to false
        matcher.setCanonEq(true);
        assertTrue(matcher.isCanonEq(), "Pre‑condition failed: canonEq should be true after first set");
        matcher.setCanonEq(false);
        // WHEN we query the flag again
        boolean result = matcher.isCanonEq();
        // THEN it should be false
        assertFalse(result, "canonEq should be false after setCanonEq(false)");
    }

    @Test
    void repeatedSetTrueKeepsTrue() {
        // Call setCanonEq(true) several times; the flag must stay true.
        matcher.setCanonEq(true);
        matcher.setCanonEq(true);
        matcher.setCanonEq(true);
        assertTrue(matcher.isCanonEq(), "canonEq should remain true after repeated setCanonEq(true)");
    }

    @Test
    void repeatedSetFalseKeepsFalse() {
        // Call setCanonEq(false) several times; the flag must stay false.
        matcher.setCanonEq(false);
        matcher.setCanonEq(false);
        matcher.setCanonEq(false);
        assertFalse(matcher.isCanonEq(), "canonEq should remain false after repeated setCanonEq(false)");
    }

    @Test
    void unrelatedSettersDoNotChangeDefaultCanonEq() {
        // Default canonEq is false; invoke unrelated setters and verify it stays false.
        matcher.setCaseSensitive(true);
        matcher.setUnicodeCase(true);
        matcher.setRegex(".*");
        matcher.setName("anotherName");
        assertFalse(matcher.isCanonEq(), "Unrelated setters must not change default canonEq (expected false)");
    }

    @Test
    void unrelatedSettersDoNotAffectTrueCanonEq() {
        // Set canonEq to true, then call unrelated setters; value must stay true.
        matcher.setCanonEq(true);
        matcher.setCaseSensitive(false);
        matcher.setUnicodeCase(false);
        matcher.setRegex("[a-z]+");
        matcher.setName("stillTrue");
        assertTrue(matcher.isCanonEq(), "Unrelated setters must not change canonEq when it is true");
    }

    @Test
    void startDoesNotAlterDefaultCanonEq() {
        // Default is false; after start() it must stay false.
        matcher.start();
        assertFalse(matcher.isCanonEq(), "Calling start() must not modify canonEq (expected false)");
    }

    @Test
    void startDoesNotAlterTrueCanonEq() {
        matcher.setCanonEq(true);
        matcher.start();
        assertTrue(matcher.isCanonEq(), "Calling start() must not modify canonEq when it is true");
    }

    @Test
    void stopDoesNotAlterDefaultCanonEq() {
        // Default is false; after stop() it must stay false.
        matcher.stop();
        assertFalse(matcher.isCanonEq(), "Calling stop() must not modify canonEq (expected false)");
    }

    @Test
    void stopDoesNotAlterTrueCanonEq() {
        matcher.setCanonEq(true);
        matcher.stop();
        assertTrue(matcher.isCanonEq(), "Calling stop() must not modify canonEq when it is true");
    }

    @Test
    void toggleSequenceEndsWithTrue() {
        // false -> true -> false -> true => final true
        matcher.setCanonEq(false);
        matcher.setCanonEq(true);
        matcher.setCanonEq(false);
        matcher.setCanonEq(true);
        assertTrue(matcher.isCanonEq(), "Final state after toggle sequence should be true");
    }

    @Test
    void toggleSequenceEndsWithFalse() {
        // true -> false -> true -> false => final false
        matcher.setCanonEq(true);
        matcher.setCanonEq(false);
        matcher.setCanonEq(true);
        matcher.setCanonEq(false);
        assertFalse(matcher.isCanonEq(), "Final state after toggle sequence should be false");
    }

    @Test
    void repeatedTogglesWithUnrelatedSettersEndsTrue() {
        // true, unrelated, false, unrelated, true => final true
        matcher.setCanonEq(true);
        matcher.setCaseSensitive(true);
        matcher.setUnicodeCase(true);
        matcher.setCanonEq(false);
        matcher.setCaseSensitive(false);
        matcher.setUnicodeCase(false);
        matcher.setCanonEq(true);
        assertTrue(matcher.isCanonEq(), "Final state should be true after interleaved unrelated setters");
    }

    @Test
    void repeatedTogglesWithUnrelatedSettersEndsFalse() {
        // false, unrelated, true, unrelated, false => final false
        matcher.setCanonEq(false);
        matcher.setCaseSensitive(true);
        matcher.setUnicodeCase(false);
        matcher.setCanonEq(true);
        matcher.setCaseSensitive(false);
        matcher.setUnicodeCase(true);
        matcher.setCanonEq(false);
        assertFalse(matcher.isCanonEq(), "Final state should be false after interleaved unrelated setters");
    }
}
