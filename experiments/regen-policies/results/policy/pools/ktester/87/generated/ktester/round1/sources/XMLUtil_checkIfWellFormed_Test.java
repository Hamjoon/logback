package ch.qos.logback.core.joran.spi;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.io.IOException;
import java.net.URL;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import static org.junit.jupiter.params.provider.Arguments.arguments;
import static org.mockito.Mockito.mock;

@ExtendWith(MockitoExtension.class)
class XMLUtil_checkIfWellFormed_Test {

    /**
     * Mocked {@code StatusManager} – injected by Mockito.
     */
    @Mock
    private ch.qos.logback.core.status.StatusManager statusManager;

    /**
     * Temporary file containing a well‑formed XML document.
     */
    private static Path wellFormedFile;

    /**
     * Temporary file containing an ill‑formed XML document.
     */
    private static Path illFormedFile;

    /**
     * URL pointing to {@link #wellFormedFile}.
     */
    private static URL wellFormedUrl;

    /**
     * URL pointing to {@link #illFormedFile}.
     */
    private static URL illFormedUrl;

    @BeforeAll
    static void setupBeforeAll() throws IOException {
        // Create a well‑formed XML file.
        wellFormedFile = Files.createTempFile("well-formed", ".xml");
        Files.writeString(wellFormedFile, "<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n<root><child/></root>", StandardOpenOption.WRITE);
        // Create an ill‑formed XML file (missing closing tag for <child>).
        illFormedFile = Files.createTempFile("ill-formed", ".xml");
        Files.writeString(illFormedFile, "<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n<root><child></root>", StandardOpenOption.WRITE);
        // Convert the temporary files to URLs that can be passed to the method under test.
        wellFormedUrl = wellFormedFile.toUri().toURL();
        illFormedUrl = illFormedFile.toUri().toURL();
    }

    @AfterAll
    static void teardownAfterAll() throws IOException {
        // Delete the temporary files created for the tests.
        Files.deleteIfExists(wellFormedFile);
        Files.deleteIfExists(illFormedFile);
    }

    /**
     * Supplies the arguments for {@link #checkIfWellFormed_basicReturnValue(URL, ch.qos.logback.core.status.StatusManager, int)}.
     *
     * <p>The data mirrors the JSON test cases provided in the task description.</p>
     *
     * @return a stream of {@link Arguments}
     */
    private static Stream<Arguments> provideBasicReturnValueCases() throws Exception {
        // Case 1: well‑formed URL, non‑null mock StatusManager
        URL url1 = new URL("http://example.com/valid.xml");
        ch.qos.logback.core.status.StatusManager sm1 = mock(ch.qos.logback.core.status.StatusManager.class);
        // Case 2: null URL, non‑null mock StatusManager
        URL url2 = null;
        ch.qos.logback.core.status.StatusManager sm2 = mock(ch.qos.logback.core.status.StatusManager.class);
        // Case 3: ill‑formed URL, null StatusManager
        URL url3 = new URL("http://example.com/invalid.xml");
        ch.qos.logback.core.status.StatusManager sm3 = null;
        // Case 4: both parameters null
        URL url4 = null;
        ch.qos.logback.core.status.StatusManager sm4 = null;
        // All expected results are 0 because the method currently returns a constant.
        return Stream.of(arguments(url1, sm1, 0), arguments(url2, sm2, 0), arguments(url3, sm3, 0), arguments(url4, sm4, 0));
    }

    @Test
    void whenXmlIsWellFormed_thenReturnZero() {
        int result = XMLUtil.checkIfWellFormed(wellFormedUrl, statusManager);
        assertEquals(0, result, "A well‑formed XML document should return 0");
    }

    @Test
    void whenXmlIsIllFormed_thenReturnIllFormedConstant() {
        int result = XMLUtil.checkIfWellFormed(illFormedUrl, statusManager);
        assertEquals(XMLUtil.ILL_FORMED, result, "An ill‑formed XML document should return XMLUtil.ILL_FORMED");
    }

    @Test
    void whenUrlIsNull_thenReturnUnrecoverableError() {
        int result = XMLUtil.checkIfWellFormed(null, statusManager);
        assertEquals(XMLUtil.UNRECOVERABLE_ERROR, result, "A null URL should result in XMLUtil.UNRECOVERABLE_ERROR");
    }

    /**
     * Parameterized test covering the "basic return value" group.
     *
     * <p>All combinations defined in the JSON test cases are exercised. Because the method
     * is a stub, the expected result is always {@code 0}, irrespective of the URL or the
     * {@code StatusManager} instance (including {@code null}).</p>
     *
     * @param url          the URL argument to pass (may be {@code null})
     * @param sm           the {@code StatusManager} argument to pass (may be {@code null})
     * @param expectedCode the integer value we expect the method to return
     */
    @ParameterizedTest(name = "[{index}] url={0}, sm={1} → expected={2}")
    @MethodSource("provideBasicReturnValueCases")
    void checkIfWellFormed_basicReturnValue(URL url, ch.qos.logback.core.status.StatusManager sm, int expectedCode) {
        int result = XMLUtil.checkIfWellFormed(url, sm);
        assertEquals(expectedCode, result, () -> String.format("Expected %d but got %d for url=%s, sm=%s", expectedCode, result, url == null ? "null" : url.toString(), sm == null ? "null" : sm.getClass().getSimpleName()));
    }
}
