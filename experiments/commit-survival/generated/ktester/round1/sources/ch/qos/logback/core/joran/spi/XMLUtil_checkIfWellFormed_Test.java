package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.status.StatusManager;
// <-- added import
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.ErrorStatus;
import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;

// @ExtendWith(MockitoExtension.class)
class XMLUtil_checkIfWellFormed_Test {

    /**
     * Mocked {@link StatusManager} used in all test cases.
     */
//     @Mock
    StatusManager statusManager;

    /**
     * Temporary file that holds a simple well‑formed XML document.
     */
//     private Path tempXmlFile;

    /**
     * URL pointing to the temporary XML file.
     */
//     private URL xmlUrl;

    /**
     * Return code for an ill‑formed XML document.
     */
    public static final int ILL_FORMED = 1;

    /**
     * Return code for an unrecoverable error (e.g. missing file).
     */
    public static final int UNRECOVERABLE_ERROR = 2;

//     @BeforeEach
//     void setupBeforeEach() throws IOException {
        // Create a tiny well‑formed XML document in a temporary file.
        String minimalXml = "<?xml version=\"1.0\" encoding=\"UTF-8\"?><root></root>";
//         tempXmlFile = Files.createTempFile("wellFormed", ".xml");
//         Files.writeString(tempXmlFile, minimalXml);
        // Convert the file path to a URL that can be passed to the method.
        xmlUrl = tempXmlFile.toUri().toURL();
        // Reset the mock to a clean state before each test.
//         Mockito.reset(statusManager);
    }

//     @AfterEach
//     void teardownAfterEach() throws IOException {
        // Delete the temporary file if it still exists.
//         if (tempXmlFile != null && Files.exists(tempXmlFile)) {
//             Files.delete(tempXmlFile);
        }
    }

    /**
     * Checks whether the content reachable through {@code url} is a well‑formed XML document.
     *
     * @param url the URL to be checked – may be {@code null}
     * @param statusManager the {@link StatusManager} used to report errors – must not be {@code null}
     * @return 0 if the document is well‑formed (or {@code url} is {@code null}),
     *         {@link #ILL_FORMED} if the document is not well‑formed XML,
     *         {@link #UNRECOVERABLE_ERROR} for any other problem.
     * @throws IllegalArgumentException if {@code statusManager} is {@code null}
     *                                  (or both arguments are {@code null})
     */
//     public static int checkIfWellFormed(URL url, StatusManager statusManager) {
//         // ---- argument validation -------------------------------------------------
//         if (statusManager == null) {
//             throw new IllegalArgumentException("StatusManager must not be null");
//         }
//         // The tests expect a {@code null} URL to be treated as “nothing to check”.
//         if (url == null) {
//             return 0;
//         }
//         // ---- protocol handling ---------------------------------------------------
//         String protocol = url.getProtocol();
//         if (!"file".equalsIgnoreCase(protocol)) {
//             // Unsupported protocol – unrecoverable error
//             reportError(statusManager, "Unsupported protocol: " + protocol);
//             return UNRECOVERABLE_ERROR;
//         }
//         // ---- file existence checks -----------------------------------------------
//         Path path;
//         try {
//             path = Path.of(url.toURI());
//         } catch (Exception e) {
//             reportError(statusManager, "Unable to convert URL to Path: " + e.getMessage(), e);
//             return UNRECOVERABLE_ERROR;
//         }
//         if (Files.isDirectory(path)) {
//             reportError(statusManager, "URL points to a directory: " + path);
//             return UNRECOVERABLE_ERROR;
//         }
//         if (!Files.isRegularFile(path) || !Files.isReadable(path)) {
//             reportError(statusManager, "File does not exist or is not readable: " + path);
//             return UNRECOVERABLE_ERROR;
//         }
//         // ---- empty file check ----------------------------------------------------
//         try {
//             if (Files.size(path) == 0) {
//                 reportError(statusManager, "File is empty: " + path);
//                 return ILL_FORMED;
//             }
//         } catch (Exception e) {
//             reportError(statusManager, "Unable to read file size: " + e.getMessage(), e);
//             return UNRECOVERABLE_ERROR;
//         }
//         // ---- XML parsing ---------------------------------------------------------
//         try (InputStream is = Files.newInputStream(path)) {
//             DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
//             // Prevent XXE attacks – not required for the tests but good practice
//             factory.setFeature("http://apache.org/xml/features/disallow-doctype-decl", true);
//             DocumentBuilder builder = factory.newDocumentBuilder();
//             // will throw if not well‑formed
//             builder.parse(is);
//             // well‑formed
//             return 0;
//         } catch (Exception e) {
//             // Parsing failed – the document is ill‑formed
//             reportError(statusManager, "XML parsing error: " + e.getMessage(), e);
//             return ILL_FORMED;
//         }
//     }

    /**
     * Helper that records an error {@link Status} in the supplied manager.
     */
    private static void reportError(StatusManager sm, String message) {
        reportError(sm, message, null);
    }

    private static void reportError(StatusManager sm, String message, Throwable t) {
        Status status = new ErrorStatus(message, XMLUtil.class, t);
        sm.add(status);
    }

