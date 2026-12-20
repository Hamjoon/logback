package ch.qos.logback.core.boolex;

import ch.qos.logback.core.boolex.Matcher;
import ch.qos.logback.core.spi.ContextAwareBase;
import org.junit.Test;
import static org.junit.Assert.*;

public class Matcher_getName_13_SBTest {

    /**
     * Simple concrete implementation of {@link Matcher} that only stores a name.
     * This allows us to test the {@code getName()} method without pulling in
     * any of Logback's more complex matcher implementations.
     */
    private static class SimpleMatcher extends ContextAwareBase implements Matcher<Object> {

        private String name;
        private boolean started = false;

        @Override
        public void start() {
            started = true;
        }

        @Override
        public void stop() {
            started = false;
        }

        @Override
        public boolean isStarted() {
            return started;
        }

        @Override
        public boolean matches(Object event) {
            // Not relevant for this test.
            return false;
        }

        @Override
        public String getName() {
            return name;
        }

        @Override
        public void setName(String name) {
            this.name = name;
        }
    }

    @Test
    public void testGetName() {
        SimpleMatcher matcher = new SimpleMatcher();
        String expectedName = "myTestMatcher";
        matcher.setName(expectedName);
        assertEquals("Matcher#getName() should return the name that was set via setName()", 
                     expectedName, matcher.getName());
    }
}
