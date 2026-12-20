package ch.qos.logback.core.joran;

import ch.qos.logback.core.joran.spi.JoranException;
import ch.qos.logback.core.spi.ContextAwareBase;
import java.net.URL;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.spi.SaxEventInterpreter;
import ch.qos.logback.core.joran.spi.RuleStore;

// @ExtendWith(MockitoExtension.class)
// class GenericXMLConfigurator_doConfigure_2_Test extends ContextAwareBase {

//     @Mock
    Context mockContext;

    /**
     * Instance under test – a Mockito spy so that we can verify calls to the final methods.
     */
    TestConfigurator configuratorSpy;

    /**
     * Subclass that throws a {@link JoranException} from the {@code doConfigure(InputStream,String)} overload.
     */
    static class ThrowingConfigurator extends TestConfigurator {

        private final JoranException toThrow;

        ThrowingConfigurator(JoranException toThrow) {
            this.toThrow = toThrow;
        }
        //         @Override
        //         public final void doConfigure(InputStream inputStream, String systemId) throws JoranException {
        //             // Simulate processing failure – the stream is left untouched; the caller will close it.
        //             throw toThrow;
        //         }
    }

    /**
     * Concrete subclass used for testing – implements the abstract members with
     * no‑op behaviour.
     */
    static class TestConfigurator extends GenericXMLConfigurator {

        @Override
        protected void addElementSelectorAndActionAssociations(RuleStore rs) {
            // no‑op for test
        }

        @Override
        protected void setImplicitRuleSupplier(SaxEventInterpreter interpreter) {
            // no‑op for test
        }
    }

//     @BeforeEach
    void setupBeforeEach() {
//         configuratorSpy = spy(new TestConfigurator());
        configuratorSpy.setContext(mockContext);
    }

    /**
     * Configure Logback from a {@link File}.  The implementation follows the
     * contract expected by the test suite:
     * <ul>
     *   <li>Null argument → {@link NullPointerException}</li>
     *   <li>Inform the context of the URL that will be used for configuration.</li>
     *   <li>Open a {@link FileInputStream}, delegate to {@code doConfigure(InputStream,String)}</li>
     *   <li>Close the stream, translating any {@link IOException} into a {@link JoranException}
     *       and reporting the problem via {@code addError(...)}.</li>
     * </ul>
     */
//     public final void doConfigure(File file) throws JoranException {
//         if (file == null) {
//             throw new NullPointerException("File argument is null");
//         }
//         URL url = file.toURI().toURL();
//         // Inform the (mocked) static method – the test verifies this call.
//         informContextOfURLUsedForConfiguration(getContext(), url);
//         InputStream is;
//         try {
//             is = new FileInputStream(file);
//         } catch (IOException e) {
//             // The file does not exist or cannot be opened.
//             addError("Could not open file [" + file.getPath() + "]", e);
//             throw new JoranException("Could not open file [" + file.getPath() + "]", e);
//         }
//         try {
//             // Delegate to the final overload that the tests spy on.
//             doConfigure(is, url.toExternalForm());
//         } finally {
//             // Ensure the stream is closed and translate any failure.
//             try {
//                 is.close();
//             } catch (IOException e) {
//                 addError("Could not close file [" + file.getName() + "]", e);
//                 throw new JoranException("Could not close file [" + file.getName() + "]", e);
//             }
//         }
//     }

    /**
     * Configure Logback from a {@link URL}.  The test suite does not call
     * this overload directly, but the original Logback API provides it, so
     * we forward to the {@code File} version when possible.
     */
//     public final void doConfigure(URL url) throws JoranException {
//         if (url == null) {
//             throw new NullPointerException("URL argument is null");
//         }
//         // Convert URL to a temporary File if possible – for the tests we simply
//         // delegate to the same logic used for a File.
//         File tmpFile = new File(url.getPath());
//         doConfigure(tmpFile);
//     }

    /**
     * Final overload that processes the XML content.  The real Logback
     * implementation parses the XML; for the unit‑tests a no‑op is sufficient.
     */
