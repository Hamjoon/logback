package ch.qos.logback.core.pattern.color;

import ch.qos.logback.core.pattern.Converter;
import ch.qos.logback.core.spi.Context;
import org.junit.Test;

import java.util.Collections;

import static org.junit.Assert.*;

/**
 * Comprehensive JUnit‑4 test suite for {@link BoldRedCompositeConverter}.
 * <p>
 * The tests cover:
 * <ul>
 *   <li>Public API extraction</li>
 *   <li>Normal (happy‑path) usage – verifying that the ANSI colour codes are
 *       correctly prefixed to the child converter output.</li>
 *   <li>Edge‑case handling such as {@code null} child converters,
 *       {@code null} events and empty child output.</li>
 *   <li>Exception scenarios – ensuring that the class behaves predictably
 *       when required configuration is missing.</li>
 *   <li>Basic lifecycle behaviour inherited from {@link DynamicConverter}.</li>
 * </ul>
 *
 * The test class does **not** use any mocking framework; concrete
 * {@link Converter} subclasses are created directly as required.
 */
public class BoldRedCompositeConverterTest {

    /**
     * Simple {@link Converter} implementation that returns a predefined string.
     */
    private static class StubConverter extends Converter<String> {
        private final String payload;

        StubConverter(String payload) {
            this.payload = payload;
        }

        @Override
        public String convert(String event) {
            return payload;
        }
    }

    /**
     * Helper method to create a fully‑initialised {@link BoldRedCompositeConverter}
     * with the given child converter.
     */
    private BoldRedCompositeConverter<String> createConverter(Converter<String> child) {
        BoldRedCompositeConverter<String> converter = new BoldRedCompositeConverter<>();
        // The parent classes expect the converter to be started before use.
        converter.start();
        if (child != null) {
            converter.setChildConverter(child);
        }
        return converter;
    }

    /**
     * -----------------------------------------------------------------------
     * 1. Public method extraction (informational – not a test)
     * -----------------------------------------------------------------------
     * The class under test declares the following public methods (inherited):
     *
     * <pre>
     *   public String convert(E event)                // from CompositeConverter
     *   public Converter<E> getChildConverter()       // from CompositeConverter
     *   public void setChildConverter(Converter<E>)   // from CompositeConverter
     *   public String toString()                      // from CompositeConverter
     *   public void start()                           // from DynamicConverter / LifeCycle
     *   public void stop()                            // from DynamicConverter / LifeCycle
     *   public boolean isStarted()                    // from DynamicConverter / LifeCycle
     *   public void setOptionList(List<String>)       // from DynamicConverter
     *   public String getFirstOption()                // from DynamicConverter
     *   public List<String> getOptionList()           // from DynamicConverter
     *   public void setContext(Context)               // from ContextAware
     *   public Context getContext()                   // from ContextAware
     *   public void addStatus(Status)                 // from ContextAware
     *   public void addInfo(String)                   // from ContextAware
     *   public void addInfo(String, Throwable)       // from ContextAware
     *   public void addWarn(String)                   // from ContextAware
     *   public void addWarn(String, Throwable)       // from ContextAware
     *   public void addError(String)                  // from ContextAware
     *   public void addError(String, Throwable)      // from ContextAware
     * </pre>
     *
     * The only method overridden in {@code BoldRedCompositeConverter} is:
     *
     * <pre>
     *   protected String getForegroundColorCode(E event)
     * </pre>
     *
     * (protected, therefore accessed via reflection in a dedicated test.)
     */

    // -----------------------------------------------------------------------
    // 2. Basic functionality tests
    // -----------------------------------------------------------------------

    @Test
    public void testConvertAddsBoldRedPrefix() {
        String childText = "payload";
        StubConverter child = new StubConverter(childText);
        BoldRedCompositeConverter<String> converter = createConverter(child);

        String result = converter.convert("anyEvent");

        // Expected prefix – defined in ANSIConstants
        String expectedPrefix = ANSIConstants.BOLD + ANSIConstants.RED_FG;

        assertNotNull("Result must not be null", result);
        assertTrue("Result must start with the bold‑red ANSI prefix",
                result.startsWith(expectedPrefix));
        assertTrue("Result must contain the child converter output",
                result.contains(childText));
    }

