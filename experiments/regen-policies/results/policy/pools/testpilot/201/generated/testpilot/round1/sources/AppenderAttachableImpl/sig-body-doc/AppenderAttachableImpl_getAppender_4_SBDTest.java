package ch.qos.logback.core.spi;

import ch.qos.logback.core.Appender;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;

/**
 * Tests for {@link AppenderAttachableImpl#getAppender(String)}.
 */
public class AppenderAttachableImpl_getAppender_4_SBDTest {

    @Test
    public void testGetAppender() {
        // Arrange: create an attachable and two mock appenders with distinct names
        AppenderAttachableImpl<String> attachable = new AppenderAttachableImpl<>();

        @SuppressWarnings("unchecked")
        Appender<String> appenderA = (Appender<String>) Mockito.mock(Appender.class);
        Mockito.when(appenderA.getName()).thenReturn("A");

        @SuppressWarnings("unchecked")
        Appender<String> appenderB = (Appender<String>) Mockito.mock(Appender.class);
        Mockito.when(appenderB.getName()).thenReturn("B");

        // Add the mock appenders to the attachable
        attachable.addAppender(appenderA);
        attachable.addAppender(appenderB);

        // Act & Assert: matching names return the correct appender
        assertSame("Should return appenderA for name \"A\"", appenderA, attachable.getAppender("A"));
        assertSame("Should return appenderB for name \"B\"", appenderB, attachable.getAppender("B"));

        // Act & Assert: unknown name returns null
        assertNull("Unknown name should yield null", attachable.getAppender("C"));

        // Act & Assert: null argument returns null (guard clause)
        assertNull("Null name should yield null", attachable.getAppender(null));
    }
}
