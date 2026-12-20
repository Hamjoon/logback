package ch.qos.logback.core.rolling.helper;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.regex.Pattern;

@ExtendWith(MockitoExtension.class)
class RenameUtil_toString_Test {

    private RenameUtil renameUtil;

    @BeforeEach
    void setupBeforeEach() {
        // Instantiate the class under test before each test method
        renameUtil = new RenameUtil();
    }

    @AfterEach
    void teardownAfterEach() {
        // No per‑test cleanup required
        renameUtil = null;
    }

    @Test
    void toString_returnsExpectedString() {
        // given – the RenameUtil instance is already created in @BeforeEach
        // when
        String result = renameUtil.toString();
        // then
        assertEquals("c.q.l.co.rolling.helper.RenameUtil", result, "RenameUtil.toString() should return the fully‑qualified short name");
    }

    /**
     * Call {@code toString()} twice on the same {@link RenameUtil} instance and verify that
     * both invocations return the identical constant string, confirming idempotence.
     */
    @Test
    void toString_idempotent() {
        // first invocation
        String first = renameUtil.toString();
        // second invocation
        String second = renameUtil.toString();
        // both results must be equal and match the expected constant
        assertEquals(first, second, "Subsequent calls to toString() should return the same value");
        assertEquals("c.q.l.co.rolling.helper.RenameUtil", second, "The constant value must match the expected identifier");
    }

    /**
     * Assert that {@code toString()} never returns {@code null}; the returned value
     * should equal the expected fully‑qualified identifier.
     */
    @Test
    void toString_nonNull() {
        String result = renameUtil.toString();
        assertNotNull(result, "RenameUtil.toString() must not return null");
        assertEquals("c.q.l.co.rolling.helper.RenameUtil", result, "The non‑null result must be the expected identifier");
    }

    /**
     * Validate that the string returned by {@code toString()} matches the exact pattern
     * {@code ^c\.q\.l\.co\.rolling\.helper\.RenameUtil$}.
     */
    @Test
    void toString_patternMatch() {
        String result = renameUtil.toString();
        boolean matches = Pattern.matches("^c\\.q\\.l\\.co\\.rolling\\.helper\\.RenameUtil$", result);
        assertTrue(matches, "RenameUtil.toString() should match the exact pattern '^c\\.q\\.l\\.co\\.rolling\\.helper\\.RenameUtil$'");
    }
}
