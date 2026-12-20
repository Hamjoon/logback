package ch.qos.logback.core.pattern;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.pattern.FormatInfo;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.lang.reflect.Method;
import java.util.Arrays;
import java.util.List;

/**
 * Unit tests for {@link IdentityCompositeConverter}.
 *
 * The tests focus on the concrete behaviour provided by {@code IdentityCompositeConverter}
 * (the {@code transform} method) as well as the public API inherited from
 * {@link CompositeConverter} and its super‑classes.
 *
 * No external mocking frameworks are used – all objects are real instances
 * created through their public constructors or factory methods.
 */
public class IdentityCompositeConverterTest {

    /**
     * Helper method to invoke the protected {@code transform} method via reflection.
     */
    private <E> String invokeTransform(IdentityCompositeConverter<E> converter, E event, String in) throws Exception {
        Method m = IdentityCompositeConverter.class.getDeclaredMethod("transform", Object.class, String.class);
        m.setAccessible(true);
        return (String) m.invoke(converter, event, in);
    }

    @Test
    public void transform_ShouldReturnInputUnchanged() throws Exception {
        IdentityCompositeConverter<String> converter = new IdentityCompositeConverter<>();
        String input = "the‑input‑string";
        String result = invokeTransform(converter, "any‑event", input);
        assertEquals("transform must return the original input unchanged", input, result);
    }

    @Test
    public void childConverter_SetAndGet_ShouldReturnSameInstance() {
        IdentityCompositeConverter<String> parent = new IdentityCompositeConverter<>();
        IdentityCompositeConverter<String> child = new IdentityCompositeConverter<>();

        // initially no child
        assertNull("Initially child converter should be null", parent.getChildConverter());

        parent.setChildConverter(child);
        assertSame("Getter must return the exact instance set via setter", child, parent.getChildConverter());
    }

    @Test
    public void toString_ShouldContainClassName() {
        IdentityCompositeConverter<String> converter = new IdentityCompositeConverter<>();
        String representation = converter.toString();
        assertNotNull("toString must never return null", representation);
        assertThat("toString should contain the simple class name",
                representation, containsString(IdentityCompositeConverter.class.getSimpleName()));
    }

    @Test
    public void lifecycle_StartAndStop_ShouldToggleIsStarted() {
        IdentityCompositeConverter<String> converter = new IdentityCompositeConverter<>();

        // By default the component is not started
        assertFalse("Initially isStarted should be false", converter.isStarted());

        converter.start();
        assertTrue("After start() isStarted should be true", converter.isStarted());

        converter.stop();
        assertFalse("After stop() isStarted should be false again", converter.isStarted());
    }

    @Test
    public void options_SetAndRetrieve_FirstOptionShouldMatch() {
        IdentityCompositeConverter<String> converter = new IdentityCompositeConverter<>();
        List<String> options = Arrays.asList("first‑option", "second‑option");
        converter.setOptionList(options);

        assertEquals("getFirstOption must return the first element of the option list",
                "first‑option", converter.getFirstOption());

        // also verify that the internal list is the same instance (defensive copy is not required by contract)
        assertSame("Internal option list should be the same instance passed to setOptionList",
                options, getInternalOptionList(converter));
    }

    /**
     * Uses reflection to obtain the protected {@code getOptionList} method from the
     * {@link DynamicConverter} super‑class.
     */
    @SuppressWarnings("unchecked")
    private List<String> getInternalOptionList(IdentityCompositeConverter<?> converter) {
        try {
            Method m = DynamicConverter.class.getDeclaredMethod("getOptionList");
            m.setAccessible(true);
            return (List<String>) m.invoke(converter);
        } catch (Exception e) {
            fail("Unable to access getOptionList via reflection: " + e);
            return null; // unreachable
        }
    }

    @Test
    public void formattingInfo_SetAndGet_ShouldPreserveInstance() {
        IdentityCompositeConverter<String> converter = new IdentityCompositeConverter<>();
        FormatInfo fmtInfo = new FormatInfo(1, 10, true);
        converter.setFormattingInfo(fmtInfo);

        FormatInfo retrieved = converter.getFormattingInfo();
        assertSame("FormattingInfo getter must return the same instance that was set", fmtInfo, retrieved);
    }

    @Test
    public void contextAware_SetAndGetContext_ShouldWork() {
        IdentityCompositeConverter<String> converter = new IdentityCompositeConverter<>();
        Context mockContext = new Context() {
            // Minimal stub implementation; all methods are no‑ops
            @Override public void addStatus(Status status) {}
            @Override public void addInfo(String msg) {}
            @Override public void addInfo(String msg, Throwable ex) {}
            @Override public void addWarn(String msg) {}
            @Override public void addWarn(String msg, Throwable ex) {}
            @Override public void addError(String msg) {}
            @Override public void addError(String msg, Throwable ex) {}
            @Override public String getName() { return "test-context"; }
            @Override public void setName(String name) {}
        };

        converter.setContext(mockContext);
        assertSame("Context should be returned unchanged by getContext()", mockContext, converter.getContext());
    }

    @Test
    public void write_ShouldNotThrowWhenBufferIsNull() {
        // The write method is final in FormattingConverter and delegates to write(StringBuilder, E)
        // The default implementation should handle a null StringBuilder gracefully.
        IdentityCompositeConverter<String> converter = new IdentityCompositeConverter<>();
        try {
            converter.write(null, "event");
        } catch (Exception e) {
            fail("write(null, event) must not throw an exception, but got: " + e);
        }
    }

    @Test
    public void convert_ShouldDelegateToTransformWhenNoChild() {
        // When there is no child converter, CompositeConverter.convert is expected to call
        // transform(event, null) (implementation detail of Logback). We verify that the result
        // equals the input passed to transform (which is null in this case).
        IdentityCompositeConverter<String> converter = new IdentityCompositeConverter<>();

        // No child is set
        assertNull("Child converter must be null for this test", converter.getChildConverter());

        // The contract of IdentityCompositeConverter is that transform returns its second argument unchanged.
        // Therefore convert(event) should return null (the value passed to transform).
        String result = converter.convert("any-event");
        assertNull("convert(event) with no child should return null (the unchanged input)", result);
    }
}
