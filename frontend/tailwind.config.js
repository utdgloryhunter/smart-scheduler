export default {
  content: ["./index.html", "./src/**/*.{js,jsx}"],
  theme: {
    extend: {
      colors: {
        sand: "#F4EFE7",
        ink: "#1B3137",
        sage: "#D6E6DF",
        moss: "#1F8A70",
        coral: "#D9485F",
        amber: "#DCA76A",
        cloud: "#FFFDF9",
      },
      fontFamily: {
        sans: ["Manrope", "Segoe UI", "sans-serif"],
        display: ["Fraunces", "Georgia", "serif"],
      },
      boxShadow: {
        card: "0 24px 60px -28px rgba(27, 49, 55, 0.28)",
      },
      keyframes: {
        rise: {
          "0%": { opacity: 0, transform: "translateY(16px)" },
          "100%": { opacity: 1, transform: "translateY(0)" },
        },
      },
      animation: {
        rise: "rise 0.45s ease-out both",
      },
    },
  },
  plugins: [],
};
