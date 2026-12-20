package ch.qos.logback.core.pattern.parser;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.pattern.CompositeConverter;
import ch.qos.logback.core.pattern.Converter;
import ch.qos.logback.core.status.ErrorStatus;
import org.junit.Test;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.instanceOf;

public class Compiler_compile_1_STest {

    @Test
    public void testCompile() {
        // ------------------------------------------------------------
        // 1. Prepare a real Logback context – this will collect any
        //    status messages generated during compilation.
        // ------------------------------------------------------------
        ContextBase context = new ContextBase();

        // ------------------------------------------------------------
        // 2. Parse a simple pattern that contains only a literal.
        // ------------------------------------------------------------
        String pattern = "Hello world";
        Parser<Object> parser = new Parser<>(pattern, context);
        Node node = parser.parse();

        // ------------------------------------------------------------
        // 3. Create a Compiler from the parsed node and compile the pattern.
        // ------------------------------------------------------------
        Compiler<Object> compiler = new Compiler<>(node, context);
        Converter<Object> root = compiler.compile();

        // ------------------------------------------------------------
        // 4. Basic sanity checks on the returned converter.
        // ------------------------------------------------------------
        assertNotNull("The compiled converter chain must not be null", root);
        assertThat("The root converter should be a CompositeConverter (or a subclass)",
                root, instanceOf(CompositeConverter.class));

        // ------------------------------------------------------------
        // 5. Exercise the converter chain.
        // ------------------------------------------------------------
        root.start(); // converters need to be started before use
        String result = root.convert(null);
        assertEquals("The compiled pattern should produce the expected output",
                "Hello world", result);

        // ------------------------------------------------------------
        // 6. Ensure that no error status was recorded for a valid pattern.
        // ------------------------------------------------------------
        boolean hasError = context.getStatusManager()
                .getCopyOfStatusList()
                .stream()
                .anyMatch(s -> s instanceof ErrorStatus);
        assertFalse("No ErrorStatus should be present for a valid pattern", hasError);
    }
}
