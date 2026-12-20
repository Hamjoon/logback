package ch.qos.logback.core.joran.action;

import java.net.MalformedURLException;
import java.net.URL;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import static org.mockito.Mockito.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import java.util.stream.Stream;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

class IncludeAction_attributeToURL_Test {

    private IncludeAction includeActionSpy;

    @BeforeEach
    void setupBeforeEach() {
        // Create a real IncludeAction instance and spy on it to verify protected error handling.
        IncludeAction realInstance = new IncludeAction();
        includeActionSpy = Mockito.spy(realInstance);
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset the spy to avoid side‑effects between tests.
        includeActionSpy = null;
    }

    private static Stream<Arguments> validUrlProvider() {
        return Stream.of(// Simple HTTP
        Arguments.of("http://example.com/path", "http://example.com/path"), // File URL
        Arguments.of("file:/tmp/test.txt", "file:/tmp/test.txt"), // Percent‑encoded space
        Arguments.of("http://example.com/space%20here", "http://example.com/space%20here"), // Complex HTTPS with port, query and fragment
        Arguments.of("https://example.com:8080/path?query=param#fragment", "https://example.com:8080/path?query=param#fragment"), // FTP
        Arguments.of("ftp://ftp.example.org/resource.txt", "ftp://ftp.example.org/resource.txt"), // JAR protocol
        Arguments.of("jar:file:/tmp/app.jar!/com/example/Config.xml", "jar:file:/tmp/app.jar!/com/example/Config.xml"), // Windows absolute file URL
        Arguments.of("file:///C:/Windows/System32/drivers/etc/hosts", "file:///C:/Windows/System32/drivers/etc/hosts"), // IPv6 host URL
        Arguments.of("http://[2001:db8::1]/index.html", "http://[2001:db8::1]/index.html"));
    }

    private static Stream<Arguments> malformedUrlProvider() {
        return Stream.of(Arguments.of("ht!tp://bad_url"), Arguments.of("://missing-protocol"), // missing closing bracket
        Arguments.of("http://[2001:db8::1"), // relative path, not a URL
        Arguments.of("relative/path/to/file.xml"));
    }

    private static Stream<Arguments> edgeCaseUrlProvider() {
        return Stream.of(// Empty string – malformed
        Arguments.of("", null), // Whitespace only – malformed
        Arguments.of("   ", null), // Literal space in URL – malformed
        Arguments.of("http://example.com/space here", null), // Valid URL with percent‑encoded space (already covered in valid, but kept for completeness)
        Arguments.of("http://example.com/space%20here", "http://example.com/space%20here"));
    }

    @Test
    void attributeToURL_givenWellFormedUrl_returnsUrlObject() throws MalformedURLException {
        // GIVEN
        String urlString = "http://www.example.com/path?query=param";
        // WHEN
        URL result = includeActionSpy.attributeToURL(urlString);
        // THEN
        assertNotNull(result, "Resulting URL should not be null for a well‑formed string");
        assertEquals(new URL(urlString), result, "The returned URL should match the input string");
        // No error should have been recorded.
        verify(includeActionSpy, never()).addError(anyString(), any(Throwable.class));
    }

    @Test
    void attributeToURL_givenMalformedUrl_returnsNullAndLogsError() {
        // GIVEN
        String malformedUrl = "ht!tp://[invalid]";
        // WHEN
        URL result = includeActionSpy.attributeToURL(malformedUrl);
        // THEN
        assertNull(result, "Result should be null when the URL is malformed");
        // Verify that addError was called exactly once with a message containing the original attribute
        // and that the cause is a MalformedURLException.
        verify(includeActionSpy, times(1)).addError(// the error message should contain the problematic URL
        contains(malformedUrl), isA(MalformedURLException.class));
    }

    @ParameterizedTest(name = "[{index}] valid URL: {0}")
    @MethodSource("validUrlProvider")
    void attributeToURL_givenValidUrl_returnsUrlObject(String inputUrl, String expectedUrl) throws Exception {
        // Reset any previous interactions (important for parameterized tests).
        clearInvocations(includeActionSpy);
        // WHEN
        URL result = includeActionSpy.attributeToURL(inputUrl);
        // THEN
        assertNotNull(result, "Result should not be null for a well‑formed URL");
        assertEquals(new URL(expectedUrl), result, "Returned URL should match the expected string representation");
        // No error should be recorded for a valid URL.
        verify(includeActionSpy, never()).addError(anyString(), any(Throwable.class));
    }

    @Test
    void attributeToURL_givenNullInput_propagatesNullPointerException() {
        // The method does not catch NullPointerException, so it should propagate.
        assertThrows(NullPointerException.class, () -> includeActionSpy.attributeToURL(null), "Passing null should result in NullPointerException");
        // No error should be logged because the exception occurs before addError can be invoked.
        verify(includeActionSpy, never()).addError(anyString(), any(Throwable.class));
    }

    @ParameterizedTest(name = "[{index}] edge case URL: \"{0}\"")
    @MethodSource("edgeCaseUrlProvider")
    void attributeToURL_givenEdgeCaseUrl_behavesAsExpected(String input, String expected) throws Exception {
        clearInvocations(includeActionSpy);
        // WHEN
        URL result = includeActionSpy.attributeToURL(input);
        // THEN
        if (expected == null) {
            // Expected failure – method should return null and log an error.
            assertNull(result, "Result should be null for malformed edge‑case input");
            verify(includeActionSpy, times(1)).addError(contains(input == null ? "null" : input), isA(MalformedURLException.class));
        } else {
            // Expected successful conversion.
            assertNotNull(result, "Result should not be null for a well‑formed edge‑case URL");
            assertEquals(new URL(expected), result, "Returned URL should match the expected representation");
            verify(includeActionSpy, never()).addError(anyString(), any(Throwable.class));
        }
    }
}
