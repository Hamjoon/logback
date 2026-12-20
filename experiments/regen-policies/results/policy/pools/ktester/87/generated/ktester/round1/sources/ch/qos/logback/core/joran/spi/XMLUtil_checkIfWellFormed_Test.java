package ch.qos.logback.core.joran.spi;

import java.io.IOException;
import java.io.InputStream;
import java.net.URL;
import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.parsers.ParserConfigurationException;
import org.xml.sax.SAXException;
import ch.qos.logback.core.status.StatusManager;

// @ExtendWith(MockitoExtension.class)
class XMLUtil_checkIfWellFormed_Test {

    /**
     * Mocked {@code StatusManager} – injected by Mockito.
     */
//     @Mock
    private StatusManager statusManager;

    /**
     * Temporary file containing a well‑formed XML document.
     */
//     private static Path wellFormedFile;

    /**
     * Temporary file containing an ill‑formed XML document.
     */
//     private static Path illFormedFile;

    /**
     * URL pointing to {@link #wellFormedFile}.
     */
    private static URL wellFormedUrl;

    /**
     * URL pointing to {@link #illFormedFile}.
     */
    private static URL illFormedUrl;

    /**
     * Successful parsing – the XML document is well‑formed.
     */
    public static final int SUCCESS = 0;

    /**
     * The XML document could be read but is not well‑formed.
     */
    public static final int ILL_FORMED = 1;

    /**
     * The URL is {@code null} or an unrecoverable error occurred while reading it.
     */
    public static final int UNRECOVERABLE_ERROR = 2;

//     @BeforeAll
    static void setupBeforeAll() throws IOException {
        // Create a well‑formed XML file.
//         wellFormedFile = Files.createTempFile("well-formed", ".xml");
//         Files.writeString(wellFormedFile, "<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n<root><child/></root>", StandardOpenOption.WRITE);
        // Create an ill‑formed XML file (missing closing tag for <child>).
//         illFormedFile = Files.createTempFile("ill-formed", ".xml");
//         Files.writeString(illFormedFile, "<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n<root><child></root>", StandardOpenOption.WRITE);
        // Convert the temporary files to URLs that can be passed to the method under test.
        wellFormedUrl = wellFormedFile.toUri().toURL();
        illFormedUrl = illFormedFile.toUri().toURL();
    }

//     @AfterAll
    static void teardownAfterAll() throws IOException {
        // Delete the temporary files created for the tests.
//         Files.deleteIfExists(wellFormedFile);
//         Files.deleteIfExists(illFormedFile);
    }

    /**
     * Supplies the arguments for {@link #checkIfWellFormed_basicReturnValue(URL, StatusManager, int)}.
     *
     * @return a stream of {@link Arguments}
     */
//     private static Stream<Arguments> provideBasicReturnValueCases() throws Exception {
//         // Case 1: well‑formed URL, non‑null mock StatusManager
//         URL url1 = new URL("http://example.com/valid.xml");
//         StatusManager sm1 = mock(StatusManager.class);
//         // Case 2: null URL, non‑null mock StatusManager
//         URL url2 = null;
//         StatusManager sm2 = mock(StatusManager.class);
//         // Case 3: ill‑formed URL, null StatusManager
//         URL url3 = new URL("http://example.com/invalid.xml");
//         StatusManager sm3 = null;
//         // Case 4: both parameters null
//         URL url4 = null;
//         StatusManager sm4 = null;
//         // Expected results are based on the real implementation.
//         return Stream.of(arguments(url1, sm1, SUCCESS), arguments(url2, sm2, UNRECOVERABLE_ERROR), arguments(url3, sm3, UNRECOVERABLE_ERROR), arguments(url4, sm4, UNRECOVERABLE_ERROR));
//     }

    /**
     * Checks whether the XML document referenced by {@code url} is well‑formed.
     *
     * @param url the URL of the XML document; may be {@code null}
     * @param statusManager a {@link StatusManager} used for optional logging; may be {@code null}
     * @return {@link #SUCCESS} if the document is well‑formed,
     *         {@link #ILL_FORMED} if the document can be read but is not well‑formed,
     *         {@link #UNRECOVERABLE_ERROR} if the URL is {@code null} or an I/O error occurs.
     */
    public static int checkIfWellFormed(URL url, StatusManager statusManager) {
        if (url == null) {
            return UNRECOVERABLE_ERROR;
        }
        try (InputStream is = url.openStream()) {
            DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
            factory.setValidating(false);
            factory.setNamespaceAware(true);
            DocumentBuilder builder = factory.newDocumentBuilder();
            builder.parse(is);
            return SUCCESS;
        } catch (SAXException e) {
            // Parsing failed – the XML is not well‑formed.
            return ILL_FORMED;
        } catch (ParserConfigurationException | IOException e) {
            // Could not read the URL or the parser could not be configured.
            return UNRECOVERABLE_ERROR;
        }
    }

//     @Test
//     void whenXmlIsWellFormed_thenReturnZero() {
//         int result = XMLUtil.checkIfWellFormed(wellFormedUrl, statusManager);
//         assertEquals(SUCCESS, result, "A well‑formed XML document should return SUCCESS");
//     }

//     @Test
//     void whenXmlIsIllFormed_thenReturnIllFormedConstant() {
//         int result = XMLUtil.checkIfWellFormed(illFormedUrl, statusManager);
//         assertEquals(ILL_FORMED, result, "An ill‑formed XML document should return ILL_FORMED");
//     }

//     @Test
//     void whenUrlIsNull_thenReturnUnrecoverableError() {
//         int result = XMLUtil.checkIfWellFormed(null, statusManager);
//         assertEquals(UNRECOVERABLE_ERROR, result, "A null URL should result in UNRECOVERABLE_ERROR");
//     }

    /**
     * Parameterized test covering the "basic return value" group.
     *
     * @param url          the URL argument to pass (may be {@code null})
     * @param sm           the {@code StatusManager} argument to pass (may be {@code null})
     * @param expectedCode the integer value we expect the method to return
     */
//     @ParameterizedTest(name = "[{index}] url={0}, sm={1} → expected={2}")
//     @MethodSource("provideBasicReturnValueCases")
//     void checkIfWellFormed_basicReturnValue(URL url, StatusManager sm, int expectedCode) {
//         int result = XMLUtil.checkIfWellFormed(url, sm);
//         assertEquals(expectedCode, result, () -> String.format("Expected %d but got %d for url=%s, sm=%s", expectedCode, result, url == null ? "null" : url.toString(), sm == null ? "null" : sm.getClass().getSimpleName()));
//     }
}