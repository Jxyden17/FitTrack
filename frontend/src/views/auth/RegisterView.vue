<template>
  <section class="mx-auto max-w-xl rounded-[2rem] border border-white/80 bg-white/90 p-6 shadow-[0_24px_70px_-42px_rgba(15,23,42,0.36)] backdrop-blur sm:p-8">
    <PageHeader
      :label="$t('register.label')"
      :title="$t('register.title')"
      :description="$t('register.description')"
    />

    <FeedbackBanner class="mt-6" :message="errorMessage" tone="error" />

    <form class="mt-8 space-y-4" @submit.prevent="submitRegistration">
      <TextInput v-model="form.username" :label="$t('register.usernameLabel')" required />
      <TextInput
        v-model="form.password"
        :label="$t('register.passwordLabel')"
        type="password"
        :trim="false"
        required
      />

      <Button type="submit" class="w-full" :disabled="isSubmitting">
        {{ isSubmitting ? $t('common.creating') : $t('register.continueButton') }}
      </Button>
    </form>

    <p class="mt-6 text-sm leading-6 text-slate-600">
      {{ $t('register.loginPrompt') }}
      <RouterLink class="font-semibold text-emerald-700 outline-none transition hover:text-emerald-600 focus-visible:rounded-md focus-visible:ring-4 focus-visible:ring-emerald-100" to="/login">
        {{ $t('register.loginLink') }}
      </RouterLink>
    </p>
  </section>
</template>

<script setup>
import { reactive, ref } from 'vue'
import { RouterLink, useRouter } from 'vue-router'
import PageHeader from '../../shared/components/ui/PageHeader.vue'
import TextInput from '../../shared/components/ui/TextInput.vue'
import Button from '../../shared/components/ui/Button.vue'
import FeedbackBanner from '../../shared/components/ui/FeedbackBanner.vue'
import { useAuth } from '../../shared/composables/useAuth'

const auth = useAuth()
const router = useRouter()

const form = reactive({
  username: '',
  password: '',
})

const isSubmitting = ref(false)
const errorMessage = ref('')

const submitRegistration = async () => {
  isSubmitting.value = true
  errorMessage.value = ''

  try {
    await auth.register({
      username: form.username,
      password: form.password,
    })

    await router.push({
      name: 'login',
      query: {
        registered: '1',
        username: form.username,
      },
    })
  } catch (error) {
    errorMessage.value = error.message
  } finally {
    isSubmitting.value = false
  }
}
</script>
