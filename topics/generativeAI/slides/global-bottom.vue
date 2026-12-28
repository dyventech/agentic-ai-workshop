<template>
  <div v-if="$nav.currentLayout !== 'cover'" class="brand-foot">
    <span class="logo-mark" />
    <span>dyven.tech</span>
    <span class="pg">{{ $nav.currentPage }} / {{ $nav.total }}</span>
  </div>
</template>

<style scoped>
.brand-foot {
  position: absolute; right: 1.4rem; bottom: 0.9rem; z-index: 10;
  display: flex; align-items: center; gap: 0.45rem;
  background: var(--ink); color: var(--butter);
  font-family: var(--body); font-size: 0.62rem; font-weight: 700; letter-spacing: 0.06em;
  padding: 0.28rem 0.7rem; border-radius: 999px;
}
.pg { color: var(--ink3); font-weight: 500; }
</style>
