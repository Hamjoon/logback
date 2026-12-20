package ch.qos.logback.core.pattern.parser;

import ch.qos.logback.core.pattern.FormatInfo;
import org.junit.jupiter.api.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;

/**
 * Unit tests for {@link FormattingNode#setFormatInfo(FormatInfo)}.
 *
 * <p>All tests are written with JUnit 5.  The class lives in the same package as the
 * production code, therefore the package‑private constructor of {@link FormattingNode}
 * can be used directly.</p>
 */
@ExtendWith(MockitoExtension.class)
class FormattingNode_setFormatInfo_Test {

    private FormattingNode formattingNode;

    @BeforeAll
    static void setupBeforeAll() {
        // No global resources needed for these tests
    }

    @BeforeEach
    void setupBeforeEach() {
        // The constructor expects a node type; we reuse the constant defined in Node.
        formattingNode = new FormattingNode(Node.LITERAL);
    }

    @AfterEach
    void teardownAfterEach() {
        // Help the garbage collector – not strictly required.
        formattingNode = null;
    }

    @AfterAll
    static void teardownAfterAll() {
        // No global resources to clean up
    }

    /* --------------------------------------------------------------------- *
     *  Parameterized test covering the four scenarios described in the JSON *
     * --------------------------------------------------------------------- */

    /**
     * Verifies that {@link FormattingNode#setFormatInfo(FormatInfo)} stores the
     * supplied {@link FormatInfo} instance (or {@code null}) and that the same
     * reference can be retrieved via {@link FormattingNode#getFormatInfo()}.
     *
     * @param formatInfo the value passed to the setter (may be {@code null})
     * @param description a short description of the scenario (used only for readability)
     */
    @ParameterizedTest(name = "[{index}] {1}")
    @MethodSource("provideSetFormatInfoCases")
    void testSetFormatInfo(FormatInfo formatInfo, String description) {
        // Act: set the value
        formattingNode.setFormatInfo(formatInfo);

        // Assert: the getter must return exactly the same reference (or null)
        if (formatInfo == null) {
            assertNull(formattingNode.getFormatInfo(),
                    "Getter should return null after setting a null FormatInfo");
        } else {
            assertSame(formatInfo, formattingNode.getFormatInfo(),
                    "Getter should return the same FormatInfo instance that was set");
        }
    }

    /**
     * Supplies the four test cases defined in the JSON description.
     *
     * <ul>
     *   <li>Non‑null default instance</li>
     *   <li>Null value</li>
     *   <li>Another non‑null instance (different values)</li>
     *   <li>Re‑using the same instance twice</li>
     * </ul>
     *
     * @return a stream of arguments for the parameterized test
     */
    private static Stream<Arguments> provideSetFormatInfoCases() {
        // 1. a fresh, non‑null FormatInfo (using the simplest constructor)
        FormatInfo fresh = new FormatInfo(0, 0);

        // 2. null – directly represented in the argument list
        // 3. a different non‑null instance with explicit values
        FormatInfo different = new FormatInfo(1, 5, true, false);

        // 4. an existing instance that will be reused in the test
        FormatInfo existing = new FormatInfo(2, 8, false, true);

        return Stream.of(
                Arguments.of(fresh, "Verify that a non‑null FormatInfo object is stored correctly"),
                Arguments.of(null, "Ensure that the setter accepts a null argument"),
                Arguments.of(different, "Check that a second call overwrites the previous value"),
                Arguments.of(existing, "Validate that setting the same instance twice keeps the reference")
        );
    }

    /* --------------------------------------------------------------------- *
     *  Additional explicit tests (not covered by the parameterized one)    *
     * --------------------------------------------------------------------- */

    @Test
    void setFormatInfo_overwritesPreviousValue() {
        // given
        FormatInfo first = new FormatInfo(1, 2);
        FormatInfo second = new FormatInfo(3, 4, false, true);
        formattingNode.setFormatInfo(first);
        assertSame(first, formattingNode.getFormatInfo(),
                "Initial formatInfo should be stored");

        // when
        formattingNode.setFormatInfo(second);

        // then
        assertSame(second, formattingNode.getFormatInfo(),
                "Calling setFormatInfo a second time should replace the previous value");
    }

    @Test
    void setFormatInfo_acceptsNull_whenPreviouslyNonNull() {
        // given
        formattingNode.setFormatInfo(new FormatInfo(0, 0));
        assertNotNull(formattingNode.getFormatInfo(), "Precondition check");

        // when
        formattingNode.setFormatInfo(null);

        // then
        assertNull(formattingNode.getFormatInfo(),
                "Setting a null FormatInfo should result in a null return from getFormatInfo()");
    }

    @Test
    void setFormatInfo_doesNotAffectEqualsOrHashCodeDirectly() {
        // given
        FormattingNode other = new FormattingNode(Node.LITERAL);
        FormatInfo fi = new FormatInfo(7, 14);
        formattingNode.setFormatInfo(fi);
        other.setFormatInfo(fi);

        // when / then
        assertEquals(formattingNode, other,
                "Two FormattingNode instances with the same FormatInfo should be equal");
        assertEquals(formattingNode.hashCode(), other.hashCode(),
                "Hash codes should be equal for equal objects");
    }
}