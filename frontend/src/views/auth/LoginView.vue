<template>
  <section class="mx-auto max-w-xl rounded-[2rem] border border-white/80 bg-white/90 p-6 shadow-[0_24px_70px_-42px_rgba(15,23,42,0.36)] backdrop-blur sm:p-8">
    <PageHeader
      :label="$t('login.label')"
      :title="$t('login.title')"
      :description="$t('login.description')"
    />

    <FeedbackBanner class="mt-6" :message="infoMessage" tone="success" />
    <FeedbackBanner class="mt-4" :message="errorMessage" tone="error" />

    <form class="mt-8 space-y-4" @submit.prevent="submitLogin">
      <TextInput v-model="form.username" :label="$t('login.usernameLabel')" required />
      <TextInput
        v-model="form.password"
        :label="$t('login.passwordLabel')"
        type="password"
        :trim="false"
        required
      />
      <Button type="submit" class="w-full" :disabled="isSubmitting">
        {{ isSubmitting ? $t('common.loading') : $t('login.continueButton') }}
      </Button>
    </form>

    <p class="mt-6 text-sm leading-6 text-slate-600">
      {{ $t('login.registerPrompt') }}
      <RouterLink class="font-semibold text-emerald-700 outline-none transition hover:text-emerald-600 focus-visible:rounded-md focus-visible:ring-4 focus-visible:ring-emerald-100" to="/register">
        {{ $t('login.registerLink') }}
      </RouterLink>
    </p>
  </section>
</template>

<script setup>
import { reactive, ref, watch } from 'vue'
import { RouterLink, useRoute, useRouter } from 'vue-router'
import { useI18n } from 'vue-i18n'
import PageHeader from '../../shared/components/ui/PageHeader.vue'
import TextInput from '../../shared/components/ui/TextInput.vue'
import Button from '../../shared/components/ui/Button.vue'
import FeedbackBanner from '../../shared/components/ui/FeedbackBanner.vue'
import { useAuth } from '../../shared/composables/useAuth'

const form = reactive({
  username: '',
  password: '',
})

const auth = useAuth()
const route = useRoute()
const router = useRouter()
const { t } = useI18n()

const isSubmitting = ref(false)
const errorMessage = ref('')
const infoMessage = ref('')

watch(
  () => route.query,
  (query) => {
    form.username = typeof query.username === 'string' ? query.username : form.username
    infoMessage.value = query.registered === '1' ? t('login.registrationSuccess') : ''
  },
  { immediate: true },
)

const resolveRedirectTarget = () => {
  if (typeof route.query.redirect === 'string' && route.query.redirect.startsWith('/')) {
    return route.query.redirect
  }

  return '/'
}

const submitLogin = async () => {
  isSubmitting.value = true
  errorMessage.value = ''
  infoMessage.value = ''

  try {
    await auth.login({
      username: form.username,
      password: form.password,
    })
    await router.push(resolveRedirectTarget())
  } catch (error) {
    errorMessage.value = error.message
  } finally {
    isSubmitting.value = false
  }
}
</script>
