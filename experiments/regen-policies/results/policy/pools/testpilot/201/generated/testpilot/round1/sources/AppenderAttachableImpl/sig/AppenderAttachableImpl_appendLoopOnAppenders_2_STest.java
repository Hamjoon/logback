package ch.qos.logback.core.spi;

import ch.qos.logback.core.Appender;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;

/**
 * Tests for {@link AppenderAttachableImpl#appendLoopOnAppenders(Object)}.
 */
public class AppenderAttachableImpl_appendLoopOnAppenders_2_STest {

    @Test
    public void testAppendLoopOnAppenders() {
        // --------------------------------------------------------------------
        // 1. Verify that the method iterates over all attached appenders,
        //    invokes doAppend on each, and returns the correct count.
        // --------------------------------------------------------------------
        AppenderAttachableImpl<String> attachable = new AppenderAttachableImpl<>();

        @SuppressWarnings("unchecked")
        Appender<String> appenderA = Mockito.mock(Appender.class);
        @SuppressWarnings("unchecked")
        Appender<String> appenderB = Mockito.mock(Appender.class);

        attachable.addAppender(appenderA);
        attachable.addAppender(appenderB);

        String testEvent = "test-message";

        int invokedCount = attachable.appendLoopOnAppenders(testEvent);

        // The method should have called doAppend on both appenders exactly once.
        Mockito.verify(appenderA, Mockito.times(1)).doAppend(testEvent);
        Mockito.verify(appenderB, Mockito.times(1)).doAppend(testEvent);

        // The returned count must equal the number of attached appenders.
        assertThat(invokedCount, is(2));

        // --------------------------------------------------------------------
        // 2. Verify behaviour when no appenders are attached – should return 0
        //    and not throw any exception.
        // --------------------------------------------------------------------
        AppenderAttachableImpl<String> emptyAttachable = new AppenderAttachableImpl<>();
        int emptyCount = emptyAttachable.appendLoopOnAppenders(testEvent);
        assertThat(emptyCount, is(0));
    }
}
