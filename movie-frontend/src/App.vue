<template>
  <div id="app">
    <router-view />
  </div>
</template>

<script setup>
</script>

<style>
:focus-visible {
  outline: 2px solid var(--color-accent);
  outline-offset: 2px;
}

@media (prefers-reduced-motion: reduce) {
  *,
  *::before,
  *::after {
    animation-duration: 0.01ms !important;
    animation-iteration-count: 1 !important;
    transition-duration: 0.01ms !important;
  }
}

#app {
  font-family: var(--font-body);
  min-height: 100vh;
  background: var(--color-background);
  position: relative;
  overflow-x: hidden;
}

/* Film grain overlay */
#app::before {
  content: '';
  position: fixed;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  background-image: url("data:image/svg+xml,%3Csvg viewBox='0 0 256 256' xmlns='http://www.w3.org/2000/svg'%3E%3Cfilter id='noise'%3E%3CfeTurbulence type='fractalNoise' baseFrequency='0.9' numOctaves='4' stitchTiles='stitch'/%3E%3C/filter%3E%3Crect width='100%25' height='100%25' filter='url(%23noise)' opacity='0.03'/%3E%3C/svg%3E");
  pointer-events: none;
  z-index: 1;
}

/* Cinema curtain depth */
#app::after {
  content: '';
  position: fixed;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background:
    radial-gradient(ellipse at 20% 0%, rgba(196, 30, 58, 0.08) 0%, transparent 60%),
    radial-gradient(ellipse at 80% 100%, rgba(212, 165, 116, 0.04) 0%, transparent 60%),
    radial-gradient(ellipse at 50% 50%, rgba(139, 0, 0, 0.03) 0%, transparent 70%);
  pointer-events: none;
  z-index: 0;
}

/* Typography defaults */
h1, h2, h3, h4, h5, h6 {
  font-family: var(--font-display);
  font-weight: 400;
  letter-spacing: -0.02em;
}

code, pre, .mono {
  font-family: var(--font-mono);
}
</style>
