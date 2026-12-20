package ch.qos.logback.core.pattern.parser;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.pattern.CompositeConverter;
import ch.qos.logback.core.pattern.Converter;
import ch.qos.logback.core.pattern.DynamicConverter;
import ch.qos.logback.core.spi.ContextAwareBase;
import ch.qos.logback.core.status.ErrorStatus;
import ch.qos.logback.classic.Level;
import ch.qos.logback.classic.LoggerContext;
import ch.qos.logback.classic.spi.LoggingEvent;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class Compiler_compile_1_STest {

    @Test
    public void testCompile() {
        // ------------------------------------------------------------
        // 1. Prepare a real Logback context – this will collect any
        //    status messages generated during compilation.
        // ------------------------------------------------------------
        ContextBase context = new ContextBase();

        // ------------------------------------------------------------
        // 2. Create a Compiler for a simple pattern that contains a
        //    literal and a dynamic %msg conversion word.
        // ------------------------------------------------------------
        Compiler<Object> compiler = new Compiler<>("Hello %msg world", context);

        // ------------------------------------------------------------
        // 3. Compile the pattern.
        // ------------------------------------------------------------
        Converter<Object> root = compiler.compile();

        // ------------------------------------------------------------
        // 4. Basic sanity checks on the returned converter.
        // ------------------------------------------------------------
        assertNotNull("The compiled converter chain must not be null", root);
        assertThat("The root converter should be a CompositeConverter",
                root, instanceOf(CompositeConverter.class));

        // ------------------------------------------------------------
        // 5. Verify that the chain contains a DynamicConverter for %msg.
        //    The CompositeConverter holds its children via the 'next' link.
        // ------------------------------------------------------------
        Converter<Object> child = root.getNext(); // first child after the composite root
        assertNotNull("The composite root must have a child converter", child);
        assertThat("The child converter for %msg should be a DynamicConverter",
                child, instanceOf(DynamicConverter.class));

        // ------------------------------------------------------------
        // 6. Exercise the converter chain with a real LoggingEvent.
        // ------------------------------------------------------------
        LoggerContext loggerContext = new LoggerContext();
        LoggingEvent event = new LoggingEvent();
        event.setLoggerName("testLogger");
        event.setLevel(Level.INFO);
        event.setMessage("TestMessage");
        event.setThreadName(Thread.currentThread().getName());
        event.setTimeStamp(System.currentTimeMillis());

        // The converters need to be started before use.
        root.start();

        String result = root.convert(event);
        assertEquals("The compiled pattern should produce the expected output",
                "Hello TestMessage world", result);

        // ------------------------------------------------------------
        // 7. Ensure that no error status was recorded for a valid pattern.
        // ------------------------------------------------------------
        boolean hasError = context.getStatusManager()
                .getCopyOfStatusList()
                .stream()
                .anyMatch(s -> s instanceof ErrorStatus);
        assertFalse("No ErrorStatus should be present for a valid pattern", hasError);
    }
}
