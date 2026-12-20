package ch.qos.logback.core.boolex;

import org.junit.Test;
import static org.junit.Assert.*;

public class Matcher_getName_13_SBTest {

    /**
     * Minimal concrete implementation of {@link Matcher}.  The abstract
     * {@code Matcher} class already provides {@code getName()} and
     * {@code setName(String)} as well as the {@code LifeCycle} methods, so
     * we only need to implement {@code matches(Object)} for the test.
     */
    private static class SimpleMatcher extends Matcher<Object> {
        @Override
        public boolean matches(Object event) {
            // Not relevant for this test.
            return false;
        }
    }

    @Test
    public void testGetName() {
        SimpleMatcher matcher = new SimpleMatcher();
        String expectedName = "myTestMatcher";
        matcher.setName(expectedName);
        assertEquals(
                "Matcher#getName() should return the name that was set via setName()",
                expectedName,
                matcher.getName()
        );
    }
}
