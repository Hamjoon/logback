package ch.qos.logback.core.pattern;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class FormattingConverter_getFormattingInfo_Test {

    private TestFormattingConverter converter;

    /**
     * Concrete subclass used only for testing the abstract {@link FormattingConverter}.
     */
    private static class TestFormattingConverter extends FormattingConverter<Object> {

        // Minimal implementation required by the abstract parent.
        @Override
        public String convert(Object event) {
            // For the purpose of these tests the conversion result is irrelevant.
            return "";
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance before each test.
        converter = new TestFormattingConverter();
    }

    @AfterEach
    void teardownAfterEach() {
        // Help GC and avoid accidental reuse.
        converter = null;
    }

    @Test
    void getFormattingInfo_returnsFormattingInfoSetViaSetter() {
        // given
        FormatInfo mockedInfo = mock(FormatInfo.class);
        converter.setFormattingInfo(mockedInfo);
        // when
        FormatInfo result = converter.getFormattingInfo();
        // then
        assertSame(mockedInfo, result, "The returned FormatInfo should be the same instance that was set.");
    }

    /**
     * Verify that a newly created {@code FormattingConverter} returns {@code null}
     * when {@code getFormattingInfo()} is called before any setter invocation.
     */
    @Test
    void getFormattingInfo_returnsNullByDefault() {
        // when
        FormatInfo result = converter.getFormattingInfo();
        // then
        assertNull(result, "A fresh FormattingConverter should have a null formattingInfo.");
    }

    /**
     * Verify that after explicitly setting {@code null} via {@code setFormattingInfo(null)},
     * the getter returns {@code null}.
     */
    @Test
    void getFormattingInfo_returnsNullAfterSettingNull() {
        // given
        converter.setFormattingInfo(null);
        // when
        FormatInfo result = converter.getFormattingInfo();
        // then
        assertNull(result, "After setFormattingInfo(null) the getter should return null.");
    }

    /**
     * Verify that after setting a concrete {@link FormatInfo} instance,
     * the getter returns that exact instance (reference equality) and the
     * internal state of the object matches the supplied values.
     */
    @Test
    void getFormattingInfo_returnsExactInstanceAfterNonNullSet() {
        // given
        // The 4‑argument constructor is (min, max, leftPad, truncate)
        FormatInfo info = new FormatInfo(5, 10, true, false);
        converter.setFormattingInfo(info);
        // when
        FormatInfo result = converter.getFormattingInfo();
        // then
        assertSame(info, result, "The getter must return the same reference that was set.");
        // Additional sanity check on the object's fields
        assertEquals(5, result.getMin(), "Min length should be 5.");
        assertEquals(10, result.getMax(), "Max length should be 10.");
        assertTrue(result.isLeftPad(), "Left pad flag should be true.");
    }
}
