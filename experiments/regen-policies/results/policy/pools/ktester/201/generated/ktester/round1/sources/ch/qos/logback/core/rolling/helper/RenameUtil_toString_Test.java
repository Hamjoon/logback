package ch.qos.logback.core.rolling.helper;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.util.stream.Stream;

class RenameUtil_toString_Test {

    private RenameUtil renameUtil;

    @BeforeEach
    void setupBeforeEach() {
        // Instantiate a fresh RenameUtil before each test.
        renameUtil = new RenameUtil();
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear the instance reference to aid garbage collection.
        renameUtil = null;
    }

    /**
     * Provides test data for {@link #toString_returnsExpectedConstant(String)}.
     *
     * <p>Each element is a two‑element array: {@code [expectedResult]}. The input list is empty
     * because {@code toString()} does not require any parameters.</p>
     */
    private static Stream<String> toStringProvider() {
        return // The only expected constant defined in RenameUtil.toString()
        Stream.// The only expected constant defined in RenameUtil.toString()
        of("c.q.l.co.rolling.helper.RenameUtil");
    }

    @Test
    @DisplayName("RenameUtil.toString() should return the fully‑qualified class identifier")
    void toString_returnsExpectedConstant() {
        // Expected constant defined by RenameUtil.toString()
        String expected = "c.q.l.co.rolling.helper.RenameUtil";
        // When: invoke the method under test
        String actual = renameUtil.toString();
        // Then: the result must match the constant defined in the implementation
        assertEquals(expected, actual, "toString() should return the constant identifier defined in RenameUtil");
    }
}