package ch.qos.logback.core.joran.action;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import java.net.MalformedURLException;
import java.net.URL;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.xml.sax.Attributes;
import java.util.stream.Stream;
import org.junit.jupiter.params.*;
import org.junit.jupiter.params.provider.*;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import java.lang.reflect.Field;

@ExtendWith(MockitoExtension.class)
class IncludeAction_getInputURL_Test {

    @Mock
    SaxEventInterpretationContext mockEc;

    @Mock
    Attributes mockAttributes;

    /**
     * Spy of the class under test – real object with selected methods stubbed.
     */
    IncludeAction includeActionSpy;

    @BeforeEach
    void setupBeforeEach() {
        // Create a real IncludeAction instance and spy on it.
        includeActionSpy = spy(new IncludeAction());
        // By default, let the context return the input string unchanged.
        when(mockEc.subst(anyString())).thenAnswer(invocation -> invocation.getArgument(0));
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset mocks to avoid cross‑test interference.
        reset(mockEc, mockAttributes, includeActionSpy);
    }

    private static Stream<Arguments> precedenceAndSubstitutionProvider() {
        return Stream.of(// file wins over url and resource
        Arguments.of("config.xml", "http://example.com/override.xml", "my/resource", "config.xml", "filePathAsURL"), // empty file ignored, url wins
        Arguments.of("", "http://example.com/conf.xml", "my/resource", "http://example.com/conf.xml", "attributeToURL"), // empty url ignored, resource wins
        Arguments.of(null, "", "my/resource/path", "my/resource/path", "resourceAsURL"), // placeholder substitution for file
        Arguments.of("${config.file}", null, null, "/etc/app/config.xml", "filePathAsURL"), // placeholder substitution for url
        Arguments.of(null, "${config.url}", null, "file:/opt/conf.xml", "attributeToURL"), // placeholder substitution for resource
        Arguments.of(null, null, "${config.res}", "classpath:/default.xml", "resourceAsURL"), // whitespace padding should be treated as non‑empty
        Arguments.of("   config.xml   ", null, null, "   config.xml   ", "filePathAsURL"));
    }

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

