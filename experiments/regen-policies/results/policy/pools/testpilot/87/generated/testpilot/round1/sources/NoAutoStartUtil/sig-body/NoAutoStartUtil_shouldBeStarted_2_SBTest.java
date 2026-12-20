package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.spi.LifeCycle;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

/**
 * Tests for {@link NoAutoStartUtil#shouldBeStarted(Object)}.
 */
public class NoAutoStartUtil_shouldBeStarted_2_SBTest {

    // Simple LifeCycle implementation without the @NoAutoStart annotation.
    public static class SimpleLifeCycle implements LifeCycle {
        @Override public void start() {}
        @Override public void stop() {}
        @Override public boolean isStarted() { return false; }
    }

    // Simple LifeCycle implementation *with* the @NoAutoStart annotation.
    @NoAutoStart
    public static class NoAutoStartLifeCycle implements LifeCycle {
        @Override public void start() {}
        @Override public void stop() {}
        @Override public boolean isStarted() { return false; }
    }

    @Test
    public void testShouldBeStarted() {
        // 1. Object that does NOT implement LifeCycle → should be false.
        Object plainObject = new Object();
        assertThat(NoAutoStartUtil.shouldBeStarted(plainObject), Matchers.is(false));

        // 2. LifeCycle implementation WITHOUT @NoAutoStart → should be true.
        LifeCycle lcWithoutAnno = new SimpleLifeCycle();
        assertThat(NoAutoStartUtil.shouldBeStarted(lcWithoutAnno), Matchers.is(true));

        // 3. LifeCycle implementation WITH @NoAutoStart → should be false.
        LifeCycle lcWithAnno = new NoAutoStartLifeCycle();
        assertThat(NoAutoStartUtil.shouldBeStarted(lcWithAnno), Matchers.is(false));

        // 4. Verify that a Mockito mock of LifeCycle (which has no annotation) behaves like case 2.
        LifeCycle mockLc = Mockito.mock(LifeCycle.class);
        assertThat(NoAutoStartUtil.shouldBeStarted(mockLc), Matchers.is(true));
    }
}
