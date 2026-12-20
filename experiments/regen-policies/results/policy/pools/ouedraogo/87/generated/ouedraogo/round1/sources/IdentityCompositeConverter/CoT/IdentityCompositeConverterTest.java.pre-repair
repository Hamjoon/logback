package ch.qos.logback.core.pattern;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.Status;
import org.junit.Test;

import java.util.Collections;
import java.util.List;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class IdentityCompositeConverterTest {

    /**
     * Simple concrete Converter used for testing. It returns a configurable
     * string when {@link #convert(Object)} is called.
     */
    private static class StubConverter extends Converter<String> {
        private final String result;

        StubConverter(String result) {
            this.result = result;
        }

        @Override
        public String convert(String event) {
            // ignore the event, return the preset result (may be null)
            return result;
        }
    }

    /**
     * --------------------------------------------------------------------
     *  List of public (inherited) methods that are relevant for testing
     * --------------------------------------------------------------------
     *
     * IdentityCompositeConverter<E> inherits the following public methods:
     *
     *  - String convert(E event)                     // from CompositeConverter
     *  - Converter<E> getChildConverter()           // from CompositeConverter
     *  - void setChildConverter(Converter<E> child) // from CompositeConverter
     *  - String toString()                          // from Object (overridden in CompositeConverter)
     *
     *  It also inherits many lifecycle / context methods from DynamicConverter,
     *  but those are not specific to the identity behaviour and are therefore
     *  not exercised here.
     *
     *  In addition, the protected method:
     *
     *  - String transform(E event, String in)       // overridden in this class
     *
     *  is directly accessible from the test class because the test resides in
     *  the same package (ch.qos.logback.core.pattern).  The tests below cover
     *  all of these methods.
     */

    // --------------------------------------------------------------------
    //  Basic behaviour of the protected `transform` method
    // --------------------------------------------------------------------
    @Test
    public void testTransformReturnsInputStringUnchanged() {
        IdentityCompositeConverter<String> converter = new IdentityCompositeConverter<>();

        // normal string
        assertEquals("hello", converter.transform("event", "hello"));

        // empty string
        assertEquals("", converter.transform("event", ""));

        // null input string – should be returned as null
        assertNull(converter.transform("event", null));

        // null event – should have no effect on the returned string
        assertEquals("world", converter.transform(null, "world"));
    }

    // --------------------------------------------------------------------
    //  getChildConverter / setChildConverter
    // --------------------------------------------------------------------
    @Test
    public void testSetAndGetChildConverter() {
        IdentityCompositeConverter<String> converter = new IdentityCompositeConverter<>();
        StubConverter child = new StubConverter("child-output");

        converter.setChildConverter(child);
        assertSame("The retrieved child converter should be the same instance that was set",
                child, converter.getChildConverter());
    }

    @Test
    public void testSetChildConverterToNull() {
        IdentityCompositeConverter<String> converter = new IdentityCompositeConverter<>();
        converter.setChildConverter(null);
        assertNull("Getting the child converter after setting it to null should return null",
                converter.getChildConverter());
    }

    // --------------------------------------------------------------------
    //  convert(E) – normal path with a non‑null child
    // --------------------------------------------------------------------
    @Test
    public void testConvertDelegatesToChildAndAppliesIdentityTransform() {
        IdentityCompositeConverter<String> converter = new IdentityCompositeConverter<>();

        // child returns a string that incorporates the event value
        StubConverter child = new StubConverter(null) {
            @Override
            public String convert(String event) {
                return "converted-" + event;
            }
        };
        converter.setChildConverter(child);

        String result = converter.convert("myEvent");
        assertEquals("convert should return exactly what the child produced (identity transform)",
                "converted-myEvent", result);
    }

    // --------------------------------------------------------------------
    //  convert(E) – child returns null
    // --------------------------------------------------------------------
    @Test
    public void testConvertWhenChildReturnsNull() {
        IdentityCompositeConverter<String> converter = new IdentityCompositeConverter<>();
        StubConverter child = new StubConverter(null); // child returns null
        converter.setChildConverter(child);

        assertNull("When the child converter returns null, convert should also return null",
                converter.convert("anyEvent"));
    }

    // --------------------------------------------------------------------
    //  convert(E) – no child set (null child)
    // --------------------------------------------------------------------
    @Test
    public void testConvertWithNoChildConverter() {
        IdentityCompositeConverter<String> converter = new IdentityCompositeConverter<>();
        converter.setChildConverter(null); // explicitly ensure null

        // The contract of CompositeConverter (as implemented in Logback) is that
        // a null child yields a null result from convert.  We assert this
        // behaviour; if the implementation throws NPE we fail the test with a
        // clear message.
        try {
            String result = converter.convert("event");
            assertNull("convert should return null when no child converter is configured", result);
        } catch (NullPointerException npe) {
            fail("convert threw NullPointerException when child converter was null");
        }
    }

    // --------------------------------------------------------------------
    //  toString – should never be null and should contain class name
    // --------------------------------------------------------------------
    @Test
    public void testToStringContainsClassName() {
        IdentityCompositeConverter<String> converter = new IdentityCompositeConverter<>();
        String description = converter.toString();

        assertNotNull("toString must never return null", description);
        assertThat(description, containsString(IdentityCompositeConverter.class.getSimpleName()));
    }

    // --------------------------------------------------------------------
    //  Lifecycle methods – simple sanity checks (they are inherited from
    //  DynamicConverter).  These do not depend on the identity logic but are
    //  public API that callers may use.
    // --------------------------------------------------------------------
    @Test
    public void testLifecycleStartStopIsStarted() {
        IdentityCompositeConverter<String> converter = new IdentityCompositeConverter<>();

        // Initially not started
        assertFalse("Converter should not be started before start() is called", converter.isStarted());

        // Start and verify state
        converter.start();
        assertTrue("Converter should be started after start() is called", converter.isStarted());

        // Stop and verify state
        converter.stop();
        assertFalse("Converter should not be started after stop() is called", converter.isStarted());
    }

    // --------------------------------------------------------------------
    //  Option handling – verify that setting and retrieving options works
    //  (inherited from DynamicConverter)
    // --------------------------------------------------------------------
    @Test
    public void testOptionListHandling() {
        IdentityCompositeConverter<String> converter = new IdentityCompositeConverter<>();

        List<String> options = Collections.singletonList("opt1");
        converter.setOptionList(options);

        // getFirstOption should return the first element, or null if empty
        assertEquals("First option should be 'opt1'", "opt1", converter.getFirstOption());

        // The internal list should be the same as what we set (modulo immutability)
        assertSame("Option list reference should be the same as setOptionList argument",
                options, converter.getOptionList());
    }

    // --------------------------------------------------------------------
    //  Context handling – ensure that the context can be set and retrieved.
    // --------------------------------------------------------------------
    @Test
    public void testContextAwareMethods() {
        IdentityCompositeConverter<String> converter = new IdentityCompositeConverter<>();
        Context dummyContext = new Context() {
            // Minimal stub implementation – all methods are no‑ops.
            @Override public void addStatus(Status status) {}
            @Override public void addInfo(String msg) {}
            @Override public void addInfo(String msg, Throwable ex) {}
            @Override public void addWarn(String msg) {}
            @Override public void addWarn(String msg, Throwable ex) {}
            @Override public void addError(String msg) {}
            @Override public void addError(String msg, Throwable ex) {}
            @Override public String getName() { return "dummy"; }
            @Override public void setName(String name) {}
            @Override public void start() {}
            @Override public void stop() {}
            @Override public boolean isStarted() { return true; }
        };

        converter.setContext(dummyContext);
        assertSame("Context retrieved should be the same instance that was set",
                dummyContext, converter.getContext());
    }
}
