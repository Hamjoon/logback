package ch.qos.logback.core.encoder;

import ch.qos.logback.core.Layout;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import java.lang.reflect.Field;
import java.nio.charset.Charset;
import ch.qos.logback.core.spi.ContextAware;

@ExtendWith(MockitoExtension.class)
class LayoutWrappingEncoder_setLayout_Test {

    private LayoutWrappingEncoder<String> encoder;

    @Mock
    private Layout<String> mockLayout1;

    @Mock
    private Layout<String> mockLayout2;

    @Mock
    private ContextAware mockParent;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh encoder instance before each test
        encoder = new LayoutWrappingEncoder<>();
    }

    @AfterEach
    void teardownAfterEach() {
        // Ensure the encoder is stopped after each test to avoid side‑effects
        if (encoder != null && encoder.isStarted()) {
            encoder.stop();
        }
    }

    @Test
    void setLayout_assignsLayout_correctly() {
        // given: a mock layout (mockLayout1) – already provided by @Mock
        // when:
        encoder.setLayout(mockLayout1);
        // then:
        assertSame(mockLayout1, encoder.getLayout(), "The layout set via setLayout should be returned by getLayout");
    }

    @Test
    void setLayout_overwritesPreviousLayout() {
        // given:
        encoder.setLayout(mockLayout1);
        assertSame(mockLayout1, encoder.getLayout(), "Initial layout should be mockLayout1");
        // when:
        encoder.setLayout(mockLayout2);
        // then:
        assertSame(mockLayout2, encoder.getLayout(), "Calling setLayout a second time should replace the previous layout");
    }

    /**
     * Verify that passing {@code null} to {@code setLayout} clears the previously
     * stored layout without throwing an exception.
     */
    @Test
    void setLayout_nullClearsLayout() {
        // given: a layout is already set
        encoder.setLayout(mockLayout1);
        assertNotNull(encoder.getLayout(), "Pre‑condition: layout should be non‑null");
        // when: we set a null layout
        encoder.setLayout(null);
        // then: the getter must return null
        assertNull(encoder.getLayout(), "Calling setLayout(null) should clear the layout reference");
    }

    /**
     * Ensure that {@code setLayout} can be invoked after the encoder has been
     * started and that the internal reference is updated accordingly.
     */
    @Test
    void setLayout_afterStart_updatesLayout() {
        // given: encoder is started with an initial layout
        Layout<String> initialLayout = mock(Layout.class);
        encoder.setLayout(initialLayout);
        encoder.start();
        assertTrue(encoder.isStarted(), "Encoder should be started");
        assertSame(initialLayout, encoder.getLayout(), "Layout before start must be the one we set");
        // when: we replace the layout after start
        Layout<String> newLayout = mock(Layout.class);
        encoder.setLayout(newLayout);
        // then: getter returns the new layout
        assertSame(newLayout, encoder.getLayout(), "Layout set after start should replace the previous one");
    }

    /**
     * Confirm that setting the same {@link Layout} instance multiple times does
     * not create a new reference; the getter continues to return the original
     * instance.
     */
    @Test
    void setLayout_sameInstance_noChange() {
        // given: a mock layout instance
        Layout<String> layout = mock(Layout.class);
        encoder.setLayout(layout);
        assertSame(layout, encoder.getLayout(), "First setLayout should store the layout");
        // when: we call setLayout again with the *same* instance
        encoder.setLayout(layout);
        // then: the reference is unchanged
        assertSame(layout, encoder.getLayout(), "Setting the same layout again must not change the stored reference");
    }

    /**
     * Validate that calling {@code setLayout} does not affect the
     * {@code immediateFlush} flag that may have been configured beforehand.
     * The flag is a private field in the superclass, so we access it via reflection.
     */
    @Test
    void setLayout_doesNotAffectImmediateFlush() throws Exception {
        // given: immediateFlush is set to true
        encoder.setImmediateFlush(true);
        // sanity check via reflection
        Field immediateFlushField = LayoutWrappingEncoder.class.getDeclaredField("immediateFlush");
        immediateFlushField.setAccessible(true);
        assertEquals(Boolean.TRUE, immediateFlushField.get(encoder), "Pre‑condition: immediateFlush should be true");
        // when: we set a layout
        Layout<String> layout = mock(Layout.class);
        encoder.setLayout(layout);
        // then: the immediateFlush flag must remain true
        assertEquals(Boolean.TRUE, immediateFlushField.get(encoder), "setLayout must not modify the immediateFlush flag");
    }

    /**
     * Check that {@code setLayout} does not interfere with the {@code parent}
     * {@link ContextAware} reference previously set on the encoder.
     * The {@code parent} field is package‑private, therefore we use reflection.
     */
    @Test
    void setLayout_doesNotAffectParent() throws Exception {
        // given: a parent ContextAware is set
        encoder.setParent(mockParent);
        Field parentField = LayoutWrappingEncoder.class.getDeclaredField("parent");
        parentField.setAccessible(true);
        assertSame(mockParent, parentField.get(encoder), "Pre‑condition: parent should be the mock we set");
        // when: we set a layout
        Layout<String> layout = mock(Layout.class);
        encoder.setLayout(layout);
        // then: the parent reference must stay unchanged
        assertSame(mockParent, parentField.get(encoder), "setLayout must not modify the parent ContextAware reference");
    }
}