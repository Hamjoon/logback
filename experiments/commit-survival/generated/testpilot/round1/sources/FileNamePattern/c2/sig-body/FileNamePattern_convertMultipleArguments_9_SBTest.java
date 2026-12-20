package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.pattern.Converter;
import ch.qos.logback.core.pattern.LiteralConverter;
import ch.qos.logback.core.pattern.MonoTypedConverter;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;

import static org.junit.Assert.assertEquals;

/**
 * Tests the {@code convertMultipleArguments(Object...)} method of {@link FileNamePattern}.
 * The test builds a custom converter chain:
 * <ul>
 *   <li>A {@link MonoTypedConverter} that only accepts {@link Integer} arguments and
 *       renders them as {@code "int:" + value}.</li>
 *   <li>A {@link LiteralConverter} that appends a fixed suffix.</li>
 * </ul>
 * The expected result is the concatenation of the applicable conversion(s) followed by the suffix.
 */
public class FileNamePattern_convertMultipleArguments_9_SBTest {

    @Test
    public void testConvertMultipleArguments() throws Exception {
        // --------------------------------------------------------------------
        // 1. Create a FileNamePattern instance (the pattern string itself is irrelevant
        //    because we will replace the internal converter chain via reflection).
        // --------------------------------------------------------------------
        FileNamePattern fnp = new FileNamePattern("ignored-pattern", new ContextBase());

        // --------------------------------------------------------------------
        // 2. Build a mock MonoTypedConverter.
        //    - It is applicable only to Integer objects.
        //    - Its convert method returns "int:" + the integer value.
        // --------------------------------------------------------------------
        MonoTypedConverter mono = Mockito.mock(MonoTypedConverter.class);
        Mockito.when(mono.isApplicable(Mockito.any())).thenAnswer(invocation -> {
            Object arg = invocation.getArgument(0);
            return arg instanceof Integer;
        });
        Mockito.when(mono.convert(Mockito.any())).thenAnswer(invocation -> {
            Object arg = invocation.getArgument(0);
            return "int:" + arg;
        });

        // --------------------------------------------------------------------
        // 3. Create a LiteralConverter that will act as the non‑MonoTyped converter.
        //    It simply appends a fixed suffix.
        // --------------------------------------------------------------------
        LiteralConverter literal = new LiteralConverter();
        literal.setLiteral("-suffix");
        literal.start(); // initialise the converter (required by the framework)

        // --------------------------------------------------------------------
        // 4. Chain the converters: mono -> literal.
        // --------------------------------------------------------------------
        mono.setNext(literal);

        // --------------------------------------------------------------------
        // 5. Inject the custom chain into the FileNamePattern instance.
        // --------------------------------------------------------------------
        Field headField = FileNamePattern.class.getDeclaredField("headTokenConverter");
        headField.setAccessible(true);
        headField.set(fnp, mono);

        // --------------------------------------------------------------------
        // 6. Invoke convertMultipleArguments with a mixture of arguments.
        // --------------------------------------------------------------------
        String result = fnp.convertMultipleArguments("string", 42, 7L);

        // --------------------------------------------------------------------
        // 7. Verify the result.
        //    - Only the Integer arguments (42) are processed by the MonoTypedConverter.
        //    - The LiteralConverter appends its suffix.
        // --------------------------------------------------------------------
        assertEquals("int:42-suffix", result);
    }
}
