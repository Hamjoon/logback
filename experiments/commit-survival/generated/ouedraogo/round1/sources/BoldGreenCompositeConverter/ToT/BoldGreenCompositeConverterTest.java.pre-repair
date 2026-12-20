package ch.qos.logback.core.pattern.color;

import ch.qos.logback.core.pattern.CompositeConverter;
import ch.qos.logback.core.pattern.DynamicConverter;
import ch.qos.logback.core.spi.ContextAware;
import ch.qos.logback.core.spi.LifeCycle;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.Status;
import org.junit.Test;
import org.junit.Before;
import org.junit.After;
import org.mockito.Mockito;

import java.util.Arrays;
import java.util.List;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class BoldGreenCompositeConverterTest {

    private BoldGreenCompositeConverter<Object> converter;

    @Before
    public void setUp() {
        converter = new BoldGreenCompositeConverter<>();
    }

    @After
    public void tearDown() {
        // Ensure the converter is stopped after each test to avoid side‑effects
        if (converter.isStarted()) {
            converter.stop();
        }
    }

    /**
     * The core contract of {@link BoldGreenCompositeConverter} is to return the
     * ANSI code for *bold green* regardless of the event supplied.
     */
    @Test
    public void testGetForegroundColorCodeReturnsBoldGreen() {
        // The method does not depend on the event; null is a valid argument.
        String code = converter.getForegroundColorCode(null);
        assertThat("The ANSI code must be the concatenation of BOLD and GREEN_FG",
                code, is(ANSIConstants.BOLD + ANSIConstants.GREEN_FG));
    }

    /**
     * Verify that the {@link LifeCycle} methods behave as defined in the
     * {@link DynamicConverter} super‑class – i.e. {@code start()} marks the
     * converter as started and {@code stop()} clears that flag.
     */
    @Test
    public void testLifecycleStartStop() {
        assertFalse("Initially the converter must not be started", converter.isStarted());

        converter.start();
        assertTrue("After start() the converter must be started", converter.isStarted());

        converter.stop();
        assertFalse("After stop() the converter must not be started", converter.isStarted());
    }

    /**
     * The converter inherits option handling from {@link DynamicConverter}.
     * When an option list is supplied, {@code getFirstOption()} should return
     * the first element; when the list is {@code null} or empty it should
     * return {@code null}.
     */
    @Test
    public void testOptionListBehaviour() {
        // No options set → first option is null
        assertNull("Without an option list the first option must be null", converter.getFirstOption());

        // Single option
        List<String> single = Arrays.asList("first");
        converter.setOptionList(single);
        assertEquals("first", converter.getFirstOption());

        // Multiple options – only the first is returned
        List<String> many = Arrays.asList("alpha", "beta", "gamma");
        converter.setOptionList(many);
        assertEquals("alpha", converter.getFirstOption());

        // Null option list – should behave like an empty list
        converter.setOptionList(null);
        assertNull("A null option list must result in a null first option", converter.getFirstOption());
    }

    /**
     * The {@link ContextAware} contract requires that a context can be set and
     * retrieved without throwing. We use a Mockito mock for the {@link Context}
     * because the real implementation is not needed for this unit test.
     */
    @Test
    public void testContextAwareMethods() {
        Context mockContext = Mockito.mock(Context.class);
        converter.setContext(mockContext);
        assertSame("The context returned must be the same instance that was set",
                mockContext, converter.getContext());

        // The status‑adding methods are void; we only verify that they do not
        // throw any exception.
        Status mockStatus = Mockito.mock(Status.class);
        converter.addStatus(mockStatus);
        converter.addInfo("info message");
        converter.addInfo("info with throwable", new RuntimeException("test"));
        converter.addWarn("warning message");
        converter.addWarn("warning with throwable", new IllegalStateException("test"));
        converter.addError("error message");
        converter.addError("error with throwable", new AssertionError("test"));
    }

    /**
     * Although {@link BoldGreenCompositeConverter} does not override {@code toString},
     * the inherited implementation should never return {@code null} and must contain
     * the class name for debugging purposes.
     */
    @Test
    public void testToStringContainsClassName() {
        String description = converter.toString();
        assertNotNull("toString() must never return null", description);
        assertThat(description, containsString(BoldGreenCompositeConverter.class.getSimpleName()));
    }
}
