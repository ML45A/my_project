// Cinema Editorial Design System — JavaScript Tokens

export const colors = {
  primary: '#C41E3A',
  primaryLight: '#E8576B',
  primaryDark: '#8B0000',

  accent: '#D4A574',
  accentLight: '#E8CC9A',
  accentDark: '#A0784C',

  success: '#2D8B4E',
  warning: '#D4782F',
  error: '#C41E3A',
  info: '#5B7FA5',

  background: '#1A1A1A',
  surface: '#252525',
  surfaceDark: '#141414',

  foreground: '#F5F0EB',
  foregroundLight: '#E0D8CF',
  muted: '#2E2E2E',
  textLight: '#8A8279',

  border: 'rgba(245, 240, 235, 0.12)',
  borderLight: 'rgba(245, 240, 235, 0.2)',

  ring: '#C41E3A',
  ringLight: '#E8576B',

  gradientPrimary: 'linear-gradient(135deg, #8B0000 0%, #C41E3A 50%, #E8576B 100%)',
  gradientAccent: 'linear-gradient(135deg, #A0784C 0%, #D4A574 50%, #E8CC9A 100%)',
  gradientDark: 'linear-gradient(180deg, #1A1A1A 0%, #252525 50%, #141414 100%)'
}

export const fonts = {
  display: "'DM Serif Display', 'Noto Serif SC', 'STSong', serif",
  body: "'Source Serif 4', 'Noto Serif SC', Georgia, serif",
  mono: "'JetBrains Mono', 'Cascadia Code', 'Consolas', monospace",
  sans: "system-ui, -apple-system, 'PingFang SC', 'Microsoft YaHei', sans-serif"
}

export const spacing = {
  xs: '4px', sm: '8px', md: '16px', lg: '24px', xl: '32px', '2xl': '48px', '3xl': '64px'
}

export const radius = {
  sm: '4px', md: '8px', lg: '12px', xl: '16px', '2xl': '24px', full: '9999px'
}

export const animation = {
  fast: '150ms', normal: '200ms', slow: '300ms', glacial: '600ms'
}

export const easing = {
  easeOut: 'cubic-bezier(0.215, 0.61, 0.355, 1)',
  easeIn: 'cubic-bezier(0.55, 0.085, 0.68, 0.53)',
  easeInOut: 'cubic-bezier(0.645, 0.045, 0.355, 1)',
  spring: 'cubic-bezier(0.175, 0.885, 0.32, 1.275)'
}

export const zIndex = {
  base: 0, dropdown: 1000, sticky: 1020, fixed: 1030,
  modalBackdrop: 1040, modal: 1050, popover: 1060, tooltip: 1070
}

export default colors
