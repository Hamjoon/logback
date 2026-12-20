package ch.qos.logback.core.html;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.pattern.parser.Parser;
import ch.qos.logback.core.spi.ScanException;
import ch.qos.logback.core.spi.DeferredProcessingAware;
import ch.qos.logback.core.spi.ILoggingEvent;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.Collections;
import java.util.Map;

import static org.junit.Assert.*;

public class HTMLLayoutBase_setPattern_1_SDTest {

    @Test
    public void testSetPattern() throws ScanException {
        // -----------------------------------------------------------------
        // 1. Create a minimal concrete instance of the abstract HTMLLayoutBase.
        // -----------------------------------------------------------------
        HTMLLayoutBase layout = new HTMLLayoutBase() {
            @Override
            public String getContentType() {
                // HTMLLayoutBase requires a concrete content type.
                return "text/html";
            }

            @Override
            protected Map<String, java.util.function.Supplier<? extends ch.qos.logback.core.pattern.Converter<?>>> 
                    getDefaultConverterSupplierMap() {
                // For the purpose of this test we do not need any custom converters.
                return Collections.emptyMap();
            }
        };

        // -----------------------------------------------------------------
        // 2. Provide a (mocked) Context – the layout expects a non‑null context.
        // -----------------------------------------------------------------
        Context mockContext = Mockito.mock(Context.class);
        layout.setContext(mockContext);

        // -----------------------------------------------------------------
        // 3. Set a simple conversion pattern and start the layout.
        //    The pattern "%msg" means that the layout should output only the
        //    logging event's message.
        // -----------------------------------------------------------------
        String pattern = "%msg";
        layout.setPattern(pattern);
        layout.start();               // triggers parsing of the pattern

        // -----------------------------------------------------------------
        // 4. Build a mocked ILoggingEvent with a known message.
        // -----------------------------------------------------------------
        String expectedMessage = "Hello‑JUnit‑Test";
        ILoggingEvent event = Mockito.mock(ILoggingEvent.class);
        Mockito.when(event.getMessage()).thenReturn(expectedMessage);
        // The layout may call getFormattedMessage() – make it behave the same.
        Mockito.when(event.getFormattedMessage()).thenReturn(expectedMessage);
        // Some converters also ask for the level; provide a dummy value.
        Mockito.when(event.getLevel()).thenReturn(ch.qos.logback.classic.Level.INFO);
        // Ensure the event is considered prepared (some layouts call prepareForDeferredProcessing()).
        if (event instanceof DeferredProcessingAware) {
            ((DeferredProcessingAware) event).prepareForDeferredProcessing();
        }

        // -----------------------------------------------------------------
        // 5. Invoke the layout and verify that the output contains exactly the
        //    message we supplied – proving that the pattern was stored and
        //    correctly interpreted.
        // -----------------------------------------------------------------
        String result = layout.doLayout(event);
        assertNotNull("doLayout must not return null", result);
        assertTrue("Result should contain the message set in the pattern",
                result.contains(expectedMessage));

        // -----------------------------------------------------------------
        // 6. Verify that the internal parser was indeed created from the pattern.
        //    HTMLLayoutBase keeps the parser in a protected field named
        //    \"parser\". Access it via reflection to ensure it is not null.
        // -----------------------------------------------------------------
        try {
            java.lang.reflect.Field parserField = HTMLLayoutBase.class.getDeclaredField("parser");
            parserField.setAccessible(true);
            Parser parser = (Parser) parserField.get(layout);
            assertNotNull("Parser should have been created after start()", parser);
            // The parser class does not expose the pattern directly, so we only
            // check that it is non‑null. The fact that the layout produced the
            // expected output already proves that the pattern was parsed.
        } catch (NoSuchFieldException | IllegalAccessException e) {
            fail("Reflection on HTMLLayoutBase.parser failed: " + e.getMessage());
        }

        // Clean up
        layout.stop();
    }
}
