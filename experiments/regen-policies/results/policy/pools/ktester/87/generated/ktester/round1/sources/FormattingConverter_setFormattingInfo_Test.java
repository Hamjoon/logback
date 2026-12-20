package ch.qos.logback.core.pattern;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class FormattingConverter_setFormattingInfo_Test {

    private FormattingConverter<Object> converter;

    /**
     * Simple concrete implementation of the abstract {@link FormattingConverter}
     * so that we can instantiate it in the tests.
     */
    private static class DummyFormattingConverter extends FormattingConverter<Object> {

        @Override
        public String convert(Object event) {
            // No conversion needed for the purpose of these tests.
            return "";
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance before each test.
        converter = new DummyFormattingConverter();
    }

    @AfterEach
    void teardownAfterEach() {
        // Help GC and ensure no state leaks between tests.
        converter = null;
    }

    @Test
    void setFormattingInfo_whenNotSet_shouldStoreInfo() {
        // given
        FormatInfo info = new FormatInfo(5, 10, true, false);
        // when
        converter.setFormattingInfo(info);
        // then
        assertSame(info, converter.getFormattingInfo(), "FormattingInfo should be stored and returned unchanged");
    }

    @Test
    void setFormattingInfo_whenAlreadySet_shouldThrowIllegalStateException() {
        // given
        FormatInfo firstInfo = new FormatInfo(1, 2);
        FormatInfo secondInfo = new FormatInfo(3, 4);
        converter.setFormattingInfo(firstInfo);
        // when / then
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> converter.setFormattingInfo(secondInfo), "Calling setFormattingInfo a second time must fail");
        assertEquals("FormattingInfo has been already set", ex.getMessage());
    }

    /* -------------------------------------------------------------
     *  Group: Successful setting of null FormattingInfo
     * ------------------------------------------------------------- */
    @Test
    void setFormattingInfo_whenNull_shouldStoreNull() {
        // given
        FormatInfo nullInfo = null;
        // when
        converter.setFormattingInfo(nullInfo);
        // then
        assertNull(converter.getFormattingInfo(), "FormattingInfo should remain null after setting a null value");
    }

    /* -------------------------------------------------------------
     *  Group: Successful setting with extreme integer values
     * ------------------------------------------------------------- */
    @Test
    void setFormattingInfo_withExtremeValues_shouldStoreInfo() {
        // given
        FormatInfo extremeInfo = new FormatInfo(Integer.MAX_VALUE, Integer.MAX_VALUE, false, false);
        // when
        converter.setFormattingInfo(extremeInfo);
        // then
        assertSame(extremeInfo, converter.getFormattingInfo(), "FormattingInfo with extreme values should be stored unchanged");
    }

    /* -------------------------------------------------------------
     *  Group: Successful setting with negative values
     * ------------------------------------------------------------- */
    @Test
    void setFormattingInfo_withNegativeValues_shouldStoreInfo() {
        // given
        FormatInfo negativeInfo = new FormatInfo(-1, -10, true, false);
        // when
        converter.setFormattingInfo(negativeInfo);
        // then
        assertSame(negativeInfo, converter.getFormattingInfo(), "FormattingInfo with negative values should be stored unchanged");
    }

    /* -------------------------------------------------------------
     *  Group: IllegalStateException when second call uses null
     * ------------------------------------------------------------- */
    @Test
    void setFormattingInfo_secondCallWithNull_shouldThrowIllegalStateException() {
        // given
        FormatInfo firstInfo = new FormatInfo(2, 5, false, false);
        converter.setFormattingInfo(firstInfo);
        // when / then
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> converter.setFormattingInfo(null), "Second call with null must still fail because the field is already set");
        assertEquals("FormattingInfo has been already set", ex.getMessage());
        // and the original info must remain unchanged
        assertSame(firstInfo, converter.getFormattingInfo(), "Original FormattingInfo must remain after the failed second call");
    }

    /* -------------------------------------------------------------
     *  Group: Original FormattingInfo remains after exception
     * ------------------------------------------------------------- */
    @Test
    void setFormattingInfo_originalRemainsAfterException() {
        // given
        FormatInfo firstInfo = new FormatInfo(3, 6, true, false);
        FormatInfo secondInfo = new FormatInfo(7, 8, false, false);
        converter.setFormattingInfo(firstInfo);
        // when / then
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> converter.setFormattingInfo(secondInfo), "Second call must throw IllegalStateException");
        assertEquals("FormattingInfo has been already set", ex.getMessage());
        // then verify that the original instance is still stored
        assertSame(firstInfo, converter.getFormattingInfo(), "After exception, the original FormattingInfo should still be present");
    }
}