    @Test
    public void testConvertWithEmptyChildOutput() {
        StubConverter child = new StubConverter("");
        BoldRedCompositeConverter<String> converter = createConverter(child);

        String result = converter.convert("event");

        String expectedPrefix = ANSIConstants.BOLD + ANSIConstants.RED_FG;
        assertNotNull(result);
        assertTrue(result.startsWith(expectedPrefix));
        // With an empty payload the result should be exactly the prefix
        // (the base class usually appends a reset code; we only assert that
        // nothing else is injected between prefix and the (empty) payload).
        assertEquals("When child output is empty, result should be just the prefix",
                expectedPrefix, result);
    }

    @Test
    public void testConvertWithNullEvent() {
        StubConverter child = new StubConverter("static");
        BoldRedCompositeConverter<String> converter = createConverter(child);

        // The overridden method does not use the event, therefore null is allowed.
        String result = converter.convert(null);

        String expectedPrefix = ANSIConstants.BOLD + ANSIConstants.RED_FG;
        assertNotNull(result);
        assertTrue(result.startsWith(expectedPrefix));
        assertTrue(result.contains("static"));
    }

    @Test
    public void testConvertWithoutChildConverterThrowsNPE() {
        BoldRedCompositeConverter<String> converter = createConverter(null);

        try {
            converter.convert("event");
            fail("Expected NullPointerException when child converter is not set");
        } catch (NullPointerException expected) {
            // Expected path – the base class dereferences the child without a null‑check.
        }
    }

    // -----------------------------------------------------------------------
    // 3. Protected method edge‑case tests (via reflection)
    // -----------------------------------------------------------------------

    @Test
    public void testGetForegroundColorCodeReturnsBoldRed() throws Exception {
        BoldRedCompositeConverter<String> converter = createConverter(new StubConverter("x"));
        // Access the protected method via reflection
        java.lang.reflect.Method method =
                BoldRedCompositeConverter.class.getDeclaredMethod("getForegroundColorCode", Object.class);
        method.setAccessible(true);
        String code = (String) method.invoke(converter, "anyEvent");
        assertEquals("The foreground colour code must be BOLD + RED_FG",
                ANSIConstants.BOLD + ANSIConstants.RED_FG, code);
    }

    @Test
    public void testGetForegroundColorCodeIgnoresEventParameter() throws Exception {
        BoldRedCompositeConverter<String> converter = createConverter(new StubConverter("x"));
        java.lang.reflect.Method method =
                BoldRedCompositeConverter.class.getDeclaredMethod("getForegroundColorCode", Object.class);
        method.setAccessible(true);
        String code1 = (String) method.invoke(converter, "event1");
        String code2 = (String) method.invoke(converter, "event2");
        assertEquals(code1, code2);
    }

    // -----------------------------------------------------------------------
    // 4. Lifecycle tests (inherited from DynamicConverter / LifeCycle)
    // -----------------------------------------------------------------------

    @Test
    public void testLifecycleStartAndStop() {
        BoldRedCompositeConverter<String> converter = new BoldRedCompositeConverter<>();
        assertFalse("Initially the converter must not be started", converter.isStarted());

        converter.start();
        assertTrue("After start() the converter must be started", converter.isStarted());

        converter.stop();
        assertFalse("After stop() the converter must not be started", converter.isStarted());
    }

    // -----------------------------------------------------------------------
    // 5. Miscellaneous public API tests
    // -----------------------------------------------------------------------

    @Test
    public void testChildGetterAndSetter() {
        StubConverter child = new StubConverter("hello");
        BoldRedCompositeConverter<String> converter = createConverter(child);

        assertSame("Getter must return the same instance that was set",
                child, converter.getChildConverter());

        // Replace child with a different instance
        StubConverter other = new StubConverter("world");
        converter.setChildConverter(other);
        assertSame(other, converter.getChildConverter());
    }

    @Test
    public void testToStringIsNonNullAndContainsClassName() {
        BoldRedCompositeConverter<String> converter = createConverter(new StubConverter("x"));
        String description = converter.toString();
        assertNotNull("toString() must not return null", description);
        assertTrue("toString() should contain the simple class name",
                description.contains(BoldRedCompositeConverter.class.getSimpleName()));
    }

    @Test
    public void testOptionListHandlingDoesNotAffectColouring() {
        BoldRedCompositeConverter<String> converter = createConverter(new StubConverter("payload"));
        // Set an arbitrary option list – the colour logic should ignore it.
        converter.setOptionList(Collections.singletonList("unusedOption"));
        assertEquals("unusedOption", converter.getFirstOption());

        String result = converter.convert("event");
        String expectedPrefix = ANSIConstants.BOLD + ANSIConstants.RED_FG;
        assertTrue(result.startsWith(expectedPrefix));
    }
}
