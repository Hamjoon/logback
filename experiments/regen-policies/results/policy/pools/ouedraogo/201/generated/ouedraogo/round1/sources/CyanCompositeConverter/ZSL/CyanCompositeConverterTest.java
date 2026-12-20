package ch.qos.logback.core.pattern.color;

import ch.qos.logback.core.pattern.Converter;
import ch.qos.logback.core.pattern.color.CyanCompositeConverter;
import ch.qos.logback.core.pattern.color.ANSIConstants;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

import java.lang.reflect.Method;

/**
 * Unit tests for {@link CyanCompositeConverter}.
 *
 * The class under test inherits the conversion logic from
 * {@link ForegroundCompositeConverterBase}.  The tests therefore verify:
 *
 * <ul>
 *   <li>The concrete implementation returns the correct cyan ANSI code.</li>
 *   <li>The {@code convert} method correctly wraps the output of its child
 *       converter with the cyan foreground code and the default reset code.</li>
 *   <li>The protected {@code transform} method behaves identically to
 *       {@code convert} when invoked directly via reflection.</li>
 *   <li>The lifecycle methods {@code start}/{@code stop}/{@code isStarted}
 *       function as expected (delegated from {@link DynamicConverter}).</li>
 * </ul>
 *
 * No external mocking frameworks are used – real objects are instantiated
 * directly, as required by the task description.
 */
public class CyanCompositeConverterTest {

    /**
     * Simple concrete {@link Converter} that returns a constant string.
     */
    private static class ConstantConverter extends Converter<Object> {
        private final String payload;

        ConstantConverter(String payload) {
            this.payload = payload;
        }

        @Override
        public String convert(Object event) {
            return payload;
        }
    }

    /**
     * Verify that the concrete implementation of {@code getForegroundColorCode}
     * returns the cyan ANSI constant defined in {@link ANSIConstants}.
     */
    @Test
    public void testGetForegroundColorCode_returnsCyanConstant() throws Exception {
        CyanCompositeConverter<Object> converter = new CyanCompositeConverter<>();

        // The method is protected in the superclass, so we use reflection.
        Method method = ForegroundCompositeConverterBase.class
                .getDeclaredMethod("getForegroundColorCode", Object.class);
        method.setAccessible(true);
        String result = (String) method.invoke(converter, (Object) null);

        assertThat("Foreground color code should be the cyan constant",
                result, equalTo(ANSIConstants.CYAN_FG));
    }

    /**
     * Verify that {@code convert} wraps the child converter's output with the
     * cyan foreground code and the default reset code.
     */
    @Test
    public void testConvertWrapsChildOutput() {
        // Arrange
        CyanCompositeConverter<Object> cyanConverter = new CyanCompositeConverter<>();
        ConstantConverter child = new ConstantConverter("HelloWorld");
        cyanConverter.setChildConverter(child);
        cyanConverter.start(); // ensure the converter is started

        // Act
        String result = cyanConverter.convert(null); // event is irrelevant for this test

        // Assert
        assertNotNull("Result must not be null", result);
        assertThat("Result must start with cyan foreground code",
                result, startsWith(ANSIConstants.CYAN_FG));
        assertThat("Result must contain the child payload",
                result, containsString("HelloWorld"));
        assertThat("Result must end with the default reset code",
                result, endsWith(ANSIConstants.DEFAULT_FG));
    }

    /**
     * Directly invoke the protected {@code transform} method and verify that it
     * produces the same output as {@code convert}.
     */
    @Test
    public void testTransformProducesSameResultAsConvert() throws Exception {
        // Arrange
        CyanCompositeConverter<Object> cyanConverter = new CyanCompositeConverter<>();
        ConstantConverter child = new ConstantConverter("Payload");
        cyanConverter.setChildConverter(child);
        cyanConverter.start();

        // Obtain the protected transform method via reflection
        Method transformMethod = ForegroundCompositeConverterBase.class
                .getDeclaredMethod("transform", Object.class, String.class);
        transformMethod.setAccessible(true);

        // Act
        String transformResult = (String) transformMethod.invoke(cyanConverter, null, "Payload");
        String convertResult = cyanConverter.convert(null);

        // Assert
        assertThat("Transform result should be identical to convert result",
                transformResult, equalTo(convertResult));
    }

    /**
     * Verify the lifecycle methods inherited from {@link DynamicConverter}.
     */
    @Test
    public void testLifecycleMethods() {
        CyanCompositeConverter<Object> converter = new CyanCompositeConverter<>();

        // Initially not started
        assertFalse("Converter should not be started initially", converter.isStarted());

        // Start the converter
        converter.start();
        assertTrue("Converter should be started after start()", converter.isStarted());

        // Stop the converter
        converter.stop();
        assertFalse("Converter should not be started after stop()", converter.isStarted());
    }
}
