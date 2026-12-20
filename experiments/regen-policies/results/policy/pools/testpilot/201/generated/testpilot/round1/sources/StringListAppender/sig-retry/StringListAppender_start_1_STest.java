package ch.qos.logback.core.testUtil;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.Layout;
import ch.qos.logback.core.LayoutBase;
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

        // Provide a minimal Layout implementation – the real StringListAppender does not
        // create a Layout on its own, it expects one to be supplied before start().
        Layout<String> layout = new LayoutBase<String>() {
            @Override
            public String doLayout(String event) {
                return event;
            }
        };
        appender.setLayout(layout);

        // Verify that before start the appender is not started and layout is the one we set
        assertFalse(appender.isStarted());
        assertSame(layout, getLayout(appender));

        // Act: start the appender
        appender.start();

        // Assert: the appender is started
        assertTrue(appender.isStarted());

        // The start() implementation should have left the Layout non‑null
        Layout<?> actualLayout = getLayout(appender);
        assertNotNull("Layout should be initialised by start()", actualLayout);

        // The Layout itself must be started (it implements LifeCycle)
        assertTrue("Layout should be started", ((LifeCycle) actualLayout).isStarted());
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
