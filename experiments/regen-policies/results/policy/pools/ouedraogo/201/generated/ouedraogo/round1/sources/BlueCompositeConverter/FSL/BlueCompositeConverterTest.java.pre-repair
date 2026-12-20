package ch.qos.logback.core.pattern.color;

import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Method;
import java.util.Arrays;
import java.util.List;

/**
 * Unit tests for {@link BlueCompositeConverter}.
 *
 * The tests focus on the behavior that is observable from the public
 * and protected API of the class and its super‑classes without requiring
 * concrete implementations of the abstract {@code Converter} hierarchy
 * (which are not part of the supplied source).
 *
 * The following aspects are verified:
 * <ul>
 *   <li>the {@code getForegroundColorCode} method returns the expected ANSI code;</li>
 *   <li>the {@code LifeCycle} contract (start / stop / isStarted) works;</li>
 *   <li>option handling inherited from {@link ch.qos.logback.core.pattern.DynamicConverter}
 *       behaves correctly (setting a list and retrieving the first option).</li>
 * </ul>
 */
public class BlueCompositeConverterTest {

    /**
     * Helper that invokes the protected {@code getForegroundColorCode}
     * method via reflection.
     */
    private String invokeGetForegroundColorCode(BlueCompositeConverter<?> converter, Object event) throws Exception {
        Method method = ForegroundCompositeConverterBase.class
                .getDeclaredMethod("getForegroundColorCode", Object.class);
        method.setAccessible(true);
        return (String) method.invoke(converter, event);
    }

    @Test
    public void testGetForegroundColorCode_ReturnsBlueConstant() throws Exception {
        BlueCompositeConverter<Object> converter = new BlueCompositeConverter<>();
        // The method is protected in the base class; we use reflection to call it.
        String colorCode = invokeGetForegroundColorCode(converter, null);
        assertEquals("The foreground color code must be the blue ANSI constant",
                ANSIConstants.BLUE_FG, colorCode);
    }

    @Test
    public void testLifeCycle_StartStop() {
        BlueCompositeConverter<Object> converter = new BlueCompositeConverter<>();

        // Initially the converter must not be started.
        assertFalse("Converter should be stopped before start()", converter.isStarted());

        // After start() it must report started.
        converter.start();
        assertTrue("Converter should be started after start()", converter.isStarted());

        // After stop() it must report stopped again.
        converter.stop();
        assertFalse("Converter should be stopped after stop()", converter.isStarted());
    }

    @Test
    public void testOptionList_FirstOptionIsReturned() {
        BlueCompositeConverter<Object> converter = new BlueCompositeConverter<>();

        List<String> options = Arrays.asList("firstOption", "secondOption", "thirdOption");
        converter.setOptionList(options);

        // The first option should be returned by getFirstOption().
        assertEquals("The first option should be returned",
                "firstOption", converter.getFirstOption());

        // Verify that the internal list is the same reference (no defensive copy required by contract).
        assertSame("Option list should be stored unchanged", options, converter.getOptionList());
    }

    @Test
    public void testToString_IncludesClassName() {
        BlueCompositeConverter<Object> converter = new BlueCompositeConverter<>();
        String description = converter.toString();

        // The default implementation in CompositeConverter returns a string that
        // contains the concrete class name. We only check that the class name appears.
        assertNotNull("toString() must not return null", description);
        assertThat("toString() should contain the simple class name",
                description, org.hamcrest.Matchers.containsString(BlueCompositeConverter.class.getSimpleName()));
    }
}
