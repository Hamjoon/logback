package ch.qos.logback.core;

import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.*;
import ch.qos.logback.core.status.ErrorStatus;
import ch.qos.logback.core.status.InfoStatus;
import ch.qos.logback.core.status.WarnStatus;
import ch.qos.logback.core.status.Status;
import java.lang.reflect.Field;
import java.util.stream.Stream;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class BasicStatusManager_getLevel_Test {

    private BasicStatusManager bsm;

    @BeforeEach
    void setupBeforeEach() {
        bsm = new BasicStatusManager();
    }

    @AfterEach
    void teardownAfterEach() {
        // Help GC – not strictly required but keeps the pattern symmetric.
        bsm = null;
    }

    /**
     * Supplies a stream of level values required by {@link #getLevelReturnsExactlyTheStoredValue(int)}.
     * The collection covers:
     * <ul>
     *   <li>Standard Logback levels (INFO, DEBUG, WARN, ERROR)</li>
     *   <li>An arbitrary positive integer (12345)</li>
     *   <li>Boundary integers (Integer.MAX_VALUE, Integer.MIN_VALUE, zero)</li>
     * </ul>
     */
    private static Stream<Arguments> provideLevelValues() {
        return Stream.of(// typical default
        Arguments.of(Status.INFO), // non‑default but valid
        Arguments.of(Status.WARN), Arguments.of(Status.ERROR), // arbitrary value
        Arguments.of(12345), // upper extreme
        Arguments.of(Integer.MAX_VALUE), // lower extreme
        Arguments.of(Integer.MIN_VALUE), // zero (non‑standard)
        Arguments.of(0));
    }

    @Test
    void defaultLevelIsInfo() {
        // given: a freshly created BasicStatusManager (handled in @BeforeEach)
        // when
        int level = bsm.getLevel();
        // then
        assertEquals(Status.INFO, level, "Default level should be INFO");
    }

    @Test
    void levelBecomesErrorAfterAddingErrorStatus() {
        // given
        ErrorStatus errorStatus = new ErrorStatus("error occurred", this);
        assertEquals(Status.ERROR, errorStatus.getLevel());
        // when
        bsm.add(errorStatus);
        int level = bsm.getLevel();
        // then
        assertEquals(Status.ERROR, level, "Level should be updated to ERROR after adding an ErrorStatus");
    }

    @Test
    void levelTracksHighestSeverity() {
        // given
        InfoStatus infoStatus = new InfoStatus("info", this);
        WarnStatus warnStatus = new WarnStatus("warn", this);
        ErrorStatus errorStatus = new ErrorStatus("error", this);
        // when: add INFO first
        bsm.add(infoStatus);
        assertEquals(Status.INFO, bsm.getLevel(), "Level should stay INFO after adding INFO");
        // when: add WARN
        bsm.add(warnStatus);
        assertEquals(Status.WARN, bsm.getLevel(), "Level should be upgraded to WARN after adding WARN");
        // when: add ERROR
        bsm.add(errorStatus);
        assertEquals(Status.ERROR, bsm.getLevel(), "Level should be upgraded to ERROR after adding ERROR");
        // when: add another INFO (lower severity)
        bsm.add(new InfoStatus("another info", this));
        assertEquals(Status.ERROR, bsm.getLevel(), "Level must remain ERROR when a lower‑severity status is added");
    }

    /**
     * Parameterised test that sets the {@code level} field to a variety of
     * values (including standard Logback levels, an arbitrary integer and
     * extreme boundary values) and verifies that {@link BasicStatusManager#getLevel()}
     * returns exactly the value that was stored.
     */
    @ParameterizedTest(name = "set level to {0} → expect getLevel() == {0}")
    @MethodSource("provideLevelValues")
    void getLevelReturnsExactlyTheStoredValue(int setLevel) throws Exception {
        // Use reflection to bypass the package‑private visibility of the field.
        Field levelField = BasicStatusManager.class.getDeclaredField("level");
        levelField.setAccessible(true);
        levelField.setInt(bsm, setLevel);
        // The getter should return the same integer without any transformation.
        assertEquals(setLevel, bsm.getLevel(), "getLevel() must return the exact value assigned to the field");
    }

    /**
     * Verifies that consecutive calls to {@code getLevel()} are idempotent
     * after the internal {@code level} field has been manually set.
     */
    @Test
    void getLevelIsIdempotentAfterManualSetting() throws Exception {
        int manuallySet = Status.WARN;
        // Set the field via reflection.
        Field levelField = BasicStatusManager.class.getDeclaredField("level");
        levelField.setAccessible(true);
        levelField.setInt(bsm, manuallySet);
        // First call
        int first = bsm.getLevel();
        // Second call
        int second = bsm.getLevel();
        assertEquals(manuallySet, first, "First call should return the manually set value");
        assertEquals(first, second, "Second call should return the same value as the first call");
    }
}
