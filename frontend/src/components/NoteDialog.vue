<script setup>
import { onMounted, ref } from "vue";

import RichEditor from "./RichEditor.vue";
import { noteText } from "../noteContent";

const props = defineProps({
  note: Object,
  deleting: Boolean,
  busy: Boolean,
  error: String,
});
const emit = defineEmits(["close", "save", "remove"]);
const dialog = ref(null);
const title = ref(props.note?.title ?? "");
const content = ref(props.note?.content ?? "");
onMounted(() => dialog.value.showModal());
</script>

<template>
  <dialog
    ref="dialog"
    class="panel m-auto max-h-[90dvh] overflow-auto text-ink backdrop:bg-[#071124a3]"
    :class="deleting ? 'w-[min(32rem,94vw)] motion-safe:open:animate-appear' : 'w-[min(46rem,94vw)] motion-safe:open:animate-note-pop'"
    aria-labelledby="dialog-title"
    @cancel.prevent="!busy && emit('close')"
  >
    <form
      class="grid gap-5 p-6 sm:p-8"
      @submit.prevent="
        deleting ? emit('remove') : emit('save', { title, content })
      "
    >
      <h2 id="dialog-title" class="display text-3xl">
        {{ deleting ? "Delete note?" : note ? "Edit note" : "New note" }}
      </h2>
      <p v-if="deleting" class="break-words">
        “{{ note.title }}” will be permanently deleted.
      </p>
      <template v-else>
        <label class="field"
          >Title<input class="field-input"
            v-model="title"
            autofocus
            required
            maxlength="160"
            placeholder="Note title"
        /></label>
        <RichEditor v-model="content" />
      </template>
      <p v-if="error" role="alert" class="text-danger">{{ error }}</p>
      <div class="flex flex-wrap justify-end gap-2">
        <button
          type="button"
          :autofocus="deleting"
          class="secondary"
          :disabled="busy"
          @click="emit('close')"
        >
          Cancel
        </button>
        <button
          :class="deleting ? 'danger' : 'primary'"
          :disabled="
            busy ||
            (!deleting &&
              (!title.trim() ||
                !noteText(content).trim() ||
                content.length > 50000))
          "
        >
          {{
            busy
              ? deleting
                ? "Deleting…"
                : "Saving…"
              : deleting
                ? "Delete note"
                : "Save note"
          }}
        </button>
      </div>
    </form>
  </dialog>
</template>
