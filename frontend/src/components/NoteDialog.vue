<script setup>
import { onMounted, ref } from 'vue'

import RichEditor from './RichEditor.vue'
import { noteText } from '../noteContent'

const props = defineProps({ note: Object, deleting: Boolean, busy: Boolean, error: String })
const emit = defineEmits(['close', 'save', 'remove'])
const dialog = ref(null)
const fullPage = ref(false)
const title = ref(props.note?.title ?? '')
const content = ref(props.note?.content ?? '')
onMounted(() => dialog.value.showModal())
</script>

<template>
  <dialog ref="dialog" class="m-auto overflow-auto text-ink backdrop:bg-[#071124a3]"
    :class="[fullPage ? 'h-dvh max-h-none w-full max-w-none bg-surface' : 'panel max-h-[90dvh]',
      deleting ? 'w-[min(32rem,94vw)] motion-safe:open:animate-appear' : !fullPage && 'w-[min(46rem,94vw)] motion-safe:open:animate-note-pop']"
    aria-labelledby="dialog-title" @cancel.prevent="!busy && emit('close')">
    <form class="grid gap-5 p-6 sm:p-8" :class="fullPage && 'mx-auto max-w-4xl'" @submit.prevent="deleting ? emit('remove') : emit('save', { title, content })">
      <div class="flex items-center justify-between gap-3">
        <h2 id="dialog-title" class="display text-3xl">{{ deleting ? 'Delete note?' : note ? 'Edit note' : 'New note' }}</h2>
        <button v-if="!deleting" type="button" class="secondary grid size-10 shrink-0 place-items-center p-0"
          :aria-label="fullPage ? 'Collapse note' : 'Expand note'" :title="fullPage ? 'Collapse note' : 'Expand note'"
          @click="fullPage = !fullPage">
          <svg aria-hidden="true" width="18" height="18" viewBox="0 0 24 24" fill="none"
            stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
            <path :d="fullPage ? 'M21 3l-7 7m0-6v6h6M3 21l7-7m-6 0h6v6' : 'M14 10l7-7m-6 0h6v6M10 14l-7 7m0-6v6h6'" />
          </svg>
        </button>
      </div>
      <p v-if="deleting" class="break-words">“{{ note.title }}” will be permanently deleted.</p>
      <template v-else>
        <label class="field">Title<input class="field-input" v-model="title" autofocus required maxlength="160" placeholder="Note title"></label>
        <RichEditor v-model="content" :class="fullPage && '[&_[contenteditable]]:min-h-[55dvh] [&_[contenteditable]]:max-h-none'" />
      </template>
      <p v-if="error" role="alert" class="text-danger">{{ error }}</p>
      <div class="flex flex-wrap justify-end gap-2">
        <button type="button" :autofocus="deleting" class="secondary" :disabled="busy" @click="emit('close')">Cancel</button>
        <button :class="deleting ? 'danger' : 'primary'" :disabled="busy || (!deleting && (!title.trim() || !noteText(content).trim() || content.length > 50000))">
          {{ busy ? (deleting ? 'Deleting…' : 'Saving…') : deleting ? 'Delete note' : 'Save note' }}
        </button>
      </div>
    </form>
  </dialog>
</template>

