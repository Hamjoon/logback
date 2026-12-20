package ch.qos.logback.core.testUtil;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.Layout;
import ch.qos.logback.core.spi.LifeCycle;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class StringListAppender_start_1_STest {

    @Test
    public void testStart() throws Exception {
        // Arrange: create the appender and a mock Context (required for Layout start)
        StringListAppender appender = new StringListAppender();
        Context mockContext = Mockito.mock(Context.class);
        appender.setContext(mockContext);

        // Verify that before start the appender is not started and layout is null
        assertFalse(appender.isStarted());
        assertNull(getLayout(appender));

        // Act: start the appender
        appender.start();

        // Assert: the appender is started
        assertTrue(appender.isStarted());

        // The start() implementation should have created a non‑null Layout
        Layout<?> layout = getLayout(appender);
        assertNotNull("Layout should be initialised by start()", layout);

        // The Layout itself must be started (it implements LifeCycle)
        assertTrue("Layout should be started", ((LifeCycle) layout).isStarted());
    }

    /**
     * Helper that uses reflection to obtain the (possibly protected) {@code layout}
     * field from {@link StringListAppender}.
     */
    private static Layout<?> getLayout(StringListAppender appender) throws Exception {
        Field layoutField = StringListAppender.class.getDeclaredField("layout");
        layoutField.setAccessible(true);
        return (Layout<?>) layoutField.get(appender);
    }
}
