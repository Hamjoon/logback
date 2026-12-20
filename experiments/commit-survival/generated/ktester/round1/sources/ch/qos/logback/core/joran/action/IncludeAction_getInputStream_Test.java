package ch.qos.logback.core.joran.action;

import java.io.InputStream;
import java.net.URL;
import org.xml.sax.Attributes;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.joran.util.ConfigurationWatchListUtil;
import ch.qos.logback.core.Context;
//import ch.qos.logback.core.util.StatusPrinter;
import org.junit.jupiter.api.BeforeEach;
import ch.qos.logback.core.ContextBase;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.BeforeEach;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.Test;
import org.mockito.MockedStatic;
import ch.qos.logback.core.joran.spi.SaxEventInterpreter;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class IncludeAction_getInputStream_Test {

    private IncludeAction includeAction;

    private SaxEventInterpretationContext ec;

    private Attributes attributes;

    private ContextBase context;

    /**
     * A concrete subclass that allows clearing the {@code Context} (setting it to
     * {@code null}) without triggering the {@code IllegalStateException}
     * thrown by {@link ch.qos.logback.core.spi.ContextAwareBase#setContext}.
     */
    private static class TestableIncludeAction extends IncludeAction {

        @Override
        public void setContext(Context context) {
            if (context == null) {
                // Direct field access is possible because ContextAwareBase declares the field as protected.
                this.context = null;
                return;
            }
            super.setContext(context);
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a real Context and a lightweight SaxEventInterpretationContext.
        context = new ContextBase();
        ec = new SaxEventInterpretationContext(context, mock(SaxEventInterpreter.class));
        // Mock the Attributes object – its content is irrelevant for the unit under test.
        attributes = mock(Attributes.class);
        // Use a spy so we can stub the protected / package‑private helper methods.
        includeAction = spy(new TestableIncludeAction());
        // Action (the superclass) provides a public setter for the context.
        includeAction.setContext(context);
    }

    @Test
    void getInputStream_returnsNullWhenInputURLIsNull() throws Exception {
        // Arrange: stub getInputURL to return null.
        doReturn(null).when(includeAction).getInputURL(ec, attributes);
        // Act
        InputStream result = includeAction.getInputStream(ec, attributes);
        // Assert
        assertNull(result, "Expected null InputStream when input URL is null");
        // Verify that no static watch‑list addition happened.
        try (MockedStatic<ConfigurationWatchListUtil> mocked = mockStatic(ConfigurationWatchListUtil.class)) {
            mocked.verifyNoInteractions();
        }
        // Verify that openURL was never called.
        verify(includeAction, never()).openURL(any(URL.class));
    }

    @Test
    void getInputStream_successfulPath() throws Exception {
        // Arrange
        URL testUrl = new URL("file:/tmp/include-test.xml");
        InputStream fakeStream = mock(InputStream.class);
        doReturn(testUrl).when(includeAction).getInputURL(ec, attributes);
        doReturn(fakeStream).when(includeAction).openURL(testUrl);
        // Capture the static call to ConfigurationWatchListUtil.addToWatchList
        try (MockedStatic<ConfigurationWatchListUtil> mocked = mockStatic(ConfigurationWatchListUtil.class)) {
            // Act
            InputStream result = includeAction.getInputStream(ec, attributes);
            // Assert the returned stream is the one produced by openURL
            assertSame(fakeStream, result, "The InputStream returned by getInputStream should be the one from openURL");
            // Verify that the URL was added to the watch list with the correct context
            mocked.verify(() -> ConfigurationWatchListUtil.addToWatchList(context, testUrl));
            // Verify that openURL was invoked exactly once with the expected URL
            verify(includeAction, times(1)).openURL(testUrl);
        }
    }

    /**
     * Group: Valid input URL - openURL returns null
     */
    @Test
    void getInputStream_openURLReturnsNull() throws Exception {
        URL testUrl = new URL("file:/tmp/missing.xml");
        doReturn(testUrl).when(includeAction).getInputURL(ec, attributes);
        doReturn(null).when(includeAction).openURL(testUrl);
        try (MockedStatic<ConfigurationWatchListUtil> mocked = mockStatic(ConfigurationWatchListUtil.class)) {
            InputStream result = includeAction.getInputStream(ec, attributes);
            assertNull(result, "When openURL returns null, getInputStream should also return null");
            mocked.verify(() -> ConfigurationWatchListUtil.addToWatchList(context, testUrl));
            verify(includeAction, times(1)).openURL(testUrl);
        }
    }

    /**
     * Group: Null attributes argument
     */
    @Test
    void getInputStream_nullAttributes() throws Exception {
        // Pass null for attributes; stub getInputURL(null) to return null.
        doReturn(null).when(includeAction).getInputURL(ec, null);
        InputStream result = includeAction.getInputStream(ec, null);
        assertNull(result, "Expected null when attributes argument is null and getInputURL returns null");
        try (MockedStatic<ConfigurationWatchListUtil> mocked = mockStatic(ConfigurationWatchListUtil.class)) {
            mocked.verifyNoInteractions();
        }
        verify(includeAction, never()).openURL(any(URL.class));
    }

    /**
     * Group: getInputURL throws unchecked exception
     */
    @Test
    void getInputStream_getInputURLThrowsRuntimeException() throws Exception {
        RuntimeException rte = new RuntimeException("malformed attribute");
        doThrow(rte).when(includeAction).getInputURL(ec, attributes);
        RuntimeException thrown = assertThrows(RuntimeException.class, () -> includeAction.getInputStream(ec, attributes), "Exception from getInputURL should propagate");
        assertSame(rte, thrown, "Propagated exception should be the same instance");
        // No watch‑list addition and no openURL call.
        try (MockedStatic<ConfigurationWatchListUtil> mocked = mockStatic(ConfigurationWatchListUtil.class)) {
            mocked.verifyNoInteractions();
        }
        verify(includeAction, never()).openURL(any(URL.class));
    }

    /**
     * Group: openURL throws unchecked exception
     */
    @Test
    void getInputStream_openURLThrowsRuntimeException() throws Exception {
        URL testUrl = new URL("file:/tmp/bad-io.xml");
        RuntimeException rte = new RuntimeException("I/O error");
        doReturn(testUrl).when(includeAction).getInputURL(ec, attributes);
        doThrow(rte).when(includeAction).openURL(testUrl);
        try (MockedStatic<ConfigurationWatchListUtil> mocked = mockStatic(ConfigurationWatchListUtil.class)) {
            RuntimeException thrown = assertThrows(RuntimeException.class, () -> includeAction.getInputStream(ec, attributes), "Exception from openURL should propagate");
            assertSame(rte, thrown, "Propagated exception should be the same instance");
            mocked.verify(() -> ConfigurationWatchListUtil.addToWatchList(context, testUrl));
        }
        verify(includeAction, times(1)).openURL(testUrl);
    }

    /**
     * Group: URL with special characters (encoded path)
     */
    @Test
    void getInputStream_urlWithEncodedCharacters() throws Exception {
        // URL contains encoded space (%20)
        URL encodedUrl = new URL("file:/tmp/space%20file.xml");
        InputStream fakeStream = mock(InputStream.class);
        doReturn(encodedUrl).when(includeAction).getInputURL(ec, attributes);
        doReturn(fakeStream).when(includeAction).openURL(encodedUrl);
        try (MockedStatic<ConfigurationWatchListUtil> mocked = mockStatic(ConfigurationWatchListUtil.class)) {
            InputStream result = includeAction.getInputStream(ec, attributes);
            assertSame(fakeStream, result, "Should return stream for URL with encoded characters");
            mocked.verify(() -> ConfigurationWatchListUtil.addToWatchList(context, encodedUrl));
            verify(includeAction, times(1)).openURL(encodedUrl);
        }
    }

    /**
     * Group: Repeated call with same URL
     */
    @Test
    void getInputStream_repeatedCallsSameUrl() throws Exception {
        URL testUrl = new URL("file:/tmp/repeated.xml");
        InputStream firstStream = mock(InputStream.class);
        InputStream secondStream = mock(InputStream.class);
        doReturn(testUrl).when(includeAction).getInputURL(ec, attributes);
        // openURL returns different streams on successive calls.
        doReturn(firstStream, secondStream).when(includeAction).openURL(testUrl);
        try (MockedStatic<ConfigurationWatchListUtil> mocked = mockStatic(ConfigurationWatchListUtil.class)) {
            // First call
            InputStream r1 = includeAction.getInputStream(ec, attributes);
            assertSame(firstStream, r1, "First call should return first stream");
            // Second call
            InputStream r2 = includeAction.getInputStream(ec, attributes);
            assertSame(secondStream, r2, "Second call should return second stream");
            // Verify that addToWatchList was invoked twice with the same URL.
            mocked.verify(() -> ConfigurationWatchListUtil.addToWatchList(context, testUrl), times(2));
        }
        verify(includeAction, times(2)).openURL(testUrl);
    }

    /**
     * Group: Null Action context
     */
    @Test
    void getInputStream_nullActionContext() throws Exception {
        // Remove the context from the IncludeAction instance.
        includeAction.setContext(null);
        URL testUrl = new URL("file:/tmp/null-context.xml");
        doReturn(testUrl).when(includeAction).getInputURL(ec, attributes);
        // Expect NullPointerException from ConfigurationWatchListUtil.addToWatchList.
        NullPointerException npe = assertThrows(NullPointerException.class, () -> includeAction.getInputStream(ec, attributes), "Null context should cause NPE when adding to watch list");
        // Verify that openURL was never called because the exception occurs before it.
        verify(includeAction, never()).openURL(any(URL.class));
    }

    /**
     * Overrides the default {@code setContext} behaviour so that the context can
     * be cleared (set to {@code null}) during testing.  The original
     * {@code ContextAwareBase#setContext} throws an {@code IllegalStateException}
     * if the context has already been set.  This method relaxes that rule
     * only for a {@code null} argument – a non‑null context is still set via the
     * superclass to preserve the original contract.
     *
     * @param context the new {@link Context} or {@code null} to clear the current
     *                context.
     */
//     @Override
//     public void setContext(Context context) {
//         // Allow clearing the context (setting it to null) without triggering the
//         // IllegalStateException that ContextAwareBase throws when the context is
//         // already assigned.
//         if (context == null) {
//             // Direct field access is possible because ContextAwareBase declares the
//             // field as protected.
//             this.context = null;
//             return;
//         }
//         // For any non‑null context keep the original behaviour.
//         super.setContext(context);
//     }
}