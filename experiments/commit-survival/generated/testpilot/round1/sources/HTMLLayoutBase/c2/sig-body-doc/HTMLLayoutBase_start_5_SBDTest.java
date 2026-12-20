package ch.qos.logback.core.html;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.LayoutBase;
import ch.qos.logback.core.pattern.Converter;
import ch.qos.logback.core.pattern.parser.Parser;
import ch.qos.logback.core.spi.ScanException;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.lang.reflect.Method;

import static org.junit.Assert.*;

public class HTMLLayoutBase_start_5_SBDTest {

    @Test
    public void testStart() throws Exception {
        // -----------------------------------------------------------------
        // 1. Happy path – a valid pattern should result in a started layout
        //    and a non‑null, started converter chain.
        // -----------------------------------------------------------------
        HTMLLayoutBase<String> layout = new HTMLLayoutBase<String>() {
            @Override
            public String doLayout(String event) {
                return null; // not needed for this test
            }
        };
        // mock a Context – the layout only stores it, it does not call any
        // methods during start() that require a real implementation.
        Context mockContext = Mockito.mock(Context.class);
        layout.setContext(mockContext);
        layout.setPattern("%msg");               // a simple, valid pattern
        layout.start();

        // LayoutBase provides isStarted()
        assertTrue("Layout should be started for a valid pattern", layout.isStarted());

        // The protected field 'head' holds the first converter in the chain.
        Field headField = LayoutBase.class.getDeclaredField("head");
        headField.setAccessible(true);
        Object head = headField.get(layout);
        assertNotNull("Converter chain head must not be null for a valid pattern", head);
        // Each converter implements LifeCycle, therefore has isStarted()
        Method isStartedMethod = head.getClass().getMethod("isStarted");
        boolean headStarted = (Boolean) isStartedMethod.invoke(head);
        assertTrue("First converter must be started", headStarted);

        // -----------------------------------------------------------------
        // 2. Error path – an invalid pattern should leave the layout not started
        //    and the converter chain should be null.
        // -----------------------------------------------------------------
        layout.stop();                           // reset state
        layout.setPattern("%invalid{");          // malformed pattern triggers ScanException
        layout.start();

        assertFalse("Layout must NOT be started when pattern is invalid", layout.isStarted());

        Object headAfterError = headField.get(layout);
        assertNull("Converter chain head must be null after a pattern error", headAfterError);
    }
}
