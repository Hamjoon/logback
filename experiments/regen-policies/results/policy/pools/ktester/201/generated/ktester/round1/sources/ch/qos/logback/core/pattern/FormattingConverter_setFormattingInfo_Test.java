package ch.qos.logback.core.pattern;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class FormattingConverter_setFormattingInfo_Test {

    private FormattingConverter<Object> converter;

    /**
     * A shared instance used for the “same object twice” scenario.
     */
//     private static final FormatInfo SHARED_INFO = new FormatInfo(4, false);

    /**
     * Simple concrete implementation of the abstract {@link FormattingConverter}.
     */
    private static class DummyConverter extends FormattingConverter<Object> {

        @Override
        public String convert(Object event) {
            // No conversion logic needed for these tests.
            return "";
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance for each test to avoid state leakage.
        converter = new DummyConverter();
    }

    @AfterEach
    void teardownAfterEach() {
        // Help GC and ensure no accidental reuse.
        converter = null;
    }

    /**
     * Provides a {@link FormatInfo} instance and a {@code null} value.
     */
    private static Stream<Arguments> firstAssignmentProvider() {
        return Stream.of(// non‑null instance
        Arguments.of(new FormatInfo(5, Integer.MAX_VALUE)), // null value
        Arguments.of((FormatInfo) null));
    }

    /**
     * Supplies combinations for the second‑assignment failure scenarios.
     */
    private static Stream<Arguments> secondAssignmentProvider() {
        FormatInfo firstA = new FormatInfo(3, Integer.MAX_VALUE);
        FormatInfo secondA = new FormatInfo(7, Integer.MAX_VALUE);
        FormatInfo firstB = new FormatInfo(10, Integer.MAX_VALUE);
        FormatInfo secondB = null;
        return Stream.of(// different non‑null instances
        Arguments.of(firstA, secondA), // second argument is null
        Arguments.of(firstB, secondB), // both arguments reference the same instance
        Arguments.of(SHARED_INFO, SHARED_INFO));
    }

    @Test
    void setFormattingInfo_whenNotSet_thenSetsAndRetrievable() {
        // given
        FormatInfo formatInfo = new FormatInfo(1, 10, true, false);
        // when
        converter.setFormattingInfo(formatInfo);
        // then
        assertSame(formatInfo, converter.getFormattingInfo(), "FormattingInfo should be stored and returned unchanged");
    }

    @Test
    void setFormattingInfo_whenAlreadySet_thenThrowsIllegalStateException() {
        // given
        // default instance
        FormatInfo firstInfo = new FormatInfo();
        converter.setFormattingInfo(firstInfo);
        FormatInfo secondInfo = new FormatInfo(5, 15);
        // when / then
        IllegalStateException thrown = assertThrows(IllegalStateException.class, () -> converter.setFormattingInfo(secondInfo), "Calling setFormattingInfo a second time must throw IllegalStateException");
        assertEquals("FormattingInfo has been already set", thrown.getMessage(), "Exception message should match the contract");
    }

    /**
     * Verifies that the first call to {@code setFormattingInfo} stores the
     * supplied {@link FormatInfo} (or {@code null}) and that the same instance
     * is returned by {@code getFormattingInfo()}.
     */
    @ParameterizedTest(name = "setFormattingInfo succeeds on first call with {0}")
    @MethodSource("firstAssignmentProvider")
    void setFormattingInfo_successfulFirstAssignment(FormatInfo formattingInfo) {
        // when
        converter.setFormattingInfo(formattingInfo);
        // then
        assertSame(formattingInfo, converter.getFormattingInfo(), "FormattingInfo should be stored and returned unchanged");
    }

    /**
     * After a successful first assignment, any subsequent call must throw
     * {@link IllegalStateException} regardless of the argument (different,
     * {@code null}, or the same instance). The original {@link FormatInfo}
     * must remain unchanged.
     */
    @ParameterizedTest(name = "second setFormattingInfo throws with first={0}, second={1}")
    @MethodSource("secondAssignmentProvider")
    void setFormattingInfo_secondAssignmentThrows(FormatInfo firstInfo, FormatInfo secondInfo) {
        // given – first successful assignment
        converter.setFormattingInfo(firstInfo);
        // when / then – second call must fail
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> converter.setFormattingInfo(secondInfo), "Calling setFormattingInfo a second time must throw IllegalStateException");
        assertEquals("FormattingInfo has been already set", ex.getMessage(), "Exception message should match the contract");
        // the original instance must still be stored
        assertSame(firstInfo, converter.getFormattingInfo(), "Original FormattingInfo must remain unchanged after failed second set");
    }
}