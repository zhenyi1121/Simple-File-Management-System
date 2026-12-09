<script setup>
import { computed, onMounted, onUnmounted, ref } from "vue";
import { loadContent, noteText, saveContent } from "../noteContent";

const props = defineProps({ modelValue: { type: String, required: true } });
const emit = defineEmits(["update:modelValue"]);
const field = ref(null);
const text = ref("");
const words = computed(
  () => text.value.trim().split(/\s+/).filter(Boolean).length,
);
const active = ref([]);
let selection;
const groups = [
  [
    ["undo", "↶", "Undo"],
    ["redo", "↷", "Redo"],
  ],
  [
    ["bold", "B", "Bold"],
    ["italic", "I", "Italic"],
    ["underline", "U", "Underline"],
    ["strikeThrough", "S", "Strikethrough"],
  ],
  [
    ["insertUnorderedList", "• ☰", "Bulleted list"],
    ["insertOrderedList", "1. ☰", "Numbered list"],
  ],
  [
    ["outdent", "⇤", "Decrease indent"],
    ["indent", "⇥", "Increase indent"],
  ],
  [
    ["justifyLeft", "Left", "Align left"],
    ["justifyCenter", "Center", "Center text"],
    ["justifyRight", "Right", "Align right"],
  ],
  [["removeFormat", "T×", "Clear inline formatting"]],
];

function remember() {
  const current = window.getSelection();
  if (
    !current?.rangeCount ||
    !field.value?.contains(current.anchorNode) ||
    !field.value.contains(current.focusNode)
  )
    return;
  selection = current.getRangeAt(0).cloneRange();
  active.value = groups
    .flat()
    .filter(([cmd]) => document.queryCommandState(cmd))
    .map(([cmd]) => cmd);
}

function sync() {
  text.value = field.value.innerText;
  emit("update:modelValue", saveContent(field.value));
  remember();
}

function command(name, value) {
  field.value.focus();
  if (selection && field.value.contains(selection.commonAncestorContainer)) {
    const current = window.getSelection();
    current.removeAllRanges();
    current.addRange(selection);
  }
  document.execCommand(name, false, value);
  sync();
}

function choose(event, name) {
  command(name, event.target.value);
  event.target.selectedIndex = 0;
}

function paste(event) {
  document.execCommand(
    "insertText",
    false,
    event.clipboardData.getData("text/plain"),
  );
}

onMounted(() => {
  loadContent(field.value, props.modelValue);
  text.value = noteText(props.modelValue);
  document.addEventListener("selectionchange", remember);
});
onUnmounted(() => document.removeEventListener("selectionchange", remember));
</script>

<template>
  <div>
    <span id="note-content-label" class="font-semibold">Content</span>
    <div class="mt-2 overflow-hidden rounded-xl border border-line">
      <div class="flex flex-wrap items-center gap-1.5 border-b border-line bg-page p-2 [&_select]:rich-control [&_select]:rounded-md" role="group" aria-label="Text formatting">
        <div v-for="group in groups" :key="group[0][0]" class="inline-flex">
          <button
            v-for="[cmd, icon, label] in group"
            :key="cmd"
            type="button"
            :title="label"
            :aria-label="label"
            class="rich-control first:rounded-l-md last:rounded-r-md not-first:border-s-0 hover:bg-accent hover:text-on-accent"
            :class="[{ bold: 'font-bold', italic: 'italic', underline: 'underline', strikeThrough: 'line-through' }[cmd], active.includes(cmd) && 'bg-accent! text-on-accent']"
            @mousedown.prevent
            @click="command(cmd)"
          >
            {{ icon }}
          </button>
        </div>
        <select
          aria-label="Paragraph style"
          @change="choose($event, 'formatBlock')"
        >
          <option disabled selected>Format</option>
          <option value="p">Paragraph</option>
          <option value="h2">Heading</option>
          <option value="h3">Subheading</option>
          <option value="blockquote">Quote</option>
        </select>
        <select aria-label="Font family" @change="choose($event, 'fontName')">
          <option disabled selected>Font</option>
          <option>Arial</option>
          <option>Georgia</option>
          <option>monospace</option>
        </select>
        <select aria-label="Font size" @change="choose($event, 'fontSize')">
          <option disabled selected>Size</option>
          <option value="2">Small</option>
          <option value="3">Normal</option>
          <option value="5">Large</option>
          <option value="6">Extra large</option>
        </select>
      </div>
      <div
        ref="field"
        class="min-h-44 max-h-[38vh] overflow-auto p-4 wrap-anywhere whitespace-pre-wrap focus-visible:outline-2 focus-visible:outline-accent focus-visible:-outline-offset-2 [&_ul]:list-disc [&_ol]:list-decimal [&_ol]:pl-[1.6em] [&_ul]:pl-[1.6em] [&_h2]:text-[1.55em] [&_h3]:text-[1.25em] [&_:is(h2,h3)]:my-[.3em] [&_:is(h2,h3)]:font-semibold [&_:is(h2,h3)]:leading-tight [&_blockquote]:ml-2 [&_blockquote]:border-l-[3px] [&_blockquote]:border-accent [&_blockquote]:pl-3"
        role="textbox"
        aria-multiline="true"
        aria-labelledby="note-content-label"
        contenteditable="true"
        @input="sync"
        @paste.prevent="paste"
        @drop.prevent
      ></div>
      <div class="border-t border-line bg-page px-3 py-1.5 text-right text-xs text-muted">
        {{ words }} {{ words === 1 ? "word" : "words" }} ·
        {{ text.length }} characters
      </div>
    </div>
    <p v-if="modelValue.length > 50000" class="text-danger" role="alert">
      This note exceeds the storage limit. Shorten the text or simplify the
      formatting to save.
    </p>
  </div>
</template>
