package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.pattern.Converter;
import ch.qos.logback.core.pattern.MonoTypedConverter;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.Arrays;

import static org.junit.Assert.assertEquals;

/**
 * Tests the {@code convertMultipleArguments(Object...)} method of {@link FileNamePattern}.
 */
public class FileNamePattern_convertMultipleArguments_9_SBTest {

    @Test
    public void testConvertMultipleArguments() {
        // -----------------------------------------------------------------
        // Arrange
        // -----------------------------------------------------------------
        // Create a FileNamePattern instance – the actual pattern string is
        // irrelevant for this test because we will replace the internal
        // token converter chain with our own mocks.
        Context mockContext = Mockito.mock(Context.class);
        FileNamePattern fnp = new FileNamePattern("unusedPattern", mockContext);

        // Mock a MonoTypedConverter that only accepts String arguments.
        @SuppressWarnings("unchecked")
        MonoTypedConverter<Object> monoTyped = (MonoTypedConverter<Object>) Mockito.mock(MonoTypedConverter.class);
        Mockito.when(monoTyped.isApplicable(Mockito.any()))
                .thenAnswer(invocation -> invocation.getArgument(0) instanceof String);
        Mockito.when(monoTyped.convert(Mockito.any()))
                .thenAnswer(invocation -> "M:" + invocation.getArgument(0));

        // Mock a regular (non‑MonoTyped) Converter that receives the whole
        // argument array.
        @SuppressWarnings("unchecked")
        Converter<Object> regular = (Converter<Object>) Mockito.mock(Converter.class);
        Mockito.when(regular.convert(Mockito.any()))
                .thenAnswer(invocation -> {
                    Object arg = invocation.getArgument(0);
                    // The method is called with the original Object[] array.
                    return "A:" + Arrays.toString((Object[]) arg);
                });

        // Wire the chain: monoTyped -> regular -> null
        monoTyped.setNext(regular);
        regular.setNext(null);

        // Inject the chain into the FileNamePattern instance.
        // The field is package‑private, so we can set it directly.
        fnp.headTokenConverter = monoTyped;

        // -----------------------------------------------------------------
        // Act
        // -----------------------------------------------------------------
        Object[] args = new Object[]{"foo", 123, "bar"};
        String result = fnp.convertMultipleArguments(args);

        // -----------------------------------------------------------------
        // Assert
        // -----------------------------------------------------------------
        // Expected:
        // - monoTyped processes "foo" and "bar" (the only String values)
        // - regular processes the whole array once
        String expected = "M:fooM:barA:[foo, 123, bar]";
        assertEquals(expected, result);
    }
}
