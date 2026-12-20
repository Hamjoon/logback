package ch.qos.logback.core.encoder;

import ch.qos.logback.core.Layout;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class LayoutWrappingEncoder_setLayout_Test {

    private LayoutWrappingEncoder<String> encoder;

    @Mock
    private Layout<String> mockLayout;

    @Mock
    private Layout<String> // second mock layout for overwrite test
    mockLayout2;

    @Mock
    private Layout<String> // mock used to verify no interactions
    mockLayoutWithSideEffect;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance for each test to avoid state leakage
        encoder = new LayoutWrappingEncoder<>();
    }

    @AfterEach
    void teardownAfterEach() {
        // Ensure the encoder is stopped after each test to release any resources it may hold
        if (encoder != null && encoder.isStarted()) {
            encoder.stop();
        }
    }

    @Test
    void setLayout_assignsProvidedLayout() {
        // given – a mock Layout instance (already provided by @Mock)
        // when
        encoder.setLayout(mockLayout);
        // then
        assertSame(mockLayout, encoder.getLayout(), "The layout set via setLayout should be returned by getLayout");
    }

    @Test
    void setLayout_allowsNullLayout() {
        // given – encoder currently has no layout
        // when
        encoder.setLayout(null);
        // then
        assertNull(encoder.getLayout(), "Setting a null layout should result in getLayout returning null");
    }

    @Test
    void setLayout_twice_overwritesPreviousLayout() {
        // given – first layout is set
        encoder.setLayout(mockLayout);
        assertSame(mockLayout, encoder.getLayout(), "First layout should be stored correctly");
        // when – a second, different layout is set
        encoder.setLayout(mockLayout2);
        // then – the encoder must now reference the second layout
        assertSame(mockLayout2, encoder.getLayout(), "Second call to setLayout should overwrite the previous layout");
    }

    @Test
    void setLayout_doesNotInvokeLayoutMethods() {
        // given – a mock layout that we will monitor for any interaction
        // (Mockito creates a mock that records all method calls)
        // when – setLayout is called
        encoder.setLayout(mockLayoutWithSideEffect);
        // then – the layout reference is stored
        assertSame(mockLayoutWithSideEffect, encoder.getLayout(), "Layout should be stored even if it has potential side effects");
        // and – no method on the layout should have been invoked by setLayout
        verifyNoInteractions(mockLayoutWithSideEffect);
    }
}