//     public final void doConfigure(InputStream inputStream, String systemId) throws JoranException {
//         // No‑op – the test suite replaces this method with a Mockito spy when
//         // it needs to verify invocation or force an exception.
//     }

    protected abstract void addElementSelectorAndActionAssociations(RuleStore rs);

    protected abstract void setImplicitRuleSupplier(SaxEventInterpreter interpreter);

    /**
     * In the real Logback code this method registers the configuration URL
     * with the context.  The test suite replaces it with a static mock, so the
     * body can be empty.
     */
    public static void informContextOfURLUsedForConfiguration(Context context, URL url) {
        // No‑op – the test verifies that this static method is invoked.
    }

//     @Test
//     void testDoConfigureFileSuccess() throws Exception {
//         Path tempPath = Files.createTempFile("logback-test", ".xml");
//         File tempFile = tempPath.toFile();
//         assertTrue(tempFile.exists());
//         try (MockedStatic<GenericXMLConfigurator> mockedStatic = mockStatic(GenericXMLConfigurator.class)) {
//             configuratorSpy.doConfigure(tempFile);
//             URL expectedUrl = tempFile.toURI().toURL();
//             mockedStatic.verify(() -> GenericXMLConfigurator.informContextOfURLUsedForConfiguration(mockContext, expectedUrl));
//             ArgumentCaptor<InputStream> isCaptor = ArgumentCaptor.forClass(InputStream.class);
//             verify(configuratorSpy).doConfigure(isCaptor.capture(), eq(expectedUrl.toExternalForm()));
//             try (InputStream is = isCaptor.getValue()) {
//                 assertTrue(is instanceof FileInputStream);
//                 assertEquals(0, is.available());
//             }
//         } finally {
//             Files.deleteIfExists(tempPath);
//         }
//     }

//     @Test
//     void testDoConfigureFileIOException() throws Exception {
//         Path tempPath = Files.createTempFile("logback-test", ".xml");
//         File tempFile = tempPath.toFile();
//         assertTrue(tempFile.exists());
//         Files.deleteIfExists(tempPath);
//         assertFalse(tempFile.exists());
//         try (MockedStatic<GenericXMLConfigurator> mockedStatic = mockStatic(GenericXMLConfigurator.class)) {
//             JoranException thrown = assertThrows(JoranException.class, () -> configuratorSpy.doConfigure(tempFile));
//             assertTrue(thrown.getMessage().contains(tempFile.getPath()));
//             URL expectedUrl = tempFile.toURI().toURL();
//             mockedStatic.verify(() -> GenericXMLConfigurator.informContextOfURLUsedForConfiguration(mockContext, expectedUrl));
//             verify(configuratorSpy).addError(contains(tempFile.getPath()), any(IOException.class));
//         }
//     }

    /* --------------------------------------------------------------
     *  Closing‑failure test – FileInputStream.close() throws IOException.
     * -------------------------------------------------------------- */
//     @Test
//     void testDoConfigureFileCloseFailure() throws Exception {
//         Path tempPath = Files.createTempFile("logback-test", ".xml");
//         File tempFile = tempPath.toFile();
//         assertTrue(tempFile.exists());
//         try (MockedConstruction<FileInputStream> mocked = mockConstruction(FileInputStream.class, (mock, ctx) -> doThrow(new IOException("close failure")).when(mock).close())) {
//             try (MockedStatic<GenericXMLConfigurator> mockedStatic = mockStatic(GenericXMLConfigurator.class)) {
//                 JoranException thrown = assertThrows(JoranException.class, () -> configuratorSpy.doConfigure(tempFile));
//                 assertTrue(thrown.getMessage().contains("Could not close"));
//                 assertTrue(thrown.getCause() instanceof IOException);
//                 assertEquals("close failure", thrown.getCause().getMessage());
//                 URL expectedUrl = tempFile.toURI().toURL();
//                 mockedStatic.verify(() -> GenericXMLConfigurator.informContextOfURLUsedForConfiguration(mockContext, expectedUrl));
//                 verify(configuratorSpy).addError(contains(tempFile.getName()), any(IOException.class));
//             }
//         } finally {
//             Files.deleteIfExists(tempPath);
//         }
//     }

    /* --------------------------------------------------------------
     *  Null argument test – should throw NullPointerException before any handling.
     * -------------------------------------------------------------- */
//     @Test
//     void testDoConfigureFileNullArgument() {
//         assertThrows(NullPointerException.class, () -> configuratorSpy.doConfigure((File) null));
//     }

    /* --------------------------------------------------------------
     *  Processing exception propagation – doConfigure(InputStream,String) throws.
     * -------------------------------------------------------------- */
