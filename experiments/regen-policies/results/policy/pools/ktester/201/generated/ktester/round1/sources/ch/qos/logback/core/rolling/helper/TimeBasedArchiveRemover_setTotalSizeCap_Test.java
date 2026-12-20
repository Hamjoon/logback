package ch.qos.logback.core.rolling.helper;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.CoreConstants;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import java.lang.reflect.Field;

@ExtendWith(MockitoExtension.class)
class TimeBasedArchiveRemover_setTotalSizeCap_Test {

    /**
     * Mocked {@link Context} required by {@link FileNamePattern}.
     */
    @Mock
    Context mockContext;

    /**
     * Instance of the test‑specific subclass.
     */
    TestableTimeBasedArchiveRemover remover;

    /**
     * Simple pattern used for the {@link FileNamePattern} construction.
     */
    private static final String FILE_PATTERN = "log-%d{yyyy-MM-dd}.txt";

    /**
     * Simple date pattern used for the {@link RollingCalendar} construction.
     */
    private static final String DATE_PATTERN = "yyyy-MM-dd";

    /**
     * Concrete subclass that exposes the {@code totalSizeCap} field via reflection.
     * No additional behaviour is added – we only need a way to read the private
     * field for verification.
     */
    private static class TestableTimeBasedArchiveRemover extends TimeBasedArchiveRemover {

        TestableTimeBasedArchiveRemover(FileNamePattern fileNamePattern, RollingCalendar rc) {
            super(fileNamePattern, rc);
        }

        /**
         * Returns the current value of the private {@code totalSizeCap} field.
         *
         * @return the cap in bytes (or {@link CoreConstants#UNBOUNDED_TOTAL_SIZE_CAP})
         */
        long getTotalSizeCap() {
            try {
                Field field = TimeBasedArchiveRemover.class.getDeclaredField("totalSizeCap");
                field.setAccessible(true);
                return (Long) field.get(this);
            } catch (NoSuchFieldException | IllegalAccessException e) {
                throw new AssertionError("Unable to access totalSizeCap field via reflection", e);
            }
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Build the collaborators needed by the constructor.
        FileNamePattern fileNamePattern = new FileNamePattern(FILE_PATTERN, mockContext);
        RollingCalendar rc = new RollingCalendar(DATE_PATTERN);
        // Create the concrete testable remover.
        remover = new TestableTimeBasedArchiveRemover(fileNamePattern, rc);
    }

    @Test
    void defaultTotalSizeCap_isUnbounded() {
        // The default value is defined in CoreConstants.UNBOUNDED_TOTAL_SIZE_CAP.
        assertEquals(CoreConstants.UNBOUNDED_TOTAL_SIZE_CAP, remover.getTotalSizeCap(), "Default totalSizeCap should be UNBOUNDED_TOTAL_SIZE_CAP");
    }

    @Test
    void setTotalSizeCap_changesInternalState() {
        // 10 MiB
        long newCap = 10L * 1024L * 1024L;
        remover.setTotalSizeCap(newCap);
        assertEquals(newCap, remover.getTotalSizeCap(), "totalSizeCap should reflect the value passed to setTotalSizeCap");
    }

    /**
     * Parameterized test covering a range of interesting cap values:
     * <ul>
     *   <li>Zero – effectively disables any size limit.</li>
     *   <li>Positive values – typical use‑cases (1 MiB, 5 MiB).</li>
     *   <li>{@link CoreConstants#UNBOUNDED_TOTAL_SIZE_CAP} – the sentinel for “no cap”.</li>
     *   <li>Negative value other than the sentinel – should still be stored as‑is
     *       because the setter does not validate the argument.</li>
     * </ul>
     */
    @ParameterizedTest
    @ValueSource(longs = { 0L, // 1 MiB
    1L * 1024L * 1024L, // 5 MiB
    5L * 1024L * 1024L, CoreConstants.UNBOUNDED_TOTAL_SIZE_CAP, // arbitrary negative
    -12345L })
    void setTotalSizeCap_acceptsVariousValues(long cap) {
        remover.setTotalSizeCap(cap);
        assertEquals(cap, remover.getTotalSizeCap(), () -> "totalSizeCap should be set to the provided value: " + cap);
    }

    /**
     * Ensure that calling the setter repeatedly overwrites the previous value.
     */
    @Test
    void setTotalSizeCap_multipleCalls_lastValueWins() {
        // 1 MiB
        remover.setTotalSizeCap(1L * 1024L * 1024L);
        assertEquals(1L * 1024L * 1024L, remover.getTotalSizeCap());
        // 3 MiB
        remover.setTotalSizeCap(3L * 1024L * 1024L);
        assertEquals(3L * 1024L * 1024L, remover.getTotalSizeCap(), "Subsequent calls must replace the previous cap");
    }
}
