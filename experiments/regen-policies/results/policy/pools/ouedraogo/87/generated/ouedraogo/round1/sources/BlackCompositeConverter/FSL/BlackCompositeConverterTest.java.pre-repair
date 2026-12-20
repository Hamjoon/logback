package ch.qos.logback.core.pattern.color;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.pattern.FormatInfo;
import org.junit.Test;

import java.lang.reflect.Method;
import java.util.Collections;
import java.util.List;

import static org.junit.Assert.*;

public class BlackCompositeConverterTest {

    /**
     * Helper subclass that makes the protected {@code getForegroundColorCode}
     * method visible for testing.
     */
    private static class TestableBlackCompositeConverter<E> extends BlackCompositeConverter<E> {
        public String exposeGetForegroundColorCode(E event) {
            return super.getForegroundColorCode(event);
        }
    }

    /**
     * Verify that the {@code getForegroundColorCode} implementation returns
     * the ANSI constant that represents black foreground colour.
     */
    @Test
    public void testGetForegroundColorCodeReturnsBlackConstant() {
        TestableBlackCompositeConverter<Object> converter = new TestableBlackCompositeConverter<>();
        String colourCode = converter.exposeGetForegroundColorCode(new Object());

        // The constant is defined in {@code ANSIConstants}.  We compare against it
        // directly to avoid hard‑coding the escape sequence.
        assertEquals("Foreground colour code should be the black ANSI constant",
                ANSIConstants.BLACK_FG, colourCode);
    }

    /**
     * The converter implements {@link ch.qos.logback.core.spi.LifeCycle}.
     * After {@code start()} the converter must report {@code isStarted()==true},
     * and after {@code stop()} it must report {@code false}.
     */
    @Test
    public void testLifeCycleStartStop() {
        BlackCompositeConverter<Object> converter = new BlackCompositeConverter<>();

        // Initially the converter is not started
        assertFalse("Converter should not be started before start() is called", converter.isStarted());

        // Start and verify
        converter.start();
        assertTrue("Converter should be started after start() is called", converter.isStarted());

        // Stop and verify
        converter.stop();
        assertFalse("Converter should not be started after stop() is called", converter.isStarted());
    }

    /**
     * {@code setChildConverter} and {@code getChildConverter} are concrete
     * methods provided by {@link ch.qos.logback.core.pattern.CompositeConverter}.
     * This test ensures that a child converter can be stored and retrieved.
     * We use another {@code BlackCompositeConverter} instance as the child;
     * the child itself is not exercised – we only verify the wiring.
     */
    @Test
    public void testSetAndGetChildConverter() {
        BlackCompositeConverter<Object> parent = new BlackCompositeConverter<>();
        BlackCompositeConverter<Object> child = new BlackCompositeConverter<>();

        // Initially there is no child
        assertNull("Initially child converter should be null", parent.getChildConverter());

        // Set child and verify retrieval
        parent.setChildConverter(child);
        assertSame("Child converter returned by getChildConverter() must be the same instance set earlier",
                child, parent.getChildConverter());

        // Reset to null and verify again
        parent.setChildConverter(null);
        assertNull("After resetting, child converter should be null again", parent.getChildConverter());
    }

    /**
     * The {@code setOptionList} / {@code getOptionList} behaviour is defined in the
     * {@link ch.qos.logback.core.pattern.DynamicConverter} base class.
     * This test confirms that an option list can be stored and later retrieved.
     */
    @Test
    public void testOptionListHandling() {
        BlackCompositeConverter<Object> converter = new BlackCompositeConverter<>();

        List<String> options = Collections.singletonList("sampleOption");
        converter.setOptionList(options);

        List<String> retrieved = converter.getOptionList();
        assertEquals("Option list retrieved must equal the one that was set", options, retrieved);

        // The first option shortcut should also work
        assertEquals("First option should match the single entry supplied",
                "sampleOption", converter.getFirstOption());
    }

    /**
     * Verify that the {@code setContext} / {@code getContext} pair works.
     * We use a minimal stub implementation of {@link Context} because the
     * concrete class is not part of the public API supplied for the test.
     */
    @Test
    public void testContextAwareMethods() {
        BlackCompositeConverter<Object> converter = new BlackCompositeConverter<>();

        // Create a simple Context stub (anonymous class implementing the interface)
        Context stubContext = new Context() {
            @Override public void addStatus(Status status) {}
            @Override public void addInfo(String msg) {}
            @Override public void addInfo(String msg, Throwable ex) {}
            @Override public void addWarn(String msg) {}
            @Override public void addWarn(String msg, Throwable ex) {}
            @Override public void addError(String msg) {}
            @Override public void addError(String msg, Throwable ex) {}
            @Override public Context getContext() { return this; }
            @Override public void setContext(Context context) {}
        };

        // Initially no context
        assertNull("Context should be null before being set", converter.getContext());

        // Set and verify
        converter.setContext(stubContext);
        assertSame("Context retrieved must be the same instance that was set", stubContext, converter.getContext());
    }

    /**
     * The {@code toString()} method is inherited from {@link CompositeConverter}.
     * The default implementation returns the class name; we verify that it is
     * non‑null and contains the simple name of the class.
     */
    @Test
    public void testToStringImplementation() {
        BlackCompositeConverter<Object> converter = new BlackCompositeConverter<>();
        String description = converter.toString();

        assertNotNull("toString() must not return null", description);
        assertTrue("toString() should contain the simple class name",
                description.contains(BlackCompositeConverter.class.getSimpleName()));
    }
}
