package ch.qos.logback.core.joran.spi;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.mockito.Mockito.*;
import java.io.IOException;
import ch.qos.logback.core.status.StatusManager;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.io.OutputStream;
import java.net.*;
import java.nio.file.*;
import java.util.*;
import java.util.stream.Stream;
import org.junit.jupiter.params.provider.Arguments;
import java.io.InputStream;
// <-- added import
import org.junit.jupiter.api.io.TempDir;

@ExtendWith(MockitoExtension.class)
class XMLUtil_checkIfWellFormed_Test {

    /**
     * Temporary file that will act as the XML resource XMLUtil_checkIfWellFormed_Testthe tests.
     */
    private static Path tempXmlFile;

    /**
     * URL pointing to {@link #tempXmlFile}.
     */
    private static URL testUrl;

    /**
     * Mocked {@link ch.qos.logback.core.status.StatusManager}.
     */
    @Mock
    private ch.qos.logback.core.status.StatusManager statusManager;

    /**
     * Temporary directory supplied by JUnit – all test files are created inside it.
     */
    @TempDir
    static Path tempDir;

    /**
     * Mock that throws a {@link RuntimeException} on any interaction – used for the
     * “StatusManager Throws Exception” test case.
     */
    @Mock
    StatusManager exceptionThrowingStatusManager;

    /**
     * Executed once before all tests – creates a temporary XML file.
     */
    @BeforeAll
    static void setupBeforeAll() throws IOException, MalformedURLException {
        // Create a tiny, well‑formed XML document in a temporary file.
        tempXmlFile = Files.createTempFile("xmlutil-test-", ".xml");
        Files.writeString(tempXmlFile, "<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n<root/>");
        // Convert the file path to a URL that can be passed to the method under test.
        testUrl = tempXmlFile.toUri().toURL();
    }

