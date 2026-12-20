package ch.qos.logback.core.pattern.color;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.pattern.CompositeConverter;
import ch.qos.logback.core.pattern.Converter;
import ch.qos.logback.core.pattern.DynamicConverter;
import ch.qos.logback.core.spi.LifeCycle;
import ch.qos.logback.core.spi.ContextAware;
import org.junit.Test;

import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import static ch.qos.logback.core.pattern.color.ANSIConstants.BOLD;
import static ch.qos.logback.core.pattern.color.ANSIConstants.YELLOW_FG;
import static org.junit.Assert.*;

/**
 * Unit tests for {@link BoldYellowCompositeConverter}.
 *
 * <p>The tests focus on the only concrete behaviour introduced by this class –
 * the foreground colour code – while also exercising the lifecycle and option
 * handling inherited from the parent hierarchy.  No external mocking frameworks
 * are used and no library classes are subclassed; reflection is employed only
 * to access protected members required for a thorough verification.</p>
 */
public class BoldYellowCompositeConverterTest {

    /**
     * Helper to invoke a protected method via reflection.
     *
     * @param target the object on which to invoke the method
     * @param methodName the name of the method
     * @param paramTypes the parameter types
     * @param args the arguments
     * @return the result of the method invocation
     * @throws Exception if reflection fails
     */
    private static Object invokeProtected(Object target,
                                          String methodName,
                                          Class<?>[] paramTypes,
                                          Object... args) throws Exception {
        Method m = target.getClass().getDeclaredMethod(methodName, paramTypes);
        m.setAccessible(true);
        return m.invoke(target, args);
    }

    /**
     * Verify that the lifecycle methods work as specified by {@link LifeCycle}.
     */
    @Test
    public void lifecycle_startStop_isStarted() {
        BoldYellowCompositeConverter<Object> converter = new BoldYellowCompositeConverter<>();

        // initially not started
        assertFalse(converter.isStarted());

        // start → should be started
        converter.start();
        assertTrue(converter.isStarted());

        // stop → should no longer be started
        converter.stop();
        assertFalse(converter.isStarted());
    }

    /**
     * The converter should correctly store and retrieve the option list
     * defined in {@link DynamicConverter}.
     */
    @Test
    public void optionHandling_setAndGetOptionList() throws Exception {
        BoldYellowCompositeConverter<Object> converter = new BoldYellowCompositeConverter<>();

        // empty list → first option is null
        converter.setOptionList(Collections.emptyList());
        assertNull(converter.getFirstOption());

        // single option
        List<String> oneOption = Collections.singletonList("first");
        converter.setOptionList(oneOption);
        assertEquals("first", converter.getFirstOption());

        // multiple options – only the first is returned
        List<String> many = new ArrayList<>();
        many.add("alpha");
        many.add("beta");
        many.add("gamma");
        converter.setOptionList(many);
        assertEquals("alpha", converter.getFirstOption());

        // verify the internal list is the same instance (contract of the API)
        // we use reflection to fetch the protected field.
        @SuppressWarnings("unchecked")
        List<String> internal = (List<String>) invokeProtected(converter, "getOptionList", new Class<?>[0]);
        assertSame(many, internal);
    }

    /**
     * The concrete implementation must return the concatenation of the BOLD
     * and YELLOW foreground ANSI constants, regardless of the event supplied.
     */
    @Test
    public void getForegroundColorCode_returnsBoldYellow() throws Exception {
        BoldYellowCompositeConverter<Object> converter = new BoldYellowCompositeConverter<>();

        // The method is protected – use reflection.
        String result = (String) invokeProtected(
                converter,
                "getForegroundColorCode",
                new Class<?>[]{Object.class},
                new Object[]{null});

        assertEquals(BOLD + YELLOW_FG, result);
    }

