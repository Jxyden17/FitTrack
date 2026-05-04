<template>
  <header class="sticky top-0 z-50 border-b border-white/70 bg-white/80 shadow-[0_18px_50px_-38px_rgba(15,23,42,0.55)] backdrop-blur-xl">
    <nav class="mx-auto flex max-w-7xl items-center justify-between gap-3 px-4 py-3 sm:px-6 lg:px-8">
      <RouterLink to="/" class="flex min-w-0 items-center gap-3">
        <span class="flex h-11 w-11 shrink-0 items-center justify-center rounded-[1.1rem] bg-emerald-600 text-sm font-semibold tracking-[0.12em] text-white shadow-[0_14px_35px_-20px_rgba(5,150,105,0.85)]">
          WT
        </span>
        <div class="min-w-0">
          <p class="truncate text-xs font-semibold uppercase tracking-[0.22em] text-emerald-700">{{ $t('brand.name') }}</p>
          <p class="hidden max-w-[12rem] truncate text-sm font-medium text-slate-600 sm:block">{{ $t('brand.tagline') }}</p>
        </div>
      </RouterLink>

      <div
        v-if="auth.isAuthenticated.value"
        class="hidden items-center gap-1 rounded-full border border-slate-200 bg-white/75 p-1 shadow-[0_14px_40px_-32px_rgba(15,23,42,0.6)] md:flex"
      >
        <RouterLink
          v-for="link in visibleLinks"
          :key="link.to"
          :to="link.to"
          class="inline-flex min-h-10 items-center rounded-full px-4 py-2 text-sm font-medium transition"
          :class="isActive(link.to)
            ? 'bg-slate-950 text-white shadow-sm'
            : 'text-slate-600 hover:bg-slate-100 hover:text-slate-950'"
        >
          {{ $t(link.labelKey) }}
        </RouterLink>
      </div>

      <div class="hidden items-center gap-3 md:flex">
        <LanguageSwitcher class="hidden sm:flex" />
        <template v-if="auth.isAuthenticated.value">
          <span class="hidden text-sm font-medium text-slate-600 sm:inline">
            {{ $t('nav.welcome', { name: auth.currentUser.value?.username ?? '' }) }}
          </span>
          <Button variant="secondary" :disabled="isLoggingOut" @click="signOut">
            {{ $t('nav.logout') }}
          </Button>
        </template>
        <template v-else>
          <RouterLink to="/register">
            <Button variant="secondary">{{ $t('nav.register') }}</Button>
          </RouterLink>
          <RouterLink to="/login">
            <Button variant="primary">{{ $t('nav.signIn') }}</Button>
          </RouterLink>
        </template>
      </div>

      <button
        type="button"
        class="inline-flex h-11 w-11 shrink-0 items-center justify-center rounded-full border border-slate-200 bg-white/90 text-slate-700 shadow-[0_10px_30px_-26px_rgba(15,23,42,0.65)] transition active:scale-[0.98] md:hidden"
        :aria-expanded="isMobileMenuOpen"
        aria-controls="mobile-navigation"
        :aria-label="$t('common.menu')"
        @click="toggleMobileMenu"
      >
        <span class="sr-only">{{ $t('common.menu') }}</span>
        <span class="flex w-4 flex-col gap-1.5" aria-hidden="true">
          <span
            class="h-0.5 rounded-full bg-current transition"
            :class="isMobileMenuOpen ? 'translate-y-2 rotate-45' : ''"
          />
          <span
            class="h-0.5 rounded-full bg-current transition"
            :class="isMobileMenuOpen ? 'opacity-0' : ''"
          />
          <span
            class="h-0.5 rounded-full bg-current transition"
            :class="isMobileMenuOpen ? '-translate-y-2 -rotate-45' : ''"
          />
        </span>
      </button>
    </nav>

    <div
      v-show="isMobileMenuOpen"
      id="mobile-navigation"
      class="border-t border-slate-200/70 px-4 py-3 md:hidden"
    >
      <div class="mx-auto flex max-w-7xl flex-col gap-3">
        <div v-if="auth.isAuthenticated.value" class="flex flex-col gap-2">
          <RouterLink
            v-for="link in visibleLinks"
            :key="link.to"
            :to="link.to"
            class="inline-flex min-h-12 w-full items-center justify-between rounded-2xl px-4 py-3 text-sm font-semibold transition"
            :class="isActive(link.to)
              ? 'bg-slate-950 text-white shadow-[0_14px_35px_-24px_rgba(15,23,42,0.9)]'
              : 'bg-white/90 text-slate-600 ring-1 ring-slate-200 hover:bg-white hover:text-slate-950'"
            @click="closeMobileMenu"
          >
            {{ $t(link.labelKey) }}
          </RouterLink>
        </div>
        <div class="h-px bg-slate-200/80" />
        <div class="flex flex-col gap-2">
          <Button
            v-if="auth.isAuthenticated.value"
            class="w-full justify-center rounded-2xl"
            variant="secondary"
            :disabled="isLoggingOut"
            @click="signOut"
          >
            {{ $t('nav.logout') }}
          </Button>
          <template v-else>
            <RouterLink class="block" to="/register">
              <Button class="w-full rounded-2xl" variant="secondary" @click="closeMobileMenu">{{ $t('nav.register') }}</Button>
            </RouterLink>
            <RouterLink class="block" to="/login">
              <Button class="w-full rounded-2xl" variant="primary" @click="closeMobileMenu">{{ $t('nav.signIn') }}</Button>
            </RouterLink>
          </template>
          <LanguageSwitcher class="w-full sm:hidden" />
        </div>
      </div>
    </div>
  </header>
</template>

<script setup>
import { computed, ref, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import Button from '../ui/Button.vue'
import LanguageSwitcher from '../ui/LanguageSwitcher.vue'
import { useAuth } from '../../composables/useAuth'

const props = defineProps({
  links: {
    type: Array,
    default: () => [
      { labelKey: 'nav.home', to: '/' },
      { labelKey: 'nav.weight', to: '/weight' },
      { labelKey: 'nav.insights', to: '/insights' },
    ],
  },
})

const route = useRoute()
const router = useRouter()
const auth = useAuth()
const isLoggingOut = ref(false)
const isMobileMenuOpen = ref(false)
const visibleLinks = computed(() => props.links)

const isActive = (path) => route.path === path
const toggleMobileMenu = () => {
  isMobileMenuOpen.value = !isMobileMenuOpen.value
}

const closeMobileMenu = () => {
  isMobileMenuOpen.value = false
}

watch(
  () => route.fullPath,
  () => {
    closeMobileMenu()
  },
)

const signOut = async () => {
  isLoggingOut.value = true

  try {
    await auth.logout()
    closeMobileMenu()
    await router.push('/login')
  } finally {
    isLoggingOut.value = false
  }
}
</script>
