package ch.qos.logback.core.pattern;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.Status;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Unit tests for {@link IdentityCompositeConverter}.
 *
 * The tests cover:
 * <ul>
 *   <li>Public API surface inherited from {@link CompositeConverter}</li>
 *   <li>The {@code transform} method (the only behaviour added by this class)</li>
 *   <li>Edge‑cases such as {@code null} inputs, empty strings and a {@code null} child converter</li>
 *   <li>Lifecycle and context related methods inherited from {@link DynamicConverter}</li>
 * </ul>
 */
public class IdentityCompositeConverterTest {

    /**
     * Simple concrete {@link Converter} used as a child in the tests.
     * It returns the event itself (or {@code null}) when {@code convert} is called.
     */
    private static class EchoConverter extends Converter<String> {
        @Override
        public String convert(String event) {
            return event;
        }

        @Override
        public void write(StringBuilder buf, String event) {
            if (event != null) {
                buf.append(event);
            }
        }
    }

    /**
     * Child converter that deliberately returns {@code null}.
     */
    private static class NullReturningConverter extends Converter<String> {
        @Override
        public String convert(String event) {
            return null;
        }

        @Override
        public void write(StringBuilder buf, String event) {
            // no output
        }
    }

    /**
     * ----------------------------------------------------------------------
     *  1. Extracted public methods (including inherited ones)
     * ----------------------------------------------------------------------
     *
     * <pre>
     * public String convert(E event)
     * public Converter<E> getChildConverter()
     * public void setChildConverter(Converter<E> child)
     * public String toString()
     *
     * // from DynamicConverter
     * public void start()
     * public void stop()
     * public boolean isStarted()
     * public void setOptionList(List<String> optionList)
     * public String getFirstOption()
     * protected List<String> getOptionList()
     * public void setContext(Context context)
     * public Context getContext()
     * public void addStatus(Status status)
     * public void addInfo(String msg)
     * public void addInfo(String msg, Throwable ex)
     * public void addWarn(String msg)
     * public void addWarn(String msg, Throwable ex)
     * public void addError(String msg)
     * public void addError(String msg, Throwable ex)
     * </pre>
     */

    // ----------------------------------------------------------------------
    //  Basic functionality tests
    // ----------------------------------------------------------------------

    @Test
    public void testTransformReturnsInputString() {
        IdentityCompositeConverter<String> icc = new IdentityCompositeConverter<>();
        String input = "sample text";
        // 'event' is not used by the implementation, we can pass null
        assertEquals("transform should return the same string it receives",
                     input,
                     icc.transform(null, input));
    }

    @Test
    public void testTransformWithNullInputReturnsNull() {
        IdentityCompositeConverter<String> icc = new IdentityCompositeConverter<>();
        assertNull("transform should return null when input string is null",
                   icc.transform(null, null));
    }

    @Test
    public void testConvertDelegatesToChildAndAppliesIdentityTransform() {
        IdentityCompositeConverter<String> icc = new IdentityCompositeConverter<>();
        EchoConverter child = new EchoConverter();
        icc.setChildConverter(child);

        String event = "eventPayload";
        // EchoConverter returns the event itself; IdentityCompositeConverter should return it unchanged
        assertEquals("convert should return the child's conversion unchanged",
                     event,
                     icc.convert(event));
    }

    @Test
    public void testConvertWhenChildReturnsNull() {
        IdentityCompositeConverter<String> icc = new IdentityCompositeConverter<>();
        NullReturningConverter child = new NullReturningConverter();
        icc.setChildConverter(child);

        assertNull("convert should propagate null from child converter",
                   icc.convert("any"));
    }

    @Test
    public void testSetAndGetChildConverter() {
        IdentityCompositeConverter<String> icc = new IdentityCompositeConverter<>();
        EchoConverter child = new EchoConverter();
        icc.setChildConverter(child);
        assertSame("getChildConverter should return the instance set via setChildConverter",
                   child,
                   icc.getChildConverter());
    }

    @Test
    public void testToStringIsNotNull() {
        IdentityCompositeConverter<String> icc = new IdentityCompositeConverter<>();
        assertNotNull("toString should never return null", icc.toString());
    }

    // ----------------------------------------------------------------------
    //  Edge‑case / exception tests
    // ----------------------------------------------------------------------

    @Test(expected = NullPointerException.class)
    public void testConvertThrowsWhenChildIsNull() {
        IdentityCompositeConverter<String> icc = new IdentityCompositeConverter<>();
        // Do NOT set a child converter – it stays null.
        // According to the typical implementation of CompositeConverter.convert,
        // a NullPointerException is expected when trying to delegate to a null child.
        icc.convert("any");
    }

    @Test
    public void testSetOptionListAndGetFirstOption() {
        IdentityCompositeConverter<String> icc = new IdentityCompositeConverter<>();
        List<String> options = new ArrayList<>();
        options.add("first");
        options.add("second");
        icc.setOptionList(options);
        assertEquals("getFirstOption should return the first element of the option list",
                     "first",
                     icc.getFirstOption());
    }

    @Test
    public void testSetOptionListWithEmptyList() {
        IdentityCompositeConverter<String> icc = new IdentityCompositeConverter<>();
        icc.setOptionList(new ArrayList<String>());
        assertNull("getFirstOption should return null when option list is empty",
                   icc.getFirstOption());
    }

    @Test
    public void testLifecycleMethods() {
        IdentityCompositeConverter<String> icc = new IdentityCompositeConverter<>();
        assertFalse("Initially the converter should not be started", icc.isStarted());

        icc.start();
        assertTrue("After start() the converter should be started", icc.isStarted());

        icc.stop();
        assertFalse("After stop() the converter should not be started", icc.isStarted());
    }

    @Test
    public void testContextAwareMethodsDoNotThrow() {
        IdentityCompositeConverter<String> icc = new IdentityCompositeConverter<>();
        // Use a dummy Context implementation (null is acceptable for this test because the method
        // only stores the reference). The goal is to ensure the call does not raise an exception.
        icc.setContext(null);
        assertNull("getContext should return the value previously set (null in this case)",
                   icc.getContext());

        // The following methods are void and should not throw.
        icc.addInfo("info message");
        icc.addWarn("warn message");
        icc.addError("error message");
        icc.addInfo("info with exception", new RuntimeException("test"));
        icc.addWarn("warn with exception", new IllegalStateException("test"));
        icc.addError("error with exception", new IllegalArgumentException("test"));
        icc.addStatus(null); // passing null status – implementation must tolerate it
    }
}
