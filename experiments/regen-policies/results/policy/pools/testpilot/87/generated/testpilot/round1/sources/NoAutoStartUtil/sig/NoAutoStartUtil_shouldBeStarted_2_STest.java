package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.spi.LifeCycle;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.is;
import org.mockito.Mockito;

public class NoAutoStartUtil_shouldBeStarted_2_STest {

    @Test
    public void testShouldBeStarted() {
        // Case 1: object implements LifeCycle and is already started -> shouldBeStarted returns false
        LifeCycle startedLifecycle = Mockito.mock(LifeCycle.class);
        Mockito.when(startedLifecycle.isStarted()).thenReturn(true);
        assertThat(NoAutoStartUtil.shouldBeStarted(startedLifecycle), is(false));

        // Case 2: object implements LifeCycle but is not started -> shouldBeStarted returns true
        LifeCycle notStartedLifecycle = Mockito.mock(LifeCycle.class);
        Mockito.when(notStartedLifecycle.isStarted()).thenReturn(false);
        assertThat(NoAutoStartUtil.shouldBeStarted(notStartedLifecycle), is(true));

        // Case 3: object does NOT implement LifeCycle -> shouldBeStarted returns true
        Object plainObject = new Object();
        assertThat(NoAutoStartUtil.shouldBeStarted(plainObject), is(true));
    }
}
