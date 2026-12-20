package ch.qos.logback.core.joran.event;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.status.Status;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import org.xml.sax.InputSource;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
// corrected import
// import ch.qos.logback.core.status.StatusChecker;

// correct test‑utility import
@ExtendWith(MockitoExtension.class)
class SaxEventRecorder_resolveEntity_Test {

//     private static Context context;

//     private static StatusChecker statusChecker;

    @BeforeAll
    static void setupBeforeAll() {
        // shared immutable objects can be created here
        context = new ContextBase();
//         statusChecker = new StatusChecker(context);
    }

    @BeforeEach
    void setupBeforeEach() {
        // Ensure the context is clean before each test
        context.reset();
    }

    /**
     * Provides the exhaustive set of arguments derived from the JSON test cases.
     *
     * @return a stream of {@link Arguments} where each argument consists of
     *         publicId, systemId and the exact expected third warning message.
     */
    private static Stream<Arguments> resolveEntityArguments() {
        return Stream.of(// group: resolveEntity behavior
        Arguments.of(null, null, "returning contents of SYSTEM null as a white space"), Arguments.of(null, "http://example.com/external.dtd", "returning contents of SYSTEM http://example.com/external.dtd as a white space"), Arguments.of("-//W3C//DTD XHTML 1.0 Transitional//EN", null, "returning contents of SYSTEM null as a white space"), Arguments.of("-//W3C//DTD XHTML 1.0 Transitional//EN", "file:/etc/passwd", "returning contents of SYSTEM file:/etc/passwd as a white space"), Arguments.of("", "", "returning contents of SYSTEM  as a white space"), // group: resolveEntity edge cases
        Arguments.of("", null, "returning contents of SYSTEM null as a white space"), Arguments.of(null, "", "returning contents of SYSTEM  as a white space"), Arguments.of("   ", "   ", "returning contents of SYSTEM     as a white space"), Arguments.of("!@#$%^&*()_+", "!@#$%^&*()_+", "returning contents of SYSTEM !@#$%^&*()_+ as a white space"), Arguments.of("aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa", "bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb", "returning contents of SYSTEM bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb as a white space"), Arguments.of(null, "文件.dtd", "returning contents of SYSTEM 文件.dtd as a white space"), Arguments.of("examplePublic", "line1\nline2.dtd", "returning contents of SYSTEM line1\nline2.dtd as a white space"));
    }

    /**
     * Verify that {@code resolveEntity} logs the expected WARN messages
     * and returns an {@link InputSource} whose content is a single whitespace
     * character, regardless of the supplied systemId.
     */
    @Test
    void resolveEntity_returnsWhiteSpaceAndLogsWarnings() throws IOException {
        // GIVEN
        SaxEventRecorder recorder = new SaxEventRecorder(context);
        String publicId = "-//W3C//DTD XHTML 1.0 Strict//EN";
        String systemId = "http://example.com/evil.dtd";
        // WHEN
        InputSource is = recorder.resolveEntity(publicId, systemId);
        assertNotNull(is, "resolveEntity should never return null");
        // read the bytes from the InputSource
        try (InputStream isStream = is.getByteStream()) {
            assertNotNull(isStream, "InputSource should contain a byte stream");
            byte[] bytes = isStream.readAllBytes();
            String content = new String(bytes, StandardCharsets.UTF_8);
            assertEquals(" ", content, "The returned InputSource must contain a single space");
        }
        // THEN – verify warnings have been recorded
        assertEquals(Status.WARN, statusChecker.getHighestLevel(0), "The highest status level after resolveEntity should be WARN");
        statusChecker.assertContainsMatch(Status.WARN, "Document Type Declaration");
        statusChecker.assertContainsMatch(Status.WARN, "disallowed to prevent Server-Side Request Forgery");
        statusChecker.assertContainsMatch(Status.WARN, "returning contents of SYSTEM " + systemId);
    }

    /**
     * Calling {@code resolveEntity} multiple times should add warnings each time
     * and always return the same white‑space content.
     */
    @Test
    void resolveEntity_multipleCallsAccumulateWarnings() throws IOException {
        // GIVEN
        SaxEventRecorder recorder = new SaxEventRecorder(context);
        String systemId1 = "file:///etc/passwd";
        String systemId2 = "http://malicious.com/evil.dtd";
        // WHEN – first call
        InputSource first = recorder.resolveEntity(null, systemId1);
        // WHEN – second call
        InputSource second = recorder.resolveEntity(null, systemId2);
        // Verify both InputSources contain a single space
        try (InputStream s1 = first.getByteStream();
            InputStream s2 = second.getByteStream()) {
            assertEquals(" ", new String(s1.readAllBytes(), StandardCharsets.UTF_8));
            assertEquals(" ", new String(s2.readAllBytes(), StandardCharsets.UTF_8));
        }
        // THEN – six warnings (three per call) should be present
        assertEquals(Status.WARN, statusChecker.getHighestLevel(0));
        int expectedMatches = 6;
        int actualMatches = 0;
        for (String msg : statusChecker.getMessages()) {
            if (msg.contains("Document Type Declaration") || msg.contains("disallowed to prevent Server-Side Request Forgery") || msg.contains("returning contents of SYSTEM")) {
                actualMatches++;
            }
        }
        assertEquals(expectedMatches, actualMatches, "Expected six warning messages after two resolveEntity invocations");
    }

    /**
     * Parameterised test that covers the exhaustive list of inputs described
     * in the supplied JSON document. For each combination we verify:
     * <ol>
     *   <li>exactly three WARN statuses are recorded</li>
     *   <li>the first two WARN messages are constant</li>
     *   <li>the third WARN message contains the literal {@code systemId}
     *       value (including {@code null}, empty string or special characters)</li>
     *   <li>the returned {@link InputSource} yields a single space character</li>
     * </ol>
     */
    @ParameterizedTest(name = "[{index}] publicId=''{0}'', systemId=''{1}''")
    @MethodSource("resolveEntityArguments")
    void resolveEntity_behaviour(String publicId, String systemId, String expectedThirdWarning) throws IOException {
        // GIVEN
        SaxEventRecorder recorder = new SaxEventRecorder(context);
        // WHEN
        InputSource is = recorder.resolveEntity(publicId, systemId);
        assertNotNull(is, "resolveEntity must never return null");
        // read the bytes from the InputSource
        try (InputStream isStream = is.getByteStream()) {
            assertNotNull(isStream, "InputSource should contain a byte stream");
            byte[] bytes = isStream.readAllBytes();
            String content = new String(bytes, StandardCharsets.UTF_8);
            assertEquals(" ", content, "The returned InputSource must contain a single space");
        }
        // THEN – verify that exactly three WARN messages have been recorded
        assertEquals(Status.WARN, statusChecker.getHighestLevel(0), "The highest status level after resolveEntity should be WARN");
        var messages = statusChecker.getMessages();
        assertEquals(3, messages.size(), "Exactly three WARN messages must be recorded per call");
        assertTrue(messages.get(0).contains("Document Type Declaration"), "First warning should mention Document Type Declaration");
        assertTrue(messages.get(1).contains("disallowed to prevent Server-Side Request Forgery"), "Second warning should mention SSRF disallowance");
        assertTrue(messages.get(2).contains(expectedThirdWarning), "Third warning must contain the expected systemId rendering");
    }
}