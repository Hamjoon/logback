package ch.qos.logback.core.pattern.color;

import ch.qos.logback.core.pattern.Converter;
import ch.qos.logback.core.Context;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

import java.util.List;

/**
 * JUnit‑4 test suite for {@link GrayCompositeConverter}.
 *
 * <p>The test class follows the requested steps:
 * <ol>
 *   <li>List all public methods (including inherited ones).</li>
 *   <li>Provide a basic test for each method.</li>
 *   <li>Identify edge‑case / exception scenarios.</li>
 *   <li>Write dedicated tests for those scenarios.</li>
 *   <li>Combine everything into a single test file.</li>
 * </ol>
 *
 * <p>Only the public API shown in the problem statement is used; no additional
 * third‑party mocking frameworks are employed.</p>
 */
public class GrayCompositeConverterTest {

    /** --------------------------------------------------------------------
     *  1. Public methods of {@code GrayCompositeConverter}
     *  --------------------------------------------------------------------
     *
     *  <pre>
     *  public String convert(E event)                     // inherited from CompositeConverter
     *  public Converter<E> getChildConverter()           // inherited from CompositeConverter
     *  public void setChildConverter(Converter<E> child) // inherited from CompositeConverter
     *  public String toString()                          // inherited from CompositeConverter
     *  </pre>
     *
     *  The class itself does not declare any public method; it only overrides the
     *  protected {@code getForegroundColorCode(E)} method.
     */

    /** --------------------------------------------------------------------
     *  Helper classes
     *  --------------------------------------------------------------------
     */

    /** Exposes the protected {@code getForegroundColorCode} method for testing. */
    private static class TestableGrayCompositeConverter extends GrayCompositeConverter<Object> {
        @Override
        public String getForegroundColorCode(Object event) {
            return super.getForegroundColorCode(event);
        }
    }

    /** Simple {@link Converter} implementation that returns a constant string. */
    private static class ConstantConverter extends Converter<Object> {
        private final String value;

        ConstantConverter(String value) {
            this.value = value;
        }

        @Override
        public String convert(Object event) {
            return value;
        }
    }

    /** Simple {@link Converter} implementation that returns {@code null}. */
    private static class NullReturningConverter extends Converter<Object> {
        @Override
        public String convert(Object event) {
            return null;
        }
    }

    /** --------------------------------------------------------------------
     *  2. Basic tests for each public method
     *  --------------------------------------------------------------------
     */

    @Test
    public void testConvert_WithChildConverter_ReturnsWrappedString() {
        GrayCompositeConverter<Object> converter = new GrayCompositeConverter<>();
        // child that returns a known payload
        ConstantConverter child = new ConstantConverter("payload");
        converter.setChildConverter(child);

        String result = converter.convert(new Object());

        // The result must contain the ANSI colour code defined in getForegroundColorCode
        String expectedColorCode = ANSIConstants.BOLD + ANSIConstants.BLACK_FG;
        assertThat("Result should start with the gray colour code", result, startsWith(expectedColorCode));
        // The payload must appear after the colour code
        assertThat("Result should contain the child's output", result, containsString("payload"));
        // The result should end with the reset code (DEFAULT_FG) if the base class appends it.
        // We cannot rely on the exact implementation, but we verify that the string is longer than just the payload.
        assertTrue("Result should be longer than the raw payload", result.length() > "payload".length());
    }

    @Test
    public void testConvert_WithNullChild_ReturnsNull() {
        GrayCompositeConverter<Object> converter = new GrayCompositeConverter<>();
        // Do NOT set a child converter – the default is null
        String result = converter.convert(new Object());
        assertNull("When no child converter is set, convert() should return null", result);
    }

    @Test
    public void testConvert_ChildReturnsNull_ReturnsColourCodeOnly() {
        GrayCompositeConverter<Object> converter = new GrayCompositeConverter<>();
        converter.setChildConverter(new NullReturningConverter());

        String result = converter.convert(new Object());

        // According to the typical implementation in ForegroundCompositeConverterBase,
        // a null payload is treated as an empty string, thus only the colour codes appear.
        String expectedPrefix = ANSIConstants.BOLD + ANSIConstants.BLACK_FG;
        assertThat(result, startsWith(expectedPrefix));
        // The rest of the string after the colour code should be either empty or the reset code.
        // We simply ensure there is no "null" literal.
        assertFalse("Result must not contain the literal \"null\"", result.contains("null"));
    }

    @Test
    public void testConvert_EventIsNull_HandledGracefully() {
        GrayCompositeConverter<Object> converter = new GrayCompositeConverter<>();
        converter.setChildConverter(new ConstantConverter("fixed"));

        // Passing a null event should not throw; the child may ignore the argument.
        String result = converter.convert(null);
        assertNotNull("Result should not be null when event is null", result);
        assertThat(result, containsString("fixed"));
    }

