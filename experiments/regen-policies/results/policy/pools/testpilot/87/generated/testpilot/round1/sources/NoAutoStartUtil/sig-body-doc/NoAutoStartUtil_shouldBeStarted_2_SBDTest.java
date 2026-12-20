package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.joran.spi.NoAutoStartUtil;
import ch.qos.logback.core.joran.spi.NoAutoStart;
import ch.qos.logback.core.spi.LifeCycle;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.is;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

/**
 * Tests for {@link NoAutoStartUtil#shouldBeStarted(Object)}.
 */
public class NoAutoStartUtil_shouldBeStarted_2_SBDTest {

    /**
     * Verifies that {@code shouldBeStarted} returns:
     * <ul>
     *   <li>{@code false} for a non‑LifeCycle object</li>
     *   <li>{@code true} for a LifeCycle object that is not annotated with {@link NoAutoStart}</li>
     *   <li>{@code false} for a LifeCycle object that is annotated with {@link NoAutoStart}</li>
     * </ul>
     */
    @Test
    public void testShouldBeStarted() {
        // 1. Non‑LifeCycle object → false
        Object plainObject = new Object();
        assertThat(NoAutoStartUtil.shouldBeStarted(plainObject), is(false));

        // 2. LifeCycle mock without @NoAutoStart → true
        LifeCycle lcMock = Mockito.mock(LifeCycle.class);
        assertThat(NoAutoStartUtil.shouldBeStarted(lcMock), is(true));

        // 3. LifeCycle implementation annotated with @NoAutoStart → false
        LifeCycle annotatedInstance = new AnnotatedLifeCycle();
        assertThat(NoAutoStartUtil.shouldBeStarted(annotatedInstance), is(false));
    }

    // Simple LifeCycle implementation annotated with @NoAutoStart
    @NoAutoStart
    private static class AnnotatedLifeCycle implements LifeCycle {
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
    }
}
