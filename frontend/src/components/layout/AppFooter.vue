<template>
  <footer class="border-t border-white/70 bg-white/55 backdrop-blur">
    <div class="mx-auto flex max-w-7xl flex-col items-center justify-between gap-3 px-4 py-6 text-center text-sm text-slate-500 sm:flex-row sm:px-6 sm:text-left lg:px-8">
      <p>
        {{ $t('footer.copyright', { year, brand: $t('brand.name'), tagline: $t('brand.tagline') }) }}
      </p>
    </div>
  </footer>
</template>

<script setup>
const year = new Date().getFullYear()
</script>
