<script setup>
import { computed, onMounted, ref } from "vue";
import { listNotes, saveNote, deleteNote } from "../api/notes";
import NoteDialog from "./NoteDialog.vue";

import { noteText } from "../noteContent";

const notes = ref([]);
const loading = ref(true);
const loadError = ref("");
const query = ref("");
const modal = ref("");
const selected = ref(null);
const busy = ref(false);
const error = ref("");
const status = ref("");
defineProps({ username: { type: String, required: true } });
const sort = ref("recent");
const collator = new Intl.Collator(undefined, {
  sensitivity: "base",
  numeric: true,
});
const date = new Intl.DateTimeFormat(undefined, {
  month: "short",
  day: "numeric",
  year: "numeric",
});
const previews = computed(
  () => new Map(notes.value.map((note) => [note.id, noteText(note.content)])),
);
const visible = computed(() => {
  const term = query.value.trim().toLowerCase();
  return notes.value
    .filter((n) =>
      (n.title + "\n" + previews.value.get(n.id)).toLowerCase().includes(term),
    )
    .sort((a, b) => {
      const newest =
        Date.parse(b.updatedAt) - Date.parse(a.updatedAt) || b.id - a.id;
      if (sort.value === "oldest") return -newest;
      if (sort.value === "az")
        return collator.compare(a.title, b.title) || newest;
      if (sort.value === "za")
        return collator.compare(b.title, a.title) || newest;
      return newest;
    });
});

async function refresh() {
  loading.value = true;
  loadError.value = "";
  try {
    notes.value = await listNotes();
  } catch {
    loadError.value =
      "Could not load notes. Check your connection and try again.";
  } finally {
    loading.value = false;
  }
}
onMounted(refresh);

function open(mode, note = null) {
  selected.value = note;
  error.value = "";
  status.value = "";
  modal.value = mode;
}
async function submit(data) {
  if (busy.value) return;
  busy.value = true;
  error.value = "";
  try {
    const id = selected.value?.id;
    if (modal.value === "delete") {
      await deleteNote(id);
      notes.value = notes.value.filter((n) => n.id !== id);
      status.value = "Note deleted.";
    } else {
      const saved = await saveNote(id, data);
      notes.value = [saved, ...notes.value.filter((n) => n.id !== saved.id)];
      query.value = "";
      status.value = "Note saved.";
    }
    modal.value = "";
  } catch (e) {
    error.value = e.message;
  } finally {
    busy.value = false;
  }
}
</script>

