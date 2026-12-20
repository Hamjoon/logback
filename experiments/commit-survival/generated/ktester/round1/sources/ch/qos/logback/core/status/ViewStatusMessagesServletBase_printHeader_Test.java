package ch.qos.logback.core.status;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;
import static org.junit.jupiter.params.provider.Arguments.arguments;

@ExtendWith(MockitoExtension.class)
class ViewStatusMessagesServletBase_printHeader_Test {

    private ViewStatusMessagesServletBase servletUnderTest;

    @BeforeEach
    void setupBeforeEach() {
        // Create a minimal concrete instance of the abstract class.
        servletUnderTest = new ViewStatusMessagesServletBase() {

            @Override
            protected String getPageTitle(HttpServletRequest req, HttpServletResponse resp) {
                // Not used in this test
                return null;
            }

            @Override
            protected StatusManager getStatusManager(HttpServletRequest req, HttpServletResponse resp) {
                // Not used in this test
                return null;
            }
        };
    }

    @AfterEach
    void teardownAfterEach() {
        // Nothing to clean up after each test
        servletUnderTest = null;
    }

    /**
     * Supplies the different builder scenarios described in the JSON test cases.
     */
    private static Stream<org.junit.jupiter.params.provider.Arguments> headerCases() {
        String header = "" + "  <tr class=\"header\">\r\n" + "    <th>Date </th>\r\n" + "    <th>Level</th>\r\n" + "    <th>Origin</th>\r\n" + "    <th>Message</th>\r\n" + "  </tr>\r\n";
        return Stream.of(// Case 1: empty builder
        arguments(new StringBuilder(), header, "empty StringBuilder"), // Case 2: builder already contains a prefix
        arguments(new StringBuilder("prefix"), "prefix" + header, "builder with existing prefix"), // Case 4: small capacity builder with pre‑filled text "abc"
        arguments(new StringBuilder(5).append("abc"), "abc" + header, "small capacity builder with existing text"));
    }

    @Test
    void printHeader_appendsExpectedHtml() {
        // GIVEN
        StringBuilder buf = new StringBuilder();
        // WHEN
        servletUnderTest.printHeader(buf);
        // THEN
        String expected = "" + "  <tr class=\"header\">\r\n" + "    <th>Date </th>\r\n" + "    <th>Level</th>\r\n" + "    <th>Origin</th>\r\n" + "    <th>Message</th>\r\n" + "  </tr>\r\n";
        assertEquals(expected, buf.toString(), "printHeader should append the exact HTML header");
    }

    /**
     * Parameterized test that verifies the exact HTML header is appended
     * for various initial {@link StringBuilder} states.
     *
     * @param initialBuilder the builder supplied to {@code printHeader}
     * @param expected       the expected string after invocation
     * @param description    a short description for the test case (used in the test name)
     */
    @ParameterizedTest(name = "{index}: {2}")
    @MethodSource("headerCases")
    void printHeader_appendsCorrectHtml(StringBuilder initialBuilder, String expected, String description) {
        // WHEN
        servletUnderTest.printHeader(initialBuilder);
        // THEN
        assertEquals(expected, initialBuilder.toString(), "printHeader should correctly append the header: " + description);
    }

    /**
     * Verifies that passing a {@code null} {@link StringBuilder} results in a
     * {@link NullPointerException}. The method does not perform an explicit
     * null‑check, so the NPE is thrown by the JVM when attempting to call {@code append}
     * on a null reference.
     */
    @Test
    void printHeader_nullBuilder_throwsNullPointerException() {
        // GIVEN
        StringBuilder nullBuilder = null;
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> servletUnderTest.printHeader(nullBuilder), "printHeader should throw NullPointerException when the StringBuilder argument is null");
    }
}
