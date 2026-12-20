package ch.qos.logback.core.html;

import ch.qos.logback.classic.spi.ILoggingEvent;
import ch.qos.logback.core.html.HTMLLayout;
import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class HTMLLayoutBase_start_5_STest {

    @Test
    public void testStart() throws Exception {
        // Create a concrete HTMLLayout (which extends HTMLLayoutBase)
        HTMLLayout layout = new HTMLLayout();

        // Use a simple pattern so we can verify that the parser is built
        layout.setPattern("%msg");

        // Invoke the method under test
        layout.start();

        // The layout must be marked as started
        assertTrue("Layout should be started after start()", layout.isStarted());

        // --------------------------------------------------------------------
        // Verify that the internal parser (PatternLayoutBase.parser) has been
        // created and that the head of the converter chain is not null.
        // Both fields are protected in the superclass, so we reach them via
        // reflection.
        // --------------------------------------------------------------------
        // parser field (type: ch.qos.logback.core.pattern.parser.Parser)
        Field parserField = HTMLLayoutBase.class.getDeclaredField("parser");
        parserField.setAccessible(true);
        Object parser = parserField.get(layout);
        assertNotNull("Parser should be initialised by start()", parser);

        // head field (type: java.util.List<Converter<E>>)
        Field headField = HTMLLayoutBase.class.getDeclaredField("head");
        headField.setAccessible(true);
        Object head = headField.get(layout);
        assertNotNull("Head of the converter chain should be initialised by start()", head);
    }
}
