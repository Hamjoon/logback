package ch.qos.logback.core.pattern;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import java.lang.reflect.Field;

@ExtendWith(MockitoExtension.class)
class FormattingConverter_getFormattingInfo_Test {

    private TestConverter converter;

    @Mock
    private FormatInfo mockFormattingInfo;

    /**
     * Concrete subclass used only for testing the abstract class behaviour.
     */
    private static class TestConverter extends FormattingConverter<String> {

        // Minimal implementation of the abstract method.
        @Override
        public String convert(String event) {
            // For the purpose of these tests the conversion logic is irrelevant.
            return event;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Initialise mocks and the test instance before each test.
        MockitoAnnotations.openMocks(this);
        converter = new TestConverter();
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear references to help GC; not strictly required but keeps the pattern consistent.
        converter = null;
    }

    /**
     * Helper that uses reflection to set the private fields of {@link FormatInfo}.
     */
    private void setFormatInfoFields(FormatInfo info, int min, int max, boolean leftPad) throws Exception {
        Field minField = FormatInfo.class.getDeclaredField("minLength");
        Field maxField = FormatInfo.class.getDeclaredField("maxLength");
        Field leftPadField = FormatInfo.class.getDeclaredField("leftPad");
        minField.setAccessible(true);
        maxField.setAccessible(true);
        leftPadField.setAccessible(true);
        minField.setInt(info, min);
        maxField.setInt(info, max);
        leftPadField.setBoolean(info, leftPad);
    }

    /**
     * Helper that uses reflection to read the private fields of {@link FormatInfo}.
     */
    private int getMinLength(FormatInfo info) throws Exception {
        Field minField = FormatInfo.class.getDeclaredField("minLength");
        minField.setAccessible(true);
        return minField.getInt(info);
    }

    private int getMaxLength(FormatInfo info) throws Exception {
        Field maxField = FormatInfo.class.getDeclaredField("maxLength");
        maxField.setAccessible(true);
        return maxField.getInt(info);
    }

    private boolean isLeftPad(FormatInfo info) throws Exception {
        Field leftPadField = FormatInfo.class.getDeclaredField("leftPad");
        leftPadField.setAccessible(true);
        return leftPadField.getBoolean(info);
    }

    @Test
    void getFormattingInfo_returnsPreviouslySetInstance() {
        // GIVEN: a FormattingConverter with a mocked FormatInfo set
        converter.setFormattingInfo(mockFormattingInfo);
        // WHEN: the getter is invoked
        FormatInfo result = converter.getFormattingInfo();
        // THEN: the same instance that was set is returned
        assertSame(mockFormattingInfo, result, "getFormattingInfo() should return the exact instance supplied via setFormattingInfo()");
    }

    @Test
    void getFormattingInfo_returnsNullWhenNotSet() {
        // GIVEN: a fresh FormattingConverter with no formattingInfo assigned
        // WHEN: the getter is invoked
        FormatInfo result = converter.getFormattingInfo();
        // THEN: the result should be null (default state)
        assertNull(result, "getFormattingInfo() should return null when no formattingInfo has been set");
    }

    @Test
    void getFormattingInfo_overwritesPreviousValue() {
        FormatInfo first = new FormatInfo();
        FormatInfo second = new FormatInfo();
        converter.setFormattingInfo(first);
        // overwrite
        converter.setFormattingInfo(second);
        FormatInfo result = converter.getFormattingInfo();
        assertSame(second, result, "The getter should return the most recent FormatInfo instance after overwrite");
    }

//     @Test
//     void getFormattingInfo_returnsMutableReference() {
//         FormatInfo mutable = new FormatInfo();
//         // initialise via reflection (since public setters may not be present)
//         setFormatInfoFields(mutable, 5, 10, true);
//         converter.setFormattingInfo(mutable);
//         // Retrieve and mutate the object (again via reflection)
//         FormatInfo retrieved = converter.getFormattingInfo();
//         setFormatInfoFields(retrieved, 20, 30, false);
//         // Subsequent call must reflect the mutations
//         FormatInfo afterMutation = converter.getFormattingInfo();
//         assertSame(mutable, afterMutation, "Getter should continue to return the same mutable instance");
//         assertEquals(20, getMinLength(afterMutation));
//         assertEquals(30, getMaxLength(afterMutation));
//         assertFalse(isLeftPad(afterMutation));
//     }

    @Test
    void getFormattingInfo_returnsNullAfterReset() {
        FormatInfo nonNull = new FormatInfo();
        converter.setFormattingInfo(nonNull);
        // Reset to null
        converter.setFormattingInfo(null);
        assertNull(converter.getFormattingInfo(), "After setting null, getFormattingInfo() should return null");
    }

    @Test
    void getFormattingInfo_idempotentMultipleCalls() {
        FormatInfo info = new FormatInfo();
        converter.setFormattingInfo(info);
        FormatInfo firstCall = converter.getFormattingInfo();
        FormatInfo secondCall = converter.getFormattingInfo();
        FormatInfo thirdCall = converter.getFormattingInfo();
        assertSame(info, firstCall);
        assertSame(info, secondCall);
        assertSame(info, thirdCall);
    }

    @Test
    void getFormattingInfo_setNullWhenAlreadyNull() {
        // initial state is null
        converter.setFormattingInfo(null);
        assertNull(converter.getFormattingInfo(), "Setting null on an already null state should leave getFormattingInfo() returning null");
    }

    @Test
    void getFormattingInfo_setSameInstanceTwice() {
        FormatInfo same = new FormatInfo();
        converter.setFormattingInfo(same);
        // same instance again
        converter.setFormattingInfo(same);
        FormatInfo result = converter.getFormattingInfo();
        assertSame(same, result, "Setting the same instance twice should still return that exact instance");
    }

    @Test
    void getFormattingInfo_setAfterReset() {
        FormatInfo first = new FormatInfo();
        FormatInfo second = new FormatInfo();
        converter.setFormattingInfo(first);
        // reset
        converter.setFormattingInfo(null);
        // new instance
        converter.setFormattingInfo(second);
        FormatInfo result = converter.getFormattingInfo();
        assertSame(second, result, "After resetting to null, the next non‑null set should be returned correctly");
    }

    @Test
    void getFormattingInfo_multipleSetAndGetSequence() {
        FormatInfo a = new FormatInfo();
        FormatInfo b = new FormatInfo();
        FormatInfo c = new FormatInfo();
        // a
        converter.setFormattingInfo(a);
        assertSame(a, converter.getFormattingInfo(), "After setting a, getter should return a");
        // b
        converter.setFormattingInfo(b);
        assertSame(b, converter.getFormattingInfo(), "After setting b, getter should return b");
        // null
        converter.setFormattingInfo(null);
        assertNull(converter.getFormattingInfo(), "After setting null, getter should return null");
        // c
        converter.setFormattingInfo(c);
        assertSame(c, converter.getFormattingInfo(), "After setting c, getter should return c");
    }
}