package ch.qos.logback.core.status;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.lang.reflect.Field;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class StatusBase_getLevel_Test {

    /**
     * Instance used for the majority of the tests.
     */
    private InfoStatus infoStatus;

    /**
     * Another instance with a different level.
     */
    private ErrorStatus errorStatus;

    @BeforeEach
    void setupBeforeEach() {
        // Level constants are defined in the Status interface.
        infoStatus = new InfoStatus("info message", this);
        errorStatus = new ErrorStatus("error message", this);
    }

    @AfterEach
    void teardownAfterEach() {
        // Help the garbage collector and avoid accidental reuse.
        infoStatus = null;
        errorStatus = null;
    }

    /**
     * Supplies the collection of integer values required by the parameterized test.
     *
     * @return a stream of ints covering positive, negative, and extreme values
     */
    private static Stream<Integer> levelValuesProvider() {
        return Stream.of(// a typical positive value
        5, // a typical negative value
        -3, // upper bound of int
        Integer.MAX_VALUE, // lower bound of int
        Integer.MIN_VALUE);
    }

    /**
     * Verify that {@code getLevel()} returns the value supplied to the constructor.
     */
    @Test
    void getLevel_returnsConstructorValue() {
        Assertions.assertEquals(Status.INFO, infoStatus.getLevel(), "InfoStatus should report level INFO");
        Assertions.assertEquals(Status.ERROR, errorStatus.getLevel(), "ErrorStatus should report level ERROR");
    }

    /**
     * Adding children must not modify the parent’s level.
     */
    @Test
    void getLevel_isUnaffectedByChildren() {
        // Add a child with a different level.
        WarnStatus warnChild = new WarnStatus("warning", this);
        errorStatus.add(warnChild);
        // Parent level stays the same.
        Assertions.assertEquals(Status.ERROR, errorStatus.getLevel(), "Parent level must remain unchanged after adding a child");
        // Child level is as expected.
        Assertions.assertEquals(Status.WARN, warnChild.getLevel(), "Child level must be the level supplied at construction");
    }

    /**
     * An anonymous subclass can be instantiated with any integer level.
     */
    @Test
    void getLevel_withCustomLevel() {
        final int customLevel = 42;
        StatusBase customStatus = new StatusBase(customLevel, "custom", this) {
        };
        Assertions.assertEquals(customLevel, customStatus.getLevel(), "Custom StatusBase should return the level passed to its constructor");
    }

    /**
     * Verify that the timestamp is set (indirectly) and does not interfere with getLevel().
     */
    @Test
    void getLevel_isIndependentOfTimestamp() throws InterruptedException {
        long before = System.currentTimeMillis();
        // ensure a measurable difference
        Thread.sleep(1);
        InfoStatus s = new InfoStatus("msg", this);
        Thread.sleep(1);
        long after = System.currentTimeMillis();
        Assertions.assertTrue(s.getTimestamp() >= before && s.getTimestamp() <= after, "Timestamp should be set within construction time window");
        Assertions.assertEquals(Status.INFO, s.getLevel(), "Level must still be INFO regardless of timestamp");
    }

    /**
     * Verify that a freshly created {@link StatusBase} (via an anonymous concrete
     * subclass) reports the default level value {@code 0}.
     *
     * The default level is the value passed to the constructor; we use {@code 0}
     * because it corresponds to {@link Status#INFO}.
     */
    @Test
    void getLevel_defaultLevelIsZero() {
        // The anonymous subclass simply forwards the constructor arguments.
        StatusBase defaultStatus = new StatusBase(0, "default", this) {
        };
        Assertions.assertEquals(0, defaultStatus.getLevel(), "A newly created StatusBase with level 0 must return 0 from getLevel()");
    }

    /**
     * Parameterized test that sets the internal {@code level} field via reflection
     * to a variety of edge‑case values and verifies that {@code getLevel()} returns
     * the exact value that was set.
     *
     * @param expected the value that we expect {@code getLevel()} to return
     */
    @ParameterizedTest(name = "getLevel returns {0} after reflective field update")
    @MethodSource("levelValuesProvider")
    void getLevel_reflectionUpdatesLevel(int expected) throws Exception {
        // Start with a benign level (e.g., 0) so the constructor does not interfere.
        StatusBase status = new StatusBase(0, "reflective", this) {
        };
        // Use reflection to modify the package‑private 'level' field.
        Field levelField = StatusBase.class.getDeclaredField("level");
        levelField.setAccessible(true);
        levelField.setInt(status, expected);
        // Verify that getLevel() now reflects the new value.
        Assertions.assertEquals(expected, status.getLevel(), "After reflective update, getLevel() should return the new level value");
    }
}