<template>
  <main class="frame pb-16 pt-8 sm:pt-12">
    <div
      class="book-pattern rounded-[1.25rem] p-[clamp(1.5rem,5vw,3.6rem)] [&_h1]:wrap-anywhere [&_.text-accent]:text-[#a9c5ef] [&_.primary]:bg-[#eaf1fc] [&_.primary]:text-[#152e50] flex flex-wrap items-center justify-between gap-5"
    >
      <h1 class="display text-5xl sm:text-6xl">
        {{ username }}’s notes<span class="text-accent">.</span>
      </h1>
      <button
        class="primary"
        :disabled="loading || !!loadError"
        @click="open('edit')"
      >
        <span aria-hidden="true">＋</span> New note
      </button>
    </div>
    <div class="panel p-4 mt-5 flex flex-wrap items-center gap-4">
      <label
        class="relative w-full rounded-lg border border-line bg-surface px-3 py-2 sm:max-w-72 [&_input]:w-full [&_input]:min-w-0 [&_input]:rounded-md [&_input:focus]:outline-none after:pointer-events-none after:absolute after:inset-x-3 after:bottom-0 after:h-0.5 after:origin-left after:scale-x-0 after:rounded-sm after:bg-accent motion-safe:after:transition-transform motion-safe:after:duration-200 focus-within:after:scale-x-100 forced-colors:after:bg-[Highlight] forced-colors:after:forced-color-adjust-none flex items-center gap-4"
        ><span
          aria-hidden="true"
          class="relative size-[13px] rounded-full border-[1.5px] border-muted after:absolute after:-right-1 after:-bottom-0.5 after:h-[1.5px] after:w-[5px] after:rotate-45 after:bg-muted shrink-0"
        ></span
        ><input
          v-model="query"
          aria-label="Search notes"
          placeholder="Search notes"
          type="search"
      /></label>
      <label class="flex items-center gap-2 text-sm"
        >Sort by
        <span class="relative inline-flex items-center">
          <select v-model="sort" class="secondary appearance-none pr-11">
            <option value="recent">Recently updated</option>
            <option value="oldest">Oldest updated</option>
            <option value="az">Title A–Z</option>
            <option value="za">Title Z–A</option>
          </select>
          <span
            aria-hidden="true"
            class="pointer-events-none absolute right-4 size-2 -translate-y-0.5 rotate-45 border-r-2 border-b-2"
          ></span>
        </span>
      </label>
      <span
        class="max-sm:basis-full max-sm:text-right text-muted ml-auto text-sm"
        v-if="!loading && !loadError"
        >{{ visible.length }}
        {{ visible.length === 1 ? "note" : "notes" }}</span
      >
    </div>
    <p class="sr-only" role="status">{{ status }}</p>
    <div v-if="loading" role="status" class="empty">Loading notes…</div>
    <div v-else-if="loadError" class="empty">
      <p role="alert">{{ loadError }}</p>
      <button class="secondary mt-4" @click="refresh">Try again</button>
    </div>
    <div v-else-if="!visible.length" class="empty">
      <span
        aria-hidden="true"
        class="mx-auto mb-6 block h-[55px] w-[46px] -rotate-7 rounded-md border-2 border-accent shadow-[5px_4px_var(--color-line)] bg-[repeating-linear-gradient(to_bottom,transparent_0_6px,var(--color-line)_6px_8px)] bg-size-[24px_28px] bg-center bg-no-repeat"
      ></span>
      <h2 class="display text-3xl">
        {{ notes.length ? "No matching notes" : "Your notebook is empty" }}
      </h2>
      <p class="text-muted mt-2">
        {{
          notes.length
            ? "Try a different search."
            : "Create your first note to get started."
        }}
      </p>
      <button v-if="notes.length" class="secondary mt-4" @click="query = ''">
        Clear search
      </button>
    </div>
    <TransitionGroup
      v-else
      enter-active-class="motion-safe:transition-[opacity,transform,translate] motion-safe:duration-180"
      leave-active-class="motion-safe:transition-[opacity,transform,translate] motion-safe:duration-180"
      move-class="motion-safe:transition-transform motion-safe:duration-180"
      enter-from-class="opacity-0 translate-y-1"
      leave-to-class="opacity-0 translate-y-1"
      tag="ul"
      class="mt-6 grid gap-4 sm:grid-cols-2 lg:grid-cols-3"
    >
      <li
        v-for="note in visible"
        :key="note.id"
        class="panel relative before:pointer-events-none before:absolute before:-top-px before:right-5 before:h-[1.15rem] before:w-[.65rem] before:bg-accent before:[clip-path:polygon(0_0,100%_0,100%_100%,50%_78%,0_100%)] flex min-w-0 flex-col"
      >
        <button
          class="min-h-40 p-5 wrap-anywhere [&_h2]:pr-3 hover:[&_h2]:text-accent flex-1 text-left"
          :aria-label="'Open ' + note.title"
          @click="open('edit', note)"
        >
          <h2 class="display line-clamp-2 text-2xl">{{ note.title }}</h2>
          <p
            class="text-muted mt-3 line-clamp-4 whitespace-pre-wrap text-sm leading-relaxed"
          >
            {{ previews.get(note.id) }}
          </p>
        </button>
        <div
          class="mx-5 flex items-center justify-between border-t border-line py-2 text-xs"
        >
          <time class="text-muted" :datetime="note.updatedAt">{{
            date.format(new Date(note.updatedAt))
          }}</time>
          <button
            class="px-1 py-2 text-muted hover:text-danger"
            :aria-label="'Delete ' + note.title"
            @click="open('delete', note)"
          >
            Delete
          </button>
        </div>
      </li>
    </TransitionGroup>
  </main>
  <NoteDialog
    v-if="modal"
    :note="selected"
    :deleting="modal === 'delete'"
    :busy="busy"
    :error="error"
    @close="modal = ''"
    @save="submit"
    @remove="submit()"
  />
</template>