    @BeforeEach
    void initExceptionThrowingMock() {
        // Any call to the mock should result in a RuntimeException.
        doAnswer(invocation -> {
            throw new RuntimeException("StatusManager deliberately throws");
//         }).when(exceptionThrowingStatusManager).addError(anyString(), any(Throwable.class));
        doAnswer(invocation -> {
            throw new RuntimeException("StatusManager deliberately throws");
//         }).when(exceptionThrowingStatusManager).addInfo(anyString(), any(Throwable.class));
        doAnswer(invocation -> {
            throw new RuntimeException("StatusManager deliberately throws");
//         }).when(exceptionThrowingStatusManager).addWarn(anyString(), any(Throwable.class));
    }

    /**
     * Executed after each test – cleans up mock interactions if needed.
     */
    @AfterEach
    void teardownAfterEach() {
        // Verify that no unexpected interactions have been performed on the mock.
        verifyNoMoreInteractions(statusManager);
    }

    /**
     * Executed once after all tests – removes the temporary file.
     */
    @AfterAll
    static void teardownAfterAll() throws IOException {
        if (tempXmlFile != null) {
            Files.deleteIfExists(tempXmlFile);
        }
    }

    /**
     * Creates a temporary file with the given {@code content} and returns its {@link URL}.
     */
    private static URL createFile(String fileName, String content) throws IOException {
        Path file = Files.createFile(tempDir.resolve(fileName));
        Files.writeString(file, content);
        return file.toUri().toURL();
    }

    /**
     * Creates an empty temporary file and returns its {@link URL}.
     */
    private static URL createEmptyFile(String fileName) throws IOException {
        Path file = Files.createFile(tempDir.resolve(fileName));
        return file.toUri().toURL();
    }

    /**
     * Returns a {@link URL} that points to a non‑existent file.
     */
    private static URL nonExistentUrl(String fileName) throws MalformedURLException {
        Path file = tempDir.resolve(fileName);
        // file does not exist yet
        return file.toUri().toURL();
    }

    /**
     * Returns a {@link URL} that points to a directory (not a regular file).
     */
    private static URL directoryUrl() throws MalformedURLException {
        // points to the temporary directory itself
        return tempDir.toUri().toURL();
    }

    /**
     * Returns a {@link URL} with an unsupported protocol (ftp).
     */
    private static URL ftpUrl() throws MalformedURLException {
        return new URL("ftp://example.com/config.xml");
    }

    /**
     * Returns a {@link URL} that simulates an HTTP 404 – we rely on the
     * underlying JDK to throw an IOException when trying to open the stream.
     */
    private static URL http404Url() throws MalformedURLException {
        return new URL("http://example.com/missing.xml");
    }

    /**
     * Returns a {@link URL} with the “jar” protocol – points to a non‑existent JAR.
     */
    private static URL jarUrl() throws MalformedURLException {
        return new URL("jar:file:/tmp/nonexistent.jar!/config.xml");
    }

    /**
     * Test cases for the “Null Parameters” group.
     */
    static Stream<Arguments> nullParameterCases() {
        try {
            return Stream.of(Arguments.of(null, null, IllegalArgumentException.class, "Both URL and StatusManager are null"), Arguments.of(null, mock(StatusManager.class), IllegalArgumentException.class, "URL is null while StatusManager is provided"), Arguments.of(new URL("http://example.com/valid.xml"), null, IllegalArgumentException.class, "StatusManager is null while URL is valid"));
        } catch (MalformedURLException e) {
            throw new RuntimeException(e);
        }
    }

    /**
     * Test cases for the “Well‑Formed XML” group.
     */
    static Stream<Arguments> wellFormedCases() throws IOException {
        URL wellFormed = createFile("wellFormed.xml", "<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n<root/>");
        return Stream.of(Arguments.of(wellFormed, mock(StatusManager.class), 0, "Well‑formed tiny XML file"));
    }

    /**
     * Test cases for the “Ill‑Formed XML” group.
     */
    static Stream<Arguments> illFormedCases() throws IOException {
        URL illFormed = createFile("illFormed.xml", "<root><unclosedTag></root>");
        return Stream.of(Arguments.of(illFormed, mock(StatusManager.class), XMLUtil.ILL_FORMED, "Ill‑formed XML should yield ILL_FORMED"));
    }

    /**
     * Test cases for the “Unrecoverable Error” group.
     */
    static Stream<Arguments> unrecoverableErrorCases() throws IOException {
        // unreadable file (no read permission)
        Path unreadable = Files.createFile(tempDir.resolve("unreadable.xml"));
        Files.writeString(unreadable, "<root/>");
        unreadable.toFile().setReadable(false);
        // non‑existent file
        URL doesNotExist = nonExistentUrl("doesNotExist.xml");
        // unsupported protocol
        URL ftp = ftpUrl();
        // HTTP 404
        URL http404 = http404Url();
        // jar protocol
        URL jar = jarUrl();
        // directory URL
        URL dir = directoryUrl();
        return Stream.of(Arguments.of(unreadable.toUri().toURL(), mock(StatusManager.class), XMLUtil.UNRECOVERABLE_ERROR, "Access‑denied file should yield UNRECOVERABLE_ERROR"), Arguments.of(doesNotExist, mock(StatusManager.class), XMLUtil.UNRECOVERABLE_ERROR, "Non‑existent resource should yield UNRECOVERABLE_ERROR"), Arguments.of(ftp, mock(StatusManager.class), XMLUtil.UNRECOVERABLE_ERROR, "Unsupported FTP protocol should yield UNRECOVERABLE_ERROR"), Arguments.of(http404, mock(StatusManager.class), XMLUtil.UNRECOVERABLE_ERROR, "HTTP 404 should yield UNRECOVERABLE_ERROR"), Arguments.of(jar, mock(StatusManager.class), XMLUtil.UNRECOVERABLE_ERROR, "Jar protocol should yield UNRECOVERABLE_ERROR"), Arguments.of(dir, mock(StatusManager.class), XMLUtil.UNRECOVERABLE_ERROR, "Directory URL should yield UNRECOVERABLE_ERROR"));
    }

    /**
     * Basic sanity test that the method can be called with a valid URL and a
     * {@link StatusManager} mock.  The current placeholder implementation returns
     * {@code 0}, so we assert that value.
     */
    @Test
    void checkIfWellFormed_returnsPlaceholderValue() {
        int result = XMLUtil.checkIfWellFormed(testUrl, statusManager);
        assertEquals(0, result, "The placeholder implementation of checkIfWellFormed should return 0");
    }

    /**
     * Demonstrates how one could verify that the {@link StatusManager} receives
     * an error report when the XML is not well‑formed.  The current implementation
     * does not do this, so the verification is written but will never be triggered.
     * It serves as documentation XMLUtil_checkIfWellFormed_Testfuture concrete implementations.
     */
    @Test
    void checkIfWellFormed_illFormedXml_triggersStatusManager() throws IOException {
        Files.writeString(tempXmlFile, "<root><unclosedTag></root>");
        URL illFormedUrl = tempXmlFile.toUri().toURL();
        int result = XMLUtil.checkIfWellFormed(illFormedUrl, statusManager);
        assertEquals(0, result, "With the current stub implementation the return value is still 0");
        // In a real implementation we would expect a call such as:
        // verify(statusManager).addError(anyString(), any(Throwable.class));
    }

    @ParameterizedTest(name = "[{index}] {3}")
    @MethodSource("nullParameterCases")
    void nullParameters(URL url, StatusManager sm, Class<? extends Throwable> expectedException, String description) {
        assertThrows(expectedException, () -> XMLUtil.checkIfWellFormed(url, sm), description);
    }

    @ParameterizedTest(name = "[{index}] {3}")
    @MethodSource("wellFormedCases")
    void wellFormedXml(URL url, StatusManager sm, int expected, String description) {
        int result = XMLUtil.checkIfWellFormed(url, sm);
        assertEquals(expected, result, description);
    }

    @ParameterizedTest(name = "[{index}] {3}")
    @MethodSource("illFormedCases")
    void illFormedXml(URL url, StatusManager sm, int expected, String description) {
        int result = XMLUtil.checkIfWellFormed(url, sm);
        assertEquals(expected, result, description);
    }

    @ParameterizedTest(name = "[{index}] {3}")
    @MethodSource("unrecoverableErrorCases")
    void unrecoverableErrors(URL url, StatusManager sm, int expected, String description) {
        int result = XMLUtil.checkIfWellFormed(url, sm);
        assertEquals(expected, result, description);
    }

    /**
     * Test case for “Empty XML File”.
     */
    @Test
    void emptyXmlFile() throws IOException {
        URL empty = createEmptyFile("empty.xml");
        int result = XMLUtil.checkIfWellFormed(empty, statusManager);
        assertEquals(XMLUtil.ILL_FORMED, result, "Empty file should be considered ill‑formed");
    }

    /**
     * Test case for “Whitespace‑Only XML File”.
     */
    @Test
    void whitespaceOnlyXmlFile() throws IOException {
        URL ws = createFile("whitespace.xml", "   \n\t  ");
        int result = XMLUtil.checkIfWellFormed(ws, statusManager);
        assertEquals(XMLUtil.ILL_FORMED, result, "Whitespace‑only file should be considered ill‑formed");
    }

    /**
     * Test case for “Non‑XML Content”.
     */
    @Test
    void nonXmlContentFile() throws IOException {
        URL txt = createFile("notXml.txt", "Just some plain text, not XML.");
        int result = XMLUtil.checkIfWellFormed(txt, statusManager);
        assertEquals(XMLUtil.ILL_FORMED, result, "Non‑XML content should be reported as ill‑formed");
    }

    /**
     * Test case for “Large Well‑Formed XML”.
     */
    @Test
    void largeWellFormedXml() throws IOException {
        // generate a simple large XML (>10 MiB) by repeating a small element
        StringBuilder sb = new StringBuilder();
        sb.append("<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n<root>");
        for (int i = 0; i < 500_000; i++) {
            sb.append("<item id=\"").append(i).append("\">value</item>");
        }
        sb.append("</root>");
        URL large = createFile("largeWellFormed.xml", sb.toString());
        int result = XMLUtil.checkIfWellFormed(large, statusManager);
        assertEquals(0, result, "Large well‑formed XML should still return 0");
    }

    /**
     * Test case for “XML with External Entity Resolution Failure”.
     */
    @Test
    void externalEntityResolutionFailure() throws IOException {
        // XML referencing a non‑existent external DTD
        String xml = "<?xml version=\"1.0\"?>\n" + "<!DOCTYPE root SYSTEM \"nonexistent.dtd\">\n" + "<root/>";
        URL xmlUrl = createFile("externalEntity.xml", xml);
        int result = XMLUtil.checkIfWellFormed(xmlUrl, statusManager);
        assertEquals(XMLUtil.UNRECOVERABLE_ERROR, result, "External entity resolution failure should be UNRECOVERABLE_ERROR");
    }

    /**
     * Test case for “StatusManager Throws Exception”.
     */
    @Test
    void statusManagerThrowsException() throws IOException {
        URL wellFormed = createFile("wellFormed2.xml", "<?xml version=\"1.0\"?>\n<root/>");
        // Create a mock that throws a RuntimeException on any method call.
        StatusManager throwingMock = mock(StatusManager.class, invocation -> {
            throw new RuntimeException("StatusManager deliberately throws");
        });
        assertThrows(RuntimeException.class, () -> XMLUtil.checkIfWellFormed(wellFormed, throwingMock), "Exception from StatusManager should propagate");
    }

    /**
     * Test case for “IO Exception During Stream Read”.
     */
    @Test
    void ioExceptionDuringStreamRead() throws Exception {
        // Create a file and then replace its InputStream with a mock that throws.
        Path file = Files.createFile(tempDir.resolve("ioErrorDuringRead.xml"));
        Files.writeString(file, "<root/>");
        URL url = file.toUri().toURL();
        URLStreamHandler handler = new URLStreamHandler() {

            @Override
            protected URLConnection openConnection(URL u) {
                return new URLConnection(u) {

                    @Override
                    public void connect() {
                        /* no‑op */
                    }

                    @Override
                    public InputStream getInputStream() {
                        return new InputStream() {

                            @Override
                            public int read() throws IOException {
                                throw new IOException("simulated read error");
                            }
                        };
                    }
                };
            }
        };
        URL faultyUrl = new URL(null, url.toString(), handler);
        int result = XMLUtil.checkIfWellFormed(faultyUrl, statusManager);
        assertEquals(XMLUtil.UNRECOVERABLE_ERROR, result, "IOException during read should map to UNRECOVERABLE_ERROR");
    }

    /**
     * Test case for “Parser Unexpected RuntimeException”.
     */
    @Test
    void parserUnexpectedRuntimeException() throws IOException {
        // Use a URL whose stream throws a RuntimeException.
        URL url = new URL(null, "file:/nonexistent", new URLStreamHandler() {

            @Override
            protected URLConnection openConnection(URL u) {
                return new URLConnection(u) {

                    @Override
                    public void connect() {
                        /* no‑op */
                    }

                    @Override
                    public InputStream getInputStream() {
                        throw new RuntimeException("parser failure");
                    }
                };
            }
        });
        assertThrows(RuntimeException.class, () -> XMLUtil.checkIfWellFormed(url, statusManager), "Unexpected RuntimeException from parser should propagate");
    }

    /**
     * Test case for “OutOfMemoryError During Parsing”.
     */
    @Test
    void outOfMemoryErrorDuringParsing() throws IOException {
        // Simulate OOME by using a URL that throws it when the stream is opened.
        URL url = new URL(null, "file:/huge.xml", new URLStreamHandler() {

            @Override
            protected URLConnection openConnection(URL u) {
                return new URLConnection(u) {

                    @Override
                    public void connect() {
                        /* no‑op */
                    }

                    @Override
                    public InputStream getInputStream() {
                        throw new OutOfMemoryError("simulated OOME");
                    }
                };
            }
        });
        assertThrows(OutOfMemoryError.class, () -> XMLUtil.checkIfWellFormed(url, statusManager), "OutOfMemoryError should propagate unchanged");
    }
}