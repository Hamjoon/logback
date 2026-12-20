package ch.qos.logback.core.boolex;

import org.junit.Test;
import static org.junit.Assert.*;

public class Matcher_isCanonEq_7_STest {

    @Test
    public void testIsCanonEq() {
        // Matcher should report true when the pattern starts with the canonical equality marker "=="
        Matcher canonEqMatcher = new Matcher();
        canonEqMatcher.setExpression("==expectedValue"); // use the public API to set the pattern
        canonEqMatcher.start(); // triggers internal evaluation of canonEq
        assertTrue("Pattern starting with \"==\" should set canonEq to true",
                canonEqMatcher.isCanonEq());

        // Matcher should report false for any other pattern
        Matcher regularMatcher = new Matcher();
        regularMatcher.setExpression("someRegularPattern");
        regularMatcher.start();
        assertFalse("Pattern not starting with \"==\" should set canonEq to false",
                regularMatcher.isCanonEq());

        // Also verify that before start, canonEq remains false (default state)
        Matcher notStartedMatcher = new Matcher();
        notStartedMatcher.setExpression("==willBeIgnoredUntilStart");
        // do NOT call start()
        assertFalse("Before start() is called, canonEq should be false",
                notStartedMatcher.isCanonEq());
    }
}
