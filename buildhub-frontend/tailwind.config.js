/** @type {import('tailwindcss').Config} */
export default {
  content: ["./index.html", "./src/**/*.{js,jsx}"],
  theme: {
    extend: {
      colors: {
        blueprint: {
          900: "#0F2036",
          800: "#14283D",
          700: "#1F4368",
          600: "#2C5A85",
          500: "#3E7CB1",
          300: "#8FB8D9",
          100: "#DCEAF5",
        },
        paper: {
          100: "#F5F3ED",
          200: "#EDEAE0",
          300: "#E2DDCE",
        },
        ink: {
          900: "#1A1F26",
          700: "#3A4250",
          500: "#6B7280",
        },
        amber: {
          600: "#C87F1E",
          500: "#E8A33D",
          100: "#FBEACB",
        },
        signal: {
          green: "#3E8C5A",
          greenBg: "#E4F2E8",
          red: "#C1443A",
          redBg: "#F8E6E4",
        },
      },
      fontFamily: {
        display: ["'Space Grotesk'", "sans-serif"],
        body: ["'IBM Plex Sans'", "sans-serif"],
        mono: ["'IBM Plex Mono'", "monospace"],
      },
      backgroundImage: {
        "blueprint-grid":
          "linear-gradient(rgba(62,124,177,0.14) 1px, transparent 1px), linear-gradient(90deg, rgba(62,124,177,0.14) 1px, transparent 1px)",
      },
      backgroundSize: {
        grid: "28px 28px",
      },
      boxShadow: {
        card: "0 1px 2px rgba(15,32,54,0.06), 0 1px 12px rgba(15,32,54,0.05)",
      },
    },
  },
  plugins: [],
};
