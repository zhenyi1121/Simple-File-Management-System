<script setup>
import { onMounted, onUnmounted, ref } from "vue";
import Notebook from "./components/Notebook.vue";
import { request } from "./api/notes";

const user = ref(null);
const checking = ref(true);
const unavailable = ref(false);
const busy = ref(false);
const signup = ref(false);
const username = ref("");
const password = ref("");
const error = ref("");
const dark = ref(document.documentElement.dataset.theme === "dark");

function toggleTheme() {
  dark.value = !dark.value;
  const theme = dark.value ? "dark" : "light";
  document.documentElement.dataset.theme = theme;
  try {
    localStorage.setItem("notes-theme", theme);
  } catch {}
}

async function restore() {
  checking.value = true;
  unavailable.value = false;
  try {
    user.value = await request("/auth/me");
  } catch (e) {
    user.value = null;
    unavailable.value = e.status !== 401;
  } finally {
    checking.value = false;
  }
}

function expired() {
  user.value = null;
  error.value = "Your session expired. Log in again.";
}
const channel =
  typeof BroadcastChannel === "function"
    ? new BroadcastChannel("notes-account")
    : null;
onMounted(() => {
  window.addEventListener("notes-session-expired", expired);
  if (channel) channel.onmessage = () => location.reload();
  restore();
});
onUnmounted(() => {
  window.removeEventListener("notes-session-expired", expired);
  channel?.close();
});

async function authenticate() {
  if (busy.value) return;
  busy.value = true;
  error.value = "";
  try {
    user.value = await request(
      signup.value ? "/auth/signup" : "/auth/login",
      "POST",
      { username: username.value.trim(), password: password.value },
    );
    password.value = "";
    channel?.postMessage("changed");
  } catch (e) {
    error.value =
      e.status === 409
        ? "That username is already taken."
        : e.status === 401
          ? "Incorrect username or password."
          : e.message;
  } finally {
    busy.value = false;
  }
}

async function logout() {
  busy.value = true;
  error.value = "";
  try {
    await request("/auth/logout", "POST");
    user.value = null;
    signup.value = false;
    channel?.postMessage("changed");
  } catch (e) {
    error.value = e.message;
  } finally {
    busy.value = false;
  }
}

function switchMode() {
  signup.value = !signup.value;
  error.value = "";
  password.value = "";
}
</script>

<template>
  <header
    class="border-b border-[#395276] bg-[#102440] text-[#f2f6ff] [&_.secondary]:border-[#415a7b] [&_.secondary]:bg-[#1b3457] [&_.secondary]:text-[#e7efff] max-sm:[&_.frame]:min-h-14 max-sm:[&_.frame]:flex-nowrap"
  >
    <div
      class="frame flex min-h-16 flex-wrap items-center justify-between gap-2 py-2"
    >
      <span
        class="font-display text-[clamp(1.5rem,1.1rem+1.8vw,2rem)] leading-[1.15] font-semibold tracking-tight"
        >Note Manager</span
      >
      <div
        class="max-sm:shrink-0 max-sm:items-center max-sm:gap-1.5 max-sm:[&_button]:text-xs max-sm:[&_button]:min-h-8 max-sm:[&_button]:py-1 max-sm:[&_button]:px-2 flex gap-2"
      >
        <button
          class="secondary group grid size-10 place-items-center p-0! perspective-[12rem] max-sm:size-8"
          aria-label="Dark theme"
          :aria-pressed="dark"
          @click="toggleTheme"
        >
          <span
            aria-hidden="true"
            class="grid transform-3d group-aria-pressed:rotate-y-180 motion-safe:transition-transform motion-safe:duration-320"
          >
            <span class="[grid-area:1/1] text-xl leading-none backface-hidden"
              >☀</span
            >
            <span
              class="[grid-area:1/1] text-xl leading-none backface-hidden rotate-y-180"
              >☾</span
            >
          </span>
        </button>
        <button v-if="user" class="secondary" :disabled="busy" @click="logout">
          Log out
        </button>
      </div>
    </div>
  </header>
  <p v-if="checking" class="frame mt-12" role="status">Opening notebook…</p>
  <div v-else-if="unavailable" class="frame empty">
    <p role="alert">Could not connect to your notebook.</p>
    <button class="secondary mt-4" @click="restore">Try again</button>
  </div>
  <template v-else-if="user">
    <p v-if="error" class="frame mt-4 text-danger" role="alert">{{ error }}</p>
    <Notebook :key="user.id" :username="user.username" />
  </template>
  <main v-else class="frame py-12 sm:py-20">
    <div
      class="panel mx-auto grid max-w-[54rem] overflow-hidden rounded-[1.35rem] sm:grid-cols-[minmax(0,.9fr)_minmax(0,1.1fr)]"
    >
      <div
        aria-hidden="true"
        class="book-pattern grid min-h-24 place-items-center sm:min-h-88"
      >
        <span
          class="relative aspect-3/4 w-[3.4rem] -rotate-13 rounded-[5px_12px_12px_5px] border border-[#90a6c5] bg-[linear-gradient(90deg,#213f68_7%,#6981a4_8%,#25466e_9%,#315480)] shadow-[3px_4px_#e0e6f1,5px_6px_#879bb5,7px_8px_#d5dfee,12px_20px_24px_#091a325c] before:absolute before:inset-[12%_12%_14%_18%] before:rounded-sm before:border before:border-[#a5b8d0] after:absolute after:top-0 after:right-[19%] after:h-[36%] after:w-[9%] after:bg-[#e1bd83] after:[clip-path:polygon(0_0,100%_0,100%_100%,50%_90%,0_100%)] sm:w-[43%]"
        ></span>
      </div>
      <form
        class="min-w-0 content-center [&_.primary]:py-3 grid gap-5 p-6 sm:p-10"
        @submit.prevent="authenticate"
      >
        <h1 class="display text-4xl">
          {{ signup ? "Create an account" : "Log in" }}
        </h1>
        <label class="field"
          >Username
          <input
            class="field-input"
            v-model.trim="username"
            autocomplete="username"
            required
            minlength="3"
            maxlength="40"
            pattern="[A-Za-z0-9_]{3,40}"
            title="3–40 letters, numbers, or underscores"
          />
          <small v-if="signup" class="text-muted font-normal"
            >3–40 letters, numbers, or underscores.</small
          >
        </label>
        <label class="field"
          >Password
          <input
            class="field-input"
            v-model="password"
            type="password"
            :autocomplete="signup ? 'new-password' : 'current-password'"
            required
            minlength="8"
            maxlength="128"
          />
          <small v-if="signup" class="text-muted font-normal"
            >Use at least 8 characters.</small
          >
        </label>
        <p v-if="error" role="alert" class="text-danger">{{ error }}</p>
        <button class="primary" :disabled="busy">
          {{ signup ? "Create account" : "Log in" }}
        </button>
        <button
          type="button"
          class="text-accent underline"
          :disabled="busy"
          @click="switchMode"
        >
          {{ signup ? "Already have an account? Log in" : "New here? Sign up" }}
        </button>
      </form>
    </div>
  </main>
</template>
