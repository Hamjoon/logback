package ch.qos.logback.core.model;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.function.Executable;
import java.io.*;
import java.util.List;

class Model_markAsSkipped_Test {

    private Model model;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh Model instance before each test.
        model = new Model();
    }

    @AfterEach
    void teardownAfterEach() {
        // Help the garbage collector; not strictly necessary.
        model = null;
    }

    private static byte[] serialize(Model m) throws IOException {
        try (ByteArrayOutputStream bos = new ByteArrayOutputStream();
            ObjectOutputStream out = new ObjectOutputStream(bos)) {
            out.writeObject(m);
            out.flush();
            return bos.toByteArray();
        }
    }

    private static Model deserialize(byte[] data) throws IOException, ClassNotFoundException {
        try (ByteArrayInputStream bis = new ByteArrayInputStream(data);
            ObjectInputStream in = new ObjectInputStream(bis)) {
            return (Model) in.readObject();
        }
    }

    @Test
    void markAsSkipped_setsSkippedFlag() {
        // given
        assertFalse(model.isSkipped(), "Pre‑condition: skipped flag should be false");
        // when
        model.markAsSkipped();
        // then
        assertTrue(model.isSkipped(), "markAsSkipped should set the skipped flag to true");
    }

    @Test
    void markAsSkipped_doesNotChangeHandledFlag() {
        // given
        assertFalse(model.isHandled(), "Pre‑condition: handled flag should be false");
        // when
        model.markAsSkipped();
        // then
        assertFalse(model.isHandled(), "Handled flag must remain unchanged after markAsSkipped");
    }

    @Test
    void markAsSkipped_isIdempotent() {
        // when called multiple times
        model.markAsSkipped();
        model.markAsSkipped();
        // then
        assertTrue(model.isSkipped(), "Skipped flag should stay true after repeated calls");
    }

    @Test
    void markAsSkipped_doesNotAffectOtherProperties() {
        // given: populate some other fields
        model.setTag("testTag");
        model.setLineNumber(42);
        model.addText("sample body text");
        // when
        model.markAsSkipped();
        // then: other properties remain unchanged
        assertEquals("testTag", model.getTag(), "Tag should remain unchanged");
        assertEquals(42, model.getLineNumber(), "Line number should remain unchanged");
        assertEquals("sample body text", model.getBodyText(), "Body text should remain unchanged");
        assertTrue(model.getSubModels().isEmpty(), "Sub‑models list should remain unchanged (empty)");
    }

    @Test
    @DisplayName("markAsSkipped does not modify handled flag when it is already true")
    void markAsSkipped_doesNotChangeHandledWhenAlreadyHandled() {
        // given
        model.markAsHandled();
        assertTrue(model.isHandled(), "Pre‑condition: model must be handled");
        // when
        model.markAsSkipped();
        // then
        assertTrue(model.isHandled(), "Handled flag must stay true");
        assertTrue(model.isSkipped(), "Skipped flag must be true");
    }

    @Test
    @DisplayName("markAsSkipped leaves sub‑models unchanged")
    void markAsSkipped_doesNotAlterSubModels() {
        // given a parent with a child
        Model child = new Model();
        child.setTag("child");
        model.addSubModel(child);
        assertEquals(1, model.getSubModels().size(), "Pre‑condition: one sub‑model present");
        // when
        model.markAsSkipped();
        // then
        List<Model> subs = model.getSubModels();
        assertEquals(1, subs.size(), "Sub‑models count must stay the same");
        assertSame(child, subs.get(0), "The actual sub‑model instance must stay unchanged");
    }

    @Test
    @DisplayName("markAsSkipped works when tag and bodyText are null")
    void markAsSkipped_withNullFields() {
        // tag and bodyText are null by default
        assertNull(model.getTag(), "Pre‑condition: tag is null");
        assertNull(model.getBodyText(), "Pre‑condition: bodyText is null");
        assertEquals(0, model.getLineNumber(), "Pre‑condition: lineNumber defaults to 0");
        // when
        model.markAsSkipped();
        // then
        assertTrue(model.isSkipped(), "Skipped flag must be true");
        assertNull(model.getTag(), "Tag should remain null");
        assertNull(model.getBodyText(), "BodyText should remain null");
        assertEquals(0, model.getLineNumber(), "LineNumber should stay at default 0");
    }

    @Test
    @DisplayName("duplicate creates independent skipped state")
    void markAsSkipped_afterDuplicate() {
        // given an original model with some state
        model.setTag("orig");
        model.addText("orig body");
        model.setLineNumber(7);
        Model original = model;
        // duplicate
        Model duplicate = Model.duplicate(original);
        assertNotSame(original, duplicate, "duplicate must be a different instance");
        // ensure flags are initially the same
        assertFalse(original.isSkipped(), "Original should start with skipped = false");
        assertFalse(duplicate.isSkipped(), "Duplicate should start with skipped = false");
        // when
        duplicate.markAsSkipped();
        // then
        assertTrue(duplicate.isSkipped(), "Duplicate's skipped flag must be true");
        assertFalse(original.isSkipped(), "Original's skipped flag must stay false");
        // other fields must stay equal (deep copy)
        assertEquals(original.getTag(), duplicate.getTag(), "Tag must be copied");
        assertEquals(original.getBodyText(), duplicate.getBodyText(), "Body text must be copied");
        assertEquals(original.getLineNumber(), duplicate.getLineNumber(), "Line number must be copied");
    }

    @Test
    @DisplayName("markAsSkipped after resetForReuse")
    void markAsSkipped_afterResetForReuse() {
        // given a model with full state and handled = true
        model.setTag("resetTag");
        model.addText("reset body");
        model.setLineNumber(99);
        model.markAsHandled();
        assertTrue(model.isHandled(), "Pre‑condition: handled flag true");
        // when reset
        model.resetForReuse();
        // then reset should have cleared the handled flag but kept other fields
        assertFalse(model.isHandled(), "Handled flag must be cleared by resetForReuse");
        assertEquals("resetTag", model.getTag(), "Tag must survive reset");
        assertEquals("reset body", model.getBodyText(), "Body text must survive reset");
        assertEquals(99, model.getLineNumber(), "Line number must survive reset");
        // now mark as skipped
        model.markAsSkipped();
        // then
        assertTrue(model.isSkipped(), "Skipped flag must be true after markAsSkipped");
        assertFalse(model.isHandled(), "Handled flag must remain false");
    }

    @Test
    @DisplayName("markAsSkipped is idempotent when both flags already true")
    void markAsSkipped_whenHandledAndSkipped() {
        // given
        model.markAsHandled();
        model.markAsSkipped();
        assertTrue(model.isHandled(), "Pre‑condition: handled true");
        assertTrue(model.isSkipped(), "Pre‑condition: skipped true");
        // when
        // second call
        model.markAsSkipped();
        // then
        assertTrue(model.isHandled(), "Handled flag must stay true");
        assertTrue(model.isSkipped(), "Skipped flag must stay true");
    }

    @Test
    @DisplayName("markAsSkipped works after serialization/deserialization")
    void markAsSkipped_afterSerializationRoundTrip() throws IOException, ClassNotFoundException {
        // given a fully populated model
        model.setTag("serialTag");
        model.addText("serial body");
        model.setLineNumber(123);
        Model child = new Model();
        child.setTag("child");
        model.addSubModel(child);
        // serialize
        byte[] serialized = serialize(model);
        // deserialize
        Model deserialized = deserialize(serialized);
        // sanity checks on deserialized state
        assertEquals("serialTag", deserialized.getTag(), "Tag must survive serialization");
        assertEquals("serial body", deserialized.getBodyText(), "Body text must survive serialization");
        assertEquals(123, deserialized.getLineNumber(), "Line number must survive serialization");
        assertEquals(1, deserialized.getSubModels().size(), "Sub‑model count must survive serialization");
        assertEquals("child", deserialized.getSubModels().get(0).getTag(), "Sub‑model data must survive serialization");
        // when
        deserialized.markAsSkipped();
        // then
        assertTrue(deserialized.isSkipped(), "Skipped flag must be true after markAsSkipped");
        // ensure other fields unchanged
        assertEquals("serialTag", deserialized.getTag(), "Tag must remain unchanged");
        assertEquals("serial body", deserialized.getBodyText(), "Body text must remain unchanged");
        assertEquals(123, deserialized.getLineNumber(), "Line number must remain unchanged");
        assertEquals(1, deserialized.getSubModels().size(), "Sub‑model list size must remain unchanged");
    }
}
