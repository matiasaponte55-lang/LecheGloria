/** @type {import('tailwindcss').Config} */
export default {
  content: ['./index.html', './src/**/*.{js,ts,jsx,tsx}'],
  theme: {
    extend: {
      colors: {
        gloria: {
          blue: '#003A70',
          dark: '#002447',
          red: '#C8102E',
          gold: '#F2A900',
          light: '#EBF3FA',
        },
      },
    },
  },
  plugins: [],
};
