package ch.qos.logback.core.util;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.status.ErrorStatus;
import ch.qos.logback.core.status.InfoStatus;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.WarnStatus;
import org.junit.jupiter.api.*;
import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.Mockito;
import java.util.stream.Stream;

class StatusPrinter_buildStr_Test {

    /**
     * a dummy PrintStream used to keep the static PrintStream of {@link StatusPrinter} harmless
     */
    private static PrintStream originalPrintStream;

    private static ByteArrayOutputStream dummyOutput;

    private static PrintStream dummyPrintStream;

    @BeforeAll
    static void setupBeforeAll() {
        // keep the original stream so we can restore it later
        originalPrintStream = System.out;
        dummyOutput = new ByteArrayOutputStream();
        dummyPrintStream = new PrintStream(dummyOutput);
        StatusPrinter.setPrintStream(dummyPrintStream);
    }

    @BeforeEach
    void setupBeforeEach() {
        // clear any previous content
        dummyOutput.reset();
    }

    @AfterAll
    static void teardownAfterAll() {
        // restore the original stream – this is important for other test classes
        StatusPrinter.setPrintStream(originalPrintStream);
        dummyPrintStream.close();
    }

    /**
     * Supplies the three null‑argument scenarios defined in the JSON test data.
     *
     * @return a {@link Stream} of {@link Arguments} for the parameterised test
     */
    private static Stream<Arguments> provideExceptionCases() {
        // A mock Status is used for the cases where the Status argument is not null.
        Status mockStatus = Mockito.mock(Status.class);
        return Stream.of(// 1. null StringBuilder
        Arguments.of("null StringBuilder", null, "  ", mockStatus), // 2. null indentation string
        Arguments.of("null indentation", new StringBuilder(), null, mockStatus), // 3. null Status object
        Arguments.of("null Status", new StringBuilder(), "  ", null));
    }

    /**
     * Verify that a simple {@link InfoStatus} is rendered by {@code buildStr}
     * with the expected level token and class name.
     */
    @Test
    void testBuildStrInfoStatus() {
        // given
        Status info = new InfoStatus("simple info", this);
        StringBuilder sb = new StringBuilder();
        // when
        StatusPrinter.buildStr(sb, "", info);
        // then
        String result = sb.toString();
        assertTrue(result.contains("INFO"), "Result should contain the level token INFO");
        assertTrue(result.contains(this.getClass().getName()), "Result should contain the originating class name");
        // the root status is printed with a leading "|-"
        assertTrue(result.trim().startsWith("|-"), "Root status should start with \"|-\"");
    }

    /**
     * Verify that a parent status with a child status is rendered with the
     * correct indentation symbols (“+” for a child, “|-” for the root).
     */
    @Test
    void testBuildStrNestedStatus() {
        // given
        Status parent = new InfoStatus("parent", this);
        Status child = new WarnStatus("child warning", this);
        // make child a sub‑status
        parent.add(child);
        StringBuilder sb = new StringBuilder();
        // when
        StatusPrinter.buildStr(sb, "", parent);
        // then
        String result = sb.toString();
        // root line
        assertTrue(result.contains("|-INFO"), "Root line should contain \"|-INFO\"");
        // child line – according to Logback's format a child is prefixed with '+'
        assertTrue(result.contains("\n+ WARN") || result.contains("\n+WARN"), "Child line should contain a leading '+' and the WARN level");
        // both lines should reference this test class
        assertTrue(result.contains(this.getClass().getName()), "Both lines should contain the test class name");
    }

    /**
     * Verify that an {@link ErrorStatus} that carries an exception prints the
     * exception's class name (or its message) as part of the output.
     */
    @Test
    void testBuildStrErrorStatusWithException() {
        // given
        Exception ex = new IllegalArgumentException("illegal argument");
        Status error = new ErrorStatus("error with exception", this, ex);
        StringBuilder sb = new StringBuilder();
        // when
        StatusPrinter.buildStr(sb, "", error);
        // then
        String result = sb.toString();
        assertTrue(result.contains("ERROR"), "Result should contain the level token ERROR");
        assertTrue(result.contains(this.getClass().getName()), "Result should contain the originating class name");
        // the exception's simple class name should appear
        assertTrue(result.contains("IllegalArgumentException"), "Result should contain the exception type name");
        // and optionally its message
        assertTrue(result.contains("illegal argument"), "Result should contain the exception message");
    }

    /**
     * Parameterised test that verifies {@link StatusPrinter#buildStr(StringBuilder, String, Status)}
     * throws {@link NullPointerException} when any of its arguments is {@code null}.
     *
     * <p>The three cases are taken directly from the JSON test specification:
     * <ul>
     *   <li>null {@code StringBuilder}</li>
     *   <li>null {@code indentation}</li>
     *   <li>null {@code Status}</li>
     * </ul>
     * </p>
     *
     * @param description short description for the case (used in the test name)
     * @param sb          the {@link StringBuilder} argument (may be {@code null})
     * @param indentation the indentation string (may be {@code null})
     * @param status      the {@link Status} argument (may be {@code null})
     */
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("provideExceptionCases")
    void test_buildStr_exceptions(String description, StringBuilder sb, String indentation, Status status) {
        // When & Then – the method must throw NPE for the supplied null argument
        assertThrows(NullPointerException.class, () -> StatusPrinter.buildStr(sb, indentation, status), "Expected NullPointerException for case: " + description);
    }
}
