package ch.qos.logback.core.pattern.color;
import ch.qos.logback.core.pattern.DynamicConverter;


import ch.qos.logback.core.Context;
import org.junit.Test;
import org.junit.Before;
import org.junit.After;
import org.mockito.Mockito;

import java.lang.reflect.Method;
import java.util.Arrays;
import java.util.List;

import static org.junit.Assert.*;
import static ch.qos.logback.core.pattern.color.ANSIConstants.BOLD;
import static ch.qos.logback.core.pattern.color.ANSIConstants.GREEN_FG;

/**
 * Unit tests for {@link BoldGreenCompositeConverter}.
 *
 * The tests exercise:
 * <ul>
 *   <li>the protected {@code getForegroundColorCode} implementation</li>
 *   <li>the protected {@code transform} method (via reflection)</li>
 *   <li>LifeCycle handling (start/stop/isStarted)</li>
 *   <li>DynamicConverter option handling</li>
 *   <li>ContextAware behaviour</li>
 * </ul>
 *
 * No external mocking of the class under test is performed; only a Mockito mock
 * for {@link Context} is used because {@code Context} is a concrete class in the
 * library and is safe to mock.
 */
public class BoldGreenCompositeConverterTest {

    private BoldGreenCompositeConverter<Object> converter;

    @Before
    public void setUp() {
        converter = new BoldGreenCompositeConverter<>();
    }

    @After
    public void tearDown() {
        // Ensure the converter is stopped after each test to avoid side‑effects.
        if (converter.isStarted()) {
            converter.stop();
        }
    }

    /**
     * Verifies that the protected {@code getForegroundColorCode} returns the
     * concatenation of {@link ANSIConstants#BOLD} and {@link ANSIConstants#GREEN_FG}.
     */
    @Test
    public void testGetForegroundColorCode() throws Exception {
        Method method = BoldGreenCompositeConverter.class
                .getDeclaredMethod("getForegroundColorCode", Object.class);
        method.setAccessible(true);

        // The event object is irrelevant for this implementation; we pass null.
        String result = (String) method.invoke(converter, (Object) null);

        assertEquals("Foreground color code should be BOLD + GREEN_FG",
                BOLD + GREEN_FG, result);
    }

    /**
     * The {@code transform} method should wrap the supplied text with the colour
     * code returned by {@code getForegroundColorCode}.  The exact suffix (reset
     * code) is implementation‑dependent, therefore the test only checks the
     * expected prefix and that the original text appears unchanged inside the
     * result.
     */
    @Test
    public void testTransformAddsColorPrefix() throws Exception {
        Method method = BoldGreenCompositeConverter.class
                .getDeclaredMethod("transform", Object.class, String.class);
        method.setAccessible(true);

        String input = "sample message";
        String transformed = (String) method.invoke(converter, null, input);

        // Expected prefix
        String expectedPrefix = BOLD + GREEN_FG;
        assertTrue("Transformed string should start with the colour prefix",
                transformed.startsWith(expectedPrefix));

        // The original message must be present exactly once.
        assertEquals("Transformed string should contain the original message",
                1, countOccurrences(transformed, input));
    }

    /**
     * Helper that counts occurrences of a substring within a string.
     */
    private int countOccurrences(String source, String sub) {
        int count = 0;
        int idx = 0;
        while ((idx = source.indexOf(sub, idx)) != -1) {
            count++;
            idx += sub.length();
        }
        return count;
    }

    /**
     * Ensures that the LifeCycle contract works: {@code start()} puts the
     * converter into the started state and {@code stop()} clears it.
     */
    @Test
    public void testLifeCycleStartStop() {
        assertFalse("Converter should be stopped initially", converter.isStarted());

        converter.start();
        assertTrue("Converter should report started after start()", converter.isStarted());

        converter.stop();
        assertFalse("Converter should report not started after stop()", converter.isStarted());
    }

    /**
     * Verifies that option handling delegated from {@link DynamicConverter}
     * works as expected.
     */
    @Test
    public void testOptionListHandling() {
        List<String> options = Arrays.asList("firstOption", "secondOption");
        converter.setOptionList(options);

        assertEquals("First option should be returned by getFirstOption()",
                "firstOption", converter.getFirstOption());

        // Also verify that the internal list is the same instance (no copy is made)
        // by using reflection to access the protected getter.
        try {
            Method getOptionListMethod = DynamicConverter.class
                    .getDeclaredMethod("getOptionList");
            getOptionListMethod.setAccessible(true);
            @SuppressWarnings("unchecked")
            List<String> retrieved = (List<String>) getOptionListMethod.invoke(converter);
            assertSame("Internal option list should be the one we set", options, retrieved);
        } catch (Exception e) {
            fail("Reflection on getOptionList failed: " + e);
        }
    }

    /**
     * Checks that the {@link ContextAware} contract is honoured: a context can be
     * set and later retrieved unchanged.
     */
    @Test
    public void testContextAware() {
        Context mockContext = Mockito.mock(Context.class);
        converter.setContext(mockContext);
        assertSame("getContext() should return the context that was set",
                mockContext, converter.getContext());
    }

    /**
     * Basic sanity check for {@code convert(Object)} when no child converter is
     * attached. According to the parent implementation, a null child should lead
     * to a {@code null} result.
     */
    @Test
    public void testConvertWithoutChildReturnsNull() {
        // No child converter is set.
        Object result = converter.convert(new Object());
        assertNull("convert() should return null when child converter is not set", result);
    }
}
