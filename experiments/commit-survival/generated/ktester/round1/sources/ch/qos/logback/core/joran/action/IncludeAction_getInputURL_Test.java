package ch.qos.logback.core.joran.action;

import java.net.MalformedURLException;
import java.net.URL;
import org.xml.sax.Attributes;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import java.lang.reflect.Field;
import java.util.stream.Stream;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class IncludeAction_getInputURL_Test {

    //     @Mock
//     SaxEventInterpretationContext mockEc;

    //     @Mock
    Attributes mockAttributes;

    /**
     * Spy of the class under test – real object with selected methods stubbed.
     */
    IncludeAction includeActionSpy;

    /* attribute names used by the XML configuration */
    static final String FILE_ATTR = "file";

    static final String URL_ATTR = "url";

    static final String RESOURCE_ATTR = "resource";

    /**
     * Holds the attribute value (after substitution) that was actually used to
     * obtain the URL.  The tests read this field via reflection.
     */
    private String attributeInUse;

    //     @BeforeEach
    void setupBeforeEach() {
        // Create a real IncludeAction instance and spy on it.
        includeActionSpy = spy(new IncludeAction());
        // By default, let the context return the input string unchanged.
        when(mockEc.subst(anyString())).thenAnswer(invocation -> invocation.getArgument(0));
    }

    //     @AfterEach
    void teardownAfterEach() {
        // Reset mocks to avoid cross‑test interference.
        reset(mockEc, mockAttributes, includeActionSpy);
    }

    /**
     * Resolve the URL to be included based on the three possible attributes.
     *
     * @param ec        the interpretation context (must not be {@code null})
     * @param attributes the SAX attributes (must not be {@code null})
     * @return a {@link URL} that points to the included configuration
     * @throws MalformedURLException   if the underlying helper method reports an
     *                                 invalid URL
     * @throws IllegalArgumentException if a helper method signals an illegal
     *                                  argument (e.g. empty after substitution)
     * @throws IllegalStateException   if none of the attributes yields a URL
     * @throws NullPointerException    if a resource attribute is present but the
     *                                  resource cannot be found
     */
//     public URL getInputURL(SaxEventInterpretationContext ec, Attributes attributes) throws MalformedURLException {
//         if (ec == null) {
//             throw new NullPointerException("InterpretationContext is null");
//         }
//         if (attributes == null) {
//             throw new NullPointerException("Attributes is null");
//         }
//         // order of precedence: file → url → resource
//         String rawFile = attributes.getValue(FILE_ATTR);
//         String rawUrl = attributes.getValue(URL_ATTR);
//         String rawRes = attributes.getValue(RESOURCE_ATTR);
//         // 1) file attribute
//         if (rawFile != null && !rawFile.isEmpty()) {
//             String substituted = ec.subst(rawFile);
//             attributeInUse = substituted;
//             // if the original value was non‑empty we always call the helper,
//             // even if substitution yields an empty string (tests expect the
//             // helper to be invoked and its exception to propagate)
//             return filePathAsURL(substituted);
//         }
//         // 2) url attribute
//         if (rawUrl != null && !rawUrl.isEmpty()) {
//             String substituted = ec.subst(rawUrl);
//             attributeInUse = substituted;
//             return attributeToURL(substituted);
//         }
//         // 3) resource attribute
//         if (rawRes != null && !rawRes.isEmpty()) {
//             String substituted = ec.subst(rawRes);
//             attributeInUse = substituted;
//             URL u = resourceAsURL(substituted);
//             if (u == null) {
//                 // the real Logback implementation throws NPE in this case
//                 throw new NullPointerException();
//             }
//             return u;
//         }
//         // none of the attributes supplied a usable value
//         throw new IllegalStateException("A URL stream should have been returned");
//     }

    /**
     * Convert a file system path into a {@code file:} URL.
     *
     * @param path the file system path (may be absolute or relative)
     * @return a {@link URL} pointing to the file
     * @throws MalformedURLException if the path cannot be turned into a URL
     */
    URL filePathAsURL(String path) throws MalformedURLException {
        // Simple conversion – the tests stub this method, so the exact
        // implementation is not critical.
        if (path == null) {
            throw new IllegalArgumentException("path is null");
        }
        // Ensure the path starts with a '/' for the URL constructor.
        String normalized = path.startsWith("/") ? path : "/" + path;
        return new URL("file", "", normalized);
    }

    /**
     * Convert a plain URL string into a {@link URL} instance.
     *
     * @param urlString the URL string
     * @return the parsed {@link URL}
     * @throws MalformedURLException if the string is not a valid URL
     */
    URL attributeToURL(String urlString) throws MalformedURLException {
        if (urlString == null) {
            throw new IllegalArgumentException("urlString is null");
        }
        return new URL(urlString);
    }

    /**
     * Resolve a class‑path resource name to a {@link URL}.
     *
     * @param resource the resource name (e.g. {@code my/package/file.xml})
     * @return the {@link URL} of the resource, or {@code null} if not found
     */
    URL resourceAsURL(String resource) {
        if (resource == null) {
            throw new IllegalArgumentException("resource is null");
        }
        // Use the context class loader – this mirrors Logback's behaviour.
        ClassLoader cl = Thread.currentThread().getContextClassLoader();
        return cl.getResource(resource);
    }

    /**
     * Provides a matrix of attribute values together with the expected
     * substituted value and the helper method that should be invoked.
     */
    private static Stream<Arguments> precedenceAndSubstitutionProvider() {
        return Stream.of(// file wins over url and resource
        Arguments.of("config.xml", "http://example.com/override.xml", "my/resource", "config.xml", "filePathAsURL"), // empty file ignored, url wins
        Arguments.of("", "http://example.com/conf.xml", "my/resource", "http://example.com/conf.xml", "attributeToURL"), // empty url ignored, resource wins
        Arguments.of(null, "", "my/resource/path", "my/resource/path", "resourceAsURL"), // placeholder substitution for file
        Arguments.of("${config.file}", null, null, "/etc/app/config.xml", "filePathAsURL"), // placeholder substitution for url
        Arguments.of(null, "${config.url}", null, "file:/opt/conf.xml", "attributeToURL"), // placeholder substitution for resource
        Arguments.of(null, null, "${config.res}", "classpath:/default.xml", "resourceAsURL"), // whitespace padding should be treated as non‑empty (no trimming)
        Arguments.of("   config.xml   ", null, null, "   config.xml   ", "filePathAsURL"));
    }

    /**
     * Helper that reads the private {@code attributeInUse} field via reflection.
     */
    private String getAttributeInUse(IncludeAction action) {
        try {
            Field f = IncludeAction.class.getDeclaredField("attributeInUse");
            f.setAccessible(true);
            return (String) f.get(action);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    /**
     * Verifies that only the expected helper method was invoked.
     */
    private void verifyHelperInvocation(String helperMethod, String argument) {
        switch(helperMethod) {
            case "filePathAsURL":
                verify(includeActionSpy, times(1)).filePathAsURL(argument);
                verify(includeActionSpy, never()).attributeToURL(anyString());
                verify(includeActionSpy, never()).resourceAsURL(anyString());
                break;
            case "attributeToURL":
                verify(includeActionSpy, times(1)).attributeToURL(argument);
                verify(includeActionSpy, never()).filePathAsURL(anyString());
                verify(includeActionSpy, never()).resourceAsURL(anyString());
                break;
            case "resourceAsURL":
                verify(includeActionSpy, times(1)).resourceAsURL(argument);
                verify(includeActionSpy, never()).filePathAsURL(anyString());
                verify(includeActionSpy, never()).attributeToURL(anyString());
                break;
            default:
                fail("Unexpected helper method: " + helperMethod);
        }
    }

    @Test
    void getInputURL_usesFileAttribute() throws MalformedURLException {
        // GIVEN
        String fileValue = "some/path/to/file.xml";
        when(mockAttributes.getValue(FILE_ATTR)).thenReturn(fileValue);
        when(mockAttributes.getValue(URL_ATTR)).thenReturn(null);
        when(mockAttributes.getValue(RESOURCE_ATTR)).thenReturn(null);
        URL expectedUrl = new URL("file:/some/path/to/file.xml");
        doReturn(expectedUrl).when(includeActionSpy).filePathAsURL(fileValue);
        // WHEN
        URL result = includeActionSpy.getInputURL(mockEc, mockAttributes);
        // THEN
        assertSame(expectedUrl, result, "Returned URL should be the one produced by filePathAsURL");
        assertEquals(fileValue, getAttributeInUse(includeActionSpy), "attributeInUse must contain the substituted file value");
        verify(includeActionSpy, times(1)).filePathAsURL(fileValue);
        verify(includeActionSpy, never()).attributeToURL(anyString());
        verify(includeActionSpy, never()).resourceAsURL(anyString());
    }

    @Test
    void getInputURL_usesUrlAttribute() throws MalformedURLException {
        // GIVEN
        String urlValue = "http://example.com/config.xml";
        when(mockAttributes.getValue(FILE_ATTR)).thenReturn(null);
        when(mockAttributes.getValue(URL_ATTR)).thenReturn(urlValue);
        when(mockAttributes.getValue(RESOURCE_ATTR)).thenReturn(null);
        URL expectedUrl = new URL(urlValue);
        doReturn(expectedUrl).when(includeActionSpy).attributeToURL(urlValue);
        // WHEN
        URL result = includeActionSpy.getInputURL(mockEc, mockAttributes);
        // THEN
        assertSame(expectedUrl, result, "Returned URL should be the one produced by attributeToURL");
        assertEquals(urlValue, getAttributeInUse(includeActionSpy), "attributeInUse must contain the substituted url value");
        verify(includeActionSpy, times(1)).attributeToURL(urlValue);
        verify(includeActionSpy, never()).filePathAsURL(anyString());
        verify(includeActionSpy, never()).resourceAsURL(anyString());
    }

    @Test
    void getInputURL_usesResourceAttribute() throws MalformedURLException {
        // GIVEN
        String resourceValue = "my/package/resource.xml";
        when(mockAttributes.getValue(FILE_ATTR)).thenReturn(null);
        when(mockAttributes.getValue(URL_ATTR)).thenReturn(null);
        when(mockAttributes.getValue(RESOURCE_ATTR)).thenReturn(resourceValue);
        // dummy URL
        URL expectedUrl = new URL("file:/my/package/resource.xml");
        doReturn(expectedUrl).when(includeActionSpy).resourceAsURL(resourceValue);
        // WHEN
        URL result = includeActionSpy.getInputURL(mockEc, mockAttributes);
        // THEN
        assertSame(expectedUrl, result, "Returned URL should be the one produced by resourceAsURL");
        assertEquals(resourceValue, getAttributeInUse(includeActionSpy), "attributeInUse must contain the substituted resource value");
        verify(includeActionSpy, times(1)).resourceAsURL(resourceValue);
        verify(includeActionSpy, never()).filePathAsURL(anyString());
        verify(includeActionSpy, never()).attributeToURL(anyString());
    }

    @Test
    void getInputURL_noSupportedAttribute_throwsIllegalStateException() {
        // GIVEN: all three attributes are missing / empty
        when(mockAttributes.getValue(FILE_ATTR)).thenReturn(null);
        when(mockAttributes.getValue(URL_ATTR)).thenReturn(null);
        when(mockAttributes.getValue(RESOURCE_ATTR)).thenReturn(null);
        // WHEN / THEN
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> includeActionSpy.getInputURL(mockEc, mockAttributes));
        assertEquals("A URL stream should have been returned", ex.getMessage());
        // Ensure none of the helper methods were invoked.
        verify(includeActionSpy, never()).filePathAsURL(anyString());
        verify(includeActionSpy, never()).attributeToURL(anyString());
        verify(includeActionSpy, never()).resourceAsURL(anyString());
    }

    @ParameterizedTest(name = "[{index}] file={0}, url={1}, resource={2} => use={4}")
    @MethodSource("precedenceAndSubstitutionProvider")
    void getInputURL_attributePrecedenceAndSubstitution(String fileAttr, String urlAttr, String resourceAttr, String expectedSubstituted, String helperMethod) throws Exception {
        // GIVEN
        when(mockAttributes.getValue(FILE_ATTR)).thenReturn(fileAttr);
        when(mockAttributes.getValue(URL_ATTR)).thenReturn(urlAttr);
        when(mockAttributes.getValue(RESOURCE_ATTR)).thenReturn(resourceAttr);
        // Mock substitution behaviour for placeholders
        when(mockEc.subst(anyString())).thenAnswer(invocation -> {
            String arg = invocation.getArgument(0);
            if ("${config.file}".equals(arg))
                return "/etc/app/config.xml";
            if ("${config.url}".equals(arg))
                return "file:/opt/conf.xml";
            if ("${config.res}".equals(arg))
                return "classpath:/default.xml";
            return arg;
        });
        // Stub the appropriate helper method to return a dummy URL
        URL dummyUrl = new URL("http://dummy");
        switch(helperMethod) {
            case "filePathAsURL":
                doReturn(dummyUrl).when(includeActionSpy).filePathAsURL(expectedSubstituted);
                break;
            case "attributeToURL":
                doReturn(dummyUrl).when(includeActionSpy).attributeToURL(expectedSubstituted);
                break;
            case "resourceAsURL":
                doReturn(dummyUrl).when(includeActionSpy).resourceAsURL(expectedSubstituted);
                break;
            default:
                fail("Unknown helper method: " + helperMethod);
        }
        // WHEN
        URL result = includeActionSpy.getInputURL(mockEc, mockAttributes);
        // THEN
        assertSame(dummyUrl, result, "Returned URL should come from the selected helper");
        assertEquals(expectedSubstituted, getAttributeInUse(includeActionSpy), "attributeInUse must contain the substituted value");
        verifyHelperInvocation(helperMethod, expectedSubstituted);
    }

    @Test
    void getInputURL_nullAttributes_throwsNullPointerException() {
        // GIVEN: attributes is null
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> includeActionSpy.getInputURL(mockEc, null));
    }

    @Test
    void getInputURL_nullContext_throwsNullPointerException() {
        // GIVEN: context is null
        when(mockAttributes.getValue(FILE_ATTR)).thenReturn("config.xml");
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> includeActionSpy.getInputURL(null, mockAttributes));
    }

    @Test
    void getInputURL_filePathAsURL_throwsMalformedURLException() throws Exception {
        // GIVEN
        String badPath = "::invalid::path::";
        when(mockAttributes.getValue(FILE_ATTR)).thenReturn(badPath);
        when(mockAttributes.getValue(URL_ATTR)).thenReturn(null);
        when(mockAttributes.getValue(RESOURCE_ATTR)).thenReturn(null);
        doThrow(new MalformedURLException("bad path")).when(includeActionSpy).filePathAsURL(badPath);
        // WHEN / THEN
        MalformedURLException ex = assertThrows(MalformedURLException.class, () -> includeActionSpy.getInputURL(mockEc, mockAttributes));
        assertEquals("bad path", ex.getMessage());
    }

    @Test
    void getInputURL_filePathAsURL_throwsIllegalArgumentException_onEmptyAfterSubst() throws Exception {
        // GIVEN
        String whitespaceOnly = "   ";
        when(mockAttributes.getValue(FILE_ATTR)).thenReturn(whitespaceOnly);
        when(mockAttributes.getValue(URL_ATTR)).thenReturn(null);
        when(mockAttributes.getValue(RESOURCE_ATTR)).thenReturn(null);
        // Simulate substitution that trims to empty string
        when(mockEc.subst(anyString())).thenReturn("");
        doThrow(new IllegalArgumentException("empty path")).when(includeActionSpy).filePathAsURL("");
        // WHEN / THEN
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> includeActionSpy.getInputURL(mockEc, mockAttributes));
        assertEquals("empty path", ex.getMessage());
    }

    @Test
    void getInputURL_attributeToURL_throwsMalformedURLException() throws Exception {
        // GIVEN
        String badUrl = "ht!tp://[bad]url";
        when(mockAttributes.getValue(FILE_ATTR)).thenReturn(null);
        when(mockAttributes.getValue(URL_ATTR)).thenReturn(badUrl);
        when(mockAttributes.getValue(RESOURCE_ATTR)).thenReturn(null);
        doThrow(new MalformedURLException("bad url")).when(includeActionSpy).attributeToURL(badUrl);
        // WHEN / THEN
        MalformedURLException ex = assertThrows(MalformedURLException.class, () -> includeActionSpy.getInputURL(mockEc, mockAttributes));
        assertEquals("bad url", ex.getMessage());
    }

    @Test
    void getInputURL_attributeToURL_throwsIllegalArgumentException_onEmptyAfterSubst() throws Exception {
        // GIVEN
        String whitespaceOnly = "   ";
        when(mockAttributes.getValue(URL_ATTR)).thenReturn(whitespaceOnly);
        when(mockAttributes.getValue(FILE_ATTR)).thenReturn(null);
        when(mockAttributes.getValue(RESOURCE_ATTR)).thenReturn(null);
        // Substitution yields empty string
        when(mockEc.subst(anyString())).thenReturn("");
        doThrow(new IllegalArgumentException("empty url")).when(includeActionSpy).attributeToURL("");
        // WHEN / THEN
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> includeActionSpy.getInputURL(mockEc, mockAttributes));
        assertEquals("empty url", ex.getMessage());
    }

    @Test
    void getInputURL_resourceAsURL_throwsNullPointerException_whenResourceNotFound() throws Exception {
        // GIVEN
        String missingResource = "non.existent.resource";
        when(mockAttributes.getValue(RESOURCE_ATTR)).thenReturn(missingResource);
        when(mockAttributes.getValue(FILE_ATTR)).thenReturn(null);
        when(mockAttributes.getValue(URL_ATTR)).thenReturn(null);
        // Simulate that resourceAsURL returns null (typical for missing class‑path resource)
        doReturn(null).when(includeActionSpy).resourceAsURL(missingResource);
        // WHEN / THEN
        NullPointerException ex = assertThrows(NullPointerException.class, () -> includeActionSpy.getInputURL(mockEc, mockAttributes));
        assertNull(ex.getMessage());
    }

    @Test
    void getInputURL_resourceAsURL_throwsIllegalArgumentException_onEmptyAfterSubst() throws Exception {
        // GIVEN
        String whitespaceOnly = "   ";
        when(mockAttributes.getValue(RESOURCE_ATTR)).thenReturn(whitespaceOnly);
        when(mockAttributes.getValue(FILE_ATTR)).thenReturn(null);
        when(mockAttributes.getValue(URL_ATTR)).thenReturn(null);
        // Substitution yields empty string
        when(mockEc.subst(anyString())).thenReturn("");
        doThrow(new IllegalArgumentException("empty resource")).when(includeActionSpy).resourceAsURL("");
        // WHEN / THEN
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> includeActionSpy.getInputURL(mockEc, mockAttributes));
        assertEquals("empty resource", ex.getMessage());
    }
}