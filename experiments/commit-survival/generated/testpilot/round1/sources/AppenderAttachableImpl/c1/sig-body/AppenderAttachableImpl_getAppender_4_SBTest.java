package ch.qos.logback.core.spi;

import ch.qos.logback.core.Appender;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

/**
 * Tests for {@link AppenderAttachableImpl#getAppender(String)}.
 */
public class AppenderAttachableImpl_getAppender_4_SBTest {

    @Test
    public void testGetAppender() {
        // Arrange: create the attachable and two mock appenders
        AppenderAttachableImpl<Object> attachable = new AppenderAttachableImpl<>();

        @SuppressWarnings("unchecked")
        Appender<Object> appenderA = (Appender<Object>) Mockito.mock(Appender.class);
        Mockito.when(appenderA.getName()).thenReturn("A");

        @SuppressWarnings("unchecked")
        Appender<Object> appenderB = (Appender<Object>) Mockito.mock(Appender.class);
        Mockito.when(appenderB.getName()).thenReturn("B");

        // Add the mock appenders to the attachable
        attachable.addAppender(appenderA);
        attachable.addAppender(appenderB);

        // Act & Assert

        // 1. Null name should return null
        assertThat("getAppender(null) must return null", attachable.getAppender(null), Matchers.nullValue());

        // 2. Unknown name should return null
        assertThat("getAppender(\"C\") must return null when no such appender exists",
                attachable.getAppender("C"), Matchers.nullValue());

        // 3. Existing name should return the correct appender instance
        assertThat("getAppender(\"A\") must return the previously added appenderA",
                attachable.getAppender("A"), Matchers.sameInstance(appenderA));

        // 4. Another existing name should also work
        assertThat("getAppender(\"B\") must return the previously added appenderB",
                attachable.getAppender("B"), Matchers.sameInstance(appenderB));
    }
}
