/** @type {import('tailwindcss').Config} */
module.exports = {
  content: ["./src/**/*.{js,jsx,ts,tsx}"],
  theme: {
    extend: {
      colors: {
        navy:  { DEFAULT: "#1B3A5C", light: "#254e7a" },
        brand: { DEFAULT: "#2563EB" },
        teal:  { DEFAULT: "#0F766E" },
      },
      fontFamily: { sans: ["Inter", "ui-sans-serif", "system-ui"] },
    },
  },
  plugins: [],
};
