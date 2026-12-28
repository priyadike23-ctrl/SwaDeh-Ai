/** @type {import('tailwindcss').Config} */
export default {
  darkMode: 'class',
  content: ['./index.html', './src/**/*.{js,ts,jsx,tsx}'],
  theme: {
    extend: {
      colors: {
        brand: {
          DEFAULT: '#175CD3',
          dark: '#10429A',
          container: '#E6F0FF',
          onContainer: '#0C3275',
        },
        teal: {
          brand: '#0D9488',
          container: '#D9F3EF',
          onContainer: '#063B36',
        },
        mint: {
          brand: '#1FA971',
          container: '#DCF6EA',
          onContainer: '#08472D',
        },
        amber: {
          brand: '#D97706',
          container: '#FEF3DC',
          onContainer: '#5C3202',
        },
        emergency: {
          brand: '#DC2626',
          container: '#FDECEC',
          onContainer: '#650D0D',
        },
        clinical: {
          bg: '#F4F8FD',
          surface: '#FFFFFF',
          variant: '#EAF1F9',
          outline: '#CAD8EB',
          outlineVariant: '#E1EAF5',
          ink: '#0F2038',
          secondary: '#425874',
          muted: '#6B7F99',
        },
      },
      fontFamily: {
        sans: ['"Plus Jakarta Sans"', '"Noto Sans Devanagari"', 'system-ui', '-apple-system', 'sans-serif'],
      },
    },
  },
  plugins: [],
};