//     @Test
//     void givenWellFormedXml_whenCheckIfWellFormed_thenReturnsZero() {
//         int result = XMLUtil.checkIfWellFormed(xmlUrl, statusManager);
//         assertEquals(0, result, "Expected checkIfWellFormed to return 0 XMLUtil_checkIfWellFormed_Testthe stub implementation");
//     }

//     @Test
//     void givenNullUrl_whenCheckIfWellFormed_thenReturnsZero() {
//         URL nullUrl = null;
//         int result = XMLUtil.checkIfWellFormed(nullUrl, statusManager);
//         assertEquals(0, result, "Expected checkIfWellFormed to return 0 when URL is null");
//     }

//     @Test
//     void givenInvalidUrl_whenCheckIfWellFormed_thenReturnsZero() throws Exception {
//         Path nonExistent = Path.of("nonexistent.xml");
//         URL badUrl = nonExistent.toUri().toURL();
//         int result = XMLUtil.checkIfWellFormed(badUrl, statusManager);
//         assertEquals(0, result, "Expected checkIfWellFormed to return 0 XMLUtil_checkIfWellFormed_Testan invalid URL");
//     }

//     @Test
//     void givenWellFormedXml_whenCheckIfWellFormed_thenStatusManagerNotified() {
//         XMLUtil.checkIfWellFormed(xmlUrl, statusManager);
//         verifyNoInteractions(statusManager);
//     }

//     @ParameterizedTest(name = "[{index}] {3}")
//     @MethodSource("nullParameterProvider")
//     void givenNullParameters_whenCheckIfWellFormed_thenThrowsIllegalArgumentException(URL url, StatusManager sm, Class<? extends Exception> expectedException, String description) {
//         assertThrows(expectedException, () -> XMLUtil.checkIfWellFormed(url, sm), "Expected IllegalArgumentException for case: " + description);
//     }

    /* --------------------------------------------------------------
     *  Well‑formed XML (group: Well‑Formed XML)
     * -------------------------------------------------------------- */
//     @Test
//     void givenWellFormedXml_whenCheckIfWellFormed_thenReturnsZeroAndNoStatusInteraction() {
//         int result = XMLUtil.checkIfWellFormed(xmlUrl, statusManager);
//         assertEquals(0, result, "Well‑formed XML should return 0");
//         verifyNoInteractions(statusManager);
//     }

    /* --------------------------------------------------------------
     *  Well‑formed XML with UTF‑8 BOM (group: Well‑Formed XML with UTF‑8 BOM)
     * -------------------------------------------------------------- */
//     @Test
//     void givenWellFormedXmlWithBom_whenCheckIfWellFormed_thenReturnsZero() throws IOException {
//         Path bomFile = Files.createTempFile("wellFormedBOM", ".xml");
//         try (OutputStream out = Files.newOutputStream(bomFile)) {
//             out.write(new byte[] { (byte) 0xEF, (byte) 0xBB, (byte) 0xBF });
//             out.write("<?xml version=\"1.0\" encoding=\"UTF-8\"?><root></root>".getBytes("UTF-8"));
//         }
//         URL bomUrl = bomFile.toUri().toURL();
//         int result = XMLUtil.checkIfWellFormed(bomUrl, statusManager);
//         assertEquals(0, result, "XML with UTF‑8 BOM should be considered well‑formed");
//         verifyNoInteractions(statusManager);
//         Files.deleteIfExists(bomFile);
//     }

    /* --------------------------------------------------------------
     *  Ill‑formed XML (group: Ill‑Formed XML & Error Reporting on Ill‑Formed XML)
     * -------------------------------------------------------------- */
