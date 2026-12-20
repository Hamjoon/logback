package ch.qos.logback.core.html;

import ch.qos.logback.core.Context;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class HTMLLayoutBase_start_5_SDTest {

    @Test
    public void testStart() throws Exception {
        // Create a concrete instance of HTMLLayoutBase (it is not abstract in logback)
        HTMLLayoutBase<Object> layout = new HTMLLayoutBase<>();

        // Supply a mock Context – the layout expects a non‑null context during start()
        Context mockContext = Mockito.mock(Context.class);
        layout.setContext(mockContext);

        // Use a very simple pattern that is guaranteed to be parsable
        layout.setPattern("%msg");

        // Invoke the method under test
        layout.start();

        // 1. The layout must report that it has been started
        assertTrue("Layout should be started after a successful start()", layout.isStarted());

        // 2. The private field 'head' (the first Converter in the compiled chain) must be non‑null
        Field headField = HTMLLayoutBase.class.getDeclaredField("head");
        headField.setAccessible(true);
        Object head = headField.get(layout);
        assertNotNull("The converter chain head should be initialised after start()", head);
    }
}
