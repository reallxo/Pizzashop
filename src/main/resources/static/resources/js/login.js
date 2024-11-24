window.addEventListener("load", () => {
  window.scrollTo({
    top: document.querySelector("header").offsetHeight,
    behavior: "smooth",
  });
});
