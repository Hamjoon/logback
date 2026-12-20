package ch.qos.logback.core.pattern;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.util.stream.Stream;
import org.junit.jupiter.params.provider.Arguments;

class FormattingConverter_setFormattingInfo_Test {

    private TestFormattingConverter converter;

    /**
     * Simple concrete subclass used only for testing the abstract {@code FormattingConverter}.
     */
    private static class TestFormattingConverter extends FormattingConverter<Object> {

        /**
         * {@link FormattingConverter} already provides a final {@code getFormattingInfo()}
         * and a final {@code setFormattingInfo(FormatInfo)} implementation.
         * The only abstract method we have to implement comes from {@link Converter},
         * namely {@code convert(Object)}.
         */
        @Override
        public String convert(Object event) {
            // For the purpose of these tests the conversion result is irrelevant.
            // Returning a simple string keeps the implementation trivial.
            return event == null ? "null" : event.toString();
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance before each test to guarantee isolation.
        converter = new TestFormattingConverter();
    }

    @AfterEach
    void teardownAfterEach() {
        // Explicitly discard the reference; helps the GC in larger test suites.
        converter = null;
    }

    /**
     * Provides arguments for the {@link #shouldThrowWhenFormattingInfoAlreadySet(FormatInfo)} test.
     * The first argument is the value used for the *second* call to {@code setFormattingInfo}.
     */
    private static Stream<Arguments> alreadySetArguments() {
        return // second call with a non‑null FormatInfo
        Stream.// second call with a non‑null FormatInfo
        of(// second call with null
        Arguments.of(new FormatInfo(3, 8, false, true)), Arguments.of((FormatInfo) null));
    }

    @Test
    @DisplayName("setFormattingInfo assigns the provided FormatInfo when none is set")
    void shouldAssignFormattingInfoWhenNotPreviouslySet() {
        // given
        FormatInfo info = new FormatInfo(5, 10, true, false);
        // when
        converter.setFormattingInfo(info);
        // then
        assertSame(info, converter.getFormattingInfo(), "The FormattingInfo instance should be stored and returned unchanged");
    }

    @Test
    @DisplayName("setFormattingInfo throws IllegalStateException if called twice")
    void shouldThrowWhenFormattingInfoAlreadySet() {
        // given: first call sets a non‑null FormatInfo
        FormatInfo firstInfo = new FormatInfo(1, 2, true, false);
        converter.setFormattingInfo(firstInfo);
        // when / then: a second call – whatever the argument – must fail
        IllegalStateException exception = assertThrows(IllegalStateException.class, () -> converter.setFormattingInfo(new FormatInfo(3, 8, false, true)), "A second invocation must raise IllegalStateException");
        assertEquals("FormattingInfo has been already set", exception.getMessage(), "Exception message should match the contract");
        // also verify that the original info is still retained
        assertSame(firstInfo, converter.getFormattingInfo(), "Original FormattingInfo should remain unchanged after the exception");
    }

    @Test
    @DisplayName("setFormattingInfo accepts null argument when formattingInfo is initially null")
    void shouldAcceptNullArgumentWhenInitiallyNull() {
        // given: no formattingInfo set yet (converter created fresh)
        // when: we pass null – the method does not validate the argument
        assertDoesNotThrow(() -> converter.setFormattingInfo(null), "Passing null should not throw an IllegalStateException");
        // then: the internal field remains null
        assertNull(converter.getFormattingInfo(), "After setting a null value, getFormattingInfo() must return null");
    }
}