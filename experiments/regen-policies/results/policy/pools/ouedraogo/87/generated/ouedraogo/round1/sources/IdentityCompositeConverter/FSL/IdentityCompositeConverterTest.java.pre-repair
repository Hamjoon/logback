package ch.qos.logback.core.pattern;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.spi.LifeCycle;
import org.junit.Test;
import static org.junit.Assert.*;

/**
 * Test suite for {@link IdentityCompositeConverter}.
 *
 * The class under test is a trivial identity converter – it simply returns the
 * string produced by its child converter (or the empty string when no child is
 * present).  The tests exercise the public API inherited from
 * {@link CompositeConverter} and {@link DynamicConverter} without using any
 * mocking frameworks or subclassing any abstract Logback types (as required
 * by the task description).
 */
public class IdentityCompositeConverterTest {

    /**
     * Verify that the converter reports the correct life‑cycle state after
     * {@code start()} and {@code stop()} calls.
     */
    @Test
    public void testLifeCycleTransitions() {
        IdentityCompositeConverter<String> icc = new IdentityCompositeConverter<>();

        // Initially the converter is not started.
        assertFalse("Converter should not be started before start()", icc.isStarted());

        // After start() it must report started.
        icc.start();
        assertTrue("Converter should be started after start()", icc.isStarted());

        // After stop() it must report not started.
        icc.stop();
        assertFalse("Converter should not be started after stop()", icc.isStarted());
    }

    /**
     * When no child converter is attached, {@code convert(event)} must return
     * the empty string (the default behaviour of {@link CompositeConverter}).
     */
    @Test
    public void testConvertWithoutChildReturnsEmptyString() {
        IdentityCompositeConverter<String> icc = new IdentityCompositeConverter<>();
        icc.start();                     // ensure the converter is started
        String result = icc.convert("any event");
        assertEquals("When no child is set, convert should return empty string", "", result);
    }

    /**
     * The {@code setChildConverter} / {@code getChildConverter} pair must store
     * and retrieve the child converter correctly, even when the value is {@code null}.
     */
    @Test
    public void testSetAndGetChildConverter() {
        IdentityCompositeConverter<String> icc = new IdentityCompositeConverter<>();

        // Initially there is no child.
        assertNull("Initial child converter should be null", icc.getChildConverter());

        // Setting a null child must keep the getter returning null.
        icc.setChildConverter(null);
        assertNull("Child converter should remain null after setting null", icc.getChildConverter());

        // Use a concrete child converter supplied by Logback (LiteralConverter) which
        // is a non‑abstract implementation of {@link Converter}.  This avoids
        // violating the “no subclassing abstract classes” rule.
        LiteralConverter literal = new LiteralConverter();
        // The literal converter returns the literal string that we set via its option list.
        // Setting a single option makes the converter output that literal.
        literal.setOptionList(java.util.Collections.singletonList("CHILD_OUTPUT"));
        literal.start(); // required before use

        icc.setChildConverter(literal);
        assertSame("Getter should return the exact instance that was set", literal, icc.getChildConverter());

        // Verify that the identity converter forwards the child's output unchanged.
        icc.start(); // start the parent after the child is attached
        String out = icc.convert("ignored event");
        assertEquals("Identity converter must forward child output unchanged",
                     "CHILD_OUTPUT", out);
    }

    /**
     * {@code toString()} must never throw and should contain the simple class name
     * (convention used by Logback's converters).  This test simply guards against
     * regressions that could cause a {@code NullPointerException}.
     */
    @Test
    public void testToStringDoesNotThrow() {
        IdentityCompositeConverter<String> icc = new IdentityCompositeConverter<>();
        String s = icc.toString();
        assertNotNull("toString() must not return null", s);
        assertTrue("toString() should contain the class name",
                   s.contains(IdentityCompositeConverter.class.getSimpleName()));
    }

    /**
     * The converter must correctly handle a {@code null} event argument.
     * The implementation of {@code CompositeConverter.convert} does not
     * depend on the event value when the child does not use it.
     */
    @Test
    public void testConvertWithNullEvent() {
        IdentityCompositeConverter<String> icc = new IdentityCompositeConverter<>();
        icc.start(); // ensure started
        String result = icc.convert(null);
        assertEquals("With no child, convert(null) should still return empty string", "", result);
    }

    /**
     * Verify that the converter respects the {@code ContextAware} contract:
     * after setting a context, {@code getContext()} returns the same instance.
     */
    @Test
    public void testContextAware() {
        IdentityCompositeConverter<String> icc = new IdentityCompositeConverter<>();
        // Use a simple stub implementation of Context (the interface is part of Logback).
        Context stubContext = new Context() {
            @Override public void addStatus(Status status) {}
            @Override public void addInfo(String msg) {}
            @Override public void addInfo(String msg, Throwable ex) {}
            @Override public void addWarn(String msg) {}
            @Override public void addWarn(String msg, Throwable ex) {}
            @Override public void addError(String msg) {}
            @Override public void addError(String msg, Throwable ex) {}
            @Override public void setName(String name) {}
            @Override public String getName() { return "stub"; }
            @Override public void start() {}
            @Override public void stop() {}
            @Override public boolean isStarted() { return true; }
            @Override public void setContext(Context context) {}
            @Override public Context getContext() { return this; }
        };

        icc.setContext(stubContext);
        assertSame("getContext should return the context that was set", stubContext, icc.getContext());
    }
}
