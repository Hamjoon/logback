package ch.qos.logback.core.pattern.color;

import ch.qos.logback.core.pattern.Converter;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.Status;
import org.junit.Before;
import org.junit.Test;

import java.util.Collections;
import java.util.List;

import static org.junit.Assert.*;

public class CyanCompositeConverterTest {

    /**
     * A very small concrete {@link Converter} used as a child for the
     * {@link CyanCompositeConverter}. It simply returns a constant string.
     */
    private static class DummyConverter extends Converter<Object> {
        private final String payload;

        DummyConverter(String payload) {
            this.payload = payload;
        }

        @Override
        public String convert(Object event) {
            return payload;
        }
    }

    private CyanCompositeConverter<Object> cyanConverter;
    private DummyConverter dummyChild;

    @Before
    public void setUp() {
        cyanConverter = new CyanCompositeConverter<>();
        dummyChild = new DummyConverter("child-output");
        // The base classes implement LifeCycle; starting is required before conversion.
        cyanConverter.start();
    }

    /**
     * Verify that the overridden {@code getForegroundColorCode} method always returns
     * the cyan ANSI escape sequence, regardless of the supplied event (including {@code null}).
     */
    @Test
    public void testGetForegroundColorCodeReturnsCyan() {
        assertEquals(ANSIConstants.CYAN_FG, cyanConverter.getForegroundColorCode(null));
        assertEquals(ANSIConstants.CYAN_FG, cyanConverter.getForegroundColorCode(new Object()));
    }

    /**
     * When a child converter is attached, {@code convert(event)} must wrap the
     * child's output with the cyan foreground code and the default reset code.
     */
    @Test
    public void testConvertWithChildAddsColorCodes() {
        cyanConverter.setChildConverter(dummyChild);
        String result = cyanConverter.convert(null); // event is irrelevant for colour code

        // Expected pattern: CYAN_FG + child output + DEFAULT_FG
        String expected = ANSIConstants.CYAN_FG + dummyChild.convert(null) + ANSIConstants.DEFAULT_FG;

        assertEquals("Converted string should be colour‑wrapped correctly", expected, result);
    }

    /**
     * If no child converter is set, the base implementation should still return a
     * colourised empty string (i.e. just the start and reset codes). This behaviour
     * is defined by {@link ForegroundCompositeConverterBase}.
     */
    @Test
    public void testConvertWithoutChildReturnsOnlyColourCodes() {
        // Ensure no child is present
        cyanConverter.setChildConverter(null);
        String result = cyanConverter.convert(null);

        String expected = ANSIConstants.CYAN_FG + ANSIConstants.DEFAULT_FG;
        assertEquals("When no child is present, only colour codes should be emitted", expected, result);
    }

    /**
     * Verify the LifeCycle contract: after {@code start()} the converter reports
     * {@code isStarted() == true}, and after {@code stop()} it reports false.
     */
    @Test
    public void testLifeCycleStartStop() {
        assertTrue("Converter must be started after start()", cyanConverter.isStarted());

        cyanConverter.stop();
        assertFalse("Converter must report not started after stop()", cyanConverter.isStarted());
    }

    /**
     * The option list handling is delegated to {@link DynamicConverter}.
     * Supplying a null list should not cause a NPE and {@code getFirstOption()}
     * must return {@code null}.
     */
    @Test
    public void testOptionListNullHandling() {
        cyanConverter.setOptionList(null);
        assertNull("First option must be null when option list is null", cyanConverter.getFirstOption());
    }

    /**
     * Supplying a non‑empty option list should make {@code getFirstOption()}
     * return the first element.
     */
    @Test
    public void testOptionListNonEmpty() {
        List<String> options = Collections.singletonList("firstOption");
        cyanConverter.setOptionList(options);
        assertEquals("firstOption", cyanConverter.getFirstOption());
    }

    /**
     * The {@code toString()} implementation of the base class should contain the
     * class name; this is a lightweight sanity check that the method does not
     * throw.
     */
    @Test
    public void testToStringDoesNotThrow() {
        String description = cyanConverter.toString();
        assertNotNull("toString() must not return null", description);
        assertTrue("toString() should contain class name",
                description.contains(CyanCompositeConverter.class.getSimpleName()));
    }

    /**
     * Verify that {@code setChildConverter} correctly stores the child and that
     * {@code getChildConverter} returns the same instance.
     */
    @Test
    public void testSetAndGetChildConverter() {
        cyanConverter.setChildConverter(dummyChild);
        Converter<Object> retrieved = cyanConverter.getChildConverter();
        assertSame("Child converter retrieved must be the same instance that was set", dummyChild, retrieved);
    }

    /**
     * Ensure that calling {@code write} (inherited from {@link FormattingConverter})
     * produces the same colourised output as {@code convert}.
     */
    @Test
    public void testWriteProducesSameResultAsConvert() {
        cyanConverter.setChildConverter(dummyChild);
        StringBuilder sb = new StringBuilder();
        cyanConverter.write(sb, null);
        String expected = cyanConverter.convert(null);
        assertEquals("write() should produce the same string as convert()", expected, sb.toString());
    }

    /**
     * Verify that calling {@code addInfo}, {@code addWarn}, and {@code addError}
     * does not throw any exception when a {@code null} context is used.
     * (The base implementation simply forwards to the attached {@link Context},
     * which may be {@code null} – the contract is that it must handle this safely.)
     */
    @Test
    public void testLoggingMethodsDoNotThrowWhenContextIsNull() {
        cyanConverter.setContext(null);
        // The following calls should not throw NPEs
        cyanConverter.addInfo("info message");
        cyanConverter.addWarn("warn message");
        cyanConverter.addError("error message");
    }

    /**
     * When a {@link Context} is supplied, the converter must retain it.
     */
    @Test
    public void testContextPropagation() {
        Context mockContext = new Context() {
            // Minimal stub implementation – all methods are no‑ops
            @Override public void addStatus(Status status) {}
            @Override public void addInfo(String msg) {}
            @Override public void addInfo(String msg, Throwable ex) {}
            @Override public void addWarn(String msg) {}
            @Override public void addWarn(String msg, Throwable ex) {}
            @Override public void addError(String msg) {}
            @Override public void addError(String msg, Throwable ex) {}
            @Override public void setContext(Context context) {}
            @Override public Context getContext() { return this; }
        };
        cyanConverter.setContext(mockContext);
        assertSame("Context should be stored and returned unchanged", mockContext, cyanConverter.getContext());
    }
}
