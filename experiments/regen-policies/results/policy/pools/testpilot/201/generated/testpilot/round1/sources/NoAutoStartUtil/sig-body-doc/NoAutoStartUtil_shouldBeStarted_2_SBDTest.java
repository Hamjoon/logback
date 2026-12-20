package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.spi.LifeCycle;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class NoAutoStartUtil_shouldBeStarted_2_SBDTest {

    // A LifeCycle implementation without the @NoAutoStart annotation – should be started.
    static class SimpleLC implements LifeCycle {
        private boolean started = false;
        @Override public void start() { started = true; }
        @Override public void stop() { started = false; }
        @Override public boolean isStarted() { return started; }
    }

    // A LifeCycle implementation annotated with @NoAutoStart – should NOT be started.
    @NoAutoStart
    static class AnnotatedLC implements LifeCycle {
        private boolean started = false;
        @Override public void start() { started = true; }
        @Override public void stop() { started = false; }
        @Override public boolean isStarted() { return started; }
    }

    @Test
    public void testShouldBeStarted() {
        // non‑LifeCycle object → false
        assertThat(NoAutoStartUtil.shouldBeStarted(new Object()), is(false));

        // LifeCycle without @NoAutoStart → true
        assertThat(NoAutoStartUtil.shouldBeStarted(new SimpleLC()), is(true));

        // LifeCycle with @NoAutoStart → false
        assertThat(NoAutoStartUtil.shouldBeStarted(new AnnotatedLC()), is(false));
    }
}
