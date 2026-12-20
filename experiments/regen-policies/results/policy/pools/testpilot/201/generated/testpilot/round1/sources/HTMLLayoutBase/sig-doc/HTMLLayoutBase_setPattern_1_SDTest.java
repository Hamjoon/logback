package ch.qos.logback.core.html;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.pattern.parser.Parser;
import ch.qos.logback.core.spi.ScanException;
import ch.qos.logback.classic.spi.LoggingEvent;
import ch.qos.logback.classic.Level;
import org.junit.Test;
import org.mockito.Mockito;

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
        // 4. Build a LoggingEvent with a known message.
        // -----------------------------------------------------------------
        String expectedMessage = "Hello‑JUnit‑Test";
        LoggingEvent event = new LoggingEvent(
                "fqcn",                     // fully qualified class name of the logger
                org.slf4j.LoggerFactory.getLogger("test"), // logger
                Level.INFO,                // level
                expectedMessage,           // message
                null,                      // throwable
                null);                     // argument array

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
        //    "parser".  Access it via reflection to ensure it is not null and
        //    that its pattern string matches what we set.
        // -----------------------------------------------------------------
        try {
            java.lang.reflect.Field parserField = HTMLLayoutBase.class.getDeclaredField("parser");
            parserField.setAccessible(true);
            Parser parser = (Parser) parserField.get(layout);
            assertNotNull("Parser should have been created after start()", parser);
            assertEquals("Parser's pattern must match the one supplied via setPattern",
                    pattern, parser.getPattern());
        } catch (NoSuchFieldException | IllegalAccessException e) {
            fail("Reflection on HTMLLayoutBase.parser failed: " + e.getMessage());
        }

        // Clean up
        layout.stop();
    }
}