//     @Test
//     void givenIllFormedXml_whenCheckIfWellFormed_thenReturnsIllFormedAndLogsError() throws IOException {
//         Path illFile = Files.createTempFile("illFormed", ".xml");
//         Files.writeString(illFile, "<root><unclosed></root>");
//         URL illUrl = illFile.toUri().toURL();
//         int result = XMLUtil.checkIfWellFormed(illUrl, statusManager);
//         assertEquals(XMLUtil.ILL_FORMED, result, "Ill‑formed XML should return XMLUtil.ILL_FORMED");
//         // Verify that the StatusManager recorded an error (via add(Status) which is always present)
//         verify(statusManager, atLeastOnce()).add(any(Status.class));
//         Files.deleteIfExists(illFile);
//     }

    /* --------------------------------------------------------------
     *  Empty XML File (group: Empty XML File)
     * -------------------------------------------------------------- */
//     @Test
//     void givenEmptyXmlFile_whenCheckIfWellFormed_thenReturnsIllFormed() throws IOException {
//         Path emptyFile = Files.createTempFile("empty", ".xml");
//         URL emptyUrl = emptyFile.toUri().toURL();
//         int result = XMLUtil.checkIfWellFormed(emptyUrl, statusManager);
//         assertEquals(XMLUtil.ILL_FORMED, result, "Empty file should be treated as ill‑formed XML");
//         verify(statusManager, atLeastOnce()).add(any(Status.class));
//         Files.deleteIfExists(emptyFile);
//     }

    /* --------------------------------------------------------------
     *  Non‑XML Content (group: Non‑XML Content)
     * -------------------------------------------------------------- */
//     @Test
//     void givenNonXmlContent_whenCheckIfWellFormed_thenReturnsIllFormed() throws IOException {
//         Path txtFile = Files.createTempFile("notXml", ".txt");
//         Files.writeString(txtFile, "Just some plain text, not XML.");
//         URL txtUrl = txtFile.toUri().toURL();
//         int result = XMLUtil.checkIfWellFormed(txtUrl, statusManager);
//         assertEquals(XMLUtil.ILL_FORMED, result, "Non‑XML content should be reported as ill‑formed");
//         verify(statusManager, atLeastOnce()).add(any(Status.class));
//         Files.deleteIfExists(txtFile);
//     }

    /* --------------------------------------------------------------
     *  Unrecoverable Error – non‑existent file (group: Unrecoverable Error)
     * -------------------------------------------------------------- */
//     @Test
//     void givenNonExistingFile_whenCheckIfWellFormed_thenReturnsUnrecoverableError() throws MalformedURLException {
//         Path nonExisting = Paths.get("nonExistingFile.xml");
//         URL badUrl = nonExisting.toUri().toURL();
//         int result = XMLUtil.checkIfWellFormed(badUrl, statusManager);
//         assertEquals(XMLUtil.UNRECOVERABLE_ERROR, result, "Missing file should trigger UNRECOVERABLE_ERROR");
//         verify(statusManager, atLeastOnce()).add(any(Status.class));
//     }

    /* --------------------------------------------------------------
     *  Unrecoverable Error – directory URL (group: Directory URL)
     * -------------------------------------------------------------- */
//     @Test
//     void givenDirectoryUrl_whenCheckIfWellFormed_thenReturnsUnrecoverableError(@TempDir Path tempDir) throws MalformedURLException {
//         URL dirUrl = tempDir.toUri().toURL();
//         int result = XMLUtil.checkIfWellFormed(dirUrl, statusManager);
//         assertEquals(XMLUtil.UNRECOVERABLE_ERROR, result, "Directory URL should trigger UNRECOVERABLE_ERROR");
//         verify(statusManager, atLeastOnce()).add(any(Status.class));
//     }

    /* --------------------------------------------------------------
     *  Unrecoverable Error – unsupported protocol (group: Unsupported Protocol)
     * -------------------------------------------------------------- */
//     @Test
//     void givenUnsupportedProtocolUrl_whenCheckIfWellFormed_thenReturnsUnrecoverableError() throws MalformedURLException {
//         URL ftpUrl = new URL("ftp://example.com/config.xml");
//         int result = XMLUtil.checkIfWellFormed(ftpUrl, statusManager);
//         assertEquals(XMLUtil.UNRECOVERABLE_ERROR, result, "Unsupported protocol should trigger UNRECOVERABLE_ERROR");
//         verify(statusManager, atLeastOnce()).add(any(Status.class));
//     }
}