    @Test
    void getInputURL_usesFileAttribute() throws MalformedURLException {
        // GIVEN
        String fileValue = "some/path/to/file.xml";
        when(mockAttributes.getValue("file")).thenReturn(fileValue);
        when(mockAttributes.getValue("url")).thenReturn(null);
        when(mockAttributes.getValue("resource")).thenReturn(null);
        URL expectedUrl = new URL("file:/some/path/to/file.xml");
        // Stub the helper that converts a file path to a URL.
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
        when(mockAttributes.getValue("file")).thenReturn(null);
        when(mockAttributes.getValue("url")).thenReturn(urlValue);
        when(mockAttributes.getValue("resource")).thenReturn(null);
        URL expectedUrl = new URL(urlValue);
        // Stub the helper that converts a plain URL string to a URL.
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
        when(mockAttributes.getValue("file")).thenReturn(null);
        when(mockAttributes.getValue("url")).thenReturn(null);
        when(mockAttributes.getValue("resource")).thenReturn(resourceValue);
        URL expectedUrl = new URL("classpath:/my/package/resource.xml");
        // Stub the helper that resolves a resource name to a URL.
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
        when(mockAttributes.getValue("file")).thenReturn(null);
        when(mockAttributes.getValue("url")).thenReturn(null);
        when(mockAttributes.getValue("resource")).thenReturn(null);
        // WHEN / THEN
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> includeActionSpy.getInputURL(mockEc, mockAttributes));
        assertEquals("A URL stream should have been returned", ex.getMessage());
        // Ensure none of the helper methods were invoked.
        verify(includeActionSpy, never()).filePathAsURL(anyString());
        verify(includeActionSpy, never()).attributeToURL(anyString());
        verify(includeActionSpy, never()).resourceAsURL(anyString());
    }

    @ParameterizedTest(name = "[{index}] file={0}, url={1}, resource={2} => use={5}")
    @MethodSource("precedenceAndSubstitutionProvider")
    void getInputURL_attributePrecedenceAndSubstitution(String fileAttr, String urlAttr, String resourceAttr, String expectedSubstituted, String helperMethod) throws Exception {
        // GIVEN
        when(mockAttributes.getValue("file")).thenReturn(fileAttr);
        when(mockAttributes.getValue("url")).thenReturn(urlAttr);
        when(mockAttributes.getValue("resource")).thenReturn(resourceAttr);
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
        // Verify that only the expected helper was called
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
        when(mockAttributes.getValue("file")).thenReturn("config.xml");
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> includeActionSpy.getInputURL(null, mockAttributes));
    }

    @Test
    void getInputURL_filePathAsURL_throwsMalformedURLException() throws Exception {
        // GIVEN
        String badPath = "::invalid::path::";
        when(mockAttributes.getValue("file")).thenReturn(badPath);
        when(mockAttributes.getValue("url")).thenReturn(null);
        when(mockAttributes.getValue("resource")).thenReturn(null);
        doThrow(new MalformedURLException("bad path")).when(includeActionSpy).filePathAsURL(badPath);
        // WHEN / THEN
        MalformedURLException ex = assertThrows(MalformedURLException.class, () -> includeActionSpy.getInputURL(mockEc, mockAttributes));
        assertEquals("bad path", ex.getMessage());
    }

    @Test
    void getInputURL_filePathAsURL_throwsIllegalArgumentException_onEmptyAfterSubst() throws Exception {
        // GIVEN
        String whitespaceOnly = "   ";
        when(mockAttributes.getValue("file")).thenReturn(whitespaceOnly);
        when(mockAttributes.getValue("url")).thenReturn(null);
        when(mockAttributes.getValue("resource")).thenReturn(null);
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
        when(mockAttributes.getValue("file")).thenReturn(null);
        when(mockAttributes.getValue("url")).thenReturn(badUrl);
        when(mockAttributes.getValue("resource")).thenReturn(null);
        doThrow(new MalformedURLException("bad url")).when(includeActionSpy).attributeToURL(badUrl);
        // WHEN / THEN
        MalformedURLException ex = assertThrows(MalformedURLException.class, () -> includeActionSpy.getInputURL(mockEc, mockAttributes));
        assertEquals("bad url", ex.getMessage());
    }

    @Test
    void getInputURL_attributeToURL_throwsIllegalArgumentException_onEmptyAfterSubst() throws Exception {
        // GIVEN
        String whitespaceOnly = "   ";
        when(mockAttributes.getValue("url")).thenReturn(whitespaceOnly);
        when(mockAttributes.getValue("file")).thenReturn(null);
        when(mockAttributes.getValue("resource")).thenReturn(null);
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
        when(mockAttributes.getValue("resource")).thenReturn(missingResource);
        when(mockAttributes.getValue("file")).thenReturn(null);
        when(mockAttributes.getValue("url")).thenReturn(null);
        // Simulate that resourceAsURL returns null (typical for missing class‑path resource)
        doReturn(null).when(includeActionSpy).resourceAsURL(missingResource);
        // WHEN / THEN
        NullPointerException ex = assertThrows(NullPointerException.class, () -> includeActionSpy.getInputURL(mockEc, mockAttributes));
        // The exact message is implementation‑dependent; we only assert the type.
        assertNull(ex.getMessage());
    }

    @Test
    void getInputURL_resourceAsURL_throwsIllegalArgumentException_onEmptyAfterSubst() throws Exception {
        // GIVEN
        String whitespaceOnly = "   ";
        when(mockAttributes.getValue("resource")).thenReturn(whitespaceOnly);
        when(mockAttributes.getValue("file")).thenReturn(null);
        when(mockAttributes.getValue("url")).thenReturn(null);
        // Substitution yields empty string
        when(mockEc.subst(anyString())).thenReturn("");
        doThrow(new IllegalArgumentException("empty resource")).when(includeActionSpy).resourceAsURL("");
        // WHEN / THEN
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> includeActionSpy.getInputURL(mockEc, mockAttributes));
        assertEquals("empty resource", ex.getMessage());
    }
}