    /**
     * Verify that {@link CompositeConverter#convert(Object)} delegates to the
     * child converter and that the resulting string is wrapped with the colour
     * code produced by {@link #getForegroundColorCode(Object)}.
     *
     * <p>Because the library does not expose a concrete {@link Converter}
     * implementation we create a minimal one inside the test – this is the only
     * place we subclass an abstract library class and it is required to obtain
     * a meaningful conversion result.</p>
     */
    @Test
    public void convert_delegatesToChild_andWrapsWithColorCode() {
        // --- a tiny concrete Converter that returns a fixed payload -----------------
        class FixedStringConverter extends Converter<Object> {
            private final String payload;

            FixedStringConverter(String payload) {
                this.payload = payload;
            }

            @Override
            public String convert(Object event) {
                return payload;
            }
        }

        BoldYellowCompositeConverter<Object> converter = new BoldYellowCompositeConverter<>();

        // set a child that simply returns "hello"
        FixedStringConverter child = new FixedStringConverter("hello");
        converter.setChildConverter(child);

        // Exercise the public convert() method
        String result = converter.convert(new Object());

        // Expected format: <BOLD><YELLOW> + child output + ANSI reset (if any)
        // The base class adds the reset code (ANSIConstants.DEFAULT) after the
        // transformed text.  The constant is not part of the public API, but
        // we can safely assert that the result starts with the colour code and
        // ends with the child output.
        assertTrue("Result should start with the colour code",
                result.startsWith(BOLD + YELLOW_FG));
        assertTrue("Result should contain the child output",
                result.contains("hello"));
    }

    /**
     * Ensure that {@link CompositeConverter#toString()} never returns {@code null}
     * even when no child converter is attached.
     */
    @Test
    public void toString_neverNull() {
        BoldYellowCompositeConverter<Object> converter = new BoldYellowCompositeConverter<>();
        // No child set
        assertNotNull("toString must not be null", converter.toString());

        // After setting a child
        class Dummy extends Converter<Object> {
            @Override
            public String convert(Object event) {
                return "";
            }
        }
        converter.setChildConverter(new Dummy());
        assertNotNull("toString must not be null after setting child", converter.toString());
    }

    /**
     * Verify that the converter can be associated with a {@link Context}
     * without throwing exceptions.  The actual {@link Context} implementation
     * is not needed for this test – we use a minimal stub.
     */
    @Test
    public void contextAware_setAndGetContext() {
        // Minimal stub for Context
        class DummyContext implements Context {
            @Override public String getName() { return "dummy"; }
            @Override public void setName(String name) {}
            @Override public void addStatus(Status status) {}
            @Override public void addInfo(String msg) {}
            @Override public void addInfo(String msg, Throwable ex) {}
            @Override public void addWarn(String msg) {}
            @Override public void addWarn(String msg, Throwable ex) {}
            @Override public void addError(String msg) {}
            @Override public void addError(String msg, Throwable ex) {}
            @Override public void addInstanceListener(ch.qos.logback.core.spi.LifeCycle listener) {}
            @Override public void removeInstanceListener(ch.qos.logback.core.spi.LifeCycle listener) {}
            @Override public java.util.List<ch.qos.logback.core.spi.LifeCycle> getInstanceListenerList() { return null; }
            @Override public void addStatusListener(ch.qos.logback.core.status.StatusListener listener) {}
            @Override public void removeStatusListener(ch.qos.logback.core.status.StatusListener listener) {}
            @Override public java.util.List<ch.qos.logback.core.status.StatusListener> getStatusListenerList() { return null; }
            @Override public void addInfo(String msg, Object... args) {}
            @Override public void addWarn(String msg, Object... args) {}
            @Override public void addError(String msg, Object... args) {}
            @Override public void addInfo(String msg, Throwable ex, Object... args) {}
            @Override public void addWarn(String msg, Throwable ex, Object... args) {}
            @Override public void addError(String msg, Throwable ex, Object... args) {}
        }

        DummyContext ctx = new DummyContext();
        BoldYellowCompositeConverter<Object> converter = new BoldYellowCompositeConverter<>();
        converter.setContext(ctx);
        assertSame("Context returned must be the one set", ctx, converter.getContext());
    }
}
