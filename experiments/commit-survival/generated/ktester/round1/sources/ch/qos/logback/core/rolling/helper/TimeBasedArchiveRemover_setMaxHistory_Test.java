package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.Context;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class TimeBasedArchiveRemover_setMaxHistory_Test {

    private TimeBasedArchiveRemover remover;

    @Mock
    private Context // used only for constructing FileNamePattern
    mockContext;

    @BeforeEach
    void setupBeforeEach() {
        // Create a simple FileNamePattern – the pattern itself is irrelevant for this test
        FileNamePattern fileNamePattern = new FileNamePattern("logs-%d{yyyy-MM-dd}.log", mockContext);
        // RollingCalendar with a generic date pattern
        RollingCalendar rc = new RollingCalendar("yyyy-MM-dd");
        // Instantiate the class under test
        remover = new TimeBasedArchiveRemover(fileNamePattern, rc);
    }

    @AfterEach
    void teardownAfterEach() {
        // Help GC; not strictly necessary
        remover = null;
    }

    /**
     * Helper to obtain the private {@code maxHistory} field via reflection.
     */
    private static int getMaxHistoryViaReflection(TimeBasedArchiveRemover remover) throws Exception {
        Field field = TimeBasedArchiveRemover.class.getDeclaredField("maxHistory");
        field.setAccessible(true);
        return (int) field.get(remover);
    }

    /**
     * Supplies the values described in the JSON under the *setMaxHistory* group.
     */
    private static Stream<Arguments> provideTypicalMaxHistoryValues() {
        return Stream.of(// typical positive
        Arguments.of(30), // zero (no retention)
        Arguments.of(0), // negative, not validated
        Arguments.of(-5), // special constant
        Arguments.of(CoreConstants.UNBOUNDED_HISTORY), // upper‑boundary
        Arguments.of(Integer.MAX_VALUE), // extreme negative
        Arguments.of(Integer.MIN_VALUE), // just below UNBOUNDED_HISTORY (-1)
        Arguments.of(-2), // smallest positive
        Arguments.of(1), // moderate typical value
        Arguments.of(100));
    }

    /**
     * Verify that the default value of {@code maxHistory} is {@link CoreConstants#UNBOUNDED_HISTORY}
     * and that {@link TimeBasedArchiveRemover#setMaxHistory(int)} correctly updates it.
     */
    @Test
    void setMaxHistory_updatesInternalField() throws Exception {
        // Access the private field via reflection (allowed for testing purposes)
        Field maxHistoryField = TimeBasedArchiveRemover.class.getDeclaredField("maxHistory");
        maxHistoryField.setAccessible(true);
        // Default value check
        int defaultValue = (int) maxHistoryField.get(remover);
        assertEquals(CoreConstants.UNBOUNDED_HISTORY, defaultValue, "Default maxHistory should be UNBOUNDED_HISTORY");
        // Change the value
        int newValue = 7;
        remover.setMaxHistory(newValue);
        int afterSet = (int) maxHistoryField.get(remover);
        assertEquals(newValue, afterSet, "maxHistory should reflect the value set via setMaxHistory");
    }

    /**
     * Ensure that setting {@code maxHistory} to {@link CoreConstants#UNBOUNDED_HISTORY}
     * works without side‑effects.
     */
    @Test
    void setMaxHistory_toUnboundedHistory_isAccepted() throws Exception {
        Field maxHistoryField = TimeBasedArchiveRemover.class.getDeclaredField("maxHistory");
        maxHistoryField.setAccessible(true);
        remover.setMaxHistory(CoreConstants.UNBOUNDED_HISTORY);
        int afterSet = (int) maxHistoryField.get(remover);
        assertEquals(CoreConstants.UNBOUNDED_HISTORY, afterSet, "maxHistory should be set to UNBOUNDED_HISTORY when that constant is passed");
    }

    /**
     * Calls {@code setMaxHistory} twice with the same value (15) and ensures
     * the field remains unchanged – i.e. the operation is idempotent.
     */
    @Test
    void setMaxHistory_idempotentCall_keepsSameValue() throws Exception {
        int value = 15;
        remover.setMaxHistory(value);
        // second call with identical value
        remover.setMaxHistory(value);
        int actual = getMaxHistoryViaReflection(remover);
        assertEquals(value, actual, "Calling setMaxHistory repeatedly with the same value should leave the field unchanged");
    }

    /**
     * Verifies that a later call overwrites a previous value.
     * First set to 10, then to 20 – the final field value must be 20.
     */
    @Test
    void setMaxHistory_overwritePreviousValue_reflectsLatest() throws Exception {
        // initial configuration
        remover.setMaxHistory(10);
        // overwrite
        remover.setMaxHistory(20);
        int actual = getMaxHistoryViaReflection(remover);
        assertEquals(20, actual, "A subsequent call to setMaxHistory should replace the earlier value");
    }

    /**
     * Verify that the default value of {@code maxHistory} is
     * {@link CoreConstants#UNBOUNDED_HISTORY} and that the setter updates it.
     */
    @Test
    void setMaxHistory_updatesInternalField_original() throws Exception {
        Field maxHistoryField = TimeBasedArchiveRemover.class.getDeclaredField("maxHistory");
        maxHistoryField.setAccessible(true);
        // Default value check
        int defaultValue = (int) maxHistoryField.get(remover);
        assertEquals(CoreConstants.UNBOUNDED_HISTORY, defaultValue, "Default maxHistory should be UNBOUNDED_HISTORY");
        // Change the value
        int newValue = 7;
        remover.setMaxHistory(newValue);
        int afterSet = (int) maxHistoryField.get(remover);
        assertEquals(newValue, afterSet, "maxHistory should reflect the value set via setMaxHistory");
    }
}
