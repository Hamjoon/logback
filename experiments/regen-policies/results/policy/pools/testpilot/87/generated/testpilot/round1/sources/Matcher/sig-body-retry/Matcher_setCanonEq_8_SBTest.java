package ch.qos.logback.core.boolex;

import ch.qos.logback.core.boolex.Matcher;
import org.junit.Test;
import static org.junit.Assert.*;

public class Matcher_setCanonEq_8_SBTest {

    // Minimal concrete implementation of the abstract Matcher class
    private static class DummyMatcher extends Matcher<Object> {
        @Override
        public void start() {
            // no‑op
        }

        @Override
        public void stop() {
            // no‑op
        }

        @Override
        public boolean isStarted() {
            return false;
        }

        @Override
        public boolean matches(Object event) {
            // always return false – the matching logic is irrelevant for this test
            return false;
        }
    }

    @Test
    public void testSetCanonEq() {
        DummyMatcher matcher = new DummyMatcher();

        // By default canonEq should be false
        assertFalse("canonEq should be false by default", matcher.isCanonEq());

        // Set to true and verify
        matcher.setCanonEq(true);
        assertTrue("canonEq should be true after setCanonEq(true)", matcher.isCanonEq());

        // Set back to false and verify again
        matcher.setCanonEq(false);
        assertFalse("canonEq should be false after setCanonEq(false)", matcher.isCanonEq());
    }
}
