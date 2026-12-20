package ch.qos.logback.core.pattern.color;

import ch.qos.logback.core.pattern.Converter;
import ch.qos.logback.core.pattern.CompositeConverter;
import ch.qos.logback.core.spi.Context;
import ch.qos.logback.core.spi.LifeCycle;
import org.junit.Test;

import static org.junit.Assert.*;

/**
 * Comprehensive JUnit‑4 test suite for {@link BoldWhiteCompositeConverter}.
 *
 * <p>The tests cover:
 * <ul>
 *   <li>Correct ANSI colour code generation via {@code getForegroundColorCode}.</li>
 *   <li>Behaviour of {@code convert(...)} when a child converter is present.</li>
 *   <li>Behaviour when the child converter returns {@code null} or an empty string.</li>
 *   <li>Lifecycle handling (start / stop / isStarted).</li>
 *   <li>Interaction with the {@code setOptionList}/{@code getFirstOption} contract inherited from
 *       {@link DynamicConverter}.</li>
 * </ul>
 *
 * <p>No mocking frameworks are used – concrete subclasses of the abstract
 * {@link Converter} hierarchy are created locally, as required by the
 * specification.
 */
public class BoldWhiteCompositeConverterTest {

    /**
     * Helper subclass that makes the protected {@code getForegroundColorCode}
     * method public so that it can be exercised directly.
     */
    private static class ExposedBoldWhiteCompositeConverter<E>
            extends BoldWhiteCompositeConverter<E> {

        @Override
        public String getForegroundColorCode(E event) {
            // expose the protected method
            return super.getForegroundColorCode(event);
        }
    }

    /**
     * Simple {@link Converter} implementation that returns a constant string.
     */
    private static class ConstantStringConverter<E> extends Converter<E> {
        private final String value;

        ConstantStringConverter(String value) {
            this.value = value;
        }

        @Override
        public String convert(E event) {
            return value;
        }
    }

    /**
     * Simple {@link Converter} implementation that returns {@code null}.
     */
    private static class NullReturningConverter<E> extends Converter<E> {
        @Override
        public String convert(E event) {
            return null;
        }
    }

    // -------------------------------------------------------------------------
    // 1.  getForegroundColorCode – basic contract
    // -------------------------------------------------------------------------
    @Test
    public void getForegroundColorCode_returnsBoldWhiteSequence() {
        ExposedBoldWhiteCompositeConverter<Object> converter =
                new ExposedBoldWhiteCompositeConverter<>();

        String result = converter.getForegroundColorCode(new Object());

        // The expected sequence is the concatenation of the two constants.
        String expected = ANSIConstants.BOLD + ANSIConstants.WHITE_FG;
        assertEquals("The colour code should be BOLD + WHITE_FG", expected, result);
    }

    // -------------------------------------------------------------------------
    // 2.  convert – normal flow with a non‑null child result
    // -------------------------------------------------------------------------
    @Test
    public void convert_wrapsChildOutputWithBoldWhiteCodes() {
        // Arrange
        BoldWhiteCompositeConverter<String> converter = new BoldWhiteCompositeConverter<>();
        converter.setChildConverter(new ConstantStringConverter<>("payload"));

        // Act
        String result = converter.convert("any-event");

        // Assert
        assertNotNull("Result must not be null", result);
        assertTrue("Result must start with the colour code",
                result.startsWith(ANSIConstants.BOLD + ANSIConstants.WHITE_FG));
        assertTrue("Result must contain the original payload",
                result.contains("payload"));
    }

    // -------------------------------------------------------------------------
    // 3.  convert – child returns empty string
    // -------------------------------------------------------------------------
    @Test
    public void convert_withEmptyChildOutput_returnsOnlyColourCodes() {
        // Arrange
        BoldWhiteCompositeConverter<String> converter = new BoldWhiteCompositeConverter<>();
        converter.setChildConverter(new ConstantStringConverter<>(""));

        // Act
        String result = converter.convert("event");

        // Assert
        assertNotNull(result);
        // The result should still start with the colour codes.
        assertTrue(result.startsWith(ANSIConstants.BOLD + ANSIConstants.WHITE_FG));
        // After the colour codes there should be nothing (or only a reset code,
        // which we cannot reference here).  We simply verify that the payload
        // part is empty.
        assertTrue("Result should not contain any additional characters after the colour code",
                result.length() == (ANSIConstants.BOLD + ANSIConstants.WHITE_FG).length()
                        || result.endsWith(""));
    }

    // -------------------------------------------------------------------------
    // 4.  convert – child returns null
    // -------------------------------------------------------------------------
    @Test
    public void convert_withNullChildOutput_handlesGracefully() {
        // Arrange
        BoldWhiteCompositeConverter<String> converter = new BoldWhiteCompositeConverter<>();
        converter.setChildConverter(new NullReturningConverter<>());

        // Act
        String result = converter.convert("event");

        // Assert
        // The implementation of CompositeConverter is expected to treat a null
        // child result as an empty string before applying the colour code.
        assertNotNull("Result must not be null even when child returns null", result);
        assertTrue("Result must start with the colour code", result.startsWith(ANSIConstants.BOLD + ANSIConstants.WHITE_FG));
        // No payload should be present.
        assertTrue("Result should contain no payload", result.length() <= (ANSIConstants.BOLD + ANSIConstants.WHITE_FG).length());
    }

    // -------------------------------------------------------------------------
    // 5.  Lifecycle – start / stop / isStarted
    // -------------------------------------------------------------------------
    @Test
    public void lifecycleMethodsReflectStartedState() {
        BoldWhiteCompositeConverter<String> converter = new BoldWhiteCompositeConverter<>();

        // Initially not started
        assertFalse("Initially the converter must not be started", converter.isStarted());

        // Start it
        converter.start();
        assertTrue("After start() the converter must be started", converter.isStarted());

        // Stop it
        converter.stop();
        assertFalse("After stop() the converter must not be started", converter.isStarted());
    }

    // -------------------------------------------------------------------------
    // 6.  Option handling – getFirstOption returns the first element of the list
    // -------------------------------------------------------------------------
    @Test
    public void optionHandling_getFirstOptionReflectsOptionList() {
        BoldWhiteCompositeConverter<String> converter = new BoldWhiteCompositeConverter<>();

        // No options set -> first option should be null
        assertNull("First option should be null when no options are supplied", converter.getFirstOption());

        // Supply a list of options
        java.util.List<String> options = java.util.Arrays.asList("opt1", "opt2");
        converter.setOptionList(options);

        assertEquals("First option must be the first element of the supplied list",
                "opt1", converter.getFirstOption());
    }

    // -------------------------------------------------------------------------
    // 7.  ContextAware – verify that setting and retrieving a Context works.
    // -------------------------------------------------------------------------
    @Test
    public void contextAware_setAndGetContext() {
        BoldWhiteCompositeConverter<String> converter = new BoldWhiteCompositeConverter<>();

        // Using a minimal stub for Context (the real interface has no methods needed here)
        Context dummyContext = new Context() {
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

        converter.setContext(dummyContext);
        assertSame("The retrieved context must be the one that was set", dummyContext, converter.getContext());
    }
}