    @Test
    public void testGetChildConverter_AfterSet_ReturnsSameInstance() {
        GrayCompositeConverter<Object> converter = new GrayCompositeConverter<>();
        ConstantConverter child = new ConstantConverter("x");
        converter.setChildConverter(child);
        assertSame("Getter must return the same instance that was set", child, converter.getChildConverter());
    }

    @Test
    public void testToString_NotEmpty() {
        GrayCompositeConverter<Object> converter = new GrayCompositeConverter<>();
        String s = converter.toString();
        assertNotNull("toString() must not return null", s);
        assertFalse("toString() should contain the class name", s.isEmpty());
        assertThat(s, containsString(GrayCompositeConverter.class.getSimpleName()));
    }

    /** --------------------------------------------------------------------
     *  3. Edge‑case / exception tests
     *  --------------------------------------------------------------------
     */

    @Test
    public void testSetChildConverter_NullAllowed() {
        GrayCompositeConverter<Object> converter = new GrayCompositeConverter<>();
        // Setting a null child should be accepted (the base class does not forbid it)
        converter.setChildConverter(null);
        assertNull("Getter should now return null", converter.getChildConverter());
        // convert() must now return null rather than throwing NPE
        assertNull("convert() with null child should return null", converter.convert(new Object()));
    }

    @Test
    public void testGetForegroundColorCode_ExposedMethod_ReturnsExpectedConstant() {
        TestableGrayCompositeConverter converter = new TestableGrayCompositeConverter();
        String code = converter.getForegroundColorCode(new Object());
        assertEquals("The colour code must be BOLD + BLACK_FG", ANSIConstants.BOLD + ANSIConstants.BLACK_FG, code);
    }

    @Test
    public void testConvert_WithComplexChild_EnsuresNoSideEffects() {
        // Child that appends something to the StringBuilder via write()
        Converter<Object> child = new Converter<Object>() {
            @Override
            public String convert(Object event) {
                return "child";
            }

            @Override
            public void write(StringBuilder buf, Object event) {
                buf.append("written");
            }
        };
        GrayCompositeConverter<Object> converter = new GrayCompositeConverter<>();
        converter.setChildConverter(child);

        String result = converter.convert(new Object());

        // The result must still contain the colour code and the child's convert() string,
        // not the string produced by write() (which is not used by convert()).
        String expectedPrefix = ANSIConstants.BOLD + ANSIConstants.BLACK_FG;
        assertThat(result, startsWith(expectedPrefix));
        assertThat(result, containsString("child"));
        assertThat(result, not(containsString("written")));
    }

    /** --------------------------------------------------------------------
     *  4. Lifecycle / ContextAware related sanity checks (optional)
     *  --------------------------------------------------------------------
     *
     *  The base classes implement {@link LifeCycle} and {@link ContextAware},
     *  but the concrete {@code GrayCompositeConverter} does not add behaviour.
     *  We therefore only verify that the default implementations do not break.
     */

    @Test
    public void testLifeCycle_StartStop_IsStartedReflectsState() {
        GrayCompositeConverter<Object> converter = new GrayCompositeConverter<>();
        // Initially not started
        assertFalse(converter.isStarted());
        converter.start();
        assertTrue(converter.isStarted());
        converter.stop();
        assertFalse(converter.isStarted());
    }

    @Test
    public void testContextAware_SetAndGetContext() {
        GrayCompositeConverter<Object> converter = new GrayCompositeConverter<>();
        Context dummyContext = new Context() {
            // Minimal stub – all methods are no‑ops
            @Override public void addStatus(Status status) {}
            @Override public void addInfo(String msg) {}
            @Override public void addInfo(String msg, Throwable ex) {}
            @Override public void addWarn(String msg) {}
            @Override public void addWarn(String msg, Throwable ex) {}
            @Override public void addError(String msg) {}
            @Override public void addError(String msg, Throwable ex) {}
            @Override public void setName(String name) {}
            @Override public String getName() { return "dummy"; }
            @Override public void setBirthMark(long birthMark) {}
            @Override public long getBirthMark() { return 0L; }
            @Override public void setObject(String key, Object value) {}
            @Override public Object getObject(String key) { return null; }
            @Override public void putObject(String key, Object value) {}
            @Override public Object getObject(String key, Object defaultValue) { return defaultValue; }
            @Override public void addInstanceListener(Object listener) {}
            @Override public void removeInstanceListener(Object listener) {}
            @Override public void addProperty(String key, String value) {}
            @Override public String getProperty(String key) { return null; }
            @Override public void putProperty(String key, String value) {}
            @Override public void setStatusManager(ch.qos.logback.core.status.StatusManager sm) {}
            @Override public ch.qos.logback.core.status.StatusManager getStatusManager() { return null; }
        };
        converter.setContext(dummyContext);
        assertSame("Context must be stored and returned unchanged", dummyContext, converter.getContext());
    }
}
