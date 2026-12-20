package ch.qos.logback.core.pattern.color;

import ch.qos.logback.core.Context;
import org.junit.Test;
import org.junit.Before;
import java.lang.reflect.Method;
import java.util.Collections;
import java.util.List;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class CyanCompositeConverterTest {

    private CyanCompositeConverter<Object> converter;

    @Before
    public void setUp() {
        converter = new CyanCompositeConverter<>();
    }

    /**
     * Verify that the converter reports the correct ANSI foreground colour code
     * for cyan. The method is protected, therefore we invoke it via reflection.
     */
    @Test
    public void getForegroundColorCode_returnsCyanCode() throws Exception {
        // Use reflection to obtain the protected method from the superclass
        Method method = ForegroundCompositeConverterBase.class
                .getDeclaredMethod("getForegroundColorCode", Object.class);
        method.setAccessible(true);

        // The method does not depend on the event instance, we can pass null
        String colourCode = (String) method.invoke(converter, (Object) null);

        assertThat("Cyan colour code must match the constant defined in ANSIConstants",
                colourCode, is(ANSIConstants.CYAN_FG));
    }

    /**
     * The {@code transform} method should wrap the supplied text with the cyan
     * colour code and the default (reset) colour code.
     */
    @Test
    public void transform_wrapsTextWithCyanAndResetCodes() throws Exception {
        // Obtain the protected transform method via reflection
        Method transformMethod = ForegroundCompositeConverterBase.class
                .getDeclaredMethod("transform", Object.class, String.class);
        transformMethod.setAccessible(true);

        String payload = "sample text";
        String result = (String) transformMethod.invoke(converter, (Object) null, payload);

        // Expected format: CYAN_FG + payload + DEFAULT_FG
        String expected = ANSIConstants.CYAN_FG + payload + ANSIConstants.DEFAULT_FG;

        assertEquals("The transformed output should be wrapped with cyan and reset codes",
                expected, result);
    }

    /**
     * Verify that the LifeCycle methods work as expected – the converter can be
     * started and stopped and reports its state correctly.
     */
    @Test
    public void lifecycle_startAndStop_behaviour() {
        assertFalse("Initially the converter must not be started", converter.isStarted());

        converter.start();
        assertTrue("After start() the converter must be started", converter.isStarted());

        converter.stop();
        assertFalse("After stop() the converter must not be started", converter.isStarted());
    }

    /**
     * The converter should correctly store and expose the option list.
     */
    @Test
    public void optionList_handling() {
        List<String> options = Collections.singletonList("firstOption");
        converter.setOptionList(options);

        assertThat("Option list must be stored unchanged",
                converter.getOptionList(), is(options));

        assertThat("First option must be returned correctly",
                converter.getFirstOption(), is("firstOption"));
    }

    /**
     * Context handling – the converter must retain the context that is set.
     */
    @Test
    public void contextAware_setAndGetContext() {
        // Use a simple mock Context (Mockito is allowed per the instruction)
        Context mockContext = org.mockito.Mockito.mock(Context.class);
        converter.setContext(mockContext);

        assertSame("The context retrieved must be the same instance that was set",
                mockContext, converter.getContext());
    }
}