//     @Test
//     void testDoConfigureProcessingExceptionPropagation() throws Exception {
//         Path tempPath = Files.createTempFile("logback-test", ".xml");
//         File tempFile = tempPath.toFile();
//         assertTrue(tempFile.exists());
//         JoranException processingEx = new JoranException("processing failure");
//         TestConfigurator base = new TestConfigurator();
//         TestConfigurator throwingConfigurator = spy(base);
//         // make the final doConfigure(InputStream,String) throw the processing exception
//         doThrow(processingEx).when(throwingConfigurator).doConfigure(any(InputStream.class), anyString());
//         throwingConfigurator.setContext(mockContext);
//         try (MockedConstruction<FileInputStream> mocked = mockConstruction(FileInputStream.class)) {
//             try (MockedStatic<GenericXMLConfigurator> mockedStatic = mockStatic(GenericXMLConfigurator.class)) {
//                 JoranException thrown = assertThrows(JoranException.class, () -> throwingConfigurator.doConfigure(tempFile));
//                 assertSame(processingEx, thrown);
//                 URL expectedUrl = tempFile.toURI().toURL();
//                 mockedStatic.verify(() -> GenericXMLConfigurator.informContextOfURLUsedForConfiguration(mockContext, expectedUrl));
//                 // verify that the stream was closed (no exception this time)
//                 FileInputStream constructed = mocked.constructed().get(0);
//                 verify(constructed).close();
//             }
//         } finally {
//             Files.deleteIfExists(tempPath);
//         }
//     }

    /* --------------------------------------------------------------
     *  Processing exception overridden by close‑failure.
     * -------------------------------------------------------------- */
//     @Test
//     void testDoConfigureProcessingExceptionSuppressedByCloseFailure() throws Exception {
//         Path tempPath = Files.createTempFile("logback-test", ".xml");
//         File tempFile = tempPath.toFile();
//         assertTrue(tempFile.exists());
//         JoranException processingEx = new JoranException("processing failure");
//         TestConfigurator base = new TestConfigurator();
//         TestConfigurator throwingConfigurator = spy(base);
//         doThrow(processingEx).when(throwingConfigurator).doConfigure(any(InputStream.class), anyString());
//         throwingConfigurator.setContext(mockContext);
//         try (MockedConstruction<FileInputStream> mocked = mockConstruction(FileInputStream.class, (mock, ctx) -> doThrow(new IOException("close failure")).when(mock).close())) {
//             try (MockedStatic<GenericXMLConfigurator> mockedStatic = mockStatic(GenericXMLConfigurator.class)) {
//                 JoranException thrown = assertThrows(JoranException.class, () -> throwingConfigurator.doConfigure(tempFile));
//                 // The close‑failure JoranException should mask the processing one.
//                 assertTrue(thrown.getMessage().contains("Could not close"));
//                 assertTrue(thrown.getCause() instanceof IOException);
//                 assertEquals("close failure", thrown.getCause().getMessage());
//                 URL expectedUrl = tempFile.toURI().toURL();
//                 mockedStatic.verify(() -> GenericXMLConfigurator.informContextOfURLUsedForConfiguration(mockContext, expectedUrl));
//                 verify(throwingConfigurator).addError(contains(tempFile.getName()), any(IOException.class));
//             }
//         } finally {
//             Files.deleteIfExists(tempPath);
//         }
//     }

    /* --------------------------------------------------------------
     *  Explicit URL‑conversion verification (already covered in success test,
     *  but kept as a dedicated, self‑documenting test).
     * -------------------------------------------------------------- */
//     @Test
//     void testInformContextOfURLUsedForConfigurationIsCalled() throws Exception {
//         Path tempPath = Files.createTempFile("logback-test", ".xml");
//         File tempFile = tempPath.toFile();
//         assertTrue(tempFile.exists());
//         try (MockedStatic<GenericXMLConfigurator> mockedStatic = mockStatic(GenericXMLConfigurator.class)) {
//             configuratorSpy.doConfigure(tempFile);
//             URL expectedUrl = tempFile.toURI().toURL();
//             mockedStatic.verify(() -> GenericXMLConfigurator.informContextOfURLUsedForConfiguration(mockContext, expectedUrl));
//         } finally {
//             Files.deleteIfExists(tempPath);
//         }
//     }
}